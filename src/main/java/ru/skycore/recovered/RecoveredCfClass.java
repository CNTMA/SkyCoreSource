package ru.skycore.recovered;

public final class RecoveredCfClass {
   private RecoveredCfClass() {
   }

   public static boolean releaseUsedHand(boolean var0, boolean var1) {
      return var0 && var1;
   }

   public static boolean emergency(boolean var0, boolean var1, boolean var2, int var3, int var4) {
      return var0 && (var1 || var2 || var3 > 0 || var4 > 0);
   }
}
