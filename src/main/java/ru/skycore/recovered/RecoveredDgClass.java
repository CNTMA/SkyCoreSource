package ru.skycore.recovered;

public final class RecoveredDgClass {
   private RecoveredDgClass() {
   }

   public static float completion(float var0, float var1, float var2, boolean var3) {
      return Float.isFinite(var0)
            && Float.isFinite(var1)
            && Float.isFinite(var2)
            && var0 != Float.MAX_VALUE
            && var1 != Float.MAX_VALUE
            && var2 != Float.MAX_VALUE
         ? var0 + var1 + var2 + (var3 ? 1.0F : 0.0F)
         : Float.MAX_VALUE;
   }

   public static float remaining(float var0, float var1) {
      if (Float.isFinite(var0) && !(var0 < 0.0F)) {
         float var2 = Math.max(0.0F, Math.min(1.0F, var1));
         return Math.max(0.0F, var0 * (1.0F - var2));
      } else {
         return Float.MAX_VALUE;
      }
   }

   public static boolean preferDig(float var0, float var1, float var2, float var3) {
      return var0 + 0.25F < var2 && var1 >= var3 - 2.0F;
   }
}
