package ru.skycore.mixin;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.FullBrightModule;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin_cw {
   public LightmapRenderStateExtractorMixin_cw() {
   }

   @Inject(method = "extract", at = @At("TAIL"))
   private void skycore$fullBrightBrightness(LightmapRenderState var1, float var2, CallbackInfo var3) {
      if (FullBrightModule.enabled() != null) {
         var1.brightness = FullBrightModule.getBrightnessForRendering(var1.brightness);
      }
   }
}
