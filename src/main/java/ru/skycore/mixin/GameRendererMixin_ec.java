package ru.skycore.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredMpClass;
import ru.skycore.recovered.RecoveredQnClass;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin_ec {
   public GameRendererMixin_ec() {
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V", shift = Shift.AFTER))
   private void skycore$autoBagFrame(DeltaTracker var1, boolean var2, CallbackInfo var3) {
      RecoveredMpClass.render(((GameRenderer)(Object)this).mainRenderTarget());
   }

   @ModifyArg(
      method = "renderLevel",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ProjectionMatrixBuffer;getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
      )
   )
   private Matrix4f skycore$captureLevelProjection(Matrix4f var1) {
      RecoveredQnClass.captureLevelProjection(var1);
      return var1;
   }
}
