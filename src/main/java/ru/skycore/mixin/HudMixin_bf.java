package ru.skycore.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(Hud.class)
public abstract class HudMixin_bf {
   public HudMixin_bf() {
   }

   @Inject(method = "extractVignette", at = @At("HEAD"), cancellable = true)
   private void skycore$removeVignette(GuiGraphicsExtractor var1, Entity var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveVignette()) {
         var3.cancel();
      }
   }

   @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void skycore$removeScoreboard(GuiGraphicsExtractor var1, Objective var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveScoreboard()) {
         var3.cancel();
      }
   }
}
