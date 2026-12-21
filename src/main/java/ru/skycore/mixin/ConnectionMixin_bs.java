package ru.skycore.mixin;

import io.netty.channel.ChannelPipeline;
import net.minecraft.network.BandwidthDebugMonitor;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredXaClass;

@Mixin(Connection.class)
public abstract class ConnectionMixin_bs {
   public ConnectionMixin_bs() {
   }

   @Inject(method = "configureSerialization", at = @At("HEAD"))
   private static void skycore$addProxy(ChannelPipeline var0, PacketFlow var1, boolean var2, BandwidthDebugMonitor var3, CallbackInfo var4) {
      if (!var2 && var1 == PacketFlow.CLIENTBOUND && var0.get("timeout") != null && var0.get("skycore-proxy") == null) {
         RecoveredXaClass.Profile var5 = RecoveredXaClass.current();
         if (var5.enabled()) {
            var0.addFirst("skycore-proxy", RecoveredXaClass.newHandler(var5));
         }
      }
   }
}
