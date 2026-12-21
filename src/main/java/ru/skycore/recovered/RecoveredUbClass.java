package ru.skycore.recovered;

public final class RecoveredUbClass {
   private static final long K = 6491872765913424001L;
   private static final int F = 1511506914;

   private RecoveredUbClass() {
   }

   public static double a(int var0) {
      long var1 = switch (var0) {
         case 0 -> 7319397245649122554L;
         case 1 -> 7349808494927503489L;
         case 2 -> 7326893128153364763L;
         case 3 -> 7328404444903863546L;
         case 4 -> 1882041178662435099L;
         case 5 -> 7347743695842402433L;
         case 6 -> 7347798488887681153L;
         default -> 6491872765913424001L;
      };
      return Double.longBitsToDouble(var1 ^ 6491872765913424001L);
   }

   public static float b(int var0) {
      int var1 = switch (var0) {
         case 0 -> 1707485287;
         case 1 -> 1707213165;
         case 2 -> 1707133407;
         case 3 -> 1707782982;
         case 4 -> 1710574782;
         case 5 -> 1710792651;
         case 6 -> 437739573;
         case 7, 8 -> 437579985;
         default -> 1511506914;
      };
      return Float.intBitsToFloat(var1 ^ 1511506914);
   }
}
