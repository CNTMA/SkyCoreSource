package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_bv {
   @Shadow
   private ClientLevel level;

   public ClientPacketListenerMixin_bv() {
   }

   @Inject(method = "handleMoveEntity", at = @At("TAIL"))
   private void skycore$move(ClientboundMoveEntityPacket var1, CallbackInfo var2) {
      Entity var3 = var1.getEntity(this.level);
      if (var3 != null) {
         InterpolationHandler var4 = var3.getInterpolation();
         float var5 = var1.hasRotation() ? var1.getYRot() : (var4 != null ? var4.yRot() : var3.getYRot());
         float var6 = var1.hasRotation() ? var1.getXRot() : (var4 != null ? var4.xRot() : var3.getXRot());
         EntityMixin_y var7 = (EntityMixin_y)var3;
         var7.skycore$setResolvedYaw(var5);
         var7.skycore$setResolvedPitch(var6);
      }
   }

   @Inject(method = "handleEntityPositionSync", at = @At("TAIL"))
   private void skycore$sync(ClientboundEntityPositionSyncPacket var1, CallbackInfo var2) {
      Entity var3 = this.level.getEntity(var1.id());
      if (var3 instanceof Player) {
         EntityMixin_y var4 = (EntityMixin_y)var3;
         var4.skycore$setResolvedYaw(var1.values().yRot());
         var4.skycore$setResolvedPitch(var1.values().xRot());
      }
   }
}
