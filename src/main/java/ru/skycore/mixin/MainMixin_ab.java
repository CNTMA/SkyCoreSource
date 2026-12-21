package ru.skycore.mixin;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Main.class)
public abstract class MainMixin_ab {
   public MainMixin_ab() {
   }

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void skycore$enableDesktopGraphics(CallbackInfo var0) {
      if (System.getProperty("os.name", "").startsWith("Windows")) {
         System.setProperty("java.awt.headless", "false");
      }
   }
}
