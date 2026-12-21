package ru.skycore.recovered;

public final class RecoveredLmClass {
   private static float widestDigitKerning;
   private static RecoveredNeClass numericWidthFont;
   private static float widestDigitAdvance;

   private static void drawAnimatedDigit(float var0, float var1, float var2, String var3, int var4, float var5, RecoveredNeClass var6, float var7, float var8) {
      if (!(var5 <= 0.001F)) {
         if (var7 <= 0.001F) {
            drawDigit(var0, var1, var2, var3, var4, var5, var6);
         } else {
            float var9 = Math.min(var8 * 0.28F, var2 * 0.24F) * var7;
            float var10 = 0.32F * var7;
            drawDigit(var0, var1, var2, var3, var4, var5 * (1.0F - var10), var6);

            for (int var11 = -2; var11 <= 2; var11++) {
               if (var11 != 0) {
                  float var12 = var11 / 2.0F;
                  float var13 = (1.0F - Math.abs(var12) * 0.35F) / 2.8F;
                  drawDigit(var0 + var12 * var9 * 0.22F, var1 + var12 * var9, var2, var3, var4, var5 * var10 * var13, var6);
               }
            }
         }
      }
   }

   public static void renderLeft(
      float var0,
      float var1,
      float var2,
      String var3,
      String var4,
      long var5,
      long var7,
      long var9,
      int var11,
      float var12,
      RecoveredNeClass var13,
      float var14,
      boolean var15
   ) {
      render(false, var0, var1, var2, var3, var4, var5, var7, var9, var11, var12, var13, var14, var15);
   }

   private static void drawDigit(float var0, float var1, float var2, String var3, int var4, float var5, RecoveredNeClass var6) {
      if (!(var5 <= 0.001F)) {
         int var7 = var4 >>> 24 & 0xFF;
         int var8 = var4 & 16777215 | Math.round(var7 * clamp(var5, 0.0F, 1.0F)) << 24;
         RecoveredMfClass.text(var0, var1, var2, var3).font(var6).color(var8).draw();
      }
   }

   private RecoveredLmClass() {
   }

   public static float width(String var0, float var1, int var2) {
      return RecoveredMzClass.hudRegular().getWidth(var0, var1);
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public static float slotWidth(String var0, String var1, float var2, RecoveredNeClass var3, long var4, long var6, long var8, boolean var10) {
      if (!isTransitioning(var0, var1, var4, var6, var8)) {
         return var3.getWidth(var1, var2);
      }

      float var11 = progress(var4, var6, var8, var10);
      float var12 = var3.getWidth(var0, var2);
      return var12 + (var3.getWidth(var1, var2) - var12) * var11;
   }

   private static float digitX(RecoveredNeClass var0, String var1, int var2, float var3, float var4, boolean var5) {
      float var6 = var5 ? var3 - var0.getWidth(var1, var4) : var3;
      float var7 = var0.getWidth(var1.substring(0, var2), var4);
      float var8 = var2 > 0 ? var0.kerningAdvance(var1.charAt(var2 - 1), var1.charAt(var2)) * var4 : 0.0F;
      return var6 + var7 + var8;
   }

   public static float fixedNumericSlotWidth(String var0, String var1, float var2) {
      RecoveredNeClass var3 = RecoveredMzClass.hudRegular();
      if (numericWidthFont != var3) {
         float var4 = 0.0F;
         float var5 = 0.0F;

         for (int var6 = 48; var6 <= 57; var6++) {
            var4 = Math.max(var4, var3.glyph(var6).advance());

            for (int var7 = 48; var7 <= 57; var7++) {
               var5 = Math.max(var5, var3.kerningAdvance(var6, var7));
            }
         }

         numericWidthFont = var3;
         widestDigitAdvance = var4;
         widestDigitKerning = var5;
      }

      int var11 = Math.max(var0.length(), var1.length());
      return var2 * (var11 * widestDigitAdvance + Math.max(0, var11 - 1) * widestDigitKerning);
   }

   private static float progress(long var0, long var2, long var4, boolean var6) {
      float var7 = clamp((float)(var2 - var0) / ((float)var4 * 1000000.0F), 0.0F, 1.0F);
      float var8 = 1.0F - var7;
      return var6 ? 1.0F - var8 * var8 * var8 : var7;
   }

   public static float slotWidth(String var0, String var1, float var2, int var3, long var4, long var6, long var8, boolean var10) {
      return slotWidth(var0, var1, var2, RecoveredMzClass.hudRegular(), var4, var6, var8, var10);
   }

   public static void renderLeft(
      float var0,
      float var1,
      float var2,
      String var3,
      String var4,
      long var5,
      long var7,
      long var9,
      int var11,
      float var12,
      int var13,
      float var14,
      boolean var15
   ) {
      renderLeft(var0, var1, var2, var3, var4, var5, var7, var9, var11, var12, RecoveredMzClass.hudRegular(), var14, var15);
   }

   private static void render(
      boolean var0,
      float var1,
      float var2,
      float var3,
      String var4,
      String var5,
      long var6,
      long var8,
      long var10,
      int var12,
      float var13,
      RecoveredNeClass var14,
      float var15,
      boolean var16
   ) {
      boolean var17 = isTransitioning(var4, var5, var6, var8, var10);
      float var18 = var17 ? progress(var6, var8, var10, var16) : 1.0F;
      float var19 = var17 ? clamp((float)(var8 - var6) / ((float)var10 * 1000000.0F), 0.0F, 1.0F) : 1.0F;
      float var20 = var17 ? 1.0F - smoothstep(0.7F, 1.0F, var19) : 0.0F;
      float var21 = smoothstep(0.0F, 1.0F, var19);
      int var22 = var17 ? Math.max(var4.length(), var5.length()) : var5.length();
      if (var22 != 0) {
         float var23 = var14.getWidth(var4, var3);
         float var24 = var14.getWidth(var5, var3);
         float var25 = var0 ? var1 - Math.max(var23, var24) - 2.0F : var1 - 2.0F;
         RecoveredMfClass.pushScissor(var25, var2 - var15 - 2.0F, Math.max(var23, var24) + 4.0F, var3 + var15 * 2.0F + 4.0F);

         try {
            for (int var26 = 0; var26 < var22; var26++) {
               int var27 = var4.length() - 1 - var26;
               int var28 = var5.length() - 1 - var26;
               String var29 = var27 >= 0 ? var4.substring(var27, var27 + 1) : "";
               String var30 = var28 >= 0 ? var5.substring(var28, var28 + 1) : "";
               float var31 = var27 >= 0 ? digitX(var14, var4, var27, var1, var3, var0) : digitX(var14, var5, var28, var1, var3, var0);
               float var32 = var28 >= 0 ? digitX(var14, var5, var28, var1, var3, var0) : var31;
               float var33 = var31 + (var32 - var31) * var18;
               if (var17 && !var29.equals(var30)) {
                  if (!var29.isEmpty()) {
                     drawAnimatedDigit(var33, var2 - var15 * var18, var3, var29, var12, var13 * (1.0F - var21), var14, var20, var15);
                  }

                  if (!var30.isEmpty()) {
                     drawAnimatedDigit(var33, var2 + var15 * (1.0F - var18), var3, var30, var12, var13 * var21, var14, var20, var15);
                  }
               } else if (!var30.isEmpty()) {
                  drawDigit(var33, var2, var3, var30, var12, var13, var14);
               }
            }
         } finally {
            RecoveredMfClass.popScissor();
         }
      }
   }

   private static float smoothstep(float var0, float var1, float var2) {
      float var3 = clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   public static void renderRight(
      float var0,
      float var1,
      float var2,
      String var3,
      String var4,
      long var5,
      long var7,
      long var9,
      int var11,
      float var12,
      int var13,
      float var14,
      boolean var15
   ) {
      render(true, var0, var1, var2, var3, var4, var5, var7, var9, var11, var12, RecoveredMzClass.hudRegular(), var14, var15);
   }

   private static boolean isTransitioning(String var0, String var1, long var2, long var4, long var6) {
      return !var0.equals(var1) && var2 > 0L && var6 > 0L && var4 >= var2 && var4 - var2 < var6 * 1000000L;
   }
}
