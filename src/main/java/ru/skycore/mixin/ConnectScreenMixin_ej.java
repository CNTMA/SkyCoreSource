package ru.skycore.mixin;

import com.adl.nativeprotect.User;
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
import ru.skycore.recovered.RecoveredReClass;
import ru.skycore.recovered.RecoveredRhClass;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin_ej {
   public ConnectScreenMixin_ej() {
   }

   @Inject(method = "startConnecting", at = @At("HEAD"), cancellable = true)
   private static void skycore$redirectBlockedServer(
      Screen var0, Minecraft var1, ServerAddress var2, ServerData var3, boolean var4, TransferState var5, CallbackInfo var6
   ) {
      if (RecoveredRhClass.isBlocked(var2.getHost(), User.getInstance().profile("username"))) {
         var6.cancel();
         ConnectScreen.startConnecting(var0, var1, ServerAddress.parseString("skycore.bravohvh.su"), RecoveredReClass.create(), var4, null);
      }
   }
}
