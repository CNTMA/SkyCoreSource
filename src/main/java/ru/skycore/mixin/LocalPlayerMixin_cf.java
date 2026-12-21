package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.movement.NoSlowModule;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin_cf {
   public LocalPlayerMixin_cf() {
   }

   @Inject(method = "itemUseSpeedMultiplier()F", at = @At("HEAD"), cancellable = true)
   private void skycore$noSlowMultiplier(CallbackInfoReturnable<Float> var1) {
      LocalPlayer var2 = (LocalPlayer)(Object)this;
      if (NoSlowModule.INSTANCE.shouldRemoveSlowdown(var2)) {
         var1.setReturnValue(1.0F);
      }
   }
}
