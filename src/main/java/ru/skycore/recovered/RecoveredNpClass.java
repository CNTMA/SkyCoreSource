package ru.skycore.recovered;

public final class RecoveredNpClass {
   private double angle;
   private double velocity;

   public RecoveredNpClass() {
   }

   public void reset(float var1) {
      this.angle = var1;
      this.velocity = 0.0;
   }

   public float update(float var1, double var2) {
      double var4 = Math.max(0.0, Math.min(0.05, var2));
      double var6 = (this.angle - var1) % 360.0;
      if (var6 >= 180.0) {
         var6 -= 360.0;
      }

      if (var6 < -180.0) {
         var6 += 360.0;
      }

      double var8 = this.angle - var6;
      double var10 = 4.0;
      double var12 = Math.exp(-var10 * var4);
      double var14 = (this.velocity + var10 * var6) * var4;
      this.angle = var8 + (var6 + var14) * var12;
      this.velocity = (this.velocity - var10 * var14) * var12;
      return (float)this.angle;
   }
}
