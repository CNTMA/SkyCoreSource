package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOuClass {
   private static final int SEGMENT_COUNT = 9;
   private final RecoveredPgClass renderer;
   private final RecoveredOlClass fade = new RecoveredOlClass(300L, RecoveredOlClass.Easing.LINEAR);
   private static final double MODEL_SCALE = 1.5;
   private final List<RecoveredPgClass.Sprite> sprites = new ArrayList<>(108);
   private static final int ARM_COUNT = 4;
   private boolean animationTarget;
   private LivingEntity lastTarget;
   private long animationStartedMillis;
   private static final float TEXTURE_THICKNESS_COMPENSATION = 1.1F;

   public void render(LivingEntity var1, float var2, int var3, boolean var4, boolean var5) {
      boolean var6 = valid(var1);
      if (var6) {
         this.lastTarget = var1;
      }

      this.updateAnimation(var6);
      float var7 = Mth.clamp(this.fade.getValue(), 0.0F, 1.0F);
      if (this.lastTarget != null && !(var7 <= 0.01F)) {
         Vec3 var8 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2).add(0.0, this.lastTarget.getBbHeight() * 0.5, 0.0);
         double var9 = (RecoveredPeClass.nowMillis() - this.animationStartedMillis) / 4.0;
         int var11 = RecoveredPmClass.multiplyAlpha(RecoveredPmClass.lerp(-1, var3, 0.85F), var7);
         int var12 = RecoveredPmClass.multiplyAlpha(var11, 0.25F);
         int var13 = RecoveredPmClass.multiplyAlpha(var11, 0.125F);
         this.sprites.clear();

         for (int var14 = 0; var14 < 4; var14++) {
            for (int var15 = 0; var15 < 9; var15++) {
               float var16 = var15 / 8.0F;
               float var17 = (0.55F * (1.0F - var16) + 0.2F * var16) * 0.5F;
               double var18 = 0.2 * (var9 - var14 * 125.0 - var15 * 10.0) / 15.0;
               double var20 = -Math.sin(var18) * 0.45;
               double var22 = -Math.cos(var18) * 0.45;
               double var24;
               if (var14 == 0) {
                  var24 = var15 * 0.045 + 0.35;
               } else if (var14 == 2) {
                  var24 = var15 * 0.045;
               } else {
                  var24 = -var15 * 0.045 - 0.35;
               }

               Vec3 var26 = var8.add(var22 * 1.5, var24 * 1.5, -var20 * 1.5);
               float var27 = (float)(var17 * 1.5) * 1.1F;
               this.sprites.add(new RecoveredPgClass.Sprite(var26, var27, var11));
               if (var4) {
                  this.sprites.add(new RecoveredPgClass.Sprite(var26, var27 * 1.5F, var12));
                  this.sprites.add(new RecoveredPgClass.Sprite(var26, var27 * 2.25F, var13));
               }
            }
         }

         this.renderer.render(this.sprites, 1.0F, var5, true);
      } else if (!var6) {
         this.lastTarget = null;
         this.sprites.clear();
      }
   }

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.animationStartedMillis = RecoveredPeClass.nowMillis();
      this.sprites.clear();
      this.fade.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.LINEAR);
   }

   private void updateAnimation(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         this.fade.animate(this.fade.getValue(), var1 ? 1.0F : 0.0F, 300L, RecoveredOlClass.Easing.LINEAR);
      }
   }

   public RecoveredOuClass() {
      this.renderer = new RecoveredPgClass();
      this.animationStartedMillis = RecoveredPeClass.nowMillis();
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }
}
