package ru.skycore.mixin;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin_dr {
   public ModelBlockRendererMixin_dr() {
   }

   @Inject(
      method = "tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void skycore$hideGrass(
      BlockQuadOutput var1,
      float var2,
      float var3,
      float var4,
      BlockAndTintGetter var5,
      BlockPos var6,
      BlockState var7,
      BlockStateModel var8,
      long var9,
      CallbackInfo var11
   ) {
      if (NoRenderModule_jv.shouldHideGrass(var7)) {
         var11.cancel();
      }
   }
}
