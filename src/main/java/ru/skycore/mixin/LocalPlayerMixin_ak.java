package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.combat.AutoWebTrapModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEbClass;
import ru.skycore.recovered.RecoveredElClass;

@Mixin(value = LocalPlayer.class, priority = 1200)
public abstract class LocalPlayerMixin_ak {
   public LocalPlayerMixin_ak() {
   }

   @Inject(method = "tick", at = @At("HEAD"), order = 0)
   private void skycore$crystalInventoryTick(CallbackInfo var1) {
      RecoveredEaClass.beforeTick();
      AutoWebTrapModule.INSTANCE.beforeCombatTick();
      CrystalAuraModule.INSTANCE.beforeCombatTick();
      RecoveredElClass.tick();
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;tick()V"))
   private void skycore$crystalPre(CallbackInfo var1) {
      RecoveredEbClass.onClientTick();
      AutoWebTrapModule.INSTANCE.runCombatTick();
      CrystalAuraModule.INSTANCE.onSourcePreTick();
      CrystalAuraModule.INSTANCE.onSourcePostTick();
   }

   @Inject(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z", shift = Shift.AFTER))
   private void skycore$crystalPacketRotation(CallbackInfo var1) {
      RecoveredElClass.beforePacket();
      RecoveredEbClass.beforeMovementPacket();
   }

   @Inject(method = "sendPosition", at = @At("TAIL"))
   private void skycore$crystalRotationSent(CallbackInfo var1) {
      RecoveredEbClass.captureRotation();
   }
}
