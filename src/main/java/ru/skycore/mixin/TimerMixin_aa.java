package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.DeltaTracker.Timer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.module.movement.GrimGlideModule;
import ru.skycore.recovered.RecoveredWpClass;

@Mixin(Timer.class)
public abstract class TimerMixin_aa {
   @Shadow
   private float deltaTicks;
   @Shadow
   @Final
   private float msPerTick;

   public TimerMixin_aa() {
   }

   @Inject(method = "advanceGameTime", at = @At("HEAD"), cancellable = true)
   private void skycore$grimGlideDisabler(long var1, CallbackInfoReturnable<Integer> var3) {
      if (!GrimGlideModule.INSTANCE.allowGameTick(System.nanoTime())) {
         var3.setReturnValue(0);
      }
   }

   @ModifyExpressionValue(method = "advanceGameTime", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/floats/FloatUnaryOperator;apply(F)F"))
   private float skycore$criticalTickDuration(float var1) {
      float var2 = CriticalsModule.INSTANCE.timerSpeedOverride();
      return Float.isFinite(var2) ? this.msPerTick / var2 : var1;
   }

   @Inject(
      method = "advanceGameTime",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/DeltaTracker$Timer;lastMs:J", opcode = 181, shift = Shift.AFTER)
   )
   private void skycore$scaleDeltaTicks(long var1, CallbackInfoReturnable<Integer> var3) {
      float var4 = RecoveredWpClass.getSpeed();
      float var5 = CriticalsModule.INSTANCE.timerSpeedOverride();
      if (Float.isFinite(var5)) {
         var4 = 1.0F;
      }

      if (Math.abs(var4 - 1.0F) >= 0.001F) {
         this.deltaTicks *= var4;
      }
   }
}
