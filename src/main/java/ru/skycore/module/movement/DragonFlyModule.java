package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class DragonFlyModule extends Module {
   public static final DragonFlyModule INSTANCE = new DragonFlyModule();
   private float savedSpeed = 0.05F;

   @Override
   public void onEnable() {
      if (Minecraft.getInstance().player != null) {
         this.savedSpeed = Minecraft.getInstance().player.getAbilities().getFlyingSpeed();
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         if (!var1.player.getAbilities().flying) {
            var1.player.getAbilities().setFlyingSpeed(this.savedSpeed);
         } else {
            var1.player.getAbilities().setFlyingSpeed(0.15F);
            Vec2 var2 = var1.player.input.getMoveVector();
            int var3 = !var1.options.keyJump.isDown() && !var1.options.keyShift.isDown() ? 0 : 1;
            double var4 = var3 != 0 ? 0.7 : 1.09;
            double var6 = Math.toRadians(var1.player.getYRot());
            double var8 = (-Math.sin(var6) * var2.y + Math.cos(var6) * var2.x) * var4;
            double var10 = (Math.cos(var6) * var2.y + Math.sin(var6) * var2.x) * var4;
            double var12 = var1.options.keyShift.isDown() ? -0.74 : (var1.options.keyJump.isDown() ? 0.74 : 0.0);
            var1.player.setDeltaMovement(new Vec3(var8, var12, var10));
         }
      }
   }

   private DragonFlyModule() {
      super("Dragon Fly", "Faster flight with DRAGON (/fly)", Category.MOVEMENT);
   }

   @Override
   public void onDisable() {
      if (Minecraft.getInstance().player != null) {
         Minecraft.getInstance().player.getAbilities().setFlyingSpeed(this.savedSpeed);
      }
   }
}
