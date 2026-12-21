package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.combat.AntiTotemModule;
import ru.skycore.module.combat.BlockerModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEeClass;
import ru.skycore.recovered.RecoveredEgClass;
import ru.skycore.recovered.RecoveredEkClass;
import ru.skycore.recovered.RecoveredXrClass;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_aj {
   public MultiPlayerGameModeMixin_aj() {
   }

   @Inject(method = "ensureHasSentCarriedItem", at = @At("HEAD"), cancellable = true)
   private void skycore$deferConflictingSlotSync(CallbackInfo var1) {
      if (RecoveredEaClass.shouldDeferSelectedSlot()) {
         var1.cancel();
      }
   }

   @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
   private void skycore$deferConflictingPlacement(LocalPlayer var1, InteractionHand var2, BlockHitResult var3, CallbackInfoReturnable<InteractionResult> var4) {
      if (var3 == null
         || var1 == null
         || var1.level() == null
         || var1.level().getBlockState(var3.getBlockPos()).getMenuProvider(var1.level(), var3.getBlockPos()) == null) {
         if (RecoveredEaClass.guardsCombatInteractions()) {
            RecoveredXrClass.beginSuppressViaPosRot();
         }

         if (RecoveredEaClass.shouldDeferSelectedSlot() || RecoveredEaClass.guardsCombatInteractions() && !RecoveredEaClass.canInteract()) {
            RecoveredXrClass.endSuppressViaPosRot();
            var4.setReturnValue(InteractionResult.PASS);
         }
      }
   }

   @Inject(method = "useItemOn", at = @At("RETURN"))
   private void skycore$finishPlacementMoveSync(LocalPlayer var1, InteractionHand var2, BlockHitResult var3, CallbackInfoReturnable<InteractionResult> var4) {
      RecoveredXrClass.endSuppressViaPosRot();
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   private void skycore$deferConflictingAttack(Player var1, Entity var2, CallbackInfo var3) {
      if (RecoveredEaClass.guardsCombatInteractions()) {
         RecoveredXrClass.beginSuppressViaPosRot();
      }

      if (RecoveredEaClass.shouldDeferSelectedSlot() || RecoveredEaClass.guardsCombatInteractions() && !RecoveredEaClass.canInteract()) {
         RecoveredXrClass.endSuppressViaPosRot();
         var3.cancel();
      }
   }

   @Inject(method = "attack", at = @At("RETURN"))
   private void skycore$finishAttackMoveSync(Player var1, Entity var2, CallbackInfo var3) {
      RecoveredXrClass.endSuppressViaPosRot();
      SkycoreClient.modules().get(AntiTotemModule.class).ifPresent(var1x -> var1x.onAttack(var2));
   }

   @Inject(method = "startDestroyBlock", at = @At("HEAD"))
   private void skycore$sourceTool(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (!NoWebModule.isMiningAction() && CrystalAuraModule.INSTANCE.isReallyWorldModeActive() && !RecoveredEeClass.INSTANCE.method9()) {
         RecoveredEgClass.INSTANCE.beforeStart(var1);
      }
   }

   @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
   private void skycore$sourceToolContinue(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (!NoWebModule.isMiningAction() && CrystalAuraModule.INSTANCE.isReallyWorldModeActive() && !RecoveredEeClass.INSTANCE.method9()) {
         RecoveredEgClass.INSTANCE.beforeStart(var1);
      }
   }

   @Inject(method = "destroyBlock", at = @At("RETURN"))
   private void skycore$showDestroyedBlockGhost(BlockPos var1, CallbackInfoReturnable<Boolean> var2) {
      if (var2.getReturnValueZ() && var1.equals(RecoveredEeClass.INSTANCE.method10())) {
         CrystalAuraModule.INSTANCE.onBlockDestroyed(var1);
      }
   }

   @Inject(method = "stopDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void skycore$keepCrystalDig(CallbackInfo var1) {
      if (CrystalAuraModule.INSTANCE.isReallyWorldModeActive() && RecoveredEeClass.INSTANCE.shouldKeepDestroy() || BlockerModule.INSTANCE.shouldKeepDestroy()) {
         var1.cancel();
      }
   }

   @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
   private void skycore$sourceEntityGuard(Player var1, Entity var2, EntityHitResult var3, InteractionHand var4, CallbackInfoReturnable<InteractionResult> var5) {
      if (RecoveredEaClass.guardsCombatInteractions()) {
         RecoveredXrClass.beginSuppressViaPosRot();
      }

      if (RecoveredEkClass.active() || RecoveredEaClass.guardsCombatInteractions() && !RecoveredEaClass.canInteract()) {
         RecoveredXrClass.endSuppressViaPosRot();
         var5.setReturnValue(InteractionResult.PASS);
      }
   }

   @Inject(method = "interact", at = @At("RETURN"))
   private void skycore$finishEntityMoveSync(
      Player var1, Entity var2, EntityHitResult var3, InteractionHand var4, CallbackInfoReturnable<InteractionResult> var5
   ) {
      RecoveredXrClass.endSuppressViaPosRot();
   }
}
