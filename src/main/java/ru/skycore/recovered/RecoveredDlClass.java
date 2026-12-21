package ru.skycore.recovered;

public final class RecoveredDlClass {
   public static final int MAX_UNCONFIRMED_ATTEMPTS = 2;
   public static final int QUARANTINE_TICKS = 30;

   public static int waitTicks(int var0) {
      int var1 = Math.max(0, Math.min(300, var0));
      return Math.max(3, Math.min(8, 2 + (var1 + 49) / 50));
   }

   public static boolean exhausted(int var0) {
      return var0 >= 2;
   }

   public static int cooldownUntil(int var0) {
      return var0 + 30;
   }

   private RecoveredDlClass() {
   }
}
