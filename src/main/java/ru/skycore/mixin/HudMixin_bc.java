package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.DuplisheModule;

@Mixin(Hud.class)
public abstract class HudMixin_bc {
   public HudMixin_bc() {
   }

   @ModifyArgs(
      method = "extractPlayerHealth",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"
      )
   )
   private void skycore$duplisheHearts(Args var1) {
      if (var1.get(1) == Minecraft.getInstance().player) {
         SkycoreClient.modules().get(DuplisheModule.class).ifPresent(var1xx -> {
            if (var1xx.hasVisualDamage()) {
               int var2 = (Integer)var1.get(7);
               int var3 = (Integer)var1.get(8);
               var1.set(7, var1xx.displayedHealth(var2));
               var1.set(8, var1xx.displayedHealth(var3));
               if (var1xx.peckAmount() > 0.15F) {
                  var1.set(10, true);
               }
            }
         });
      }
   }
}
