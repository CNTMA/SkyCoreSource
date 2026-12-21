package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin_do {
   public GameRendererMixin_do() {
   }

   @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
   private void skycore$removeHurtShaking(CameraRenderState var1, PoseStack var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveShaking()) {
         var3.cancel();
      }
   }
}
