package ru.skycore.recovered;

import net.minecraft.util.Mth;

public final class RecoveredMlClass {
   public final RecoveredMlClass.Spring lift;
   private long lastUpdate;
   public final RecoveredMlClass.Spring roll;
   public final RecoveredMlClass.Spring pitch = new RecoveredMlClass.Spring();

   public void update(double var1, double var3, double var5, float var7, boolean var8, boolean var9, long var10) {
      float var12 = this.lastUpdate == 0L ? 0.0F : (float)(var10 - this.lastUpdate) * 1.0E-9F;
      this.lastUpdate = var10;
      if (!var9 && !(var12 <= 0.0F)) {
         if (!(var12 > 0.3F) && !(var1 * var1 + var3 * var3 + var5 * var5 > 16.0)) {
            float var13 = (float)Math.toRadians(var7);
            float var14 = Mth.sin(var13);
            float var15 = Mth.cos(var13);
            float var16 = (float)(var1 * var15 + var5 * var14);
            float var17 = (float)(var5 * var15 - var1 * var14);
            float var18 = var8 ? 0.0F : Math.max(0.0F, (float)(-var3) - 0.04F);
            float var19 = Math.min(var18 * 65.0F, 48.0F);
            this.pitch.update(Mth.clamp(var16 * 100.0F, -28.0F, 28.0F), var12);
            this.roll.update(var19 - Mth.clamp(var17 * 52.0F, -14.0F, 14.0F), var12);
            this.lift.update(Math.min(var18 * 2.5F, 1.0F), var12);
         } else {
            this.pitch.reset();
            this.roll.reset();
            this.lift.reset();
         }
      }
   }

   public RecoveredMlClass() {
      this.roll = new RecoveredMlClass.Spring();
      this.lift = new RecoveredMlClass.Spring();
   }

   public static final class Spring {
      public float velocity;
      public float value;

      public Spring() {
      }

      public void update(float var1, float var2) {
         float var3 = this.value - var1;
         float var4 = this.velocity + 16.0F * var3;
         float var5 = (float)Math.exp(-16.0F * var2);
         this.value = var1 + (var3 + var4 * var2) * var5;
         this.velocity = (this.velocity - 16.0F * var4 * var2) * var5;
      }

      public void reset() {
         this.value = this.velocity = 0.0F;
      }
   }
}
