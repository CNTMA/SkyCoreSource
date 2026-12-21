package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredEfClass {
   public static boolean sameSupportCoolingDown(BlockPos var0, BlockPos var1, int var2, int var3) {
      return var0.equals(var1) && var2 - var3 < 2;
   }

   public static boolean rejected(float var0, float var1, float var2, float var3, float var4) {
      return var0 >= var4 || var0 > var3 || var1 > var3;
   }

   public static boolean lethal(float var0, float var1) {
      return var0 >= var1;
   }

   private RecoveredEfClass() {
   }
}
