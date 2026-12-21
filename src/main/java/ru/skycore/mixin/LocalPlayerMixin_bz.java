package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.GuiMoveModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin_bz {
   public LocalPlayerMixin_bz() {
   }

   @Inject(method = "closeContainer", at = @At("HEAD"), cancellable = true)
   private void skycore$queueInventoryClose(CallbackInfo var1) {
      if (GuiMoveModule.INSTANCE.interceptInventoryClose()) {
         var1.cancel();
      }
   }
}
