package ru.skycore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.AtmosphereModule;
import ru.skycore.module.render.FogModule;
import ru.skycore.module.render.WorldTweaksModule;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin_ee {
   @Shadow
   private static boolean fogEnabled;

   public FogRendererMixin_ee() {
   }

   @Redirect(method = "getBuffer", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/fog/FogRenderer;fogEnabled:Z"))
   private boolean skycore$forceFogBufferWhenEnabled() {
      return FogModule.enabled() != null || fogEnabled;
   }

   @Inject(method = "updateBuffer", at = @At("HEAD"))
   private void skycore$applyFogToGpuBuffer(FogData var1, CallbackInfo var2) {
      FogModule var3 = FogModule.enabled();
      if (var3 != null) {
         var3.applyFog(var1);
      }
   }

   @Inject(method = "setupFog", at = @At("RETURN"))
   private void skycore$applyWorldTweaksFog(Camera var1, int var2, DeltaTracker var3, float var4, ClientLevel var5, CallbackInfoReturnable<FogData> var6) {
      if (var1.getFluidInCamera() == FogType.NONE) {
         FogModule var7 = FogModule.enabled();
         if (var7 != null && var6.getReturnValue() != null) {
            var7.applyFog((FogData)var6.getReturnValue());
         } else {
            AtmosphereModule var8 = AtmosphereModule.enabled();
            if (var8 == null || !var8.ownsFog()) {
               WorldTweaksModule var9 = WorldTweaksModule.enabled();
               if (var9 != null && var9.modifiesVanillaFog()) {
                  FogData var10 = (FogData)var6.getReturnValue();
                  if (var10 != null) {
                     var9.applyVanillaFog(var10, var2 * 16.0F);
                  }
               }
            }
         }
      }
   }
}
