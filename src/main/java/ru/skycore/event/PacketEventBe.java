package ru.skycore.event;

import net.minecraft.network.protocol.Packet;

public final class PacketEventBe {
   private boolean cancelled;
   private final Packet<?> packet;

   public boolean isCancelled() {
      return this.cancelled;
   }

   public void cancel() {
      this.cancelled = true;
   }

   public PacketEventBe(Packet<?> var1) {
      this.packet = var1;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }
}
