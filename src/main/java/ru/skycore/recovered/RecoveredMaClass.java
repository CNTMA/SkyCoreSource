package ru.skycore.recovered;

public final class RecoveredMaClass {
   private boolean running;
   private final float speed;
   private long startedAt;
   private float target;
   private float value;
   private final boolean cubic;
   private float from;

   public float update(float var1, long var2) {
      if (!this.running || this.target != var1) {
         this.from = this.value;
         this.target = var1;
         this.startedAt = var2;
         this.running = true;
      }

      float var4 = Math.clamp((float)(var2 - this.startedAt) / 1.0E9F * this.speed * 0.5F, 0.0F, 1.0F);
      float var5 = this.cubic ? 1.0F - (float)Math.pow(1.0F - var4, 3.0) : var4;
      this.value = this.from + (var1 - this.from) * var5;
      if (var4 >= 1.0F) {
         this.running = false;
      }

      return this.value;
   }

   public void set(float var1) {
      this.value = var1;
      this.from = var1;
      this.target = var1;
      this.running = false;
   }

   public RecoveredMaClass(float var1, float var2, boolean var3) {
      this.speed = var2;
      this.cubic = var3;
      this.set(var1);
   }

   public float value() {
      return this.value;
   }
}
