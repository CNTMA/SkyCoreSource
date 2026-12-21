package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredXaClass;
import ru.skycore.ui.recovered.RecoveredWdClass;

@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin_et extends Screen {
   public JoinMultiplayerScreenMixin_et(Component var1) {
      super(var1);
   }

   @Inject(method = "init", at = @At("TAIL"))
   private void skycore$addProxyButton(CallbackInfo var1) {
      RecoveredXaClass.Profile var2 = RecoveredXaClass.current();
      String var3 = var2.enabled() ? "Proxy: " + var2.host() : "Proxy: off";
      if (var3.length() > 22) {
         var3 = var3.substring(0, 21) + "…";
      }

      this.addRenderableWidget(
         Button.builder(Component.literal(var3), var1x -> Minecraft.getInstance().setScreenAndShow(new RecoveredWdClass(this))).bounds(5, 5, 120, 20).build()
      );
   }
}
