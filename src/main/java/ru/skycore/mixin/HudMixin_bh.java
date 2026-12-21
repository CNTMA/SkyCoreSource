package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.skycore.module.misc.MediaHiderModule;
import ru.skycore.module.misc.StreamerModeModule;

@Mixin(Hud.class)
public abstract class HudMixin_bh {
   public HudMixin_bh() {
   }

   @ModifyArgs(
      method = "displayScoreboardSidebar",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"
      )
   )
   private void skycore$protectScoreboardText(Args var1) {
      Component var2 = (Component)var1.get(1);
      Component var3 = MediaHiderModule.INSTANCE.isEnabled() ? MediaHiderModule.scoreboard(var2) : StreamerModeModule.protectScoreboardText(var2);
      if ("t.me/skycorexyz".equals(var3.getString())) {
         MutableComponent var4 = Component.literal("t.me/skycorexyz").withColor(16750848);
         var1.set(1, var4);
         int var5 = (Integer)var1.get(2);
         int var6 = Minecraft.getInstance().getWindow().getGuiScaledWidth() - 3;
         int var7 = Minecraft.getInstance().font.width(var4);
         var1.set(2, var5 + (var6 - var5 - var7) / 2);
         var1.set(4, -24576);
      } else {
         var1.set(1, var3);
      }
   }
}
