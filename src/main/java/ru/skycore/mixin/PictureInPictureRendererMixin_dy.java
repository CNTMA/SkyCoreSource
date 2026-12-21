package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import ru.skycore.recovered.RecoveredWeClass;
import ru.skycore.ui.recovered.RecoveredVkClass;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin_dy {
   public PictureInPictureRendererMixin_dy() {
   }

   @ModifyArg(
      method = "blitTexture",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"
      ),
      index = 11
   )
   private int skycore$fadeTargetPreview(int var1, @Local(argsOnly = true) PictureInPictureRenderState var2) {
      if (var2 instanceof GuiEntityRenderState var3
         && Minecraft.getInstance().gui.screen() instanceof RecoveredVkClass var4
         && var4.catalogCosmetic(var3.renderState()) != null) {
         int var9 = Math.round(255.0F * var4.catalogPreviewOpacity(var3.renderState()));
         return var9 << 24 | var9 << 16 | var9 << 8 | var9;
      } else if (Minecraft.getInstance().gui.screen() instanceof RecoveredWeClass var6) {
         int var8 = Math.round(255.0F * var6.previewOpacity());
         return var8 << 24 | var8 << 16 | var8 << 8 | var8;
      } else {
         return var1;
      }
   }

   @WrapOperation(
      method = "prepare",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V"
      )
   )
   private void skycore$renderTargetPreview(
      FeatureRenderDispatcher var1,
      SubmitNodeStorage var2,
      Operation<Void> var3,
      @Local(argsOnly = true) PictureInPictureRenderState var4,
      @Local(argsOnly = true) int var5
   ) {
      var3.call(new Object[]{var1, var2});
      if (var4 instanceof GuiEntityRenderState var6) {
         Screen var7 = Minecraft.getInstance().gui.screen();
         if (var7 instanceof RecoveredVkClass var8) {
            var8.renderCatalogEsp(var6, var5);
         } else if (var7 instanceof RecoveredWeClass var9) {
            var9.renderEffect(var6, var5);
         }
      }
   }
}
