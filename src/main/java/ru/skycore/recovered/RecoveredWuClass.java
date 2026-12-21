package ru.skycore.recovered;

import net.minecraft.world.phys.Vec3;

public final class RecoveredWuClass {
   private RecoveredWuClass() {
   }

   public static double nextBps(double var0, double var2, double var4) {
      return Double.isFinite(var0) && Double.isFinite(var2) && Double.isFinite(var4) && !(var2 <= 0.0) && !(var4 <= 0.0)
         ? Math.min(var4, Math.max(0.0, var0) + var2 / 20.0)
         : 0.0;
   }

   public static Vec3 movement(Vec3 var0, float var1, float var2, float var3, double var4) {
      if ((var1 != 0.0F || var2 != 0.0F) && Float.isFinite(var1) && Float.isFinite(var2) && Float.isFinite(var3) && Double.isFinite(var4) && !(var4 < 0.0)) {
         if (var2 < 0.0F) {
            var3 += 180.0F;
         }

         float var6 = var2 < 0.0F ? -0.5F : (var2 > 0.0F ? 0.5F : 1.0F);
         if (var1 > 0.0F) {
            var3 -= 90.0F * var6;
         }

         if (var1 < 0.0F) {
            var3 += 90.0F * var6;
         }

         double var7 = Math.toRadians(var3);
         return new Vec3(-Math.sin(var7) * var4 / 20.0, var0.y, Math.cos(var7) * var4 / 20.0);
      } else {
         return var0;
      }
   }
}
