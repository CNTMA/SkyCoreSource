package ru.skycore.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(Camera.class)
public abstract class CameraMixin_dj {
   public CameraMixin_dj() {
   }

   @Inject(method = "getMaxZoom", at = @At("HEAD"), cancellable = true)
   private void skycore$disableThirdPersonClip(float var1, CallbackInfoReturnable<Float> var2) {
      if (NoRenderModule_jv.shouldDisableCameraClipping()) {
         var2.setReturnValue(var1);
      }
   }
}
