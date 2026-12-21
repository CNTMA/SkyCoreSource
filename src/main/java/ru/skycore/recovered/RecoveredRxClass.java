package ru.skycore.recovered;

public final class RecoveredRxClass {
   private float targetValue;
   private final long duration;
   private float startValue;
   private final RecoveredRyClass easing;
   private float value;
   private long startTime;

   public float getValue() {
      return this.value;
   }

   public void restart() {
      long var1 = System.currentTimeMillis();
      this.value = 0.0F;
      this.startValue = 0.0F;
      this.targetValue = 0.0F;
      this.startTime = var1;
   }

   public float update(float var1) {
      long var2 = System.currentTimeMillis();
      if (var1 != this.targetValue) {
         this.startValue = this.value;
         this.targetValue = var1;
         this.startTime = var2;
      }

      long var4 = var2 - this.startTime;
      if (var4 >= this.duration) {
         this.value = this.targetValue;
         return this.value;
      } else {
         float var6 = (float)var4 / (float)this.duration;
         this.value = this.startValue + (this.targetValue - this.startValue) * this.easing.apply(var6);
         return this.value;
      }
   }

   public RecoveredRxClass(long var1, RecoveredRyClass var3) {
      this.duration = var1;
      this.easing = var3 == null ? RecoveredRyClass.LINEAR : var3;
   }

   public boolean isDone() {
      return this.value == this.targetValue && System.currentTimeMillis() - this.startTime >= this.duration;
   }
}
