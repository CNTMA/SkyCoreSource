package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredCuClass {
   private static final double DRAG = 0.99;
   private static final double GRAVITY = 0.05;
   private static final int MAX_FLIGHT_TICKS = 90;

   private static RecoveredCuClass.Aim solveTickCenter(
      Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      Vec3 var9 = var0;
      Vec3 var10 = var3;
      double var11 = 0.0;
      double var13 = var4;

      for (int var15 = 0; var15 < 90; var15++) {
         Vec3 var16 = var1.add(var2.scale(var5 + var15 + 1));
         Vec3 var17 = var16.subtract(var9);
         Vec3 var18 = var10.reverse();
         double var19 = interceptFraction(var17, var18, var11, var13);
         if (Double.isFinite(var19)) {
            Vec3 var21 = var17.add(var18.scale(var19));
            if (var21.lengthSqr() > 1.0E-8) {
               RecoveredTdClass var22 = lookAt(var21, Vec3.ZERO);
               RecoveredCuClass.Aim var23 = traceTickHitbox(var0, var22, var2, var3, var4, var5, var6, var7, var8);
               if (var23.reachable()) {
                  return var23;
               }
            }
         }

         var9 = var9.add(var10);
         var10 = var10.scale(0.99).add(0.0, -0.05, 0.0);
         var11 += var13;
         var13 *= 0.99;
      }

      return null;
   }

   private static double interceptFraction(Vec3 var0, Vec3 var1, double var2, double var4) {
      double var6 = var1.lengthSqr() - var4 * var4;
      double var8 = 2.0 * (var0.dot(var1) - var2 * var4);
      double var10 = var0.lengthSqr() - var2 * var2;
      if (Math.abs(var6) < 1.0E-8) {
         double var23 = -var10 / var8;
         return var23 >= 0.0 && var23 <= 1.0 ? var23 : Double.NaN;
      }

      double var12 = var8 * var8 - 4.0 * var6 * var10;
      if (var12 < 0.0) {
         return Double.NaN;
      }

      double var14 = Math.sqrt(var12);
      double var16 = (-var8 - Math.copySign(var14, var6)) / (2.0 * var6);
      if (var16 >= 0.0 && var16 <= 1.0) {
         return var16;
      }

      double var18 = (-var8 + Math.copySign(var14, var6)) / (2.0 * var6);
      return var18 >= 0.0 && var18 <= 1.0 ? var18 : Double.NaN;
   }

   private static RecoveredCuClass.Closest closest(Vec3 var0, RecoveredTdClass var1, float var2, Vec3 var3, Vec3 var4, Vec3 var5, int var6) {
      Vec3 var7 = var0;
      Vec3 var8 = direction(var1).scale(var2).add(var3);
      double var9 = Double.MAX_VALUE;
      RecoveredCuClass.Closest var11 = null;

      for (int var12 = 1; var12 <= 121; var12++) {
         var7 = var7.add(var8);
         var8 = var8.scale(0.99).add(0.0, -0.05, 0.0);
         Vec3 var13 = var4.add(var5.scale(var12));
         double var14 = var7.distanceToSqr(var13);
         if (var14 < var9) {
            var9 = var14;
            var11 = new RecoveredCuClass.Closest(var7, var13);
         } else if (var11 != null && var14 > var9 * 4.0) {
            break;
         }

         if (var7.y < var6) {
            break;
         }
      }

      return var11;
   }

   private RecoveredCuClass() {
   }

   private static RecoveredCuClass.Aim traceNeighborhood(
      Vec3 var0, RecoveredTdClass var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      for (int var10 = -1; var10 <= 1; var10++) {
         for (int var11 = -1; var11 <= 1; var11++) {
            if (var10 != 0 || var11 != 0) {
               RecoveredTdClass var12 = new RecoveredTdClass(
                  Mth.wrapDegrees(var1.getYaw() + var10 * 0.75F), Mth.clamp(var1.getPitch() + var11 * 0.75F, -90.0F, 90.0F)
               );
               RecoveredCuClass.Aim var13 = traceTickHitbox(var0, var12, var2, var3, var4, var5, var6, var7, var8);
               if (var13.reachable()) {
                  return var13;
               }
            }
         }
      }

      return null;
   }

   public static RecoveredCuClass.Aim trace(
      Vec3 var0, RecoveredTdClass var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      return trace(var0, var1, var2, var3, var4, var5, var6, var7, var8, false);
   }

   private static RecoveredTdClass initialRotation(Vec3 var0, Vec3 var1, Vec3 var2, float var3) {
      double var4 = var0.distanceTo(var1) / var3;
      double var6 = var3 * var3;
      RecoveredTdClass var8 = null;

      for (int var9 = 0; var9 < 6; var9++) {
         Vec3 var10 = var1.add(var2.scale(var4)).subtract(var0);
         double var11 = Math.hypot(var10.x, var10.z);
         double var13 = var6 * var6 - 0.05 * (0.05 * var11 * var11 + 2.0 * var10.y * var6);
         if (var13 < 0.0) {
            return null;
         }

         double var15 = Math.atan2(var6 - Math.sqrt(var13), 0.05 * var11);
         double var17 = Math.cos(var15);
         if (Math.abs(var17) < 1.0E-6) {
            return null;
         }

         var8 = new RecoveredTdClass((float)(Math.toDegrees(Math.atan2(var10.z, var10.x)) - 90.0), (float)(-Math.toDegrees(var15)));
         var4 = var11 / (var3 * var17);
      }

      return var8;
   }

   private static RecoveredCuClass.Aim scanFutureTickCenters(
      Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      Vec3 var9 = var1.add(var2.scale(var5 + 1));
      Vec3 var10 = var0;
      Vec3 var11 = var3;

      for (int var12 = 0; var12 < 18; var12++) {
         Vec3 var13 = var9.subtract(var10);
         if (var13.lengthSqr() > 1.0E-8) {
            RecoveredTdClass var14 = lookAt(var13, Vec3.ZERO);
            RecoveredCuClass.Aim var15 = traceTickHitbox(var0, var14, var2, var3, var4, var5, var6, var7, var8);
            if (var15.reachable()) {
               return var15;
            }

            RecoveredCuClass.Aim var16 = traceNeighborhood(var0, var14, var2, var3, var4, var5, var6, var7, var8);
            if (var16 != null) {
               return var16;
            }
         }

         var9 = var9.add(var2);
         var10 = var10.add(var11);
         var11 = var11.scale(0.99).add(0.0, -0.05, 0.0);
      }

      return null;
   }

   private static Vec3 direction(RecoveredTdClass var0) {
      float var1 = var0.getYaw() * (float) (Math.PI / 180.0);
      float var2 = var0.getPitch() * (float) (Math.PI / 180.0);
      float var3 = Mth.cos(var2);
      return new Vec3(-Mth.sin(var1) * var3, -Mth.sin(var2), Mth.cos(var1) * var3).normalize();
   }

   public static RecoveredCuClass.Aim solveMoving(
      Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8, boolean var9
   ) {
      if (var9) {
         RecoveredCuClass.Aim var10 = solveTickCenter(var0, var1, var2, var3, var4, var5, var6, var7, var8);
         if (var10 != null) {
            return var10;
         }

         RecoveredCuClass.Aim var11 = solveTickVolume(var0, var2, var3, var4, var5, var6, var7, var8);
         if (var11 != null) {
            return var11;
         }
      }

      RecoveredCuClass.Aim var31 = solve(var0, var1, var2, var3, var4, var5, var6, var7, var8);
      RecoveredCuClass.Aim var32 = var9 ? traceTickHitbox(var0, var31.rotation(), var2, var3, var4, var5, var6, var7, var8) : var31;
      if (var32.reachable()) {
         return var32;
      }

      Vec3 var12 = var1.add(var2.scale(var5 + (var9 ? 1 : 0)));
      Vec3 var13 = var0;
      Vec3 var14 = var3;
      double var15 = 0.0;
      double var17 = var4;

      for (int var19 = 0; var19 < 90; var19++) {
         Vec3 var20 = var12.subtract(var13);
         Vec3 var21 = var9 ? var14.reverse() : var2.subtract(var14);
         double var22 = interceptFraction(var20, var21, var15, var17);
         if (Double.isFinite(var22)) {
            Vec3 var24 = var20.add(var21.scale(var22));
            if (var24.lengthSqr() > 1.0E-8) {
               RecoveredTdClass var25 = lookAt(var24, Vec3.ZERO);
               RecoveredCuClass.Aim var26 = trace(var0, var25, var2, var3, var4, var5, var6, var7, var8, var9);
               if (var26.reachable()) {
                  return var26;
               }

               if (var9) {
                  RecoveredCuClass.Aim var27 = traceNeighborhood(var0, var25, var2, var3, var4, var5, var6, var7, var8);
                  if (var27 != null) {
                     return var27;
                  }
               }
            }
         }

         var12 = var12.add(var2);
         var13 = var13.add(var14);
         var14 = var14.scale(0.99).add(0.0, -0.05, 0.0);
         var15 += var17;
         var17 *= 0.99;
      }

      if (var9) {
         RecoveredCuClass.Aim var33 = scanFutureTickCenters(var0, var1, var2, var3, var4, var5, var6, var7, var8);
         if (var33 != null) {
            return var33;
         }
      }

      return var32;
   }

   private static RecoveredCuClass.Aim trace(
      Vec3 var0, RecoveredTdClass var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8, boolean var9
   ) {
      ArrayList var10 = new ArrayList();
      Vec3 var11 = var0;
      Vec3 var12 = direction(var1).scale(var4).add(var3);
      byte var13 = 0;
      var10.add(var11);

      for (int var14 = 0; var14 < 90; var14++) {
         Vec3 var15 = var11.add(var12);
         Vec3 var16 = var8.apply(var11, var15);
         Vec3 var17 = var16 == null ? var15 : var16;
         Vec3 var18;
         Vec3 var19;
         if (var9) {
            Vec3 var20 = var2.scale(var5 + var14 + 1);
            var18 = var11.subtract(var20);
            var19 = var17.subtract(var20);
         } else {
            double var26 = var16 == null ? 1.0 : Math.min(1.0, var11.distanceTo(var17) / Math.max(1.0E-6, var12.length()));
            var18 = var11.subtract(var2.scale(var5 + var14));
            var19 = var17.subtract(var2.scale(var5 + var14 + var26));
         }

         double var27 = Math.max(0.0, Math.min(0.3, (var14 - 1) / 20.0));
         AABB var22 = var6.inflate(var27);
         var13 = (byte)(var13 | (!var22.contains(var18) && !var22.clip(var18, var19).isPresent() ? 0 : 1));
         var10.add(var17);
         if (var16 != null || var15.y < var7) {
            break;
         }

         var11 = var15;
         var12 = var12.scale(0.99).add(0.0, -0.05, 0.0);
      }

      return new RecoveredCuClass.Aim(var1, List.copyOf(var10), var13 != 0);
   }

   private static RecoveredCuClass.Aim solveTickVolume(
      Vec3 var0, Vec3 var1, Vec3 var2, float var3, int var4, AABB var5, int var6, BiFunction<Vec3, Vec3, Vec3> var7
   ) {
      Vec3 var8 = var0;
      Vec3 var9 = var2;
      double var10 = 0.0;
      double var12 = var3;
      double[] var14 = new double[]{0.5, 0.25, 0.75, 0.125, 0.375, 0.625, 0.875, 0.0, 1.0};

      for (int var15 = 0; var15 < 90; var15++) {
         AABB var16 = var5.move(var1.scale(var4 + var15 + 1));
         double var17 = Math.max(0.0, Math.min(0.3, (var15 - 1) / 20.0));

         for (int var19 = 0; var19 < 2; var19++) {
            AABB var20 = var19 == 0 ? var16 : var16.inflate(Math.max(0.0, var17 - 0.002));
            if (var19 != 1 || !(var17 <= 0.002)) {
               Vec3 var21 = var20.getCenter();

               for (double var25 : var14) {
                  Vec3 var27 = var8.add(var9.scale(var25));
                  double var28 = var10 + var12 * var25;
                  if (!(var28 <= 1.0E-7)) {
                     Vec3 var30 = new Vec3(
                        Mth.clamp(var27.x, var20.minX, var20.maxX), Mth.clamp(var27.y, var20.minY, var20.maxY), Mth.clamp(var27.z, var20.minZ, var20.maxZ)
                     );
                     Vec3 var31 = new Vec3(
                        var27.x < var21.x ? var20.maxX : var20.minX, var27.y < var21.y ? var20.maxY : var20.minY, var27.z < var21.z ? var20.maxZ : var20.minZ
                     );
                     double var32 = var28 * var28;
                     if (!(var30.distanceToSqr(var27) > var32) && !(var31.distanceToSqr(var27) < var32)) {
                        Vec3 var34 = var21.distanceToSqr(var27) <= var32 ? var21 : var30;
                        Vec3 var35 = var21.distanceToSqr(var27) <= var32 ? var31 : var21;

                        for (int var36 = 0; var36 < 24; var36++) {
                           Vec3 var37 = var34.lerp(var35, 0.5);
                           if (var37.distanceToSqr(var27) < var32) {
                              var34 = var37;
                           } else {
                              var35 = var37;
                           }
                        }

                        Vec3 var38 = var34.lerp(var35, 0.5).subtract(var27);
                        if (!(var38.lengthSqr() < 1.0E-8)) {
                           RecoveredCuClass.Aim var39 = traceTickHitbox(var0, lookAt(var38, Vec3.ZERO), var1, var2, var3, var4, var5, var6, var7);
                           if (var39.reachable()) {
                              return var39;
                           }
                        }
                     }
                  }
               }
            }
         }

         var8 = var8.add(var9);
         var9 = var9.scale(0.99).add(0.0, -0.05, 0.0);
         var10 += var12;
         var12 *= 0.99;
      }

      return null;
   }

   public static RecoveredCuClass.Aim solve(
      Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      Vec3 var9 = var1.add(var2.scale(var5));
      RecoveredTdClass var10 = initialRotation(var0, var9, var2.subtract(var3), var4);
      if (var10 == null) {
         Vec3 var20 = var8.apply(var0, var1);
         return new RecoveredCuClass.Aim(lookAt(var1, var0), List.of(var0, var20 == null ? var1 : var20), false);
      }

      for (int var11 = 0; var11 < 6; var11++) {
         RecoveredCuClass.Closest var12 = closest(var0, var10, var4, var3, var9, var2, var7);
         if (var12 == null) {
            break;
         }

         RecoveredTdClass var13 = lookAt(var12.projectile(), var0);
         RecoveredTdClass var14 = lookAt(var12.target(), var0);
         float var15 = Mth.wrapDegrees(var14.getYaw() - var13.getYaw());
         float var16 = Mth.wrapDegrees(var14.getPitch() - var13.getPitch());
         var10 = new RecoveredTdClass(Mth.wrapDegrees(var10.getYaw() + var15), Mth.clamp(var10.getPitch() + var16, -90.0F, 90.0F));
         if (Math.abs(var15) < 0.05F && Math.abs(var16) < 0.05F) {
            break;
         }
      }

      return trace(var0, var10, var2, var3, var4, var5, var6, var7, var8);
   }

   public static RecoveredCuClass.Aim traceTickHitbox(
      Vec3 var0, RecoveredTdClass var1, Vec3 var2, Vec3 var3, float var4, int var5, AABB var6, int var7, BiFunction<Vec3, Vec3, Vec3> var8
   ) {
      return trace(var0, var1, var2, var3, var4, var5, var6, var7, var8, true);
   }

   public static RecoveredTdClass lookAt(Vec3 var0, Vec3 var1) {
      Vec3 var2 = var0.subtract(var1);
      float var3 = (float)var2.x;
      float var4 = (float)var2.y;
      float var5 = (float)var2.z;
      return new RecoveredTdClass(
         (float)Mth.wrapDegrees(Math.toDegrees(Mth.atan2(var5, var3)) - 90.0), (float)Mth.wrapDegrees(-Math.toDegrees(Mth.atan2(var4, Math.hypot(var3, var5))))
      );
   }

   public record Aim(RecoveredTdClass rotation, List<Vec3> path, boolean reachable) {
      public Aim {
      }
   }

   public record Closest(Vec3 projectile, Vec3 target) {
      public Closest {
      }
   }
}
