package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.CancellableEvent;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.AutoExplosionModule;
import ru.skycore.module.combat.TriggerBotModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.player.FastBreakModule;
import ru.skycore.module.player.NoDelayModule;
import ru.skycore.module.render.FreeLookModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredMpClass;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin_ai {
   @Unique
   private long skycore$lastGameUpdate = System.nanoTime();

   public MinecraftMixin_ai() {
   }

   @Inject(method = "handleKeybinds", at = @At("HEAD"))
   private void skycore$heldBlockPlacementNoDelay(CallbackInfo var1) {
      Minecraft var2 = (Minecraft)(Object)this;
      if (RecoveredMpClass.active()) {
         while (var2.options.keyInventory.consumeClick()) {
         }

         while (var2.options.keyTogglePerspective.consumeClick()) {
         }
      }

      NoDelayModule.INSTANCE.prepareHeldUse(var2);
   }

   @Shadow
   private boolean startAttack() {
      throw new AssertionError("Mixin shadow: Minecraft.startAttack");
   }

   @Inject(method = "handleKeybinds", at = @At("TAIL"))
   private void skycore$triggerBotVanillaInput(CallbackInfo var1) {
      Minecraft var2 = (Minecraft)(Object)this;
      SkycoreClient.modules().get(TriggerBotModule.class).ifPresent(var2xx -> var2xx.onVanillaKeybinds(var2, () -> this.startAttack()));
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void skycore$aimbotTick(CallbackInfo var1) {
      AimbotModule.INSTANCE.onClientTickStart();
   }

   @Inject(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V",
         shift = Shift.AFTER
      )
   )
   private void skycore$aimbotMovementTickSent(CallbackInfo var1) {
      AimbotModule.INSTANCE.afterMovementTick();
   }

   @Inject(method = "renderFrame", at = @At("HEAD"))
   private void skycore$gameUpdate(boolean var1, CallbackInfo var2) {
      FreeLookModule.INSTANCE.update((Minecraft)(Object)this);
      boolean var3 = SkycoreClient.modules().get(AttackAuraModule.class).map(Module::isEnabled).orElse(false);
      if (var3) {
         long var4 = System.nanoTime();
         long var6 = Math.max(0L, (var4 - this.skycore$lastGameUpdate) / 4166666L);
         this.skycore$lastGameUpdate += var6 * 4166666L;

         for (long var8 = 0L; var8 < Math.min(var6, 65L); var8++) {
            if (var3) {
               SkycoreClient.modules().get(AttackAuraModule.class).ifPresent(AttackAuraModule::onGameUpdate);
            }
         }
      }
   }

   @Inject(method = "setLevel", at = @At("HEAD"))
   private void skycore$worldChange(ClientLevel var1, CallbackInfo var2) {
      FreeLookModule.INSTANCE.release((Minecraft)(Object)this);
      SkycoreClient.events().post(new RecoveredBmClass());
   }

   @WrapOperation(
      method = "startAttack",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"
      )
   )
   private boolean skycore$fastBreakClick(MultiPlayerGameMode var1, BlockPos var2, Direction var3, Operation<Boolean> var4) {
      boolean var5 = (Boolean)var4.call(new Object[]{var1, var2, var3});
      if (var5) {
         FastBreakModule.INSTANCE.finishClick(var1, var2, var3);
      }

      return var5;
   }

   @WrapOperation(method = "continueAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;stopDestroyBlock()V"))
   private void skycore$keepWebMining(MultiPlayerGameMode var1, Operation<Void> var2) {
      if (!NoWebModule.INSTANCE.isMiningWeb(var1)) {
         var2.call(new Object[]{var1});
      }
   }

   @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
   private void skycore$startUseItem(CallbackInfo var1) {
      if (SkycoreClient.modules().get(AttackAuraModule.class).map(AttackAuraModule::deferShieldUseUntilAttack).orElse(false)) {
         var1.cancel();
      } else if (AutoExplosionModule.INSTANCE.isEnabled()) {
         CancellableEvent var2 = new CancellableEvent();
         SkycoreClient.events().post(var2);
         if (var2.isCancelled()) {
            var1.cancel();
         }
      }
   }
}
