package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOzClass {
   private static final int SEGMENT_COUNT = 14;
   private boolean animationTarget;
   private LivingEntity lastTarget;
   private final RecoveredPgClass renderer;
   private final RecoveredOlClass fade = new RecoveredOlClass(500L, RecoveredOlClass.Easing.LINEAR);
   private final List<RecoveredPgClass.Sprite> sprites = new ArrayList<>(60);
   private static final double VERTICAL_AMPLITUDE = 0.7;
   private static final double ARC = Math.toRadians(60.0);
   private static final int ARM_COUNT = 4;

   public RecoveredOzClass() {
      this.renderer = new RecoveredPgClass();
   }

   public void render(LivingEntity var1, float var2, int var3, int var4) {
      boolean var5 = valid(var1);
      if (var5) {
         this.lastTarget = var1;
      }

      this.updateAnimation(var5);
      float var6 = Mth.clamp(this.fade.getValue(), 0.0F, 1.0F);
      if (this.lastTarget != null && !(var6 <= 0.001F)) {
         Vec3 var7 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         double var8 = (this.lastTarget.tickCount + var2) / 20.0;
         double var10 = var8 * 3.0 % (Math.PI * 2);
         double var12 = ARC / 14.0;
         double var14 = this.lastTarget.getBbWidth();
         double var16 = this.lastTarget.getBbHeight() / 2.0 + 0.2;
         this.sprites.clear();

         for (int var18 = 0; var18 < 4; var18++) {
            double var19 = var8 + var18 * 15.0;
            double var21 = var18 * (Math.PI / 2);

            for (int var23 = 0; var23 <= 14; var23++) {
               double var24 = var23 * var12;
               double var26 = var24 + var10 + var21;
               float var28 = var23 / 14.0F;
               float var29 = 0.2F * (0.5F + var28);
               float var30 = (float)(0.5 + 0.5 * Math.sin(var8 * 1.5 + var23 * 14 * 0.035));
               int var31 = RecoveredPmClass.multiplyAlpha(RecoveredPmClass.lerp(var3, var4, var30), var6);
               this.sprites
                  .add(
                     new RecoveredPgClass.Sprite(
                        new Vec3(var7.x + var14 * Math.cos(var26), var7.y + Math.sin(var19 + var24 + var18) * 0.7 + var16, var7.z + var14 * Math.sin(var26)),
                        var29,
                        var31
                     )
                  );
            }
         }

         this.renderer.render(this.sprites, 1.0F, true, true);
      } else if (!var5) {
         this.lastTarget = null;
         this.sprites.clear();
      }
   }

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.sprites.clear();
      this.fade.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.LINEAR);
   }

   private void updateAnimation(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         this.fade.animate(this.fade.getValue(), var1 ? 1.0F : 0.0F, 500L, RecoveredOlClass.Easing.LINEAR);
      }
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }
}
