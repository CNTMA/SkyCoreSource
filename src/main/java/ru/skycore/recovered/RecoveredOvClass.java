package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOvClass {
   private static final int PARTICLES_PER_SPIRAL = 12;
   private float rotation;
   private final List<RecoveredPgClass.Sprite> sprites;
   private static final int SPIRAL_STEP = 3;
   private static final float ROTATION_PERIOD_MILLIS = 550.0F;
   private static final float ROTATION_SPEED = 4.0F;
   private long lastFrameMillis;
   private boolean animationTarget;
   private final RecoveredPgClass renderer;
   private final RecoveredOlClass fade = new RecoveredOlClass(300L, RecoveredOlClass.Easing.LINEAR);
   private static final int SPIRAL_LIMIT = 9;
   private LivingEntity lastTarget;

   private void updateAnimation(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         this.fade.animate(this.fade.getValue(), var1 ? 1.0F : 0.0F, 300L, RecoveredOlClass.Easing.LINEAR);
      }
   }

   public RecoveredOvClass() {
      this.sprites = new ArrayList<>(108);
      this.renderer = new RecoveredPgClass();
      this.lastFrameMillis = RecoveredPeClass.nowMillis();
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }

   public void render(LivingEntity var1, float var2, int var3, boolean var4, boolean var5) {
      boolean var6 = valid(var1);
      if (var6) {
         this.lastTarget = var1;
      }

      this.updateAnimation(var6);
      float var7 = Mth.clamp(this.fade.getValue(), 0.0F, 1.0F);
      if (this.lastTarget != null && !(var7 <= 0.01F)) {
         long var8 = RecoveredPeClass.nowMillis();
         this.rotation = this.rotation + 4.0F * (float)(var8 - this.lastFrameMillis) / 550.0F;
         this.lastFrameMillis = var8;
         Vec3 var10 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         float var11 = Mth.clamp((this.lastTarget.hurtTime - (this.lastTarget.hurtTime != 0 ? var2 : 0.0F)) / 10.0F, 0.0F, 1.0F);
         var11 = 1.0F - (1.0F - var11) * (1.0F - var11);
         int var12 = RecoveredPmClass.multiplyAlpha(RecoveredPmClass.lerp(var3, RecoveredPmClass.rgb(200, 100, 100), var11), var7);
         int var13 = RecoveredPmClass.multiplyAlpha(var12, 0.25F);
         int var14 = RecoveredPmClass.multiplyAlpha(var12, 0.125F);
         this.sprites.clear();

         for (byte var15 = 0; var15 < 9; var15 = (byte)(var15 + 3)) {
            float var16 = var15 * var15;

            for (int var17 = 0; var17 < 12; var17++) {
               float var18 = (0.0875F + 0.0125F * var17) * var7;
               float var19 = this.rotation + var17 * 0.1F;
               Vec3 var20 = new Vec3(
                  var10.x + 0.8F * Mth.sin(var19 + var16),
                  var10.y + 0.5 + 0.3F * Mth.sin(this.rotation + var17 * 0.2F) + 0.2F * var15,
                  var10.z + 0.8F * Mth.cos(var19 - var16)
               );
               this.sprites.add(new RecoveredPgClass.Sprite(var20, var18, var12));
               if (var4) {
                  this.sprites.add(new RecoveredPgClass.Sprite(var20, var18 * 1.5F, var13));
                  this.sprites.add(new RecoveredPgClass.Sprite(var20, var18 * 2.25F, var14));
               }
            }
         }

         this.renderer.render(this.sprites, 1.0F, var5, true);
      } else {
         this.rotation = 0.0F;
         if (!var6) {
            this.lastTarget = null;
            this.sprites.clear();
         }
      }
   }

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.lastFrameMillis = RecoveredPeClass.nowMillis();
      this.rotation = 0.0F;
      this.sprites.clear();
      this.fade.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.LINEAR);
   }
}
