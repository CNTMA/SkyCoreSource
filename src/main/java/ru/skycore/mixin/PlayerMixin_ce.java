package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.movement.NoPushModule;

@Mixin(Player.class)
public abstract class PlayerMixin_ce {
   public PlayerMixin_ce() {
   }

   @Inject(method = "isPushedByFluid", at = @At("RETURN"), cancellable = true)
   private void skycore$noWaterPush(CallbackInfoReturnable<Boolean> var1) {
      if ((Object)this == Minecraft.getInstance().player && NoPushModule.waterPush()) {
         var1.setReturnValue(false);
      }
   }
}
