package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredOoClass {
   private final RecoveredPgClass renderer;
   private final List<RecoveredPgClass.Sprite> sprites = new ArrayList<>(1056);
   private boolean present;
   private final RecoveredOlClass fade;
   private static final int COMETS = 6;
   private LivingEntity lastTarget;
   private static final int TAIL = 32;

   public RecoveredOoClass() {
      this.renderer = new RecoveredPgClass();
      this.fade = new RecoveredOlClass(450L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   }

   public void reset() {
      this.sprites.clear();
      this.lastTarget = null;
      this.present = false;
      this.fade.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   }

   public void render(LivingEntity var1, float var2, int var3, int var4) {
      int var5 = var1 != null && var1.isAlive() && !var1.isRemoved() ? 1 : 0;
      if (var5 != 0) {
         this.lastTarget = var1;
      }

      if (var5 != 0 != this.present) {
         this.present = var5 != 0;
         this.fade.animate(this.fade.getValue(), var5 != 0 ? 1.0F : 0.0F, var5 != 0 ? 450L : 350L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
      }

      float var6 = this.fade.getValue();
      if (this.lastTarget != null && !(var6 <= 0.005F)) {
         Vec3 var7 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         double var8 = (this.lastTarget.tickCount + var2) / 20.0;
         double var10 = Math.max(0.85, this.lastTarget.getBbWidth() * 1.48);
         double var12 = this.lastTarget.getBbHeight();
         int var14 = RecoveredPmClass.lerp(-28724, var3, 0.1F);
         int var15 = RecoveredPmClass.lerp(-6646017, var4, 0.1F);
         this.sprites.clear();

         for (int var16 = 0; var16 < 6; var16++) {
            double var17 = var16 * Math.PI * 2.0 / 6.0;
            double var19 = 2.75 + 0.2 * (var16 % 3);
            double var21 = var8 * var19 + var17;
            int var23 = var16 % 2 == 0 ? var14 : var15;
            int var24 = RecoveredPmClass.lerp(var23, -1, 0.63F);

            for (int var25 = 31; var25 >= 0; var25--) {
               double var26 = var25 / 31.0;
               double var28 = var26 * 2.3;
               double var30 = var21 - var28;
               double var32 = var10 * (1.0 + 0.15 * Math.sin(var8 * 1.6 + var16));
               double var34 = Math.cos(var30) * var32;
               double var36 = Math.sin(var30) * var32 * 0.79;
               double var38 = 0.52 + 0.3 * Math.sin(var8 * var19 + var17 - var28 * 0.7) + 0.04 * Math.sin(var30 * 2.0);
               Vec3 var40 = new Vec3(var7.x + var34, var7.y + var12 * var38, var7.z + var36);
               float var41 = (float)Math.pow(1.0 - var26, 1.35);
               float var42 = var6 * (0.12F + 0.86F * var41);
               float var43 = 0.042F + 0.1F * var41;
               this.sprites.add(new RecoveredPgClass.Sprite(var40, var43 * 2.8F, RecoveredPmClass.multiplyAlpha(var23, var42 * 0.34F)));
               this.sprites.add(new RecoveredPgClass.Sprite(var40, var43 * 1.75F, RecoveredPmClass.multiplyAlpha(var23, var42 * 0.48F)));
               this.sprites.add(new RecoveredPgClass.Sprite(var40, var43, RecoveredPmClass.multiplyAlpha(var24, var42 * 0.8F)));
               if (var25 < 21) {
                  this.sprites.add(new RecoveredPgClass.Sprite(var40, var43 * 0.46F, RecoveredPmClass.multiplyAlpha(-1, var42 * 0.47F)));
               }
            }

            double var44 = var10 * (1.0 + 0.15 * Math.sin(var8 * 1.6 + var16));
            Vec3 var27 = new Vec3(
               var7.x + Math.cos(var21) * var44,
               var7.y + var12 * (0.52 + 0.3 * Math.sin(var21)) + var12 * 0.04 * Math.sin(var21 * 2.0),
               var7.z + Math.sin(var21) * var44 * 0.79
            );
            this.sprites.add(new RecoveredPgClass.Sprite(var27, 0.42F, RecoveredPmClass.multiplyAlpha(var23, var6 * 0.8F)));
            this.sprites.add(new RecoveredPgClass.Sprite(var27, 0.25F, RecoveredPmClass.multiplyAlpha(var24, var6 * 0.9F)));
            this.sprites.add(new RecoveredPgClass.Sprite(var27, 0.13F, RecoveredPmClass.multiplyAlpha(-1, var6 * 0.98F)));

            for (int var45 = 0; var45 < 9; var45++) {
               double var29 = 0.22 + var45 * 0.21;
               double var31 = var21 - var29;
               double var33 = 0.12 * Math.sin(var8 * 7.5 + var16 * 9.0 + var45 * 2.5);
               double var35 = 0.12 * Math.cos(var8 * 6.7 + var16 * 5.0 + var45 * 1.8);
               double var37 = var10 * (1.0 + 0.15 * Math.sin(var8 * 1.6 + var16));
               this.sprites
                  .add(
                     new RecoveredPgClass.Sprite(
                        new Vec3(
                           var7.x + Math.cos(var31) * var37 + var33,
                           var7.y + var12 * (0.52 + 0.3 * Math.sin(var21 - var29 * 0.7)) + 0.08 * Math.sin(var8 * 6.0 + var45),
                           var7.z + Math.sin(var31) * var37 * 0.79 + var35
                        ),
                        0.045F + 0.026F * (var45 % 3),
                        RecoveredPmClass.multiplyAlpha(var24, var6 * (0.26F + var45 % 3 * 0.1F))
                     )
                  );
            }
         }

         this.renderer.render(this.sprites, 1.22F, true, true);
      } else if (var5 == 0) {
         this.lastTarget = null;
      }
   }
}
