package ru.skycore.recovered;

public final class RecoveredVoClass {
   public static final float HEADER_WIDTH = 976.0F;
   public static final float GUI_PADDING = 8.0F;
   public static final float GUI_HEIGHT = 704.0F;
   public static final float SEARCH_HEIGHT = 38.0F;
   public static final float THEMES_X = 0.0F;
   public static final float MODULE_RADIUS = 16.0F;
   public static final float SCROLL_WIDTH = 2.0F;
   public static final float MIN_SCALE = 0.35F;
   public static final float BASE_SCALE = 0.5F;
   public static final float BODY_HEIGHT = 642.0F;
   public static final float BLUR_RADIUS = 36.0F;
   public static final float GUI_WIDTH = 992.0F;
   public static final float MODULE_PADDING = 16.0F;
   public static final float MODULE_HEADER_HEIGHT = 82.0F;
   public static final float PANEL_WIDTH = 992.0F;
   public static final float AVATAR_SIZE = 30.0F;
   public static final float SEARCH_WIDTH = 192.0F;
   public static final float HEADER_BODY_GAP = 8.0F;
   public static final float GUI_RADIUS = 24.0F;
   public static final float PANEL_RADIUS = 24.0F;
   public static final float COLUMN_GAP = 8.0F;
   public static final float HEADER_ITEM_RADIUS = 16.0F;
   public static final float COLUMN_WIDTH = 316.66666F;
   public static final float MODULE_WIDTH = 316.66666F;
   public static final float PANEL_HEIGHT = 704.0F;
   public static final float PANEL_GAP = 8.0F;
   public static final float AVATAR_BOX = 38.0F;
   public static final float MODULE_GAP = 8.0F;
   public static final float BODY_WIDTH = 976.0F;
   public static final float CONTENT_WIDTH = 966.0F;
   public static final float HEADER_HEIGHT = 38.0F;
   public static final float MAX_SCALE = 0.75F;
   public static final float SEARCH_GAP = 8.0F;
   public static final float PROFILE_HEIGHT = 32.0F;
   public static final float PROFILE_GAP = 6.0F;
   public static final float CONFIG_INPUT_WIDTH = 160.0F;
   public static final float PANEL_PADDING = 8.0F;

   public static float footerHeight() {
      return 84.0F;
   }

   public static float fitScale(int var0, int var1, float var2) {
      return fitScale(var0, var1, var2, 992.0F, 704.0F);
   }

   public static float px(float var0, float var1) {
      return var0 * var1;
   }

   public static float fitScale(int var0, int var1, float var2, float var3, float var4) {
      float var5 = clampRenderFactor(var2);
      float var6 = Math.max(1.0F, var0 - 16.0F);
      float var7 = Math.max(1.0F, var1 - 16.0F);
      float var8 = Math.min(var6 / Math.max(1.0F, var3), var7 / Math.max(1.0F, var4));
      return var8 < var5 ? Math.nextDown(var8) : var5;
   }

   public static float clampRenderFactor(float var0) {
      return !Float.isFinite(var0) ? 0.5F : Math.max(0.35F, Math.min(0.75F, var0));
   }

   private RecoveredVoClass() {
   }
}
