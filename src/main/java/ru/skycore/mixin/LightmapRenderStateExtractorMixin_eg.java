package ru.skycore.mixin;

import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.WorldTweaksModule;
import ru.skycore.recovered.RecoveredPmClass;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin_eg {
   public LightmapRenderStateExtractorMixin_eg() {
   }

   @Inject(method = "extract", at = @At("TAIL"))
   private void skycore$worldLightTint(LightmapRenderState var1, float var2, CallbackInfo var3) {
      WorldTweaksModule var4 = WorldTweaksModule.enabled();
      if (var4 != null && var4.usesWorldColor()) {
         int var5 = var4.resolvedWorldColor();
         Vector3f var6 = new Vector3f(RecoveredPmClass.red(var5) / 255.0F, RecoveredPmClass.green(var5) / 255.0F, RecoveredPmClass.blue(var5) / 255.0F);
         var1.blockLightTint = new Vector3f(var1.blockLightTint).mul(var6);
         var1.skyLightColor = new Vector3f(var1.skyLightColor).mul(var6);
         var1.ambientColor = new Vector3f(var1.ambientColor).mul(var6);
      }
   }
}
