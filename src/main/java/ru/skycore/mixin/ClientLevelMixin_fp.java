package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin_fp {
   public ClientLevelMixin_fp() {
   }

   @Inject(
      method = "playSeededSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void skycore$removeSeededEntitySound(
      Entity var1, Entity var2, Holder<SoundEvent> var3, SoundSource var4, float var5, float var6, long var7, CallbackInfo var9
   ) {
      if (NoRenderModule_jv.shouldRemoveSound((SoundEvent)var3.value())) {
         var9.cancel();
      }
   }

   @Inject(
      method = "playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void skycore$removeSeededPositionedSound(
      Entity var1, double var2, double var4, double var6, Holder<SoundEvent> var8, SoundSource var9, float var10, float var11, long var12, CallbackInfo var14
   ) {
      if (NoRenderModule_jv.shouldRemoveSound((SoundEvent)var8.value())) {
         var14.cancel();
      }
   }

   @Inject(
      method = "playLocalSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void skycore$removeLocalEntitySound(Entity var1, SoundEvent var2, SoundSource var3, float var4, float var5, CallbackInfo var6) {
      if (NoRenderModule_jv.shouldRemoveSound(var2)) {
         var6.cancel();
      }
   }

   @Inject(method = "playPlayerSound", at = @At("HEAD"), cancellable = true)
   private void skycore$removePlayerSound(SoundEvent var1, SoundSource var2, float var3, float var4, CallbackInfo var5) {
      if (NoRenderModule_jv.shouldRemoveSound(var1)) {
         var5.cancel();
      }
   }

   @Inject(method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V", at = @At("HEAD"), cancellable = true)
   private void skycore$removeLocalPositionedSound(
      double var1, double var3, double var5, SoundEvent var7, SoundSource var8, float var9, float var10, boolean var11, CallbackInfo var12
   ) {
      if (NoRenderModule_jv.shouldRemoveSound(var7)) {
         var12.cancel();
      }
   }
}
