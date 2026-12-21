package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoPushModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin_cd {
   public LocalPlayerMixin_cd() {
   }

   @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
   private void skycore$noBlockPush(double var1, double var3, CallbackInfo var5) {
      if (NoPushModule.blocksPush()) {
         var5.cancel();
      }
   }
}
