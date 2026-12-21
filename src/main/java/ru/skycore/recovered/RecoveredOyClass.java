package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOyClass {
   private static final long ANIMATION_DURATION_NANOS = 333333333L;
   private float phase;
   private long lastNanos;
   private LivingEntity lastTarget;
   private final RecoveredOyClass.LinearAnimation visibility;
   private final RecoveredPgClass renderer;
   private final List<RecoveredPgClass.Sprite> sprites = new ArrayList<>(36);
   private final RecoveredOyClass.LinearAnimation hurtColor;

   public void reset() {
      this.sprites.clear();
      this.lastTarget = null;
      this.lastNanos = 0L;
      this.phase = 0.0F;
      this.visibility.set(1.0F);
      this.hurtColor.set(0.0F);
   }

   public RecoveredOyClass() {
      this.renderer = new RecoveredPgClass(RecoveredPfClass.FOLLOWING_GHOST, false, true);
      this.visibility = new RecoveredOyClass.LinearAnimation(1.0F);
      this.hurtColor = new RecoveredOyClass.LinearAnimation(0.0F);
   }

   public void render(LivingEntity var1, float var2, int var3) {
      long var4 = RecoveredPeClass.nowNanos();
      float var6 = this.lastNanos == 0L ? 0.0F : Math.max(0.0F, (float)(var4 - this.lastNanos) / 1.0E9F);
      this.lastNanos = var4;
      int var7 = var1 != null && var1.isAlive() && !var1.isRemoved() ? 1 : 0;
      if (var7 != 0) {
         this.lastTarget = var1;
      }

      float var8 = this.visibility.update(var7 != 0 ? 1.0F : 0.0F, var4);
      if (this.lastTarget != null && !(var8 < 0.005F)) {
         this.phase += var6 * 9.0F;
         Vec3 var9 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         float var10 = this.lastTarget.hurtTime > 0 ? Math.min(1.0F, (float)this.lastTarget.hurtTime / Math.max(1, this.lastTarget.hurtDuration)) : 0.0F;
         float var11 = this.hurtColor.update(var10, var4);
         int var12 = RecoveredPmClass.pack(
            Math.round(RecoveredPmClass.red(var3) * (1.0F - var11) + 255.0F * var11),
            Math.round(RecoveredPmClass.green(var3) * (1.0F - var11)),
            Math.round(RecoveredPmClass.blue(var3) * (1.0F - var11)),
            Math.round(RecoveredPmClass.alpha(var3) * var8)
         );
         this.sprites.clear();

         for (byte var13 = 0; var13 < 9; var13 = (byte)(var13 + 3)) {
            int var14 = var13 * var13;

            for (int var15 = 0; var15 < 12; var15++) {
               float var16 = this.phase + var15 * 0.1F;
               double var17 = var9.x + 0.8F * Math.sin(var16 + var14);
               double var19 = var9.y + 0.5 + 0.3F * Math.sin(this.phase + var15 * 0.2F) + 0.2F * var13;
               double var21 = var9.z + 0.8F * Math.cos(var16 - var14);
               float var23 = 25.0F * var8 * (0.005F + var15 / 1800.0F);
               this.sprites.add(new RecoveredPgClass.Sprite(new Vec3(var17, var19, var21), var23, var12));
            }
         }

         this.renderer.render(this.sprites, 1.0F, true);
      } else {
         if (var7 == 0) {
            this.lastTarget = null;
         }

         this.sprites.clear();
      }
   }

   public static final class LinearAnimation {
      private float from;
      private float value;
      private long started;
      private float target;
      private boolean running;

      private void set(float var1) {
         this.value = var1;
         this.from = var1;
         this.target = var1;
         this.started = 0L;
         this.running = false;
      }

      private float update(float var1, long var2) {
         if (Float.compare(this.target, var1) != 0 || !this.running) {
            this.target = var1;
            this.from = this.value;
            this.started = var2;
            this.running = true;
         }

         float var4 = Math.min(1.0F, Math.max(0.0F, (float)(var2 - this.started) / 3.3333334E8F));
         this.value = this.from + (this.target - this.from) * var4;
         if (var4 >= 1.0F) {
            this.running = false;
         }

         return this.value;
      }

      private LinearAnimation(float var1) {
         this.set(var1);
      }
   }
}
