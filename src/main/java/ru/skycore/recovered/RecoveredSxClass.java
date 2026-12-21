package ru.skycore.recovered;

import java.util.concurrent.ThreadLocalRandom;

public final class RecoveredSxClass {
   private static final long MIN_HOLD_MS = 60L;
   private static long lastImminentNanos = Long.MIN_VALUE;
   private static long holdMillis = 75L;
   private static final long DEFAULT_HOLD_MS = 75L;
   private static final long MAX_HOLD_MS = 91L;

   public static void reset() {
      lastImminentNanos = Long.MIN_VALUE;
      holdMillis = 75L;
   }

   public static boolean shouldFreezeMovementInput() {
      return false;
   }

   private RecoveredSxClass() {
   }

   public static void markAttackImminent() {
      lastImminentNanos = System.nanoTime();
   }

   public static void onAttack() {
      holdMillis = ThreadLocalRandom.current().nextLong(60L, 92L);
      lastImminentNanos = System.nanoTime();
   }
}
