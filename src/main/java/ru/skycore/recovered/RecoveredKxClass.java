package ru.skycore.recovered;

public final class RecoveredKxClass {
   private RecoveredKxClass() {
   }

   public static double m_4_(double var0) {
      double var2 = var0 * var0;
      double var4 = var2 * var0;
      return 3.0 * var0 * (1.0 - var0) * (1.0 - var0) * 0.44 + 3.0 * var2 * (1.0 - var0) * 0.94 + var4;
   }

   public static double m_48(double var0) {
      double var2 = var0 * var0;
      double var4 = var2 * var0;
      return 3.0 * var0 * (1.0 - var0) * (1.0 - var0) * 0.44 + 3.0 * var2 * (1.0 - var0) * 1.0 + var4;
   }
}
