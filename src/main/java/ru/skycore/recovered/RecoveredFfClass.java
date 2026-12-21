package ru.skycore.recovered;

import java.util.UUID;

public final class RecoveredFfClass {
   private int touchingSince;
   private int lastTick = -1;
   private UUID target;
   private int fullSince;
   private boolean ready;

   public boolean ready(UUID var1) {
      return this.ready && var1 != null && var1.equals(this.target);
   }

   public void reset() {
      this.target = null;
      this.lastTick = this.touchingSince = this.fullSince = -1;
      this.ready = false;
   }

   public void update(UUID var1, int var2, boolean var3, boolean var4) {
      if (var1 == null || !var1.equals(this.target) || var2 < this.lastTick) {
         this.reset();
      }

      this.target = var1;
      this.lastTick = var2;
      if (var1 != null && var4) {
         if (this.touchingSince < 0) {
            this.touchingSince = var2;
         }

         if (var3) {
            if (this.fullSince < 0) {
               this.fullSince = var2;
            }

            this.ready = var2 > this.fullSince;
         } else {
            this.fullSince = -1;
         }

         if (!var3) {
            this.ready = false;
         }
      } else {
         this.touchingSince = this.fullSince = -1;
         this.ready = false;
      }
   }

   public RecoveredFfClass() {
      this.touchingSince = -1;
      this.fullSince = -1;
   }

   public boolean waiting(UUID var1) {
      return !this.ready && this.touchingSince >= 0 && var1 != null && var1.equals(this.target);
   }
}
