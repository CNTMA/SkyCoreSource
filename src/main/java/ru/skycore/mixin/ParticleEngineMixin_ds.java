package ru.skycore.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin_ds {
   public ParticleEngineMixin_ds() {
   }

   @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
   private void skycore$removeParticle(
      ParticleOptions var1, double var2, double var4, double var6, double var8, double var10, double var12, CallbackInfoReturnable<Particle> var14
   ) {
      if (NoRenderModule_jv.shouldRemoveParticle(var1)) {
         var14.setReturnValue(null);
      }
   }
}
