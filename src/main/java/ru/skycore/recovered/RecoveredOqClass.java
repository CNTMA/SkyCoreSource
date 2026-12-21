package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOqClass {
   private final RecoveredPgClass renderer;
   private static final int SEGMENTS = 96;
   private LivingEntity lastTarget;
   private static final int EMBERS = 48;
   private final RecoveredOlClass fade;
   private boolean present;
   private final List<RecoveredPgClass.Sprite> sprites = new ArrayList<>(272);

   public RecoveredOqClass() {
      this.renderer = new RecoveredPgClass();
      this.fade = new RecoveredOlClass(400L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   }

   public void render(LivingEntity var1, float var2, int var3) {
      int var4 = var1 != null && var1.isAlive() && !var1.isRemoved() ? 1 : 0;
      if (var4 != 0) {
         this.lastTarget = var1;
      }

      if (var4 != 0 != this.present) {
         this.present = var4 != 0;
         this.fade.animate(this.fade.getValue(), var4 != 0 ? 1.0F : 0.0F, var4 != 0 ? 400L : 300L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
      }

      float var5 = this.fade.getValue();
      if (this.lastTarget != null && !(var5 < 0.005F)) {
         Vec3 var6 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         double var7 = (this.lastTarget.tickCount + var2) / 20.0;
         double var9 = Math.max(0.5, this.lastTarget.getBbWidth() * 0.93);
         double var11 = var6.y + 0.035;
         float var13 = 0.7F + 0.3F * (float)Math.sin(var7 * 6.3);
         this.sprites.clear();

         for (int var14 = 0; var14 < 2; var14++) {
            double var15 = var9 * (var14 == 0 ? 1.0 : 0.77);
            double var17 = var7 * (var14 == 0 ? 1.35 : -1.8);

            for (int var19 = 0; var19 < 96; var19++) {
               double var20 = var19 * Math.PI * 2.0 / 96.0 + var17;
               float var22 = var19 % 12 < 3 ? 1.0F : 0.56F;
               int var23 = var14 == 0 ? var3 : RecoveredPmClass.lerp(var3, -1, 0.32F);
               this.sprites
                  .add(
                     new RecoveredPgClass.Sprite(
                        new Vec3(var6.x + Math.cos(var20) * var15, var11, var6.z + Math.sin(var20) * var15),
                        0.033F + 0.015F * var22,
                        RecoveredPmClass.multiplyAlpha(var23, var5 * var13 * var22 * 0.72F)
                     )
                  );
            }
         }

         for (int var27 = 0; var27 < 4; var27++) {
            double var29 = var7 * 0.85 + var27 * Math.PI / 2.0;

            for (int var31 = 0; var31 < 12; var31++) {
               double var18 = var31 / 12.0;
               double var34 = var9 * (0.43 + 0.38 * Math.abs(Math.sin(var18 * Math.PI * 2.0)));
               this.sprites
                  .add(
                     new RecoveredPgClass.Sprite(
                        new Vec3(var6.x + Math.cos(var29 + var18 * 0.39) * var34, var11 + 0.004, var6.z + Math.sin(var29 + var18 * 0.39) * var34),
                        0.043F,
                        RecoveredPmClass.multiplyAlpha(var3, var5 * 0.54F * var13)
                     )
                  );
            }
         }

         for (int var28 = 0; var28 < 48; var28++) {
            double var30 = (var7 * (1.05 + var28 % 5 * 0.13) + var28 * 0.61803398875) % 3.0;
            double var32 = var30 / 3.0;
            double var33 = var28 * 2.399963229728653 + 0.18 * var7;
            double var21 = var9 * (0.15 + 0.7 * (var28 * 37 % 48 / 48.0));
            double var35 = var11 + var32 * (0.55 + var28 % 4 * 0.16);
            float var25 = (float)((1.0 - var32) * (0.47 + 0.3 * var13)) * var5;
            int var26 = var28 % 5 == 0 ? RecoveredPmClass.lerp(var3, -1, 0.55F) : var3;
            this.sprites
               .add(
                  new RecoveredPgClass.Sprite(
                     new Vec3(var6.x + Math.cos(var33) * var21, var35, var6.z + Math.sin(var33) * var21),
                     0.035F + 0.035F * (float)(1.0 - var32),
                     RecoveredPmClass.multiplyAlpha(var26, var25)
                  )
               );
         }

         this.renderer.render(this.sprites, 1.0F, true, true);
      } else if (var4 == 0) {
         this.lastTarget = null;
      }
   }

   public void reset() {
      this.sprites.clear();
      this.lastTarget = null;
      this.present = false;
      this.fade.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   }
}
