package ru.skycore.recovered;

import net.minecraft.util.Mth;

public class RecoveredShClass {
   public float z;
   public float x;
   public float y;

   public float sqrMagnitude() {
      return this.x * this.x + this.y * this.y + this.z * this.z;
   }

   public RecoveredShClass(float var1, float var2, float var3) {
      this.x = var1;
      this.y = var2;
      this.z = var3;
   }

   @Override
   public String toString() {
      return "Vector3 [x=" + this.x + ", y=" + this.y + ", z=" + this.z + "]";
   }

   public RecoveredShClass subtract(RecoveredShClass var1) {
      this.x = this.x - var1.x;
      this.y = this.y - var1.y;
      this.z = this.z - var1.z;
      return this;
   }

   public RecoveredShClass add(RecoveredShClass var1) {
      this.x = this.x + var1.x;
      this.y = this.y + var1.y;
      this.z = this.z + var1.z;
      return this;
   }

   public RecoveredShClass normalize() {
      float var1 = Mth.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
      if (var1 < 1.0E-4F) {
         this.x = 0.0F;
         this.y = 0.0F;
         this.z = 0.0F;
      } else {
         this.x /= var1;
         this.y /= var1;
         this.z /= var1;
      }

      return this;
   }

   public RecoveredShClass div(float var1) {
      this.x /= var1;
      this.y /= var1;
      this.z /= var1;
      return this;
   }

   public RecoveredShClass rotateDegrees(float var1) {
      float var2 = this.x;
      float var3 = this.y;
      var1 = (float)Math.toRadians(var1);
      this.x = Mth.cos(var1) * var2 - Mth.sin(var1) * var3;
      this.y = Mth.sin(var1) * var2 + Mth.cos(var1) * var3;
      return this;
   }

   public RecoveredShClass mul(float var1) {
      this.x *= var1;
      this.y *= var1;
      this.z *= var1;
      return this;
   }

   public void copy(RecoveredShClass var1) {
      this.x = var1.x;
      this.y = var1.y;
      this.z = var1.z;
   }

   public RecoveredShClass clone() {
      return new RecoveredShClass(this.x, this.y, this.z);
   }
}
