package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.integration.IrcClient;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AutoExplosionModule;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.combat.CrystalOptimizerModule;
import ru.skycore.module.combat.TargetPearlModule;
import ru.skycore.module.misc.AutoAcceptModule;
import ru.skycore.module.misc.AutoDuelModule;
import ru.skycore.module.misc.AutoMessageModule;
import ru.skycore.module.misc.ReallyWorldHelperModule;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.BaggerModule;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.movement.GrimGlideModule;
import ru.skycore.module.movement.PhaseProbeModule;
import ru.skycore.module.player.AutoKeyfinderModule;
import ru.skycore.module.player.AutoTPKeyFinderModule;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredUfClass;
import ru.skycore.recovered.RecoveredWsClass;
import ru.skycore.recovered.RecoveredXsClass;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_ar {
   public ClientPacketListenerMixin_ar() {
   }

   @Inject(method = "handleMovePlayer", at = @At("HEAD"))
   private void skycore$releasePhaseBeforeTeleport(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         AirStuckModule.INSTANCE.beforeServerCorrection(var1);
         ElytraMotionModule.INSTANCE.beforeServerCorrection(var1);
         PhaseProbeModule.INSTANCE.beforeServerTeleport();
         RecoveredWsClass.observeCorrection();
         BaggerModule.INSTANCE.onPositionCorrection();
         GrimGlideModule.INSTANCE.correction();
      }
   }

   @Inject(method = "handleOpenScreen", at = @At("HEAD"), cancellable = true)
   private void skycore$rwCloseMenu(ClientboundOpenScreenPacket var1, CallbackInfo var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.isSameThread() && RecoveredUfClass.isActive() && ReallyWorldHelperModule.INSTANCE.shouldCloseMenu(var1)) {
         var3.player.connection.send(new ServerboundContainerClosePacket(var1.getContainerId()));
         var2.cancel();
      }
   }

   @Inject(method = "onDisconnect", at = @At("HEAD"), require = 0)
   private void skycore$resetViaBypassOnDisconnect(CallbackInfo var1) {
      RecoveredXsClass.restoreForcedTargetProtocol();
   }

   @Inject(method = "handleAddEntity", at = @At("HEAD"))
   private void skycore$handleAddEntity(ClientboundAddEntityPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread() && RecoveredUfClass.isActive()) {
         SkycoreClient.events().post(new PacketEventBe(var1));
      }
   }

   @Inject(method = "handleAddEntity", at = @At("TAIL"))
   private void skycore$afterAddEntity(ClientboundAddEntityPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         CrystalAuraModule.INSTANCE.onCrystalSpawnApplied(var1);
         AutoExplosionModule.INSTANCE.onCrystalSpawnApplied(var1);
         CrystalOptimizerModule.INSTANCE.onCrystalSpawnApplied(var1);
      }
   }

   @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
   private void skycore$handleSystemChat(ClientboundSystemChatPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         if (BaggerModule.INSTANCE.shouldHideTeleportMessage(var1.content())) {
            var2.cancel();
         } else if (skycore$shouldDispatchChatPacket()) {
            PacketEventBe var3 = new PacketEventBe(var1);
            SkycoreClient.events().post(var3);
            if (var3.isCancelled()) {
               var2.cancel();
            }
         }
      }
   }

   @Inject(method = "handleDisguisedChat", at = @At("HEAD"), cancellable = true)
   private void skycore$handleDisguisedChat(ClientboundDisguisedChatPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread() && skycore$shouldDispatchChatPacket()) {
         PacketEventBe var3 = new PacketEventBe(var1);
         SkycoreClient.events().post(var3);
         if (var3.isCancelled()) {
            var2.cancel();
         }
      }
   }

   @Inject(method = "handlePlayerChat", at = @At("HEAD"), cancellable = true, require = 0)
   private void skycore$handlePlayerChat(ClientboundPlayerChatPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread() && (AutoTPKeyFinderModule.INSTANCE.isEnabled() || AutoKeyfinderModule.INSTANCE.isEnabled())) {
         PacketEventBe var3 = new PacketEventBe(var1);
         SkycoreClient.events().post(var3);
         if (var3.isCancelled()) {
            var2.cancel();
         }
      }
   }

   @Inject(method = "handleAnimate", at = @At("HEAD"))
   private void skycore$handleAnimate(ClientboundAnimatePacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread() && SkycoreClient.modules().get(TargetPearlModule.class).map(Module::isEnabled).orElse(false)) {
         SkycoreClient.events().post(new PacketEventBe(var1));
      }
   }

   private static boolean skycore$shouldDispatchChatPacket() {
      return SkycoreClient.modules().get(AutoMessageModule.class).map(Module::isEnabled).orElse(false)
         || SkycoreClient.modules().get(AutoDuelModule.class).map(Module::isEnabled).orElse(false)
         || AutoAcceptModule.INSTANCE.isEnabled()
         || AutoTPKeyFinderModule.INSTANCE.isEnabled()
         || AutoKeyfinderModule.INSTANCE.isEnabled();
   }

   @Inject(method = "handleMovePlayer", at = @At("RETURN"))
   private void skycore$afterPlayerTeleport(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      if (Minecraft.getInstance().isSameThread()) {
         if (RecoveredUfClass.isActive()) {
            SkycoreClient.events().post(new PacketEventBe(var1));
         }

         AirStuckModule.INSTANCE.restoreAfterServerCorrection(Minecraft.getInstance().player);
         ElytraMotionModule.INSTANCE.restoreAfterServerCorrection(Minecraft.getInstance().player);
         RecoveredSsClass.resyncAfterTeleport();
      }
   }

   @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
   private void skycore$handleClientCommand(String var1, CallbackInfo var2) {
      if (var1 != null && var1.startsWith("$") && var1.length() > "$".length()) {
         if (!IrcClient.isUserEnabled()) {
            RecoveredQqClass.sendIrc("IRC выключен. Напиши .irc on");
            var2.cancel();
         } else {
            IrcClient.sendMessage(var1.substring("$".length()).trim());
            var2.cancel();
         }
      } else if (SkycoreClient.commands() != null && SkycoreClient.commands().tryExecute(var1)) {
         var2.cancel();
      } else if (ReallyWorldHelperModule.INSTANCE.shouldBlockChat(var1)) {
         var2.cancel();
      }
   }

   @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
   private void skycore$handlePartyButton(String var1, CallbackInfo var2) {
      if (SkycoreClient.commands() != null && SkycoreClient.commands().tryExecute(var1)) {
         var2.cancel();
      }
   }
}
