package ru.skycore.event;

public final class CancellableEvent {
   private boolean cancelled;

   public CancellableEvent() {
   }

   public void cancel() {
      this.cancelled = true;
   }

   public void setCancelled(boolean var1) {
      this.cancelled = var1;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }
}
