package ru.skycore.mixin;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.misc.ServerRPSpoofModule;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin_bo {
   @Shadow
   @Final
   public Minecraft minecraft;
   @Shadow
   @Final
   public Connection connection;

   public ClientCommonPacketListenerImplMixin_bo() {
   }

   @Inject(method = "handleResourcePackPush", at = @At("HEAD"), cancellable = true)
   private void skycore$spoofResourcePack(ClientboundResourcePackPushPacket var1, CallbackInfo var2) {
      if (ServerRPSpoofModule.INSTANCE.isEnabled()) {
         var2.cancel();
         UUID var3 = var1.id();
         this.connection.send(new ServerboundResourcePackPacket(var3, Action.ACCEPTED));
         Runnable var4 = () -> {
            if (this.connection.isConnected()) {
               this.connection.send(new ServerboundResourcePackPacket(var3, Action.SUCCESSFULLY_LOADED));
            }
         };
         if (ServerRPSpoofModule.INSTANCE.finishOnMainThread()) {
            this.minecraft.execute(var4);
         } else {
            var4.run();
         }
      }
   }
}
