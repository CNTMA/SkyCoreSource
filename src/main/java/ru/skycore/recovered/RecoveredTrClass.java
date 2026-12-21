package ru.skycore.recovered;

import net.minecraft.world.phys.Vec3;

public final class RecoveredTrClass {
   public static final double MIN_GLIDE_SPEED = 0.12;

   private RecoveredTrClass() {
   }

   public static Vec3 limit(Vec3 var0, Vec3 var1) {
      return limit(var0, var1, true);
   }

   public static Vec3 limit(Vec3 var0, Vec3 var1, boolean var2) {
      double var3 = targetLimit(var1, var2);
      double var5 = var0.length();
      if (Double.isFinite(var3) && Double.isFinite(var5) && !(var5 <= var3)) {
         return var3 == 0.0 ? Vec3.ZERO : var0.scale(var3 / var5);
      } else {
         return var0;
      }
   }

   public static double targetLimit(Vec3 var0, boolean var1) {
      double var2 = var0.length();
      return var1 ? var2 : Math.max(0.12, var2);
   }
}
