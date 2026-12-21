package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.TeleportAnimationModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_bb {
   @Unique
   private ItemStack skycore$teleportItem = ItemStack.EMPTY;

   public MultiPlayerGameModeMixin_bb() {
   }

   @Inject(method = "useItem", at = @At("HEAD"))
   private void skycore$rememberTeleportItem(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      this.skycore$teleportItem = var1.getItemInHand(var2).copy();
   }

   @Inject(method = "useItem", at = @At("RETURN"))
   private void skycore$confirmTeleportItem(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      ItemStack var4 = this.skycore$teleportItem;
      this.skycore$teleportItem = ItemStack.EMPTY;
      InteractionResult var5 = (InteractionResult)var3.getReturnValue();
      if (var5 != null && var5.consumesAction()) {
         TeleportAnimationModule.INSTANCE.onItemUse(var1, var4);
      }
   }
}
