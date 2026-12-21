package ru.skycore.mixin;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.HandsModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin_cz {
   public GameRendererMixin_cz() {
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V",
         shift = Shift.BEFORE
      )
   )
   private void skycore$handsBeforeRender(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      HandsModule.INSTANCE.renderer().beforeHands();
   }

   @Inject(
      method = "renderItemInHand",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V",
         shift = Shift.AFTER
      )
   )
   private void skycore$handsAfterRender(CameraRenderState var1, float var2, Matrix4fc var3, CallbackInfo var4) {
      HandsModule.INSTANCE.renderer().afterHands();
   }
}
