package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.player.AutoKeyfinderModule;
import ru.skycore.setting.ModeSetting;

public final class FlightModule extends Module {
   public static final FlightModule INSTANCE = new FlightModule();
   private boolean speedOverridden;
   private static final double DRAGON_DIAGONAL_SPEED = 0.7;
   private static final double DRAGON_HORIZONTAL_SPEED = 1.09;
   private float savedSpeed;
   private static final double DRAGON_VERTICAL_SPEED = 0.74;
   public final ModeSetting mode = this.add(new ModeSetting("Mode", "Dragon Fly", "Dragon Fly", "Test"));

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         if (AutoKeyfinderModule.INSTANCE.controlsFlight(var1.player)) {
            if (this.speedOverridden) {
               var1.player.getAbilities().setFlyingSpeed(this.savedSpeed);
               this.speedOverridden = false;
            }
         } else if (!var1.player.getAbilities().flying) {
            var1.player.getAbilities().setFlyingSpeed(this.savedSpeed);
            this.speedOverridden = false;
         } else {
            this.speedOverridden = true;
            if (this.mode.is("Test")) {
               this.tickTest(var1);
            } else {
               var1.player.getAbilities().setFlyingSpeed(0.15F);
               Vec2 var2 = var1.player.input.getMoveVector();
               double var3 = Math.toRadians(var1.player.getYRot());
               double var5 = var1.options.keyShift.isDown() ? -0.74 : (var1.options.keyJump.isDown() ? 0.74 : 0.0);
               double var7 = var5 == 0.0 ? 1.09 : 0.7;
               double var9 = (-Math.sin(var3) * var2.y + Math.cos(var3) * var2.x) * var7;
               double var11 = (Math.cos(var3) * var2.y + Math.sin(var3) * var2.x) * var7;
               var1.player.setDeltaMovement(new Vec3(var9, var5, var11));
            }
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         var1.player.getAbilities().setFlyingSpeed(this.savedSpeed);
      }

      this.speedOverridden = false;
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         this.savedSpeed = var1.player.getAbilities().getFlyingSpeed();
      }
   }

   private void tickTest(Minecraft var1) {
      var1.player.getAbilities().setFlyingSpeed(0.0F);
      var1.player.setDeltaMovement(Vec3.ZERO);
      Vec2 var2 = var1.player.input.getMoveVector();
      double var3 = Math.toRadians(var1.player.getYRot());
      double var5 = -Math.sin(var3) * var2.y + Math.cos(var3) * var2.x;
      double var7 = Math.cos(var3) * var2.y + Math.sin(var3) * var2.x;
      double var9 = (var1.options.keyJump.isDown() ? 1.0 : 0.0) - (var1.options.keyShift.isDown() ? 1.0 : 0.0);
      Vec3 var11 = new Vec3(var5, var9, var7);
      if (!(var11.lengthSqr() < 1.0E-7)) {
         double var12 = TeleportExploitModule.INSTANCE.flyStep.get();
         Vec3 var14 = var1.player.position().add(var11.normalize().scale(var12));
         var1.player.setPos(var14.x, var14.y, var14.z);
      }
   }

   private FlightModule() {
      super("Flight", "Flight modes", Category.MOVEMENT);
      this.savedSpeed = 0.05F;
   }
}
