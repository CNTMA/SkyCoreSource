package ru.skycore.mixin;

import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemInHandRenderer.class)
public interface ItemInHandRendererMixin_n {
   @Accessor("mainHandHeight")
   float skycore$getMainHandHeight();
}
