package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredWeClass;
import ru.skycore.ui.recovered.RecoveredVkClass;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin_dx {
   @Shadow
   @Final
   private GuiRenderState renderState;
   @Shadow
   @Final
   private FeatureRenderDispatcher featureRenderDispatcher;

   public GuiRendererMixin_dx() {
   }

   @Inject(method = "preparePictureInPictureState", at = @At("HEAD"), cancellable = true)
   private void skycore$prepareStaticEffect(PictureInPictureRenderState var1, int var2, CallbackInfo var3) {
      if (var1 instanceof GuiEntityRenderState var4) {
         Screen var5 = Minecraft.getInstance().gui.screen();
         if (var5 instanceof RecoveredVkClass var6 && var6.prepareCatalogPreview(var4, this.renderState, this.featureRenderDispatcher, var2)) {
            var3.cancel();
         } else if (var5 instanceof RecoveredWeClass var7 && var7.prepareCatalogPreview(var4, this.renderState, this.featureRenderDispatcher, var2)) {
            var3.cancel();
         }
      }
   }
}
