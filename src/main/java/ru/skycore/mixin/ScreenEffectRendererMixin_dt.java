package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin_dt {
   public ScreenEffectRendererMixin_dt() {
   }

   @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
   private static void skycore$removeFire(PoseStack var0, SubmitNodeCollector var1, TextureAtlasSprite var2, CallbackInfo var3) {
      if (NoRenderModule_jv.shouldRemoveFireOverlay()) {
         var3.cancel();
      }
   }

   @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
   private void skycore$removeTotemOverlay(ItemStack var1, RandomSource var2, CallbackInfo var3) {
      if (var1.has(DataComponents.DEATH_PROTECTION) && NoRenderModule_jv.shouldRemoveTotemOverlay()) {
         var3.cancel();
      }
   }
}
