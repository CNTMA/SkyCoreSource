package ru.skycore.ui.hud;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class InformationHud {
   private static final float TEXT_SIZE = 9.5F;
   private final DraggableElement draggable = new DraggableElement("information", 0.03F, 0.12F);
   private static final float ICON_SIZE = 10.0F;
   private static final float BADGE_CONTENT_GAP = 7.0F;
   private static final String SEPARATOR = "*";
   private static final float RADIUS = 12.0F;
   private static final float HEIGHT = 26.0F;
   private static final float PAD_RIGHT = 7.5F;
   private static final float ICON_TEXT_GAP = 3.0F;
   private static final float SECTION_GAP = 4.0F;
   private static final float SEPARATOR_GAP = 5.5F;
   private static final float BADGE_WIDTH = 25.0F;

   public InformationHud() {
   }

   private static float drawSeparator(float var0, float var1, float var2, int var3) {
      RecoveredMfClass.text(var0, var1 + 1.5F * (var2 / 9.5F), var2, "*").font(RecoveredMzClass.hudRegular()).color(var3).draw();
      return var0 + RecoveredMzClass.hudRegular().getWidth("*", var2);
   }

   private static void drawBlock(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      if (HudPanelStyle.transparent()) {
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(shade(HudPanelStyle.background(1.0F), var6))
            .radius(var4)
            .hudGlow(false)
            .hudPanel(var5, 1.0F)
            .blur(HudPanelStyle.blurRadius(var5), 1.0F)
            .draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, 1.0F);
      } else {
         RecoveredMfClass.rect(var0, var1, var2, var3)
            .color(shade(HudPanelStyle.solidBackground(1.0F), var6))
            .radius(var4)
            .hudGlow(false)
            .hudPanel(var5, 1.0F)
            .draw();
         HudPanelStyle.drawInvertedPanel(var0, var1, var2, var3, var4, 1.0F);
      }
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private static float drawSegment(float var0, float var1, float var2, String var3, int var4) {
      RecoveredMfClass.text(var0, var1, var2, var3).font(RecoveredMzClass.hudRegular()).color(var4).draw();
      return var0 + RecoveredMzClass.hudRegular().getWidth(var3, var2);
   }

   private static String formatBps(double var0) {
      return Double.isFinite(var0) && !(var0 < 0.0) ? String.format(Locale.ROOT, "%.1f", var0) : "0.0";
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   private static int shade(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var4 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var5 = Math.round((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   public void render(float var1, float var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      LocalPlayer var5 = var4.player;
      if (var5 == null) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         ThemeManager var6 = SkycoreClient.themes();
         var2 = clamp(var2, 0.0F, 1.0F);
         int var7 = var5.blockPosition().getX();
         int var8 = var5.blockPosition().getY();
         int var9 = var5.blockPosition().getZ();
         String var10 = Integer.toString(var7);
         String var11 = Integer.toString(var8);
         String var12 = Integer.toString(var9);
         double var13 = var5.getX() - var5.xOld;
         double var15 = var5.getY() - var5.yOld;
         double var17 = var5.getZ() - var5.zOld;
         double var19 = Math.sqrt(var13 * var13 + var15 * var15 + var17 * var17) * 20.0;
         String var21 = formatBps(var19);
         float var22 = 26.0F * var1;
         float var23 = 10.0F * var1;
         float var24 = 9.5F * var1;
         float var25 = 25.0F * var1;
         float var26 = 7.5F * var1;
         float var27 = 3.0F * var1;
         float var28 = (HudPanelStyle.invertColors() ? 32.0F : 21.0F) * var1;
         float var29 = 4.0F * var1;
         float var30 = 5.5F * var1;
         float var31 = RecoveredMzClass.hudRegular().getWidth(var10, var24);
         float var32 = RecoveredMzClass.hudRegular().getWidth(var11, var24);
         float var33 = RecoveredMzClass.hudRegular().getWidth(var12, var24);
         float var34 = RecoveredMzClass.hudRegular().getWidth("x", var24);
         float var35 = RecoveredMzClass.hudRegular().getWidth("*", var24);
         float var36 = var29 + var30 + var35;
         float var37 = var31 + var34 + var32 + var34 + var33 + var34 + 2.0F * RecoveredMzClass.hudRegular().getWidth("  ", var24);
         float var38 = RecoveredMzClass.hudRegular().getWidth(var21, var24);
         float var39 = RecoveredMzClass.hudRegular().getWidth("bps", var24);
         float var40 = var38 + var39;
         float var41 = RecoveredMzClass.clickGuiIcons().getWidth("d", var23);
         float var42 = var28 + var37 + var36 + var41 + var27 + var40 + var26;
         this.draggable.setBounds(var42, var22);
         float var43 = this.draggable.x();
         float var44 = this.draggable.y();
         drawBlock(var43, var44, var42, var22, 13.0F * var1, var1, var2);
         int var45 = shade(var6.accent(), var2);
         byte var46 = -1;
         int var47 = shade(alpha(-1, 0.25F), var2);
         int var48 = alpha(-1, 0.1F * var2);
         float var49 = 13.0F * var1;
         if (HudPanelStyle.invertColors()) {
            RecoveredMfClass.rect(var43 + 0.7F * var1, var44 + 0.7F * var1, var25 - 0.7F * var1, var22 - 1.4F * var1)
               .color(alpha(-1, 0.025F * var2))
               .radius(Math.max(0.0F, var49 - var1))
               .hudGlow(false)
               .draw();
         }

         float var50 = var44 + var22 * 0.5F;
         float var51 = RecoveredMzClass.hudRegular().inkCenteredY("0", var24, var50);
         float var52 = var43 + var28;
         RecoveredMfClass.text(
               RecoveredMzClass.clickGuiIcons().inkCenteredX("e", var23, var43 + var25 * 0.5F),
               RecoveredMzClass.clickGuiIcons().inkCenteredY("e", var23, var50),
               var23,
               "e"
            )
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var45)
            .draw();
         var52 = drawSegment(var52, var51, var24, var10, var46);
         var52 = drawSegment(var52, var51, var24, "x", var47);
         var52 += RecoveredMzClass.hudRegular().getWidth("  ", var24);
         var52 = drawSegment(var52, var51, var24, var11, var46);
         var52 = drawSegment(var52, var51, var24, "y", var47);
         var52 += RecoveredMzClass.hudRegular().getWidth("  ", var24);
         var52 = drawSegment(var52, var51, var24, var12, var46);
         var52 = drawSegment(var52, var51, var24, "z", var47);
         var52 += var29;
         var52 = drawSeparator(var52, var51, var24, var48) + var30;
         RecoveredMfClass.text(var52, RecoveredMzClass.clickGuiIcons().inkCenteredY("d", var23, var50), var23, "d")
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var45)
            .draw();
         var52 += var41 + var27;
         var52 = drawSegment(var52, var51, var24, var21, var46);
         drawSegment(var52, var51, var24, "bps", var47);
      }
   }
}
