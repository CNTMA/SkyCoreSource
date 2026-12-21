package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBi;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.movement.GuiMoveModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.movement.SuperFireworkModule;
import ru.skycore.recovered.RecoveredQtClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredThClass;
import ru.skycore.recovered.RecoveredUfClass;
import ru.skycore.recovered.RecoveredWoClass;

@Mixin(value = LocalPlayer.class, priority = 1100)
public abstract class LocalPlayerMixin_cc {
   public LocalPlayerMixin_cc() {
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void skycore$preUpdate(CallbackInfo var1) {
      LocalPlayer var2 = (LocalPlayer)(Object)this;
      RecoveredSsClass.beginTick();
      RecoveredSsClass.syncEntityRenderRotations(var2);
      if (RecoveredUfClass.isActive()) {
         RecoveredTeClass.tickIdle();
         RecoveredThClass.tickIdle();
      }
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;tick()V"))
   private void skycore$playerPrePhysics(CallbackInfo var1) {
      if (RecoveredUfClass.isActive()) {
         CriticalsModule.INSTANCE.onPlayerPreTick();
         SkycoreClient.events().post(new PlayerEventBj((LocalPlayer)(Object)this));
         AimbotModule.INSTANCE.beforePlayerPhysics();
      }
   }

   @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
   private void skycore$airStuckPosition(CallbackInfo var1) {
      if (AirStuckModule.INSTANCE.shouldSuppressVanillaPosition() || ElytraMotionModule.INSTANCE.isBypassFrozen()) {
         var1.cancel();
      }
   }

   @Inject(method = "sendPosition", at = @At("TAIL"))
   private void skycore$fireworkMovementSynced(CallbackInfo var1) {
      SuperFireworkModule.INSTANCE.afterMovementSync((LocalPlayer)(Object)this);
   }

   @Inject(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z", shift = Shift.AFTER))
   private void skycore$experienceBeforeMovement(CallbackInfo var1) {
      RecoveredWoClass.beforeMovement();
      LocalPlayer var2 = (LocalPlayer)(Object)this;
      RecoveredQtClass.beforeMovement(var2);
      AimbotModule.INSTANCE.beforeMovement(var2);
   }

   @Inject(
      method = {"sendPosition", "tick"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;sendIsSprintingIfNeeded()V", shift = Shift.AFTER)
   )
   private void skycore$slowFallingSprintSynced(CallbackInfo var1) {
      SkycoreClient.modules().get(AttackAuraModule.class).ifPresent(AttackAuraModule::onSprintSynchronized);
   }

   @Inject(method = "canStartSprinting", at = @At("RETURN"), cancellable = true)
   private void skycore$slowFallingSprintReset(CallbackInfoReturnable<Boolean> var1) {
      if (NoWebModule.shouldResetSprint((LocalPlayer)(Object)this)
         || SkycoreClient.modules().get(AttackAuraModule.class).map(AttackAuraModule::suppressSlowFallingSprint).orElse(false)) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "closeContainer", at = @At("HEAD"), cancellable = true)
   private void skycore$closeContainer(CallbackInfo var1) {
      LocalPlayer var2 = (LocalPlayer)(Object)this;
      if (var2 == Minecraft.getInstance().player && GuiMoveModule.INSTANCE.interceptInventoryClose()) {
         var1.cancel();
      }
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void skycore$bobTowardFreeLook(CallbackInfo var1) {
      LocalPlayer var2 = (LocalPlayer)(Object)this;
      if (RecoveredUfClass.isActive()) {
         SkycoreClient.events().post(new PlayerEventBi(var2));
      }

      if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
         float var3 = RecoveredSsClass.getFreeYaw();
         float var4 = RecoveredSsClass.getFreePitch();
         var2.yBob = var2.yBobO + Mth.wrapDegrees(var3 - var2.yBobO) * 0.5F;
         var2.xBob = var2.xBobO + (var4 - var2.xBobO) * 0.5F;
      }
   }
}
