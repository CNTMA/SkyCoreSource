package ru.skycore.recovered;

public final class RecoveredKbClass {
   private RecoveredKbClass() {
   }

   public static float smooth(float var0, float var1) {
      float var2 = Math.clamp(var0, 0.0F, 1.0F);
      if (!(var1 <= 0.0F) && var2 != 0.0F && var2 != 1.0F) {
         float var3 = (float)(0.5 - 0.5 * Math.cos(var2 * Math.PI));
         return var2 + Math.clamp(var1, 0.0F, 1.0F) * (var3 - var2);
      } else {
         return var2;
      }
   }
}
