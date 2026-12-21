package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.skycore.recovered.RecoveredPhClass;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin_cx {
   public GuiGraphicsExtractorMixin_cx() {
   }

   @WrapOperation(
      method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/state/gui/GuiRenderState;addItem(Lnet/minecraft/client/renderer/state/gui/GuiItemRenderState;)V"
      )
   )
   private void skycore$captureItemFade(GuiRenderState var1, GuiItemRenderState var2, Operation<Void> var3) {
      RecoveredPhClass.capture(var2);
      var3.call(new Object[]{var1, var2});
   }
}
