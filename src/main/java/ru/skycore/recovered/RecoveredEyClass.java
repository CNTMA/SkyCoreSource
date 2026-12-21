package ru.skycore.recovered;

import java.util.concurrent.ThreadLocalRandom;

public final class RecoveredEyClass {
   public static float unit() {
      return (float)(ThreadLocalRandom.current().nextLong() >>> 11) * 1.110223E-16F;
   }

   private RecoveredEyClass() {
   }
}
