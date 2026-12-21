package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.movement.NoWebModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_ch {
   public MultiPlayerGameModeMixin_ch() {
   }

   @Inject(method = "continueDestroyBlock", at = @At("HEAD"))
   private void skycore$normalFastBreak(BlockPos var1, Direction var2, CallbackInfoReturnable<Boolean> var3) {
      NoWebModule.accelerateNormalBreaking();
   }
}
