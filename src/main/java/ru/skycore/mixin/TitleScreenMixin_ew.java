package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRbClass;
import ru.skycore.ui.MainMenuScreen;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin_ew {
   public TitleScreenMixin_ew() {
   }

   @Inject(method = "init", at = @At("HEAD"), cancellable = true)
   private void skycore$replaceTitleScreen(CallbackInfo var1) {
      Minecraft var2 = Minecraft.getInstance();
      RecoveredRbClass.beforeMainMenu();
      if (!(var2.gui.screen() instanceof MainMenuScreen)) {
         var2.setScreenAndShow(new MainMenuScreen());
      }

      var1.cancel();
   }
}
