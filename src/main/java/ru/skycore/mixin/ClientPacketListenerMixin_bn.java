package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.VelocityModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_bn {
   public ClientPacketListenerMixin_bn() {
   }

   @Inject(method = "handleSetEntityMotion", at = @At("HEAD"), cancellable = true)
   private void skycore$cancelHitVelocity(ClientboundSetEntityMotionPacket var1, CallbackInfo var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.isSameThread() && var3.player != null && var1.id() == var3.player.getId() && VelocityModule.cancelsKnockback()) {
         var2.cancel();
      }
   }

   @ModifyExpressionValue(
      method = "handleExplosion",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;playerKnockback()Ljava/util/Optional;")
   )
   private Optional<Vec3> skycore$noExplosionKnockback(Optional<Vec3> var1, ClientboundExplodePacket var2) {
      return var1.isPresent() && VelocityModule.cancelsExplosion() ? Optional.empty() : var1;
   }
}
