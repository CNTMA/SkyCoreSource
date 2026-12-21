package ru.skycore.recovered;

public final class RecoveredKkClass {
   private static final double DAY_LENGTH = 24000.0;

   public static long normalize(double var0) {
      long var2 = (long)Math.floor(var0) % 24000L;
      return var2 < 0L ? var2 + 24000L : var2;
   }

   public static long advance(double var0, double var2, double var4) {
      return normalize(var0 + Math.max(0.0, var4) * var2 * 20.0);
   }

   public static long withCelestialRotation(double var0, double var2) {
      return normalize(var0 + var2 / 360.0 * 24000.0);
   }

   public static long cycle(double var0, double var2, double var4, double var6, double var8) {
      double var10 = Math.max(0.001, var6);
      double var12 = Math.max(0.0, var4) * Math.max(0.0, var8) / var10;
      double var14 = var12 % 2.0;
      double var16 = var14 <= 1.0 ? var14 : 2.0 - var14;
      double var18 = var16 * var16 * (3.0 - 2.0 * var16);
      return normalize(var0 + shortestDifference(var0, var2) * var18);
   }

   public static double shortestDifference(double var0, double var2) {
      return (var2 - var0 % 24000.0 + 36000.0) % 24000.0 - 12000.0;
   }

   private RecoveredKkClass() {
   }
}
