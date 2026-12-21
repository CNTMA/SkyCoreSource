package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_aw {
   public MultiPlayerGameModeMixin_aw() {
   }

   @Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void skycore$guardStartDestroy(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (skycore$shouldBlockBreak(var1)) {
         var3.setReturnValue(false);
      }
   }

   @Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
   private void skycore$guardContinueDestroy(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      if (skycore$shouldBlockBreak(var1)) {
         var3.setReturnValue(false);
      }
   }

   private static boolean skycore$shouldBlockBreak(BlockPos var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null) {
         return true;
      }

      BlockState var2 = var1.level.getBlockState(var0);
      if (var2.isAir()) {
         return true;
      }

      FluidState var3 = var2.getFluidState();
      return !var3.isEmpty() && var2.getCollisionShape(var1.level, var0).isEmpty();
   }
}
