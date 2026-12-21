package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.CancellablePlayerEvent;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.recovered.RecoveredQtClass;
import ru.skycore.recovered.RecoveredXrClass;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_az {
   public MultiPlayerGameModeMixin_az() {
   }

   @Inject(method = "releaseUsingItem", at = @At("HEAD"), cancellable = true)
   private void skycore$releaseUsingItem(Player var1, CallbackInfo var2) {
      CancellablePlayerEvent var3 = new CancellablePlayerEvent(var1);
      SkycoreClient.events().post(var3);
      if (var3.isCancelled()) {
         var2.cancel();
      }
   }

   @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
   private void skycore$viaDropPosRotBegin(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      if (var1 instanceof LocalPlayer var4) {
         if (AimbotModule.INSTANCE.deferWeaponUse(var4, var2)) {
            var3.setReturnValue(InteractionResult.CONSUME);
            return;
         }

         if (RecoveredQtClass.defer(var4, var2)) {
            var3.setReturnValue(InteractionResult.SUCCESS);
            return;
         }
      }

      RecoveredXrClass.beginSuppressViaPosRot();
   }

   @Inject(method = "useItem", at = @At("RETURN"))
   private void skycore$viaDropPosRotEnd(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      RecoveredXrClass.endSuppressViaPosRot();
   }
}
