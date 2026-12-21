package ru.skycore.recovered;

public final class RecoveredMeClass {
   public static float cameraYawNearBob(float var0, float var1) {
      float var2 = (var0 - var1) % 360.0F;
      if (var2 >= 180.0F) {
         var2 -= 360.0F;
      }

      if (var2 < -180.0F) {
         var2 += 360.0F;
      }

      return var1 + var2;
   }

   private RecoveredMeClass() {
   }
}
