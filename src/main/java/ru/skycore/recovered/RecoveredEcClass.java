package ru.skycore.recovered;

import java.util.Arrays;

public final class RecoveredEcClass {
   public static final long DURATION = 650L;
   private final long[] next = new long[3];
   private long explosionEnd;
   private final int[] levels = new int[3];

   public RecoveredEcClass() {
   }

   public void reset() {
      Arrays.fill(this.next, 0L);
      Arrays.fill(this.levels, 0);
      this.explosionEnd = 0L;
   }

   public long explosionStart(long var1) {
      long var3 = Math.max(var1, this.explosionEnd);
      this.explosionEnd = var3 + 650L;
      return var3;
   }

   public static double rise(long var0) {
      double var2 = Math.clamp(var0 / 650.0, 0.0, 1.0);
      return 3.0 * (var2 * var2 * (3.0 - 2.0 * var2));
   }

   public int placementLevel(int var1, long var2) {
      if (var2 >= this.next[var1]) {
         this.levels[var1] = 0;
      }

      this.next[var1] = var2 + 650L;
      int var4 = this.levels[var1];
      this.levels[var1] = (var4 + 1) % 3;
      return var4;
   }
}
