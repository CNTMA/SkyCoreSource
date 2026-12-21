package ru.skycore.recovered;

public final class RecoveredDxClass {
   private long last = System.currentTimeMillis();

   public RecoveredDxClass() {
   }

   public boolean elapsed(long var1) {
      return System.currentTimeMillis() - this.last > var1;
   }

   public void reset() {
      this.last = System.currentTimeMillis();
   }
}
