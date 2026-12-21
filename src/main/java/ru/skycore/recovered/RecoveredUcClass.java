package ru.skycore.recovered;

public final class RecoveredUcClass {
   private static final int F = 1511506914;
   private static final long K = 6491872765913424001L;

   public static float b(int var0) {
      int var1 = switch (var0) {
         case 0 -> 1707405521;
         case 1 -> 1708022392;
         case 2 -> 1707942570;
         case 3 -> 1707703216;
         case 4 -> 1710415194;
         case 5 -> 1709422851;
         case 6 -> 437739573;
         case 7, 8 -> 437683276;
         case 9 -> 1721317847;
         default -> 1511506914;
      };
      return Float.intBitsToFloat(var1 ^ 1511506914);
   }

   public static double a(int var0) {
      long var1 = switch (var0) {
         case 0 -> 7345304895300132993L;
         case 1 -> 7347556695113818241L;
         default -> 6491872765913424001L;
      };
      return Double.longBitsToDouble(var1 ^ 6491872765913424001L);
   }

   private RecoveredUcClass() {
   }
}
