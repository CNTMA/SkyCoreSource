package ru.skycore.recovered;

public final class RecoveredUjClass {
   public static final float MIN_SCALE = 0.35F;
   public static final float PANEL_PADDING = 8.0F;
   public static final float PANEL_HEIGHT = 654.0F;
   public static final float BASE_SCALE = 0.5F;
   public static final float GUI_WIDTH = 1152.0F;
   public static final float HEADER_HEIGHT = 46.0F;
   public static final float THEMES_X = 24.0F;
   public static final float PANEL_GAP = 8.0F;
   public static final float PANEL_WIDTH = 224.0F;
   public static final float MAX_SCALE = 0.75F;
   public static final float BLUR_RADIUS = 36.0F;
   public static final float MODULE_GAP = 8.0F;
   public static final float SEARCH_RADIUS = 15.0F;
   public static final float MODULE_HEADER_HEIGHT = 42.0F;
   public static final float GUI_HEIGHT = 654.0F;
   public static final float MODULE_WIDTH = 208.0F;
   public static final float SEARCH_HEIGHT = 40.0F;
   public static final float BODY_HEIGHT = 608.0F;
   public static final float SEARCH_GAP = 8.0F;
   public static final float MODULE_RADIUS = 8.0F;
   public static final float PANEL_RADIUS = 16.0F;

   public static float clampRenderFactor(float var0) {
      return !Float.isFinite(var0) ? 0.5F : Math.max(0.35F, Math.min(0.75F, var0));
   }

   public static float px(float var0, float var1) {
      return var0 * var1;
   }

   public static float panelX(int var0, float var1, int var2) {
      return var2 < 0 ? 24.0F * var1 : (var0 - 1152.0F * var1) * 0.5F + var2 * 232.0F * var1;
   }

   private RecoveredUjClass() {
   }

   public static float panelY(int var0, float var1) {
      return (var0 - (654.0F + footerHeight()) * var1) * 0.5F;
   }

   public static float fitScale(int var0, int var1, float var2) {
      float var3 = clampRenderFactor(var2);
      float var4 = Math.max(1.0F, var0 - 16.0F);
      float var5 = Math.max(1.0F, var1 - 16.0F);
      float var6 = 1664.0F;
      float var7 = Math.min(var4 / var6, var5 / (654.0F + footerHeight()));
      return Math.min(var3, var7);
   }

   public static float footerHeight() {
      return 48.0F;
   }
}
