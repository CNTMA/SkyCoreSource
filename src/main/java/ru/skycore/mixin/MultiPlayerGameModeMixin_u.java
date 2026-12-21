package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MultiPlayerGameMode.class)
public interface MultiPlayerGameModeMixin_u {
   @Invoker("ensureHasSentCarriedItem")
   void skycore$ensureHasSentCarriedItem();

   @Invoker("sameDestroyTarget")
   boolean skycore$sameDestroyTarget(BlockPos var1);

   @Invoker("startPrediction")
   void skycore$startPrediction(ClientLevel var1, PredictiveAction var2);

   @Invoker("performUseItemOn")
   InteractionResult skycore$performUseItemOn(LocalPlayer var1, InteractionHand var2, BlockHitResult var3);

   @Accessor("destroyProgress")
   float skycore$getDestroyProgress();

   @Accessor("destroyProgress")
   void skycore$setDestroyProgress(float var1);

   @Accessor("destroyDelay")
   int skycore$getDestroyDelay();

   @Accessor("destroyDelay")
   void skycore$setDestroyDelay(int var1);

   @Accessor("destroyBlockPos")
   BlockPos skycore$getDestroyBlockPos();

   @Accessor("isDestroying")
   boolean skycore$isDestroying();

   @Accessor("destroyingItem")
   void skycore$setDestroyingItem(ItemStack var1);
}
