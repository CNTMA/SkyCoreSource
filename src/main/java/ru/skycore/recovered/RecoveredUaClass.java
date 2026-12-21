package ru.skycore.recovered;

public final class RecoveredUaClass {
   private RecoveredUaClass() {
   }

   public static float quantize(float var0, double var1) {
      return (float)(Math.round(var0 / (var1 * 0.15F)) * var1) * 0.15F;
   }
}
