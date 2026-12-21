package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.module.combat.AntiThornsModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_aq {
   public ClientPacketListenerMixin_aq() {
   }

   @Inject(method = "handleDamageEvent", at = @At("HEAD"), cancellable = true)
   private void skycore$thornsDamage(ClientboundDamageEventPacket var1, CallbackInfo var2) {
      skycore$dispatchThornsPacket(var1, var2);
   }

   @Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
   private void skycore$thornsMotion(ClientboundSetEntityMotionPacket var1, CallbackInfo var2) {
      skycore$dispatchThornsPacket(var1, var2);
   }

   @Unique
   private static void skycore$dispatchThornsPacket(Packet<?> var0, CallbackInfo var1) {
      if (Minecraft.getInstance().isSameThread() && AntiThornsModule.INSTANCE.isEnabled()) {
         PacketEventBe var2 = new PacketEventBe(var0);
         SkycoreClient.events().post(var2);
         if (var2.isCancelled()) {
            var1.cancel();
         }
      }
   }
}
