package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredSkClass {
   private static final float PARTIAL_TICK = 1.0F;
   private static final double EPSILON = 1.0E-7;

   public static double predictedHitboxDistanceSqr(LocalPlayer var0, LivingEntity var1, Vec3 var2) {
      Vec3 var3 = var2.subtract(var1.position());
      AABB var4 = var1.getBoundingBox().move(var3).inflate(var1.getPickRadius());
      return var4.distanceToSqr(var0.getEyePosition(1.0F));
   }

   public static boolean rayTraceEntity(LocalPlayer var0, Entity var1, float var2, float var3, double var4, boolean var6, boolean var7) {
      if (var0 != null && var1 != null && var0.level() != null) {
         Vec3 var8 = var0.getEyePosition(1.0F);
         Vec3 var9 = var8.add(Vec3.directionFromRotation(var3, var2).scale(var4));
         AABB var10 = var1.getBoundingBox();
         Optional<Vec3> var11 = var10.clip(var8, var9);
         if (!var10.contains(var8) && var11.isEmpty()) {
            return false;
         }

         if (!var6) {
            return true;
         }

         Vec3 var12 = var10.contains(var8) ? var8 : var11.orElse(var9);
         return isBlockPathClear(var0, var8, var12, var7);
      } else {
         return false;
      }
   }

   public static boolean canSeeTarget(LocalPlayer var0, LivingEntity var1, double var2) {
      return findAimPoint(var0, var1, var1.position(), var2, false, Vec3.ZERO) != null;
   }

   public static boolean rotationIntersectsTarget(
      LocalPlayer var0, LivingEntity var1, float var2, float var3, double var4, double var6, double var8, boolean var10
   ) {
      return rotationIntersectsTarget(var0, var1, var2, var3, var4, var6, var8, var10, false);
   }

   private static boolean isBlockPathClear(LocalPlayer var0, Vec3 var1, Vec3 var2) {
      return isBlockPathClear(var0, var1, var2, false);
   }

   private static List<Vec3> aimCandidates(AABB var0, Vec3 var1, double var2) {
      ArrayList var4 = new ArrayList(7);
      var4.add(var0.getCenter());
      var4.add(new Vec3((var0.minX + var0.maxX) * 0.5, Mth.clamp(var2, var0.minY, var0.maxY), (var0.minZ + var0.maxZ) * 0.5));
      var4.add(new Vec3(var1.x, var0.minY + (var0.maxY - var0.minY) * 0.75, var1.z));
      var4.add(new Vec3(var0.minX, (var0.minY + var0.maxY) * 0.5, var0.minZ));
      var4.add(new Vec3(var0.maxX, (var0.minY + var0.maxY) * 0.5, var0.maxZ));
      var4.add(new Vec3(var0.minX, (var0.minY + var0.maxY) * 0.5, var0.maxZ));
      var4.add(new Vec3(var0.maxX, (var0.minY + var0.maxY) * 0.5, var0.minZ));
      return var4;
   }

   private static boolean isBlockPathClear(LocalPlayer var0, Vec3 var1, Vec3 var2, boolean var3) {
      BlockHitResult var4 = var0.level().clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, var0));
      return var4.getType() != Type.MISS && !(var4.getLocation().distanceToSqr(var1) + 1.0E-7 >= var2.distanceToSqr(var1))
         ? var3 && var0.level().getBlockState(var4.getBlockPos()).is(BlockTags.DOORS)
         : true;
   }

   public static boolean rotationIntersectsTarget(
      LocalPlayer var0, LivingEntity var1, float var2, float var3, double var4, double var6, double var8, boolean var10, boolean var11
   ) {
      Vec3 var12 = var0.getEyePosition(1.0F);
      Vec3 var13 = Vec3.directionFromRotation(var3, var2);
      double var14 = var4 + var8;
      Vec3 var16 = var12.add(var13.scale(var14));
      AABB var17 = var1.getBoundingBox().inflate(var1.getPickRadius());
      if (var17.distanceToSqr(var12) <= 1.0E-7) {
         return var6 - var8 <= 1.0E-7;
      } else {
         Optional<Vec3> var18 = var17.clip(var12, var16);
         if (var18.isEmpty()) {
            return false;
         } else {
            Vec3 var19 = var18.get();
            double var20 = var19.distanceTo(var12);
            if (!(var20 > var14 + 1.0E-7) && !(var20 < var6 - var8 - 1.0E-7)) {
               return var10 ? true : isBlockPathClear(var0, var12, var19, var11);
            } else {
               return false;
            }
         }
      }
   }

   private RecoveredSkClass() {
   }

   public static Vec3 findAimPoint(LocalPlayer var0, LivingEntity var1, Vec3 var2, double var3, boolean var5, Vec3 var6) {
      Vec3 var7 = var0.getEyePosition(1.0F);
      Vec3 var8 = var2.subtract(var1.position());
      AABB var9 = var1.getBoundingBox().move(var8).inflate(var1.getPickRadius());
      double var10 = var3 * var3;
      if (var9.distanceToSqr(var7) <= 1.0E-7) {
         Vec3 var24 = var9.getCenter();
         if (var24.distanceToSqr(var7) <= 1.0E-7) {
            var24 = var7.add(Vec3.directionFromRotation(var0.getXRot(), var0.getYRot()).scale(0.01));
         }

         return var24;
      } else {
         double var12 = var2.y + var1.getEyeHeight();
         double var14 = Mth.clamp(var12 - 0.15, var9.minY + 0.1, var9.maxY - 0.1);
         Vec3 var16 = new Vec3((var9.minX + var9.maxX) * 0.5, var14, (var9.minZ + var9.maxZ) * 0.5);
         Vec3 var17 = new Vec3(
            Mth.clamp(var16.x + var6.x * 0.25, var9.minX, var9.maxX),
            Mth.clamp(var16.y + var6.y * 0.25, var9.minY, var9.maxY),
            Mth.clamp(var16.z + var6.z * 0.25, var9.minZ, var9.maxZ)
         );
         if (!(var17.distanceToSqr(var7) <= var10 + 1.0E-7) || !var5 && !isBlockPathClear(var0, var7, var17)) {
            List<Vec3> var18 = aimCandidates(var9, var7, var12);
            var18.sort(Comparator.comparingDouble(var17::distanceToSqr));

            for (Object recoveredElement138 : var18) {
               Vec3 var20 = (Vec3)recoveredElement138;
               if (!(var20.distanceToSqr(var7) > var10 + 1.0E-7) && (var5 || isBlockPathClear(var0, var7, var20))) {
                  return var20;
               }
            }

            return null;
         } else {
            return var17;
         }
      }
   }
}
