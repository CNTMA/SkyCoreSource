package ru.skycore.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(Hud.class)
public abstract class HudMixin_be {
   public HudMixin_be() {
   }

   @Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
   private void skycore$hideEffectIcons(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveEffectIcons()) {
         var3.cancel();
      }
   }
}
