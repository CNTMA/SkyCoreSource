package ru.skycore.recovered;

import net.minecraft.world.phys.Vec3;

public final class RecoveredTtClass {
   public static Vec3 velocity(Vec3 var0, double var1, double var3) {
      if (Double.isFinite(var1) && Double.isFinite(var3) && !(var1 <= 1.0) && !(var3 <= 0.0)) {
         double var5 = var0.horizontalDistance();
         if (Double.isFinite(var5) && !(var5 <= 0.0) && !(var5 >= var3 / 20.0)) {
            double var7 = Math.min(var1, var3 / (20.0 * var5));
            return var0.multiply(var7, 1.0, var7);
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static double startProgress(int var0, double var1) {
      if (Double.isFinite(var1) && !(var1 <= 0.0)) {
         double var3 = Math.max(0.0, Math.min(1.0, var0 / (var1 * 20.0)));
         return var3 * var3 * (3.0 - 2.0 * var3);
      } else {
         return 1.0;
      }
   }

   public static Vec3 limitDescent(Vec3 var0, double var1) {
      if (Double.isFinite(var1) && !(var1 < 0.0) && Double.isFinite(var0.y)) {
         double var3 = var1 == 0.0 ? 0.0 : -var1 / 20.0;
         return var0.y >= var3 ? var0 : new Vec3(var0.x, var3, var0.z);
      } else {
         return var0;
      }
   }

   public static Vec3 supportStart(Vec3 var0, double var1, double var3, double var5) {
      if (Double.isFinite(var3) && !(var3 < 0.0) && Double.isFinite(var5) && Double.isFinite(var1) && !(var1 < 0.0) && Double.isFinite(var0.y)) {
         double var7 = Math.max(0.0, Math.min(1.0, var5));
         double var9 = (var3 * (1.0 - var7) - var1 * var7) / 20.0;
         return var0.y >= var9 ? var0 : new Vec3(var0.x, var9, var0.z);
      } else {
         return var0;
      }
   }

   private RecoveredTtClass() {
   }

   public static Vec3 accelerate(Vec3 var0, float var1, double var2, double var4) {
      if (Double.isFinite(var2) && !(var2 <= 0.0) && Double.isFinite(var4) && !(var4 <= 0.0) && Float.isFinite(var1) && Double.isFinite(var0.y)) {
         double var6 = var0.horizontalDistance();
         double var8 = var4 / 20.0;
         if (Double.isFinite(var6) && !(var6 >= var8)) {
            double var10 = Math.min(var8, var6 + var2 / 400.0);
            if (var6 > 1.0E-8) {
               return var0.multiply(var10 / var6, 1.0, var10 / var6);
            }

            double var12 = Math.toRadians(var1);
            return new Vec3(-Math.sin(var12) * var10, var0.y, Math.cos(var12) * var10);
         } else {
            return var0;
         }
      } else {
         return var0;
      }
   }

   public static double startAccelerationFactor(int var0, double var1, double var3) {
      if (!Double.isFinite(var1) || var1 <= 0.0) {
         return 1.0;
      }

      if (!Double.isFinite(var3)) {
         return 1.0;
      }

      double var5 = Math.max(0.0, Math.min(1.0, var3));
      int var7 = (int)Math.min(2147483647L, Math.round(var1 * 20.0));
      return var5 + (1.0 - var5) * startProgress(Math.max(0, var0 - var7), 0.5);
   }
}
