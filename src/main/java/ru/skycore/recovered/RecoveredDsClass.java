package ru.skycore.recovered;

import java.util.Objects;
import net.minecraft.core.BlockPos;

public final class RecoveredDsClass {
   private boolean mined;
   private BlockPos targetStand;
   private BlockPos chosenBase;
   private int targetId = -1;

   public RecoveredDsClass() {
   }

   public boolean choose(BlockPos var1) {
      if (var1 != null
         && this.targetStand != null
         && var1.getY() == this.targetStand.getY()
         && Math.abs(var1.getX() - this.targetStand.getX()) + Math.abs(var1.getZ() - this.targetStand.getZ()) == 1) {
         if (this.chosenBase == null) {
            this.chosenBase = var1.immutable();
         }

         return this.chosenBase.equals(var1);
      } else {
         return false;
      }
   }

   public void reset() {
      this.targetId = -1;
      this.targetStand = null;
      this.chosenBase = null;
      this.mined = false;
   }

   public boolean track(int var1, BlockPos var2) {
      if (var1 < 0 || var2 == null) {
         int var3 = this.targetId != -1 ? 1 : 0;
         this.reset();
         return var3 != 0;
      }

      if (var1 == this.targetId && Objects.equals(this.targetStand, var2)) {
         return false;
      }

      this.targetId = var1;
      this.targetStand = var2.immutable();
      this.chosenBase = null;
      this.mined = false;
      return true;
   }

   public boolean mayMine(BlockPos var1) {
      return !this.mined && this.chosenBase != null && this.chosenBase.equals(var1);
   }

   public BlockPos chosenBase() {
      return this.chosenBase;
   }

   public void mined(BlockPos var1) {
      if (this.chosenBase != null && this.chosenBase.equals(var1)) {
         this.mined = true;
      }
   }
}
