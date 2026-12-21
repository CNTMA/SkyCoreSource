package ru.skycore.recovered;

public final class RecoveredTxClass {
   private float coefficient = 1.5F;
   private int correctionTicks;
   private int stableTicks;
   private boolean initialized;

   public RecoveredTxClass() {
   }

   public void correction() {
      this.correctionTicks = 40;
      this.stableTicks = 0;
      this.coefficient = 1.5F;
   }

   public void reset() {
      this.initialized = false;
      this.stableTicks = 0;
      this.correctionTicks = 0;
      this.coefficient = 1.5F;
   }

   public float update(float var1, float var2, float var3) {
      if (Float.isFinite(var1) && Float.isFinite(var2) && Float.isFinite(var3)) {
         this.coefficient = Math.min(this.coefficient, Math.max(1.5F, var3));
         int var4 = !this.initialized ? 1 : 0;
         this.initialized = true;
         if (this.correctionTicks > 0) {
            this.correctionTicks--;
            var4 = 1;
         }

         if (var4 != 0) {
            this.stableTicks = 0;
            this.coefficient = 1.5F;
         } else if (++this.stableTicks >= 6) {
            this.coefficient = Math.min(Math.max(1.5F, var3), this.coefficient + 1.0E-4F);
         }

         return this.coefficient;
      } else {
         this.reset();
         return 1.5F;
      }
   }
}
