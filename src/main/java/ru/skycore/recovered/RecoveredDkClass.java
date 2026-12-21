package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredDkClass {
   private int started;
   private BlockPos base;
   private static final int MAX_WAIT_TICKS = 10;

   public RecoveredDkClass() {
   }

   public boolean timedOut(BlockPos var1, int var2) {
      if (var1 == null) {
         this.reset();
         return false;
      }

      if (var1.equals(this.base) && var2 >= this.started) {
         return var2 - this.started >= 10;
      }

      this.base = var1.immutable();
      this.started = var2;
      return false;
   }

   public void reset() {
      this.base = null;
      this.started = 0;
   }
}
