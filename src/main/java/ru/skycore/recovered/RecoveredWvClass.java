package ru.skycore.recovered;

public final class RecoveredWvClass {
   private long lastMs = System.currentTimeMillis();

   public RecoveredWvClass() {
   }

   public boolean finished(long var1) {
      return System.currentTimeMillis() - this.lastMs >= var1;
   }

   public boolean hasTimeElapsed(long var1) {
      return this.finished(var1);
   }

   public void reset() {
      this.lastMs = System.currentTimeMillis();
   }
}
