package ru.skycore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(Camera.class)
public abstract class CameraMixin_dm {
   public CameraMixin_dm() {
   }

   @Inject(method = "extractRenderState", at = @At("TAIL"))
   private void skycore$removeBadEffectSkyBlock(CameraRenderState var1, float var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveBadEffectsVisuals()) {
         var1.entityRenderState.doesMobEffectBlockSky = false;
      }
   }
}
