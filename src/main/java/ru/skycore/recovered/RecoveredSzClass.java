package ru.skycore.recovered;

public final class RecoveredSzClass {
   private long lastThornsMillis = 0L;

   public RecoveredSzClass() {
   }

   public boolean consumeVelocity(long var1, boolean var3) {
      if (var3 && this.lastThornsMillis >= 0L && var1 - this.lastThornsMillis <= 500L) {
         this.lastThornsMillis = -1L;
         return true;
      } else {
         return false;
      }
   }

   public void markDamage(long var1) {
      this.lastThornsMillis = var1;
   }
}
