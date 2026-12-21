package ru.skycore.recovered;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import ru.skycore.module.movement.NoWebModule;

public interface RecoveredRzClass {
   default void simulate(AbstractClientPlayer var1) {
      RecoveredSiClass var2 = this.getSimulation();
      if (var2 != null && !var2.empty()) {
         double var3 = var1.xo - var1.getX();
         double var5 = var1.zo - var1.getZ();
         float var7 = var1.yBodyRotO + var1.yBodyRot - var1.yBodyRotO;
         double var8 = Mth.sin(var7 * (float) (Math.PI / 180.0));
         double var10 = -Mth.cos(var7 * (float) (Math.PI / 180.0));
         float var12 = RecoveredSdClass.config.heightMultiplier;
         float var13 = RecoveredSdClass.config.straveMultiplier;
         if (var1.isInWater()) {
            var12 *= 2.0F;
         }

         double var14 = Mth.clamp((var1.yo - var1.getY()) * 10.0, 0.0, 1.0);
         if (var1.isInWater()) {
            var2.setGravity(RecoveredSdClass.config.gravity / 10.0F);
         } else {
            var2.setGravity(RecoveredSdClass.config.gravity);
         }

         RecoveredShClass var16 = new RecoveredShClass(0.0F, -1.0F, 0.0F);
         RecoveredSgClass var17 = new RecoveredSgClass((float)(var1.getX() - var1.xo), (float)(var1.getZ() - var1.zo));
         var17.rotateDegrees(-var1.getYRot());
         double var18 = var3 * var8 + var5 * var10 + var14 + (NoWebModule.isVisuallyCrouching(var1) && !var2.isSneaking() ? 3 : 0);
         double var20 = (var1.getY() - var1.yo) * var12 + (NoWebModule.isVisuallyCrouching(var1) && !var2.isSneaking() ? 1 : 0);
         double var22 = -var17.x * var13;
         var2.setSneaking(NoWebModule.isVisuallyCrouching(var1));
         RecoveredShClass var24 = new RecoveredShClass((float)var18, (float)var20, (float)var22);
         var2.setGravityDirection(var16);
         var2.applyMovement(var24);
         var2.simulate();
      }
   }

   RecoveredSiClass getSimulation();

   default void updateSimulation(AbstractClientPlayer var1, int var2) {
      RecoveredSiClass var3 = this.getSimulation();
      if (var3 != null) {
         boolean var4 = var3.init(var2);
         if (var4) {
            var3.applyMovement(new RecoveredShClass(1.0F, 1.0F, 0.0F));

            for (int var5 = 0; var5 < 5; var5++) {
               this.simulate(var1);
            }
         }
      }
   }
}
