package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredDeClass {
   private RecoveredDeClass() {
   }

   public static BlockPos nextObstruction(BlockPos var0, boolean var1, boolean var2) {
      if (var0 == null) {
         return null;
      } else if (!var2) {
         return var0.above(2);
      } else {
         return var1 ? null : var0.above();
      }
   }
}
