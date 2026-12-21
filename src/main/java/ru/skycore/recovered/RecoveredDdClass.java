package ru.skycore.recovered;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredDdClass implements RecoveredRaClass {
   public static final float EXPLOSION_POWER = 6.0F;
   public static final float EXPLOSION_DIAMETER = 12.0F;

   public static float getExplosionDamage(Vec3 var0, Player var1, AABB var2, BlockPos var3, BlockPos var4) {
      if (mc.level == null || var1 == null || var0 == null || var2 == null) {
         return 0.0F;
      }

      if (!var1.isInvulnerable() && !var1.isCreative() && !var1.isSpectator()) {
         if (!var2.inflate(12.0).contains(var0) && var2.distanceToSqr(var0) > 144.0) {
            return 0.0F;
         }

         double var5 = Math.sqrt(squaredDistance(var2, var0)) / 12.0;
         if (var5 > 1.0) {
            return 0.0F;
         }

         float var7 = getExposure(var0, var2, var3, var4);
         if (var7 <= 0.0F) {
            return 0.0F;
         }

         double var8 = (1.0 - var5) * var7;
         float var10 = (float)((var8 * var8 + var8) / 2.0 * 7.0 * 12.0 + 1.0);
         return applyDamageReductions(var1, var10);
      } else {
         return 0.0F;
      }
   }

   public static float getDamageOfGhostBlock(Vec3 var0, Player var1, BlockPos var2) {
      AABB var3 = var1 == null ? null : var1.getBoundingBox();
      return getExplosionDamage(var0, var1, var3, null, var2);
   }

   private static float getProtectionAmount(Player var0) {
      float var1 = 0.0F;
      var1 += protectionPoints(var0.getItemBySlot(EquipmentSlot.HEAD));
      var1 += protectionPoints(var0.getItemBySlot(EquipmentSlot.CHEST));
      var1 += protectionPoints(var0.getItemBySlot(EquipmentSlot.LEGS));
      var1 += protectionPoints(var0.getItemBySlot(EquipmentSlot.FEET));
      return Math.min(var1, 20.0F);
   }

   public static float remainingHp(Player var0) {
      return var0 == null ? 0.0F : var0.getHealth() + var0.getAbsorptionAmount();
   }

   public static float getExplosionDamage(Vec3 var0, Player var1, AABB var2) {
      return getExplosionDamage(var0, var1, var2, null, null);
   }

   public static boolean isFluid(BlockPos var0) {
      if (mc.level != null && var0 != null) {
         FluidState var1 = mc.level.getFluidState(var0);
         return !var1.isEmpty() && (var1.is(FluidTags.WATER) || var1.is(FluidTags.LAVA));
      } else {
         return false;
      }
   }

   public static float getExplosionDamage(Vec3 var0, Player var1) {
      return getExplosionDamage(var0, var1, var1 == null ? null : var1.getBoundingBox(), null, null);
   }

   public static boolean intersectsEntityBox(BlockPos var0, Entity var1) {
      return var1 != null && var1.getBoundingBox().intersects(crystalOccupancy(var0));
   }

   public static boolean wouldPopTotem(Player var0, float var1) {
      return hasTotem(var0) && var1 >= remainingHp(var0) && var1 > 0.0F;
   }

   private static BlockHitResult clip(Vec3 var0, Vec3 var1) {
      return mc.level.clip(new ClipContext(var0, var1, Block.COLLIDER, Fluid.NONE, mc.player));
   }

   public static boolean wouldKill(Player var0, float var1) {
      return var0 != null && !hasTotem(var0) && var1 >= remainingHp(var0) && var1 > 0.0F;
   }

   public static AABB predictBox(Player var0, int var1) {
      if (var0 == null) {
         return new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      } else {
         AABB var2 = var0.getBoundingBox();
         Vec3 var3 = var0.getDeltaMovement();
         if (var1 <= 0) {
            return var2;
         } else {
            double var4 = var3.x * var1;
            double var6 = var3.z * var1;
            double var8 = var3.y * var1;
            if (var0.isFallFlying()) {
               return var2.move(var4, var8, var6);
            } else if (!var0.onGround()) {
               var8 += -0.08 * var1;
               return var2.move(var4, var8, var6);
            } else {
               return var2.move(var4, 0.0, var6);
            }
         }
      }
   }

   private static Vec3 nudgePast(Vec3 var0, Vec3 var1) {
      Vec3 var2 = var1.subtract(var0);
      double var3 = var2.length();
      return var3 < 1.0E-4 ? var1 : var0.add(var2.scale(0.05 / var3));
   }

   private static float getExposure(Vec3 var0, AABB var1, BlockPos var2, BlockPos var3) {
      double var4 = 1.0 / (var1.getXsize() * 2.0 + 1.0);
      double var6 = 1.0 / (var1.getYsize() * 2.0 + 1.0);
      double var8 = 1.0 / (var1.getZsize() * 2.0 + 1.0);
      if (!(var4 <= 0.0) && !(var6 <= 0.0) && !(var8 <= 0.0)) {
         double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
         double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
         int var14 = 0;
         int var15 = 0;

         for (double var16 = 0.0; var16 <= 1.0; var16 += var4) {
            for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
               for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
                  Vec3 var22 = new Vec3(
                     Mth.lerp(var16, var1.minX, var1.maxX) + var10, Mth.lerp(var18, var1.minY, var1.maxY), Mth.lerp(var20, var1.minZ, var1.maxZ) + var12
                  );
                  if (raycast(var22, var0, var2, var3) == Type.MISS) {
                     var14++;
                  }

                  var15++;
               }
            }
         }

         return var15 == 0 ? 0.0F : (float)var14 / var15;
      } else {
         return 0.0F;
      }
   }

   private static float applyDamageReductions(Player var0, float var1) {
      if (mc.level.getDifficulty() == Difficulty.EASY) {
         var1 = Math.min(var1 / 2.0F + 1.0F, var1);
      } else if (mc.level.getDifficulty() == Difficulty.HARD) {
         var1 = var1 * 3.0F / 2.0F;
      }

      float var2 = var0.getArmorValue();
      float var3 = (float)var0.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
      float var4 = 2.0F + var3 / 4.0F;
      float var5 = Mth.clamp(var2 - var1 / var4, var2 * 0.2F, 20.0F);
      var1 *= 1.0F - var5 / 25.0F;
      if (var0.hasEffect(MobEffects.RESISTANCE)) {
         int var6 = var0.getEffect(MobEffects.RESISTANCE).getAmplifier();
         int var7 = 25 - (var6 + 1) * 5;
         var1 = Math.max(var1 * var7 / 25.0F, 0.0F);
      }

      if (var1 <= 0.0F) {
         return 0.0F;
      }

      float var12 = getProtectionAmount(var0);
      if (var12 > 0.0F) {
         var1 *= 1.0F - Math.min(20.0F, var12) / 25.0F;
      }

      return var1;
   }

   private static float protectionPoints(ItemStack var0) {
      return enchantLevel(var0, Enchantments.PROTECTION) + enchantLevel(var0, Enchantments.BLAST_PROTECTION) * 2.0F;
   }

   public static boolean hasTotem(Player var0) {
      return var0 == null ? false : isTotem(var0.getOffhandItem()) || isTotem(var0.getMainHandItem());
   }

   public static boolean isTotem(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && (var0.is(Items.TOTEM_OF_UNDYING) || var0.has(DataComponents.DEATH_PROTECTION));
   }

   public static float getDamageIgnoringBlock(Vec3 var0, Player var1, BlockPos var2) {
      AABB var3 = var1 == null ? null : var1.getBoundingBox();
      return getExplosionDamage(var0, var1, var3, var2, null);
   }

   private RecoveredDdClass() {
   }

   public static boolean isFluidAtCrystal(BlockPos var0) {
      return mc.level != null && var0 != null ? isFluid(var0) || isFluid(var0.above()) : true;
   }

   public static boolean isCrystalBase(BlockState var0) {
      return var0 != null && (var0.is(Blocks.OBSIDIAN) || var0.is(Blocks.BEDROCK));
   }

   private static int enchantLevel(ItemStack var0, ResourceKey<Enchantment> var1) {
      if (var0 != null && !var0.isEmpty() && mc.level != null) {
         Holder var2 = (Holder)mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(var1).orElse(null);
         if (var2 == null) {
            return 0;
         }

         ItemEnchantments var3 = (ItemEnchantments)var0.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
         return var3.getLevel(var2);
      } else {
         return 0;
      }
   }

   private static double squaredDistance(AABB var0, Vec3 var1) {
      double var2 = Mth.clamp(var1.x, var0.minX, var0.maxX) - var1.x;
      double var4 = Mth.clamp(var1.y, var0.minY, var0.maxY) - var1.y;
      double var6 = Mth.clamp(var1.z, var0.minZ, var0.maxZ) - var1.z;
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   private static Type raycast(Vec3 var0, Vec3 var1, BlockPos var2, BlockPos var3) {
      if (mc.level != null && mc.player != null) {
         Vec3 var4 = var0;

         for (int var5 = 0; var5 < 20; var5++) {
            if (var3 != null) {
               AABB var6 = new AABB(var3);
               Optional<Vec3> var7 = var6.clip(var4, var1);
               BlockHitResult var8 = clip(var4, var1);
               if (var7.isPresent()) {
                  double var9 = var4.distanceToSqr(var7.get());
                  if ((var8.getType() != Type.BLOCK || var9 <= var4.distanceToSqr(var8.getLocation()) + 1.0E-6) && (var2 == null || !var3.equals(var2))) {
                     return Type.BLOCK;
                  }
               }
            }

            BlockHitResult var14 = clip(var4, var1);
            if (var14.getType() != Type.BLOCK) {
               return Type.MISS;
            }

            BlockPos var15 = var14.getBlockPos();
            if (var2 == null || !var15.equals(var2)) {
               return Type.BLOCK;
            }

            var4 = nudgePast(var14.getLocation(), var1);
         }

         return Type.BLOCK;
      } else {
         return Type.MISS;
      }
   }

   public static AABB crystalOccupancy(BlockPos var0) {
      return new AABB(var0).expandTowards(0.0, 1.0, 0.0);
   }
}
