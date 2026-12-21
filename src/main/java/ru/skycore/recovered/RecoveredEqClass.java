package ru.skycore.recovered;

import net.minecraft.client.player.ClientInput;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class RecoveredEqClass extends ClientInput {
   private static final float field28 = 0.3F;
   private static final float field31 = 20.0F;
   private static final double field29 = 0.014641;
   private static final float field27 = 0.3F;
   public float sideways;
   private static final float field26 = -1.0F;
   private static final float field25 = -1.0F;
   public float forward;
   public static final double field24 = 0.014641;
   public Input buttons;
   private static final double field30 = 0.0025000000000000005;
   public boolean field20 = false;

   public static RecoveredEqClass infer(Player var0) {
      Vec3 var1 = var0.position().subtract(new Vec3(var0.xo, var0.yo, var0.zo));
      double var2 = var1.horizontalDistanceSqr();
      Input var4 = new Input(false, false, false, false, !var0.onGround(), var0.isShiftKeyDown(), var2 >= 0.014641);
      if (var2 > 0.0025000000000000005) {
         double var5 = RecoveredEtClass.relativeDegrees(var1, var0.getYRot());
         double var7 = Mth.wrapDegrees(var5);
         var4 = RecoveredEtClass.directionalInput(var4, var7, 20.0F);
      }

      return new RecoveredEqClass(var4);
   }

   public RecoveredEqClass(Input var1) {
      this.buttons = var1;
   }

   public void tick() {
      if (this.buttons.forward() != this.buttons.backward()) {
         this.forward = this.buttons.forward() ? 1.0F : -1.0F;
      } else {
         this.forward = 0.0F;
      }

      if (this.buttons.left() == this.buttons.right()) {
         this.sideways = 0.0F;
      } else {
         this.sideways = this.buttons.left() ? 1.0F : -1.0F;
      }

      if (this.buttons.shift()) {
         this.sideways *= 0.3F;
         this.forward *= 0.3F;
      }
   }

   public static RecoveredEqClass from(Input var0) {
      return new RecoveredEqClass(var0);
   }
}
