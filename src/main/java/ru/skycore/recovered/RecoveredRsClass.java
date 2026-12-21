package ru.skycore.recovered;

public final class RecoveredRsClass {
   private double highestY = Double.NaN;

   public RecoveredRsClass() {
   }

   public boolean reachedDescent(boolean var1, double var2) {
      if (var1) {
         this.clear();
         return false;
      }

      if (!Double.isNaN(this.highestY) && !(var2 > this.highestY)) {
         return var2 < this.highestY;
      }

      this.highestY = var2;
      return false;
   }

   public void reset(boolean var1, double var2) {
      this.highestY = var1 ? Double.NaN : var2;
   }

   public void clear() {
      this.highestY = Double.NaN;
   }
}
