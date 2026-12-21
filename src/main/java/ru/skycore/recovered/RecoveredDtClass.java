package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RecoveredDtClass implements RecoveredRaClass {
   public static float getDamageOfGhostBlock(Vec3 var0, Player var1, BlockPos var2) {
      if (mc.level != null && mc.level.getDifficulty() != Difficulty.PEACEFUL && var1 != null) {
         double var3 = 12.0;
         if (!new AABB(
               Mth.floor(var0.x - var3 - 1.0),
               Mth.floor(var0.y - var3 - 1.0),
               Mth.floor(var0.z - var3 - 1.0),
               Mth.floor(var0.x + var3 + 1.0),
               Mth.floor(var0.y + var3 + 1.0),
               Mth.floor(var0.z + var3 + 1.0)
            )
            .intersects(var1.getBoundingBox())) {
            return 0.0F;
         }

         if (var1.isInvulnerable()) {
            return 0.0F;
         }

         double var5 = var1.distanceToSqr(var0) / 144.0;
         if (var5 > 1.0) {
            return 0.0F;
         }

         double var7 = getExposureGhost(var0, var1, var2);
         double var9 = (1.0 - var5) * var7;
         return applyDamageReductions(var1, (float)Math.floor((var9 * var9 + var9) / 2.0 * 7.0 * var3 + 1.0));
      } else {
         return 0.0F;
      }
   }

   public static float getDamageIgnoringBlock(Vec3 var0, Player var1, BlockPos var2) {
      if (mc.level != null && mc.level.getDifficulty() != Difficulty.PEACEFUL && var1 != null && var2 != null) {
         double var3 = 12.0;
         if (!new AABB(
               Mth.floor(var0.x - var3 - 1.0),
               Mth.floor(var0.y - var3 - 1.0),
               Mth.floor(var0.z - var3 - 1.0),
               Mth.floor(var0.x + var3 + 1.0),
               Mth.floor(var0.y + var3 + 1.0),
               Mth.floor(var0.z + var3 + 1.0)
            )
            .intersects(var1.getBoundingBox())) {
            return 0.0F;
         }

         if (var1.isInvulnerable()) {
            return 0.0F;
         }

         double var5 = var1.distanceToSqr(var0) / 144.0;
         if (var5 > 1.0) {
            return 0.0F;
         }

         double var7 = getExposureIgnoreBlock(var0, var1, var2);
         double var9 = (1.0 - var5) * var7;
         return applyDamageReductions(var1, (float)Math.floor((var9 * var9 + var9) / 2.0 * 7.0 * var3 + 1.0));
      } else {
         return 0.0F;
      }
   }

   public static float getExplosionDamage(Vec3 var0, Player var1, boolean var2) {
      if (mc.level != null && mc.level.getDifficulty() != Difficulty.PEACEFUL && var1 != null) {
         if (!new AABB(
               Mth.floor(var0.x - 11.0),
               Mth.floor(var0.y - 11.0),
               Mth.floor(var0.z - 11.0),
               Mth.floor(var0.x + 13.0),
               Mth.floor(var0.y + 13.0),
               Mth.floor(var0.z + 13.0)
            )
            .intersects(var1.getBoundingBox())) {
            return 0.0F;
         }

         if (var1.isInvulnerable()) {
            return 0.0F;
         }

         double var3 = var1.distanceToSqr(var0) / 144.0;
         if (var3 > 1.0) {
            return 0.0F;
         }

         double var5 = getExposure(var0, var1.getBoundingBox(), var2);
         double var7 = (1.0 - var3) * var5;
         return applyDamageReductions(var1, (float)Math.floor((var7 * var7 + var7) / 2.0 * 7.0 * 12.0 + 1.0));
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

      DamageSource var2 = mc.level.damageSources().explosion(null, null);
      var1 = CombatRules.getDamageAfterAbsorb(var0, var1, var2, var0.getArmorValue(), (float)var0.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
      if (var0.hasEffect(MobEffects.RESISTANCE)) {
         int var3 = 25 - (var0.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
         var1 = Math.max(var1 * var3 / 25.0F, 0.0F);
      }

      if (var1 <= 0.0F) {
         return 0.0F;
      }

      float var8 = getProtectionAmount(
         var0.getItemBySlot(EquipmentSlot.HEAD),
         var0.getItemBySlot(EquipmentSlot.CHEST),
         var0.getItemBySlot(EquipmentSlot.LEGS),
         var0.getItemBySlot(EquipmentSlot.FEET)
      );
      if (var8 > 0.0F) {
         var1 = CombatRules.getDamageAfterMagicAbsorb(var1, var8);
      }

      return var1;
   }

   private static int getEnchantLevel(ItemStack var0, String var1) {
      if (var0 != null && !var0.isEmpty()) {
         ItemEnchantments var2 = var0.getEnchantments();

         for (Holder<Enchantment> var4 : var2.keySet()) {
            String var5 = var4.unwrapKey().map(var0x -> var0x.identifier().getPath()).orElse("");
            if (var1.equals(var5)) {
               return var2.getLevel(var4);
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   private static float getExposureGhost(Vec3 var0, AABB var1, Entity var2, BlockPos var3) {
      double var4 = 1.0 / ((var1.maxX - var1.minX) * 2.0 + 1.0);
      double var6 = 1.0 / ((var1.maxY - var1.minY) * 2.0 + 1.0);
      double var8 = 1.0 / ((var1.maxZ - var1.minZ) * 2.0 + 1.0);
      double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
      double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
      if (!(var4 < 0.0) && !(var6 < 0.0) && !(var8 < 0.0)) {
         int var14 = 0;
         int var15 = 0;

         for (double var16 = 0.0; var16 <= 1.0; var16 += var4) {
            for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
               for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
                  Vec3 var22 = new Vec3(
                     Mth.lerp(var16, var1.minX, var1.maxX) + var10, Mth.lerp(var18, var1.minY, var1.maxY), Mth.lerp(var20, var1.minZ, var1.maxZ) + var12
                  );
                  if (raycastGhost(new ClipContext(var22, var0, Block.COLLIDER, Fluid.NONE, var2), var3).getType() == Type.MISS) {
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

   private static BlockHitResult raycastGhost(ClipContext var0, BlockPos var1) {
      return (BlockHitResult)BlockGetter.traverseBlocks(var0.getFrom(), var0.getTo(), var0, (var2, var3) -> {
         BlockState var4 = var3.equals(var1) ? Blocks.OBSIDIAN.defaultBlockState() : mc.level.getBlockState(var3);
         VoxelShape var5 = var4.getCollisionShape(mc.level, var3);
         return var5.clip(var0.getFrom(), var0.getTo(), var3);
      }, var0x -> BlockHitResult.miss(var0x.getTo(), Direction.UP, BlockPos.containing(var0x.getTo())));
   }

   private static BlockHitResult raycastIgnoreBlock(ClipContext var0, BlockPos var1) {
      return (BlockHitResult)BlockGetter.traverseBlocks(
         var0.getFrom(),
         var0.getTo(),
         var0,
         (var2, var3) -> {
            BlockState var4 = var3.equals(var1) ? Blocks.AIR.defaultBlockState() : mc.level.getBlockState(var3);
            VoxelShape var5 = var4.getCollisionShape(mc.level, var3);
            return var5.clip(var0.getFrom(), var0.getTo(), var3);
         },
         var0x -> BlockHitResult.miss(
            var0x.getTo(),
            Direction.getApproximateNearest(var0x.getFrom().x - var0x.getTo().x, var0x.getFrom().y - var0x.getTo().y, var0x.getFrom().z - var0x.getTo().z),
            BlockPos.containing(var0x.getTo())
         )
      );
   }

   private static float getExposure(Vec3 var0, AABB var1, boolean var2) {
      if (!var2) {
         return getExposure(var0, var1);
      }

      int var3 = 0;
      int var4 = 0;

      for (int var5 = 0; var5 <= 1; var5++) {
         for (int var6 = 0; var6 <= 1; var6++) {
            for (int var7 = 0; var7 <= 1; var7++) {
               Vec3 var8 = new Vec3(Mth.lerp(var5, var1.minX, var1.maxX), Mth.lerp(var6, var1.minY, var1.maxY), Mth.lerp(var7, var1.minZ, var1.maxZ));
               if (raycast(var8, var0) == Type.MISS) {
                  var3++;
               }

               var4++;
            }
         }
      }

      return var4 == 0 ? 0.0F : (float)var3 / var4;
   }

   public static boolean intersectsEntityBox(BlockPos var0, Entity var1) {
      AABB var2 = new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1.0, var0.getY() + 2.0, var0.getZ() + 1.0);
      return var1.getBoundingBox().intersects(var2);
   }

   private static float getProtectionAmount(ItemStack... var0) {
      float var1 = 0.0F;

      for (ItemStack var5 : var0) {
         var1 += getEnchantLevel(var5, "protection");
         var1 += getEnchantLevel(var5, "blast_protection") * 2.0F;
      }

      return Math.min(var1, 20.0F);
   }

   private static float getExposure(Vec3 var0, AABB var1) {
      double var2 = 0.4545454446934474;
      double var4 = 0.21739130885479366;
      double var6 = 0.4545454446934474;
      int var8 = 0;
      int var9 = 0;

      for (double var10 = 0.0; var10 <= 1.0; var10 += var2) {
         for (double var12 = 0.0; var12 <= 1.0; var12 += var4) {
            for (double var14 = 0.0; var14 <= 1.0; var14 += var6) {
               Vec3 var16 = new Vec3(
                  Mth.lerp(var10, var1.minX, var1.maxX) + 0.045454555306552624,
                  Mth.lerp(var12, var1.minY, var1.maxY),
                  Mth.lerp(var14, var1.minZ, var1.maxZ) + 0.045454555306552624
               );
               if (raycast(var16, var0) == Type.MISS) {
                  var8++;
               }

               var9++;
            }
         }
      }

      return var9 == 0 ? 0.0F : (float)var8 / var9;
   }

   private static float getExposureIgnoreBlock(Vec3 var0, Entity var1, BlockPos var2) {
      AABB var3 = var1.getBoundingBox();
      double var4 = 1.0 / ((var3.maxX - var3.minX) * 2.0 + 1.0);
      double var6 = 1.0 / ((var3.maxY - var3.minY) * 2.0 + 1.0);
      double var8 = 1.0 / ((var3.maxZ - var3.minZ) * 2.0 + 1.0);
      double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
      double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
      if (!(var4 < 0.0) && !(var6 < 0.0) && !(var8 < 0.0)) {
         int var14 = 0;
         int var15 = 0;

         for (double var16 = 0.0; var16 <= 1.0; var16 += var4) {
            for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
               for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
                  Vec3 var22 = new Vec3(
                     Mth.lerp(var16, var3.minX, var3.maxX) + var10, Mth.lerp(var18, var3.minY, var3.maxY), Mth.lerp(var20, var3.minZ, var3.maxZ) + var12
                  );
                  if (raycastIgnoreBlock(new ClipContext(var22, var0, Block.COLLIDER, Fluid.NONE, var1), var2).getType() == Type.MISS) {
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

   private static float getExposureGhost(Vec3 var0, Entity var1, BlockPos var2) {
      return getExposureGhost(var0, var1.getBoundingBox(), var1, var2);
   }

   private static Type raycast(Vec3 var0, Vec3 var1) {
      return (Type)BlockGetter.traverseBlocks(var0, var1, null, (var2, var3) -> {
         BlockState var4 = mc.level.getBlockState(var3);
         BlockHitResult var5 = var4.getCollisionShape(mc.level, var3).clip(var0, var1, var3);
         return var5 == null ? null : var5.getType();
      }, var0x -> Type.MISS);
   }

   private RecoveredDtClass() {
   }
}
