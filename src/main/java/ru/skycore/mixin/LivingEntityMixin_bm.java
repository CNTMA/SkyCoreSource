package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.VelocityModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_bm {
   public LivingEntityMixin_bm() {
   }

   @Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
   private void skycore$noLocalKnockback(double var1, double var3, double var5, DamageSource var7, float var8, boolean var9, CallbackInfo var10) {
      if ((Object)this == Minecraft.getInstance().player && VelocityModule.cancelsKnockback()) {
         var10.cancel();
      }
   }
}
