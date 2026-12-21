package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.BlockEvent;
import ru.skycore.module.player.NoInteractModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_ay {
   @Unique
   private BlockPos skycore$clickedPos;
   @Unique
   private BlockState skycore$clickedState;
   @Unique
   private Direction skycore$clickedSide;

   public MultiPlayerGameModeMixin_ay() {
   }

   @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
   private void skycore$captureClick(LocalPlayer var1, InteractionHand var2, BlockHitResult var3, CallbackInfoReturnable<InteractionResult> var4) {
      if (NoInteractModule.INSTANCE.shouldCancel(var1, var2, var3)) {
         this.skycore$clickedState = null;
         var4.setReturnValue(InteractionResult.PASS);
      } else {
         Minecraft var5 = Minecraft.getInstance();
         if (var5.level != null && var3 != null) {
            this.skycore$clickedPos = var3.getBlockPos();
            this.skycore$clickedState = var5.level.getBlockState(this.skycore$clickedPos);
            this.skycore$clickedSide = var3.getDirection();
         } else {
            this.skycore$clickedState = null;
         }
      }
   }

   @Inject(method = "useItemOn", at = @At("RETURN"))
   private void skycore$notifyPlace(LocalPlayer var1, InteractionHand var2, BlockHitResult var3, CallbackInfoReturnable<InteractionResult> var4) {
      InteractionResult var5 = (InteractionResult)var4.getReturnValue();
      if (var5 != null && var5.consumesAction()) {
         Minecraft var6 = Minecraft.getInstance();
         if (var6.level != null && var1 != null && this.skycore$clickedState != null && this.skycore$clickedPos != null) {
            BlockPos var7 = this.skycore$clickedState.canBeReplaced() ? this.skycore$clickedPos : this.skycore$clickedPos.relative(this.skycore$clickedSide);
            BlockState var8 = var6.level.getBlockState(var7);
            if (!var8.isAir()) {
               SkycoreClient.events().post(new BlockEvent(var8.getBlock(), var7));
            } else {
               ItemStack var9 = var1.getItemInHand(var2);
               if (var9.getItem() instanceof BlockItem var10) {
                  Block var12 = var10.getBlock();
                  SkycoreClient.events().post(new BlockEvent(var12, var7));
               }
            }
         }
      }
   }
}
