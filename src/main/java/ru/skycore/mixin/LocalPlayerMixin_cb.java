package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.movement.SpeedHVHModule;
import ru.skycore.recovered.RecoveredUfClass;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin_cb {
   public LocalPlayerMixin_cb() {
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Vec3 skycore$elytraMotion(Vec3 var1) {
      if (!RecoveredUfClass.isActive()) {
         return var1;
      }

      Vec3 var2 = var1;
      if (ElytraMotionModule.INSTANCE.isEnabled()) {
         var2 = ElytraMotionModule.INSTANCE.onMove(var2);
      }

      var2 = SpeedHVHModule.INSTANCE.onMove(var2);
      if (ElytraMotionModule.INSTANCE.isEnabled() && ElytraMotionModule.INSTANCE.isBypassFrozen()) {
         var2 = Vec3.ZERO;
      }

      NoWebModule.beforeMove((LocalPlayer)(Object)this, var2);
      return var2;
   }
}
