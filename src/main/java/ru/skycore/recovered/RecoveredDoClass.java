package ru.skycore.recovered;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredDoClass {
   private static final Minecraft MC = Minecraft.getInstance();
   private static boolean planningPass;
   private static final Map<Integer, Integer> PROTECTION_CACHE = new HashMap<>();
   private static int protectionTick = Integer.MIN_VALUE;
   private static final Map<RecoveredDoClass.ExposureKey, Float> EXPOSURE_CACHE = new HashMap<>();

   public static void endPlanningPass() {
      planningPass = false;
      EXPOSURE_CACHE.clear();
   }

   public static float maximumDamage(Vec3 var0, LivingEntity var1, AABB var2) {
      if (MC.level != null && !var1.isDeadOrDying()) {
         Vec3 var3 = new Vec3((var2.minX + var2.maxX) * 0.5, var2.minY, (var2.minZ + var2.maxZ) * 0.5);
         double var4 = var0.distanceTo(var3);
         return var4 > 12.0 ? 0.0F : mitigate(1.0 - var4 / 12.0, var1);
      } else {
         return 0.0F;
      }
   }

   public static boolean blockedByPlannedSupport(Vec3 var0, Vec3 var1, AABB var2) {
      return var2 != null && var2.clip(var0, var1).isPresent();
   }

   public static float rawExplosionDamage(double var0) {
      return (float)((var0 * var0 + var0) * 0.5 * 7.0 * 12.0 + 1.0);
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2, List<BlockPos> var3, BlockPos var4) {
      if (MC.level != null && !var1.isDeadOrDying()) {
         Vec3 var5 = new Vec3((var2.minX + var2.maxX) * 0.5, var2.minY, (var2.minZ + var2.maxZ) * 0.5);
         double var6 = var0.distanceTo(var5);
         if (var6 > 12.0) {
            return 0.0F;
         }

         float var8;
         if (planningPass && var3.isEmpty() && var4 == null) {
            RecoveredDoClass.ExposureKey var9 = new RecoveredDoClass.ExposureKey(var1.getId(), var0, var2);
            Float var10 = EXPOSURE_CACHE.get(var9);
            if (var10 == null) {
               var10 = exposure(var0, var1, var2, var3, null);
               EXPOSURE_CACHE.put(var9, var10);
            }

            var8 = var10;
         } else {
            var8 = exposure(var0, var1, var2, var3, var4);
         }

         return mitigate((1.0 - var6 / 12.0) * var8, var1);
      } else {
         return 0.0F;
      }
   }

   private static boolean clearThroughDigChain(Vec3 var0, Vec3 var1, LivingEntity var2, List<BlockPos> var3) {
      Vec3 var4 = var0;

      for (int var5 = 0; var5 <= var3.size(); var5++) {
         BlockPos var6 = RecoveredDqClass.rayBlock(var4, var1);
         if (var6 == null) {
            return true;
         }

         if (!var3.contains(var6)) {
            return false;
         }

         Vec3 var7 = afterVoxel(var4, var1, var6);
         if (var7 == null) {
            return true;
         }

         var4 = var7;
      }

      return false;
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2) {
      return damage(var0, var1, var2, List.of(), null);
   }

   private static float mitigate(double var0, LivingEntity var2) {
      float var3 = rawExplosionDamage(var0);
      float var4 = var2.getArmorValue();
      if (var4 > 0.0F) {
         float var5 = (float)var2.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
         float var6 = Mth.clamp(var4 - var3 / (2.0F + var5 / 4.0F), var4 * 0.2F, 20.0F);
         var3 *= 1.0F - var6 / 25.0F;
      }

      int var11 = protection(var2);
      var3 *= 1.0F - Mth.clamp(var11, 0, 20) / 25.0F;
      MobEffectInstance var12 = var2.getEffect(MobEffects.RESISTANCE);
      if (var12 != null) {
         var3 *= 1.0F - Mth.clamp((var12.getAmplifier() + 1) * 0.2F, 0.0F, 1.0F);
      }

      return Math.max(0.0F, var3);
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2, BlockPos var3, BlockPos var4) {
      return damage(var0, var1, var2, var3 == null ? List.of() : List.of(var3), var4);
   }

   private RecoveredDoClass() {
   }

   public static Vec3 afterVoxel(Vec3 var0, Vec3 var1, BlockPos var2) {
      Vec3 var3 = var1.subtract(var0);
      double var4 = Double.POSITIVE_INFINITY;

      for (int var6 = 0; var6 < 3; var6++) {
         double var7 = var6 == 0 ? var0.x : (var6 == 1 ? var0.y : var0.z);
         double var9 = var6 == 0 ? var3.x : (var6 == 1 ? var3.y : var3.z);
         int var11 = var6 == 0 ? var2.getX() : (var6 == 1 ? var2.getY() : var2.getZ());
         if (Math.abs(var9) <= 1.0E-8) {
            if (var7 < var11 || var7 > var11 + 1) {
               return null;
            }
         } else {
            var4 = Math.min(var4, Math.max((var11 - var7) / var9, (var11 + 1.0 - var7) / var9));
         }
      }

      return Double.isFinite(var4) && !(var4 + 1.0E-4 >= 1.0) ? var0.add(var3.scale(Math.max(0.0, var4) + 1.0E-4)) : null;
   }

   public static void beginPlanningPass() {
      EXPOSURE_CACHE.clear();
      planningPass = true;
   }

   public static float damage(Vec3 var0, LivingEntity var1, AABB var2, BlockPos var3) {
      return damage(var0, var1, var2, var3, null);
   }

   public static float damage(Vec3 var0, LivingEntity var1) {
      return damage(var0, var1, var1.getBoundingBox(), List.of(), null);
   }

   private static int protection(LivingEntity var0) {
      int var1 = MC.player == null ? Integer.MIN_VALUE : MC.player.tickCount;
      if (var1 != protectionTick) {
         PROTECTION_CACHE.clear();
         protectionTick = var1;
      }

      Integer var2 = PROTECTION_CACHE.get(var0.getId());
      if (var2 != null) {
         return var2;
      }

      int var3 = 0;

      for (EquipmentSlot var7 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var8 = var0.getItemBySlot(var7);

         for (Entry var10 : var8.getEnchantments().entrySet()) {
            Holder var11 = (Holder)var10.getKey();
            if (var11.is(Enchantments.PROTECTION)) {
               var3 += var10.getIntValue();
            }

            if (var11.is(Enchantments.BLAST_PROTECTION)) {
               var3 += var10.getIntValue() * 2;
            }
         }
      }

      var3 = Mth.clamp(var3, 0, 20);
      PROTECTION_CACHE.put(var0.getId(), var3);
      return var3;
   }

   private static float exposure(Vec3 var0, LivingEntity var1, AABB var2, List<BlockPos> var3, BlockPos var4) {
      double var5 = 1.0 / ((var2.maxX - var2.minX) * 2.0 + 1.0);
      double var7 = 1.0 / ((var2.maxY - var2.minY) * 2.0 + 1.0);
      double var9 = 1.0 / ((var2.maxZ - var2.minZ) * 2.0 + 1.0);
      double var11 = (1.0 - Math.floor(1.0 / var5) * var5) * 0.5;
      double var13 = (1.0 - Math.floor(1.0 / var9) * var9) * 0.5;
      AABB var15 = var4 == null ? null : new AABB(var4).deflate(1.0E-4);
      int var16 = 0;
      int var17 = 0;

      for (double var18 = 0.0; var18 <= 1.0; var18 += var5) {
         for (double var20 = 0.0; var20 <= 1.0; var20 += var7) {
            for (double var22 = 0.0; var22 <= 1.0; var22 += var9) {
               Vec3 var24 = new Vec3(
                  Mth.lerp(var18, var2.minX, var2.maxX) + var11, Mth.lerp(var20, var2.minY, var2.maxY), Mth.lerp(var22, var2.minZ, var2.maxZ) + var13
               );
               var17++;
               if (!blockedByPlannedSupport(var0, var24, var15) && clearThroughDigChain(var24, var0, var1, var3)) {
                  var16++;
               }
            }
         }
      }

      return var17 == 0 ? 0.0F : (float)var16 / var17;
   }

   public record ExposureKey(int entityId, Vec3 explosion, AABB box) {
      public ExposureKey {
      }
   }
}
