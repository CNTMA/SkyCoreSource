package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredDcClass {
   public static final int MAX_FOLLOWUP_TICKS = 80;

   private RecoveredDcClass() {
   }

   public static boolean eligible(int var0, int var1, BlockPos var2, BlockPos var3, int var4) {
      return var0 >= 0 && var0 == var1 && var4 >= 0 && var4 <= 80 && nearOriginalStand(var2, var3);
   }

   public static boolean nearOriginalStand(BlockPos var0, BlockPos var1) {
      return var0 != null
         && var1 != null
         && Math.abs(var0.getX() - var1.getX()) <= 1
         && Math.abs(var0.getY() - var1.getY()) <= 1
         && Math.abs(var0.getZ() - var1.getZ()) <= 1;
   }
}
