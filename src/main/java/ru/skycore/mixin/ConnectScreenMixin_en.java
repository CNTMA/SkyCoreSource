package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredXsClass;

@Mixin(value = ConnectScreen.class, priority = 2000)
public abstract class ConnectScreenMixin_en {
   public ConnectScreenMixin_en() {
   }

   @Inject(method = "startConnecting", at = @At("HEAD"))
   private static void skycore$prepareViaForConnect(
      Screen var0, Minecraft var1, ServerAddress var2, ServerData var3, boolean var4, TransferState var5, CallbackInfo var6
   ) {
      RecoveredXsClass.prepareViaForConnect(var2 == null ? null : var2.getHost());
   }
}
