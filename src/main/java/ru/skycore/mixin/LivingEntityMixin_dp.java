package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_dp {
   public LivingEntityMixin_dp() {
   }

   @Inject(method = "getEffectBlendFactor", at = @At("HEAD"), cancellable = true)
   private void skycore$removeBadEffectBlend(Holder<MobEffect> var1, float var2, CallbackInfoReturnable<Float> var3) {
      if ((Object)this == Minecraft.getInstance().player && NoRenderModule_jv.shouldRemoveBadEffectsVisuals()) {
         var3.setReturnValue(0.0F);
      }
   }
}
