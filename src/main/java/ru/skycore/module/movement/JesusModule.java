package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class JesusModule extends Module {
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "Custom", "Custom", "RW Jumps"));
   private final DoubleSetting speed = this.add(new DoubleSetting("Speed", 0.2, 0.05, 1.05, 0.01));
   public static final JesusModule INSTANCE = new JesusModule();

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && (var1.player.isInWater() || var1.player.isUnderWater())) {
         if (this.mode.is("RW Jumps")) {
            if (var1.options.keyJump.isDown()) {
               var1.player.setDeltaMovement(var1.player.getDeltaMovement().multiply(1.0, 0.0, 1.0).add(0.0, 0.13, 0.0));
            }
         } else {
            Vec2 var2 = var1.player.input.getMoveVector();
            if (var2.lengthSquared() == 0.0F) {
               var1.player.setDeltaMovement(0.0, var1.player.getDeltaMovement().y, 0.0);
            } else {
               double var3 = this.speed.get() * (var1.player.hasEffect(MobEffects.DOLPHINS_GRACE) ? 1.15 : 1.0);
               double var5 = Math.toRadians(var1.player.getYRot());
               double var7 = (-Math.sin(var5) * var2.y + Math.cos(var5) * var2.x) * var3;
               double var9 = (Math.cos(var5) * var2.y + Math.sin(var5) * var2.x) * var3;
               var1.player.setDeltaMovement(new Vec3(var7, var1.options.keyJump.isDown() ? 0.1 : 0.02, var9));
            }
         }
      }
   }

   private JesusModule() {
      super("Jesus", "Allows movement across water", Category.MOVEMENT);
      this.speed.visibleWhen(() -> this.mode.is("Custom"));
   }
}
