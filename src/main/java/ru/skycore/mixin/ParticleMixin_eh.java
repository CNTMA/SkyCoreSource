package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Particle.class)
public abstract class ParticleMixin_eh {
   @Shadow
   public ClientLevel level;
   @Unique
   private long skycore$lightTick = Long.MIN_VALUE;
   @Unique
   private int skycore$packedLight;

   public ParticleMixin_eh() {
   }

   @Inject(method = "getLightCoords", at = @At("HEAD"), cancellable = true)
   private void skycore$reuseLight(float var1, CallbackInfoReturnable<Integer> var2) {
      if (this.level != null && this.skycore$lightTick == this.level.getGameTime()) {
         var2.setReturnValue(this.skycore$packedLight);
      }
   }

   @Inject(method = "getLightCoords", at = @At("RETURN"))
   private void skycore$storeLight(float var1, CallbackInfoReturnable<Integer> var2) {
      if (this.level != null) {
         this.skycore$packedLight = (Integer)var2.getReturnValue();
         this.skycore$lightTick = this.level.getGameTime();
      }
   }
}
