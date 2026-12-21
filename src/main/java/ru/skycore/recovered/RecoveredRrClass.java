package ru.skycore.recovered;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;

public final class RecoveredRrClass {
   private Packet<?> bypassPacket;

   public RecoveredRrClass() {
   }

   public void send(Packet<?> var1) {
      Packet var2 = this.bypassPacket;
      this.bypassPacket = var1;

      try {
         RecoveredRcClass.sendSilentPacket(var1);
      } finally {
         this.bypassPacket = var2;
      }
   }

   private static boolean blocks(Packet<?> var0) {
      return var0 instanceof ServerboundMovePlayerPacket
         || var0 instanceof ServerboundPlayerInputPacket
         || var0 instanceof ServerboundPlayerCommandPacket
         || var0 instanceof ServerboundClientTickEndPacket;
   }

   public boolean intercept(Packet<?> var1, boolean var2) {
      return var2 && var1 != this.bypassPacket && blocks(var1);
   }
}
