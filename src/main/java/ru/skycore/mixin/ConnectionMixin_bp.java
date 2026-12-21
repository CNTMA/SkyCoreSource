package ru.skycore.mixin;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import java.net.InetSocketAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.combat.AimbotModule;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.movement.GrimGlideModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.movement.SuperFireworkModule;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEsClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredRiClass;
import ru.skycore.recovered.RecoveredUfClass;
import ru.skycore.recovered.RecoveredXrClass;
import ru.skycore.recovered.RecoveredXsClass;

@Mixin(Connection.class)
public abstract class ConnectionMixin_bp {
   public ConnectionMixin_bp() {
   }

   @ModifyVariable(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("HEAD"), argsOnly = true)
   private Packet<?> skycore$grimGlidePacket(Packet<?> var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var2.isSameThread() && var2.getConnection() != null && var2.getConnection().getConnection() == (Connection)(Object)this
         ? GrimGlideModule.INSTANCE.outgoing(var1)
         : var1;
   }

   @Unique
   private void skycore$observeSent(Packet<?> var1) {
      RecoveredRiClass.sent((Connection)(Object)this, var1);
      NoWebModule.observeSent((Connection)(Object)this, var1);
      SuperFireworkModule.INSTANCE.onMovementPacketSent(var1);
      RecoveredEaClass.sent(var1);
      AimbotModule.INSTANCE.onPacketSent(var1);
   }

   @Inject(method = "connect(Ljava/net/InetSocketAddress;ZLnet/minecraft/network/Connection;)Lio/netty/channel/ChannelFuture;", at = @At("HEAD"), require = 0)
   private static void skycore$prepareViaNativeConnect(InetSocketAddress var0, boolean var1, Connection var2, CallbackInfoReturnable<ChannelFuture> var3) {
      RecoveredXsClass.applyNativeBypassOnConnection(var2);
   }

   @Inject(method = "disconnect", at = @At("HEAD"), require = 0)
   private void skycore$resetViaBypass(CallbackInfo var1) {
      RecoveredXsClass.restoreForcedTargetProtocol();
      RecoveredEaClass.reset();
   }

   @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
   private void skycore$onContainerClose(ChannelHandlerContext var1, Packet<?> var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.getConnection() != null && var4.getConnection().getConnection() == (Connection)(Object)this) {
         NoWebModule.observeIncoming(var2);
         if (SuperFireworkModule.INSTANCE.isEnabled() && var2 instanceof ClientboundPlayerPositionPacket) {
            var4.execute(() -> SuperFireworkModule.INSTANCE.incoming(var2));
         }
      }

      if (var2 instanceof ClientboundContainerClosePacket) {
         PacketEventBe var5 = new PacketEventBe(var2);
         SkycoreClient.events().post(var5);
         if (var5.isCancelled()) {
            var3.cancel();
         }
      }
   }

   @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("HEAD"), cancellable = true)
   private void skycore$onSend(Packet<?> var1, ChannelFutureListener var2, boolean var3, CallbackInfo var4) {
      if (RecoveredXrClass.shouldDropViaPosRot(var1)) {
         var4.cancel();
      } else if (RecoveredEsClass.shouldDropFailedUseOn(var1)) {
         var4.cancel();
      } else if (AirStuckModule.INSTANCE.interceptOutgoing(var1) || ElytraMotionModule.INSTANCE.interceptOutgoing(var1)) {
         RecoveredRcClass.consumeSilent(var1);
         var4.cancel();
      } else if (RecoveredRcClass.consumeSilent(var1)) {
         CriticalsModule.INSTANCE.beforeSilentPacket(var1);
         this.skycore$observeSent(var1);
      } else if (!RecoveredUfClass.isActive()) {
         this.skycore$observeSent(var1);
      } else {
         PacketEventBf var5 = new PacketEventBf(var1);
         SkycoreClient.events().post(var5);
         CriticalsModule.INSTANCE.onPacketSend(var5);
         if (var5.isCancelled()) {
            var4.cancel();
         } else {
            this.skycore$observeSent(var1);
         }
      }
   }

   @Inject(
      method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Connection;sendPacket(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"
      )
   )
   private void skycore$beforeInventorySend(Packet<?> var1, ChannelFutureListener var2, boolean var3, CallbackInfo var4) {
      NoWebModule.beforeInventoryPacket((Connection)(Object)this, var1);
   }

   @Inject(
      method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/Connection;sendPacket(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
         shift = Shift.AFTER
      )
   )
   private void skycore$afterSend(Packet<?> var1, ChannelFutureListener var2, boolean var3, CallbackInfo var4) {
      NoWebModule.afterInventoryPacket((Connection)(Object)this, var1);
      CriticalsModule.INSTANCE.onPacketSent(var1);
   }
}
