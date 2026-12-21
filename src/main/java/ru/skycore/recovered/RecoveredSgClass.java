package ru.skycore.recovered;

import net.minecraft.util.Mth;

public class RecoveredSgClass {
   public float y;
   public float x;

   public RecoveredSgClass clone() {
      return new RecoveredSgClass(this.x, this.y);
   }

   public void copy(RecoveredSgClass var1) {
      this.x = var1.x;
      this.y = var1.y;
   }

   public RecoveredSgClass add(RecoveredSgClass var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      return this;
   }

   public RecoveredSgClass normalize() {
      float var1 = Mth.sqrt(this.x * this.x + this.y * this.y);
      if (var1 < 1.0E-4F) {
         this.x = 0.0F;
         this.y = 0.0F;
      } else {
         this.x /= var1;
         this.y /= var1;
      }

      return this;
   }

   public RecoveredSgClass(float var1, float var2) {
      this.x = var1;
      this.y = var2;
   }

   public RecoveredSgClass mul(float var1) {
      this.x *= var1;
      this.y *= var1;
      return this;
   }

   @Override
   public String toString() {
      return "Vector2 [x=" + this.x + ", y=" + this.y + "]";
   }

   public RecoveredSgClass div(float var1) {
      this.x /= var1;
      this.y /= var1;
      return this;
   }

   public RecoveredSgClass rotateDegrees(float var1) {
      float var2 = this.x;
      float var3 = this.y;
      var1 = (float)Math.toRadians(var1);
      this.x = Mth.cos(var1) * var2 - Mth.sin(var1) * var3;
      this.y = Mth.sin(var1) * var2 + Mth.cos(var1) * var3;
      return this;
   }

   public RecoveredSgClass subtract(RecoveredSgClass var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      return this;
   }
}
