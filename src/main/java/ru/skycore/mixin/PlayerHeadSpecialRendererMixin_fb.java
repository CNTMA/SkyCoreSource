package ru.skycore.mixin;

import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerHeadSpecialRenderer.class)
public interface PlayerHeadSpecialRendererMixin_fb {
   @Accessor("playerSkinRenderCache")
   PlayerSkinRenderCache pasta$getSkinCache();

   @Accessor("modelBase")
   SkullModelBase pasta$model();
}
