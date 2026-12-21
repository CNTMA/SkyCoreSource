package ru.skycore.mixin;

import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.SkullSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SkullSpecialRenderer.class)
public interface SkullSpecialRendererMixin_fg {
   @Accessor("model")
   SkullModelBase pasta$model();

   @Accessor("animation")
   float pasta$animation();

   @Accessor("renderType")
   RenderType pasta$renderType();
}
