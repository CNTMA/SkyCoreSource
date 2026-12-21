package ru.skycore.event;

import net.minecraft.world.entity.player.Player;

public final class CancellablePlayerEvent {
   private boolean cancelled;
   private final Player player;

   public void cancel() {
      this.cancelled = true;
   }

   public CancellablePlayerEvent(Player var1) {
      this.player = var1;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }

   public Player player() {
      return this.player;
   }
}
