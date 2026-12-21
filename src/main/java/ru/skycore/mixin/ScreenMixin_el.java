package ru.skycore.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;

@Mixin(Screen.class)
public abstract class ScreenMixin_el {
   public ScreenMixin_el() {
   }

   @Inject(method = "clickCommandAction", at = @At("HEAD"), cancellable = true)
   private static void skycore$runClientCommand(LocalPlayer var0, String var1, Screen var2, CallbackInfo var3) {
      if (SkycoreClient.commands() != null) {
         String var4 = var1;
         if (".party accept".equals(var1)) {
            var4 = SkycoreClient.commands().getPrefix() + "party accept";
         } else if (".party decline".equals(var1)) {
            var4 = SkycoreClient.commands().getPrefix() + "party decline";
         }

         if ((".party accept".equals(var1) || ".party decline".equals(var1)) && SkycoreClient.commands().tryExecute(var4)) {
            var3.cancel();
         }
      }
   }
}
