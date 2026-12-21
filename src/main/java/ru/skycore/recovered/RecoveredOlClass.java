package ru.skycore.recovered;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.Mth;

public final class RecoveredOlClass {
   private long durationMillis;
   private RecoveredOlClass.Easing easing;
   private long startNanos;
   private float fromValue;
   private boolean reverse;
   private float toValue;

   private void setEasing(RecoveredOlClass.Easing var1) {
      this.easing = Objects.requireNonNull(var1);
   }

   private void setDuration(long var1) {
      if (var1 < 0L) {
         throw new IllegalArgumentException("Animation duration cannot be negative");
      }

      this.durationMillis = var1;
   }

   private long elapsedMillis() {
      return TimeUnit.NANOSECONDS.toMillis(Math.max(0L, RecoveredPeClass.nowNanos() - this.startNanos));
   }

   public float getValue() {
      float var1 = this.progress();
      if (this.reverse) {
         var1 = 1.0F - var1;
      }

      return Mth.lerp(this.easing.ease(var1), this.fromValue, this.toValue);
   }

   public void animate(float var1, float var2, long var3, RecoveredOlClass.Easing var5) {
      this.fromValue = var1;
      this.toValue = var2;
      this.setDuration(var3);
      this.setEasing(var5);
      this.reverse = false;
      this.reset();
   }

   private float progress() {
      return this.durationMillis == 0L ? 1.0F : Mth.clamp((float)this.elapsedMillis() / (float)this.durationMillis, 0.0F, 1.0F);
   }

   public void reset() {
      this.startNanos = RecoveredPeClass.nowNanos();
   }

   public void setReverse(boolean var1) {
      if (this.reverse != var1) {
         long var2 = Math.min(this.elapsedMillis(), this.durationMillis);
         this.reverse = var1;
         this.startNanos = RecoveredPeClass.nowNanos() - TimeUnit.MILLISECONDS.toNanos(this.durationMillis - var2);
      }
   }

   public boolean isFinished() {
      return this.elapsedMillis() >= this.durationMillis;
   }

   public RecoveredOlClass(long var1, RecoveredOlClass.Easing var3) {
      this.setDuration(var1);
      this.setEasing(var3);
      this.reset();
   }

   public enum Easing {
      LINEAR {
         @Override
         public float ease(float value) {
            return value;
         }
      },
      EASE_IN_QUAD {
         @Override
         public float ease(float value) {
            return value * value;
         }
      },
      EASE_OUT_QUAD {
         @Override
         public float ease(float value) {
            return 1.0F - (1.0F - value) * (1.0F - value);
         }
      },
      EASE_OUT_CUBIC {
         @Override
         public float ease(float value) {
            float remaining = 1.0F - value;
            return 1.0F - remaining * remaining * remaining;
         }
      },
      EASE_OUT_EXPO {
         @Override
         public float ease(float value) {
            return value >= 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0F * value);
         }
      },
      EASE_IN_OUT_QUAD {
         @Override
         public float ease(float value) {
            return value < 0.5F ? 2.0F * value * value : 1.0F - (float)Math.pow(-2.0F * value + 2.0F, 2.0) / 2.0F;
         }
      };

      Easing() {
      }

      public abstract float ease(float var1);
   }
}
