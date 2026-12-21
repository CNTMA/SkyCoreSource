package ru.skycore.mixin;

import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.DynamicSurroundingsModule;
import ru.skycore.recovered.RecoveredMpClass;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin_ct {
   @Shadow
   @Final
   private Map<SoundInstance, ChannelHandle> instanceToChannel;
   @Shadow
   @Final
   private ChannelAccess channelAccess;

   public SoundEngineMixin_ct() {
   }

   @Inject(method = "tickInGameSound", at = @At("RETURN"))
   private void skycore$dynamicSoundTick(CallbackInfo var1) {
      DynamicSurroundingsModule.INSTANCE.onSoundTick(this.instanceToChannel, this.channelAccess);
   }

   @Inject(method = "play", at = @At("HEAD"), cancellable = true)
   private void skycore$muteAutoBagFlight(SoundInstance var1, CallbackInfoReturnable<PlayResult> var2) {
      if (RecoveredMpClass.active()) {
         Identifier var3 = var1.getIdentifier();
         if (var3.equals(SoundEvents.ELYTRA_FLYING.location())
            || var3.equals(((SoundEvent)SoundEvents.ARMOR_EQUIP_ELYTRA.value()).location())
            || var3.equals(SoundEvents.FIREWORK_ROCKET_LAUNCH.location())
            || var3.equals(SoundEvents.FIREWORK_ROCKET_SHOOT.location())) {
            var2.setReturnValue(PlayResult.NOT_STARTED);
         }
      }
   }

   @Inject(method = "play", at = @At("RETURN"))
   private void skycore$dynamicSoundPlay(SoundInstance var1, CallbackInfoReturnable<PlayResult> var2) {
      DynamicSurroundingsModule.INSTANCE.onSoundStarted(var1, this.instanceToChannel.get(var1));
   }
}
