package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOtClass {
   private LivingEntity lastTarget;
   private final RecoveredOlClass inner;
   private float clock;
   private final RecoveredPgClass renderer;
   private static final int PARTICLES_PER_SPIRAL = 20;
   private static final int SPIRAL_STEP = 3;
   private static final int SPIRAL_LIMIT = 9;
   private int dissolvedTargetId;
   private final RecoveredOlClass appear = new RecoveredOlClass(650L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
   private boolean animationTarget;
   private final RecoveredPcClass deathDissolve;
   private long lastFrameNanos;
   private final List<RecoveredPgClass.Sprite> sprites;

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.lastFrameNanos = 0L;
      this.clock = 0.0F;
      this.dissolvedTargetId = Integer.MIN_VALUE;
      this.sprites.clear();
      this.deathDissolve.clear();
      this.appear.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
      this.inner.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_IN_OUT_QUAD);
   }

   private void updateAnimations(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         float var2 = var1 ? 1.0F : 0.0F;
         this.appear
            .animate(this.appear.getValue(), var2, var1 ? 650L : 450L, var1 ? RecoveredOlClass.Easing.EASE_OUT_EXPO : RecoveredOlClass.Easing.EASE_OUT_QUAD);
         this.inner
            .animate(this.inner.getValue(), var2, var1 ? 850L : 500L, var1 ? RecoveredOlClass.Easing.EASE_IN_OUT_QUAD : RecoveredOlClass.Easing.EASE_OUT_QUAD);
      }
   }

   private static boolean dead(LivingEntity var0) {
      return var0 != null && (var0.isDeadOrDying() || var0.deathTime > 0 || var0.getHealth() <= 0.0F);
   }

   public void render(LivingEntity var1, float var2, int var3) {
      long var4 = RecoveredPeClass.nowNanos();
      long var6 = RecoveredPeClass.nowMillis();
      float var8 = this.lastFrameNanos == 0L ? 0.016F : Math.min(0.1F, (float)(var4 - this.lastFrameNanos) / 1.0E9F);
      this.lastFrameNanos = var4;
      byte var9 = (byte)(valid(var1) ? 1 : 0);
      if (var9 != 0) {
         this.lastTarget = var1;
         if (var1.getId() == this.dissolvedTargetId) {
            this.dissolvedTargetId = Integer.MIN_VALUE;
         }
      }

      if (dead(this.lastTarget) && this.lastTarget.getId() != this.dissolvedTargetId) {
         this.deathDissolve.burst(this.sprites, this.lastTarget, var3, var6);
         this.dissolvedTargetId = this.lastTarget.getId();
         var9 = 0;
      }

      this.updateAnimations(var9 != 0);
      float var10 = this.appear.getValue();
      float var11 = this.inner.getValue();
      if (this.lastTarget != null && !(var10 <= 0.01F) && !(var11 <= 0.001F)) {
         this.clock += var8 * 1000.0F;
         Vec3 var12 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         float var13 = this.clock / 120.0F;
         float var14 = Math.min(0.85F, var11 * 1.6F);
         int var15 = RecoveredOwClass.blend(var3, this.lastTarget, 1.0F);
         this.sprites.clear();

         for (byte var16 = 0; var16 < 9; var16 = (byte)(var16 + 3)) {
            int var17 = (int)Math.pow(var16, 2.0);

            for (int var18 = 0; var18 < 20; var18++) {
               float var19 = var13 + var18 * 0.1F;
               int var20 = var16 / 3 * 20 + var18;
               float var21 = RecoveredPdClass.assembly(var11, var20, 60);
               double var22 = var12.x + 0.8F * Math.sin(var19 + var17) + RecoveredPdClass.scatter(var20, 0, 1.75, var21);
               double var24 = var12.y
                  + 0.5
                  + 0.3F * Math.sin(var13 + var18 * 0.2F)
                  + 0.2F * var16
                  + RecoveredPdClass.scatter(var20, 1, 1.35, var21)
                  + (1.0F - var21) * 0.35F;
               double var26 = var12.z + 0.8F * Math.cos(var19 - var17) + RecoveredPdClass.scatter(var20, 2, 1.75, var21);
               float var28 = var11 * (0.005F + var18 / 2000.0F);
               float var29 = (float)Math.pow(var18 / 11.0F, 1.3);
               float var30 = Mth.clamp(var14 * var29 * var10, 0.0F, 1.0F);
               float var31 = 25.0F * var28 * (0.55F + var21 * 0.45F);
               if (!(var30 <= 0.004F) && !(var31 <= 0.001F)) {
                  this.sprites.add(new RecoveredPgClass.Sprite(new Vec3(var22, var24, var26), var31, RecoveredPmClass.multiplyAlpha(var15, var30)));
               }
            }
         }

         this.renderer.render(this.sprites, 1.0F, true);
         this.deathDissolve.render(var8, var6);
      } else {
         if (var9 == 0 && var10 <= 0.01F) {
            this.lastTarget = null;
            this.sprites.clear();
         }

         this.deathDissolve.render(var8, var6);
      }
   }

   public RecoveredOtClass() {
      this.inner = new RecoveredOlClass(850L, RecoveredOlClass.Easing.EASE_IN_OUT_QUAD);
      this.sprites = new ArrayList<>(60);
      this.renderer = new RecoveredPgClass();
      this.deathDissolve = new RecoveredPcClass();
      this.dissolvedTargetId = Integer.MIN_VALUE;
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }
}
