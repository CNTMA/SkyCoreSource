package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.DuplisheModule;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin_cs {
   public GameRendererMixin_cs() {
   }

   @Inject(method = "bobHurt", at = @At("TAIL"))
   private void skycore$duplisheHit(CameraRenderState var1, PoseStack var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.getCameraEntity() == var4.player) {
         SkycoreClient.modules().get(DuplisheModule.class).ifPresent(var1x -> var2.mulPose(Axis.ZP.rotationDegrees(var1x.peckAmount() * 5.0F)));
      }
   }
}
