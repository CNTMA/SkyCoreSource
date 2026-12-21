package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RecoveredCwClass {
   private static double angleBetween(Vec3 var0, Vec3 var1) {
      double var2 = var0.length() * var1.length();
      return var2 < 1.0E-9 ? 0.0 : Math.acos(Mth.clamp(var0.dot(var1) / var2, -1.0, 1.0));
   }

   public static Vec3 predictVelocity(Vec3 var0, Vec3 var1, Vec3 var2, boolean var3, double var4) {
      double var6 = Math.min(var3 ? 7.0 : 2.0, Math.max(0.0, var4));
      double var8 = var0.length();
      Vec3 var10 = var1.scale(0.5 * var6);
      double var11 = Math.max(0.025, var8 * (var3 ? 0.28 : 0.12));
      var10 = clampLength(var10, var11);
      Vec3 var13 = var0.add(var10);
      if (var3 && !(var8 < 0.12) && !(var2.lengthSqr() < 1.0E-6) && !(var1.lengthSqr() < 1.0E-7)) {
         Vec3 var14 = var2.normalize().scale(var8);
         Vec3 var15 = var14.subtract(var0);
         double var16 = var15.length();
         double var18 = var1.length();
         if (!(var16 < 1.0E-5) && !(var18 < 1.0E-5)) {
            double var20 = var1.dot(var15) / (var18 * var16);
            if (var20 <= 0.08) {
               return var13;
            }

            double var22 = angleBetween(var0, var14);
            double var24 = Mth.clamp(var22 / Math.toRadians(100.0), 0.18, 1.0);
            double var26 = Mth.clamp(var18 / Math.max(0.035, var8 * 0.1), 0.0, 1.0);
            double var28 = Mth.clamp((var20 - 0.08) / 0.92, 0.0, 1.0);
            double var30 = Math.min(0.34, var6 * 0.055) * var24 * var26 * var28;
            Vec3 var32 = var13.lerp(var14, var30);
            double var33 = Math.max(0.04, var8 * 0.42);
            return var0.add(clampLength(var32.subtract(var0), var33));
         } else {
            return var13;
         }
      } else {
         return var13;
      }
   }

   private RecoveredCwClass() {
   }

   public static Vec3 measuredNetworkVelocity(Vec3 var0, Vec3 var1, int var2, Vec3 var3) {
      if (var2 <= 0) {
         return var3.lengthSqr() <= 16.0 ? var3 : Vec3.ZERO;
      }

      Vec3 var4 = var1.subtract(var0).scale(1.0 / var2);
      return var4.lengthSqr() <= 16.0 ? var4 : var3;
   }

   private static Vec3 clampLength(Vec3 var0, double var1) {
      double var3 = var0.lengthSqr();
      return !(var3 <= var1 * var1) && !(var3 < 1.0E-12) ? var0.scale(var1 / Math.sqrt(var3)) : var0;
   }

   public static double motionFreshness(int var0) {
      return var0 <= 3 ? 1.0 : Math.max(0.0, 1.0 - (var0 - 3) / 3.0);
   }
}
