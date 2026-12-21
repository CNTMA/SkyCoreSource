package ru.skycore.mixin;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.movement.NoPushModule;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin_di {
   public ScreenEffectRendererMixin_di() {
   }

   @Inject(method = "getViewBlockingState", at = @At("RETURN"), cancellable = true)
   private static void skycore$visibleInBlocks(Player var0, CallbackInfoReturnable<@Nullable BlockState> var1) {
      if (NoPushModule.allowsBlockVisibility() && var1.getReturnValue() != null) {
         var1.setReturnValue(null);
      }
   }
}
