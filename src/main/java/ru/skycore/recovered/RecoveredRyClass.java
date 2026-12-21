package ru.skycore.recovered;

import java.util.function.UnaryOperator;

public enum RecoveredRyClass {
   LINEAR(var0 -> var0),
   CUBIC_OUT(var0 -> 1.0F - (float)Math.pow(1.0F - var0, 3.0));

   private final UnaryOperator<Float> fn;

   RecoveredRyClass(UnaryOperator<Float> nullxx) {
      this.fn = nullxx;
   }

   public float apply(float var1) {
      return this.fn.apply(Math.max(0.0F, Math.min(1.0F, var1)));
   }
}
