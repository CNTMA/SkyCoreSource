package ru.skycore.recovered;

public final class RecoveredVnClass {
   public static final int GLASS_HOVER = 452984831;
   public static final int FIELD = 184549375;
   public static final int DIVIDER = 184549375;
   private static final float TOGGLE_INSET = 0.1F;
   public static final int GLASS = 184549375;
   public static final float TOGGLE_ASPECT = 1.48F;
   public static final int CARD_BORDER = 234881023;
   public static final int DARK = -15855855;
   public static final int FIELD_BORDER = 234881023;
   public static final int GLASS_BORDER_HOVER = 654311423;
   public static final int CARD_BORDER_HOVER = 486539263;
   public static final int FIELD_HOVER = 452984831;
   public static final int CARD = 150994943;
   public static final int GLASS_BORDER = 234881023;
   public static final float GLASS_BLUR = 24.0F;

   public static void text(float var0, float var1, float var2, String var3, int var4, int var5, float var6) {
      if (var3 != null && !var3.isEmpty() && !(var6 <= 0.001F)) {
         RecoveredNeClass var7 = font(var5);
         RecoveredMfClass.text(var0, var1 - var7.textHeight(var2) * 0.5F, var2, var3).font(var7).color(alpha(var4, var6)).draw();
      }
   }

   public static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   public static float line(float var0) {
      return Math.max(0.5F, var0);
   }

   public static String ellipsize(String var0, float var1, int var2, float var3) {
      return var0 == null ? "" : font(var2).ellipsize(var0, var1, var3);
   }

   public static String tail(String var0, float var1, int var2, float var3) {
      if (var0 == null) {
         return "";
      }

      String var4 = var0;

      while (var4.length() > 1 && width(var4, var1, var2) > var3) {
         var4 = var4.substring(1);
      }

      return var4;
   }

   public static void glass(
      float var0, float var1, float var2, float var3, float var4, int var5, int var6, float var7, int var8, int var9, boolean var10, float var11, float var12
   ) {
      if (!(var12 <= 0.001F) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
         RecoveredMfClass.RectBuilder var13 = RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(alpha(mix(var5, var6, var7), var12))
            .radius(var4)
            .border(outline(var11), alpha(mix(var8, var9, var7), var12))
            .hudGlow(false);
         if (var10) {
            var13.blur(24.0F * var11, var12);
         }

         var13.draw();
      }
   }

   public static int mix(int var0, int var1, float var2) {
      var2 = clamp(var2, 0.0F, 1.0F);
      int var3 = Math.round((var0 >>> 24 & 0xFF) + ((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * var2);
      int var4 = Math.round((var0 >>> 16 & 0xFF) + ((var1 >>> 16 & 0xFF) - (var0 >>> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >>> 8 & 0xFF) + ((var1 >>> 8 & 0xFF) - (var0 >>> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var3 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   public static float toggleWidth(float var0) {
      return var0 * 1.48F;
   }

   public static void textCenter(float var0, float var1, float var2, String var3, int var4, int var5, float var6) {
      text(var0 - width(var3, var2, var5) * 0.5F, var1, var2, var3, var4, var5, var6);
   }

   public static void icon(RecoveredNeClass var0, String var1, float var2, float var3, float var4, int var5, float var6) {
      if (!(var6 <= 0.001F)) {
         RecoveredMfClass.text(var0.inkCenteredX(var1, var4, var2), var0.inkCenteredY(var1, var4, var3), var4, var1).font(var0).color(alpha(var5, var6)).draw();
      }
   }

   public static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private RecoveredVnClass() {
   }

   public static RecoveredNeClass font(int var0) {
      return RecoveredMzClass.forWeight(var0);
   }

   public static void textRight(float var0, float var1, float var2, String var3, int var4, int var5, float var6) {
      text(var0 - width(var3, var2, var5), var1, var2, var3, var4, var5, var6);
   }

   public static float width(String var0, float var1, int var2) {
      return var0 != null && !var0.isEmpty() ? font(var2).getWidth(var0, var1) : 0.0F;
   }

   public static float outline(float var0) {
      return Math.max(0.5F, 1.2F * var0);
   }

   public static void glass(float var0, float var1, float var2, float var3, float var4, float var5, boolean var6, float var7, float var8) {
      glass(var0, var1, var2, var3, var4, 184549375, 452984831, var5, 234881023, 654311423, var6, var7, var8);
   }

   public static void toggle(float var0, float var1, float var2, float var3, float var4, int var5, float var6) {
      if (!(var6 <= 0.001F)) {
         float var7 = clamp(var3, 0.0F, 1.0F);
         float var8 = toggleWidth(var2);
         float var9 = var2 * 0.1F;
         float var10 = var2 - var9 * 2.0F;
         int var11 = mix(318767103, 520093695, var4);
         int var12 = mix(var11, var5, var7);
         RecoveredMfClass.rect(var0, var1, var8, var2).color(alpha(var12, var6)).radius(var2 * 0.5F).draw();
         float var13 = (float)Math.sin(Math.PI * var7);
         float var14 = var10 * (1.0F + 0.28F * var13);
         float var15 = var0 + var9 + (var8 - var9 * 2.0F - var14) * var7;
         int var16 = mix(mix(1090519039, 1728053247, var4), -1, var7);
         RecoveredMfClass.rect(var15, var1 + var9, var14, var10).color(alpha(var16, var6)).radius(var10 * 0.5F).draw();
      }
   }
}
