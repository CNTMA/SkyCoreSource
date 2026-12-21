package ru.skycore.mixin;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.AtmosphereModule;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(Level.class)
public abstract class LevelMixin_fq {
   public LevelMixin_fq() {
   }

   @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
   private void skycore$removeRain(float var1, CallbackInfoReturnable<Float> var2) {
      if (NoRenderModule_jv.shouldRemoveWeather() || AtmosphereModule.INSTANCE.shouldHideVanillaWeather()) {
         var2.setReturnValue(0.0F);
      }
   }

   @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
   private void skycore$removeThunder(float var1, CallbackInfoReturnable<Float> var2) {
      if (NoRenderModule_jv.shouldRemoveWeather() || AtmosphereModule.INSTANCE.shouldHideVanillaWeather()) {
         var2.setReturnValue(0.0F);
      }
   }
}
