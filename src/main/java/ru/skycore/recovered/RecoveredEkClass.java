package ru.skycore.recovered;

import net.minecraft.core.BlockPos;

public final class RecoveredEkClass {
   private static BlockPos expected;

   public RecoveredEkClass() {
   }

   public void begin(BlockPos var1) {
      expected = var1;
   }

   public static boolean allows(BlockPos var0) {
      return expected == null || expected.equals(var0);
   }

   public void end() {
      expected = null;
   }

   public static boolean active() {
      return expected != null;
   }
}
