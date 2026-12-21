package ru.skycore.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.class)
public interface EditBoxMixin_f {
   @Accessor("displayPos")
   int skycore$getDisplayPos();

   @Accessor("textX")
   int skycore$getTextX();

   @Accessor("textY")
   int skycore$getTextY();

   @Accessor("font")
   Font skycore$getEditFont();
}
