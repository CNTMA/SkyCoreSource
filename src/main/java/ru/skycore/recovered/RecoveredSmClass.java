package ru.skycore.recovered;

public final class RecoveredSmClass {
   private RecoveredSmClass() {
   }

   public static boolean canSwordCritical(boolean var0, double var1, double var3, boolean var5, float var6) {
      return !var5 && var3 > 0.0 && isFalling(var0, var1) && var6 > 0.9F;
   }

   public static boolean isFalling(boolean var0, double var1) {
      return !var0 && var1 < 0.0;
   }
}
