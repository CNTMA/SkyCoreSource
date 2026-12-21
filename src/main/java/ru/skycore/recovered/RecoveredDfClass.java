package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredDfClass {
   public static boolean isAdjacentFootBase(BlockPos var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         int var2 = Math.abs(var0.getX() - var1.getX());
         int var3 = Math.abs(var0.getZ() - var1.getZ());
         return (var1.getY() == var0.getY() || var1.getY() == var0.getY() - 1) && var2 <= 1 && var3 <= 1 && var2 + var3 >= 1;
      } else {
         return false;
      }
   }

   public static double preference(BlockPos var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         double var2 = var0.getX() + 0.5 - (var1.getX() + 0.5);
         double var4 = var0.getY() + 0.5 - (var1.getY() + 0.5);
         double var6 = var0.getZ() + 0.5 - (var1.getZ() + 0.5);
         return -(var2 * var2 + 0.6 * var4 * var4 + var6 * var6);
      } else {
         return 0.0;
      }
   }

   private RecoveredDfClass() {
   }

   public static boolean canKeepBase(BlockPos var0, BlockPos var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null) {
         return Math.abs(var0.getX() - var1.getX()) <= 1 && Math.abs(var0.getY() - var1.getY()) <= 1 && Math.abs(var0.getZ() - var1.getZ()) <= 1
            ? isAdjacentFootBase(var1, var2)
            : false;
      } else {
         return false;
      }
   }
}
