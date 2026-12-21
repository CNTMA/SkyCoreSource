package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.TeleportAnimationModule;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin_ba {
   @Unique
   private Vec3 skycore$beforeTeleport;

   public ClientPacketListenerMixin_ba() {
   }

   @Inject(method = "handleMovePlayer", at = @At("HEAD"))
   private void skycore$beforeTeleport(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.isSameThread()) {
         this.skycore$beforeTeleport = var3.player != null ? var3.player.position() : null;
      }
   }

   @Inject(method = "handleMovePlayer", at = @At("RETURN"))
   private void skycore$afterTeleport(ClientboundPlayerPositionPacket var1, CallbackInfo var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.isSameThread()) {
         Vec3 var4 = this.skycore$beforeTeleport;
         this.skycore$beforeTeleport = null;
         if (var4 != null && var3.player != null) {
            TeleportAnimationModule.INSTANCE.onTeleportApplied(var4, var3.player.position());
         }
      }
   }
}
