package ru.skycore.ui.hud;

import net.minecraft.client.Minecraft;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.theme.ThemeManager;

public final class HudPanelStyle {
   private static final float BLUR_RADIUS = 36.0F;
   private static final float HUD_BACKGROUND_OPACITY = 0.72F;

   public static boolean invertColorsDarkTop() {
      InterfaceModule var0 = SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
      return var0 == null || var0.invertColorsDarkTop();
   }

   public static void drawInvertedPanel(float var0, float var1, float var2, float var3, float var4, float var5) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F)) {
         RecoveredMfClass.rect(var0, var1, var2, var3).color(alpha(-16777216, 0.17F * var5)).radius(var4).hudGlow(false).draw();
      }
   }

   public static boolean transparent() {
      ClickGUIModule var0 = SkycoreClient.modules().get(ClickGUIModule.class).orElse(null);
      return var0 != null && var0.style().is("Transparent");
   }

   private static int themedBlurBackground(int var0, int var1) {
      int var2 = var1 >>> 16 & 0xFF;
      int var3 = var1 >>> 8 & 0xFF;
      int var4 = var1 & 0xFF;
      int var5 = Math.max(var2, Math.max(var3, var4));
      if (var5 <= 0) {
         return var0;
      }

      float var6 = 27.0F / var5;
      int var7 = Math.round(var2 * var6);
      int var8 = Math.round(var3 * var6);
      int var9 = Math.round(var4 * var6);
      int var10 = var0 >>> 16 & 0xFF;
      int var11 = var0 >>> 8 & 0xFF;
      int var12 = var0 & 0xFF;
      var7 = Math.round(var7 * 0.8F + var10 * 0.2F);
      var8 = Math.round(var8 * 0.8F + var11 * 0.2F);
      var9 = Math.round(var9 * 0.8F + var12 * 0.2F);
      return var0 & 0xFF000000 | var7 << 16 | var8 << 8 | var9;
   }

   public static boolean blur() {
      InterfaceModule var0 = SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
      return transparent() && var0 != null && var0.blurEnabled();
   }

   private HudPanelStyle() {
   }

   public static float blurRadius(float var0) {
      return blur() ? 36.0F * var0 : 0.0F;
   }

   public static int background(float var0) {
      ThemeManager var1 = SkycoreClient.themes();
      int var2 = var1.backgroundHud();
      if (blur()) {
         var2 = themedBlurBackground(var2, var1.accent());
      }

      return alpha(var2, var0 * 0.72F);
   }

   public static void drawHeaderDivider(float var0, float var1, float var2, float var3, float var4, float var5) {
      int var6 = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
      float var7 = (float)Math.round((var0 + var4) * var6) / var6;
      float var8 = (float)Math.round((var0 + var2 - var4) * var6) / var6;
      float var9 = snapToPixel(var1 + var3);
      if (var8 > var7) {
         RecoveredMfClass.rect(var7, var9 - 1.0F / var6, var8 - var7, 1.0F / var6).color(alpha(251658239, var5)).hudGlow(false).draw();
      }
   }

   public static float snapToPixel(float var0) {
      int var1 = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
      return (float)Math.round(var0 * var1) / var1;
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * Math.max(0.0F, Math.min(1.0F, var1)));
      return var0 & 16777215 | var3 << 24;
   }

   public static int border(float var0) {
      return 0;
   }

   public static int solidBackground(float var0) {
      return alpha(-15856114, var0 * 0.72F);
   }

   public static void drawListContrast(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      if (!invertColors()) {
         RecoveredMfClass.rect(var0, var1, var2, var4).color(alpha(-16777216, 0.17F * var7)).radius(var5).hudGlow(false).draw();
      } else if (!invertColorsDarkTop() && !(var4 <= var3)) {
         float var14 = snapToPixel(var1 + var3);
         float var9 = Math.max(0.0F, var1 + var4 - var14);
         float var10 = Math.min(var5, var9);
         RecoveredMfClass.rect(var0, var14, var2, var9).color(alpha(-16777216, 0.17F * var7)).radius(0.0F, 0.0F, var10, var10).hudGlow(false).draw();
      } else {
         float var8 = Math.min(var5, var3);
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(alpha(-16777216, 0.17F * var7))
            .radius(var8, var8, var4 <= var3 ? var8 : 0.0F, var4 <= var3 ? var8 : 0.0F)
            .hudGlow(false)
            .draw();
      }

      if (var4 - var3 >= 1.0F) {
         drawHeaderDivider(var0, var1, var2, var3, var6, var7);
      }
   }

   public static boolean invertColors() {
      InterfaceModule var0 = SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
      return var0 != null && var0.invertColors();
   }
}
