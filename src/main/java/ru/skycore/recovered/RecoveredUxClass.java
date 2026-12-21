package ru.skycore.recovered;

public final class RecoveredUxClass {
   public static final int TRACK = -14934494;
   public static final int TOGGLER_KNOB = -13355203;
   public static final int TEXT_QUATERNARY = -13355203;
   public static final int TEXT_SECONDARY = -6183767;
   public static final int CHIP_BORDER = 318767103;
   public static final int BORDER = 234881023;
   public static final int FIELD = -15197923;
   public static final int SURFACE = -15658476;
   public static final int FIELD_ACTIVE = -14934494;
   public static final int CHIP_IDLE = -15197923;
   public static final int TEXT_PRIMARY = -1;
   public static final int BASE = -15855855;
   public static final int ELEVATED = -15526633;
   public static final int TEXT_TERTIARY = -10854809;

   public static int mixColor(int var0, int var1, float var2) {
      var2 = clamp(var2, 0.0F, 1.0F);
      int var3 = Math.round((var0 >>> 24 & 0xFF) + ((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * var2);
      int var4 = Math.round((var0 >>> 16 & 0xFF) + ((var1 >>> 16 & 0xFF) - (var0 >>> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >>> 8 & 0xFF) + ((var1 >>> 8 & 0xFF) - (var0 >>> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   public static int alpha(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = Math.round((var0 >>> 24 & 0xFF) * var1);
      return var2 << 24 | var0 & 16777215;
   }

   public static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private RecoveredUxClass() {
   }
}
