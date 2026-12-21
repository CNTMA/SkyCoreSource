package ru.skycore.mixin;

import net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(MobEffectFogEnvironment.class)
public abstract class MobEffectFogEnvironmentMixin_dq {
   public MobEffectFogEnvironmentMixin_dq() {
   }

   @Shadow
   public abstract Holder<MobEffect> getMobEffect();

   @Inject(method = "isApplicable", at = @At("HEAD"), cancellable = true)
   private void skycore$removeBadEffectFog(FogType var1, Entity var2, CallbackInfoReturnable<Boolean> var3) {
      Holder var4 = this.getMobEffect();
      if (NoRenderModule_jv.shouldRemoveBadEffectsVisuals() && (var4 == MobEffects.DARKNESS || var4 == MobEffects.BLINDNESS)) {
         var3.setReturnValue(false);
      }
   }
}
