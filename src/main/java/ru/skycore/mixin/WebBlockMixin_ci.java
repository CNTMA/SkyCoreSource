package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoWebModule;

@Mixin(WebBlock.class)
public abstract class WebBlockMixin_ci {
   public WebBlockMixin_ci() {
   }

   @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
   private void skycore$webTouch(BlockState var1, Level var2, BlockPos var3, Entity var4, InsideBlockEffectApplier var5, boolean var6, CallbackInfo var7) {
      if (var4 == Minecraft.getInstance().player && NoWebModule.onCobwebCollision(var3)) {
         var7.cancel();
      }
   }
}
