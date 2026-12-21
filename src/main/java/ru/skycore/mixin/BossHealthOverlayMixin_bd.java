package ru.skycore.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin_bd {
   public BossHealthOverlayMixin_bd() {
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
   private void skycore$removeBossBar(GuiGraphicsExtractor var1, CallbackInfo var2) {
      if (NoRenderModule_jv.shouldRemoveBossBar()) {
         var2.cancel();
      }
   }
}
