package ru.skycore.mixin;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Hud.class)
public interface HudMixin_k {
   @Accessor("overlayMessageTime")
   void skycore$setOverlayMessageTime(int var1);

   @Accessor("toolHighlightTimer")
   void skycore$setToolHighlightTimer(int var1);
}
