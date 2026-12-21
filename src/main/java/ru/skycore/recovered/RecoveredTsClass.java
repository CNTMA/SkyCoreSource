package ru.skycore.recovered;

public final class RecoveredTsClass {
   private static final int F = 1511506914;
   private static final long K = 6491872765913424001L;

   public static double a(int var0) {
      long var1 = switch (var0) {
         case 0 -> 7479563350986906938L;
         case 1 -> -1878862161254657102L;
         case 2 -> 7344509875600118706L;
         case 3 -> 7331396727780735259L;
         case 4 -> 7313652925705166459L;
         case 5 -> 1875683147858665601L;
         case 6 -> 7347688888996929809L;
         default -> 6491872765913424001L;
      };
      return Double.longBitsToDouble(var1 ^ 6491872765913424001L);
   }

   public static float b(int var0) {
      int var1 = switch (var0) {
         case 0 -> 448250850;
         case 1 -> 456639458;
         case 2 -> 459785186;
         case 3 -> 465028066;
         case 4 -> 467649506;
         case 5 -> 468173794;
         case 6 -> 404472802;
         case 7 -> 406307810;
         case 8 -> 404997090;
         case 9 -> 413385698;
         case 10 -> 421774306;
         case 11 -> -1734097950;
         default -> 1511506914;
      };
      return Float.intBitsToFloat(var1 ^ 1511506914);
   }

   private RecoveredTsClass() {
   }
}
