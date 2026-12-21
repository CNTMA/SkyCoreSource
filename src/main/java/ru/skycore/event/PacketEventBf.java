package ru.skycore.event;

import net.minecraft.network.protocol.Packet;

public final class PacketEventBf {
   private final Packet<?> packet;
   private boolean cancelled;

   public void cancel() {
      this.cancelled = true;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public PacketEventBf(Packet<?> var1) {
      this.packet = var1;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }
}
