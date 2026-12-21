package ru.skycore.recovered;

public final class RecoveredObClass {
   private static boolean active;
   private static float pitch;
   private static float yaw;

   public static float yaw() {
      return yaw;
   }

   public static void begin(float var0, float var1) {
      yaw = var0;
      pitch = var1;
      active = true;
   }

   private RecoveredObClass() {
   }

   public static void end() {
      active = false;
   }

   public static float pitch() {
      return pitch;
   }

   public static boolean isActive() {
      return active;
   }
}
