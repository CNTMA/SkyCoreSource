package ru.skycore.setting;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberSetting extends Setting<Double> {
   private final String suffix;
   private final double min;
   private final double step;
   private final double max;

   public double ratio() {
      return this.max == this.min ? 0.0 : (this.get() - this.min) / (this.max - this.min);
   }

   public String formatValue() {
      int var1 = this.step > 0.0
         ? Math.max(0, Math.max(BigDecimal.valueOf(this.step).stripTrailingZeros().scale(), BigDecimal.valueOf(this.min).stripTrailingZeros().scale()))
         : 2;
      return BigDecimal.valueOf(this.get()).setScale(var1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
   }

   public void setRatio(double var1) {
      this.set(this.min + Math.max(0.0, Math.min(1.0, var1)) * (this.max - this.min));
   }

   public double getMin() {
      return this.min;
   }

   public double getStep() {
      return this.step;
   }

   public NumberSetting(String var1, double var2, double var4, double var6, double var8) {
      this(var1, "", var2, var4, var6, var8, "");
   }

   public void step(int var1) {
      if (var1 != 0) {
         double var2 = this.step > 0.0 ? Math.max(1.0, Math.ceil(0.1 / this.step - 1.0E-9)) * this.step : 0.1;
         this.set(this.get() + Integer.signum(var1) * var2);
      }
   }

   public void set(Double var1) {
      double var2 = var1 != null && Double.isFinite(var1) ? var1 : this.getDefault();
      var2 = Math.max(this.min, Math.min(this.max, var2));
      if (this.step > 0.0) {
         var2 = this.min + Math.round((var2 - this.min) / this.step) * this.step;
         var2 = Math.max(this.min, Math.min(this.max, var2));
      }

      super.set(var2 == -0.0 ? 0.0 : var2);
   }

   public double getMax() {
      return this.max;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public NumberSetting(String var1, String var2, double var3, double var5, double var7, double var9, String var11) {
      super(var1, var2, var3);
      if (Double.isFinite(var5) && Double.isFinite(var7) && !(var7 < var5)) {
         this.min = var5;
         this.max = var7;
         this.step = var9 > 0.0 && Double.isFinite(var9) ? var9 : 0.0;
         this.suffix = var11 == null ? "" : var11;
         this.set(var3);
      } else {
         throw new IllegalArgumentException("Invalid range");
      }
   }
}
