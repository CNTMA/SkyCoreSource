package ru.skycore.recovered;

public final class RecoveredWpClass {
   private static volatile float speed = 1.0F;

   public static void resetSpeed() {
      speed = 1.0F;
   }

   public static void setSpeed(float var0) {
      speed = Float.isFinite(var0) ? Math.max(0.05F, var0) : 1.0F;
   }

   private RecoveredWpClass() {
   }

   public static float getSpeed() {
      return 1.0F;
   }
}
