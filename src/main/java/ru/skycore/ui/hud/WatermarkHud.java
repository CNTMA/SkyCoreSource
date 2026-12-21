package ru.skycore.ui.hud;

import com.adl.nativeprotect.User;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredLmClass;
import ru.skycore.recovered.RecoveredMcClass;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredPkClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class WatermarkHud {
   private long fpsTransitionAt;
   private final DraggableElement draggable = new DraggableElement("watermark", 0.0065F, 0.0115F).movable(false);
   private static final float OUTER_LEFT = 0.0F;
   private static final float AVATAR_SIZE = 13.0F;
   private static final float HEIGHT = 26.0F;
   private static final float LOGO_AVATAR_GAP = 7.0F;
   private int displayedPing;
   private int previousFps;
   private static final long VALUE_TRANSITION_MS = 280L;
   private static final float LOGO_BADGE_WIDTH = 25.0F;
   private long lastFpsSampleAt;
   private static final Identifier AVATAR = RecoveredPkClass.TEXTURE;
   private long pingTransitionAt;
   private static final float VALUE_GAP = 0.0F;
   private long lastPingSampleAt;
   private static final float ICON_SIZE = 9.0F;
   private static final String SEPARATOR = "*";
   private int previousPing;
   private static final float RADIUS = 12.0F;
   private static final float SECOND_ROW_GAP = 4.0F;
   private static final float LOGO_SIZE = 12.0F;
   public static final String LOGO_GLYPH = "a";
   private static final float ICON_TEXT_GAP = 3.0F;
   private static final long PING_SAMPLE_MS = 5000L;
   private static final float SEPARATOR_TEXT_GAP = 5.5F;
   private static final long FPS_SAMPLE_MS = 1500L;
   private int displayedFps;
   private static final float OUTER_RIGHT = 5.0F;
   private static final float TEXT_SIZE = 9.5F;
   private static final float SECTION_GAP = 4.0F;

   public WatermarkHud() {
   }

   public static String displayUsername() {
      String var0 = User.getInstance().profile("username");
      return var0 != null && !var0.isBlank() ? var0.trim() : "Unknown";
   }

   private void updateFps(Minecraft var1) {
      long var2 = System.nanoTime();
      long var4 = var2 / 1000000L;
      if (this.lastFpsSampleAt == 0L || var4 - this.lastFpsSampleAt >= 1500L) {
         int var6 = Math.max(0, var1.getFps());
         if (this.lastFpsSampleAt == 0L) {
            this.displayedFps = var6;
            this.previousFps = var6;
         } else if (var6 != this.displayedFps) {
            this.previousFps = this.displayedFps;
            this.displayedFps = var6;
            this.fpsTransitionAt = var2;
         }

         this.lastFpsSampleAt = var4;
      }
   }

   private static String[] splitServerAddress(String var0) {
      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      if (var1.startsWith("[") && var1.contains("]")) {
         return new String[]{"", var1, ""};
      }

      var1 = var1.replaceFirst(":\\d+$", "");
      String[] var2 = var1.split("\\.");
      if (var2.length < 2) {
         return new String[]{"", var1, ""};
      }

      int var3 = var2.length - 2;
      String var4 = var3 == 0 ? "" : String.join(".", Arrays.copyOfRange(var2, 0, var3)) + ".";
      return new String[]{var4, var2[var3], "." + var2[var2.length - 1]};
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private void drawSeparator(float var1, float var2, float var3, int var4) {
      RecoveredMfClass.text(var1, var2 + 1.5F * (var3 / 9.5F), var3, "*").font(RecoveredMzClass.hudRegular()).color(var4).draw();
   }

   private void drawBackground(float var1, float var2, float var3, float var4, float var5, float var6, float var7, boolean var8) {
      if (var8) {
         RecoveredMfClass.rect(var1, var2, var3 + 2.0F, var4)
            .color(shade(HudPanelStyle.background(1.0F), var7))
            .radius(var5)
            .hudGlow(false)
            .hudPanel(var6, 1.0F)
            .blur(HudPanelStyle.blurRadius(var6), 1.0F)
            .draw();
         HudPanelStyle.drawInvertedPanel(var1, var2, var3 + 2.0F, var4, var5, 1.0F);
      } else {
         RecoveredMfClass.rect(var1, var2, var3, var4)
            .color(shade(HudPanelStyle.solidBackground(1.0F), var7))
            .radius(var5)
            .hudGlow(false)
            .hudPanel(var6, 1.0F)
            .draw();
         HudPanelStyle.drawInvertedPanel(var1, var2, var3, var4, var5, 1.0F);
      }
   }

   public void render(float var1) {
      this.render(var1, 1.0F);
   }

   public void render(float var1, float var2) {
      Minecraft var3 = Minecraft.getInstance();
      ThemeManager var4 = SkycoreClient.themes();
      var2 = clamp(var2, 0.0F, 1.0F);
      this.updateFps(var3);
      this.updatePing(var3);
      String var5 = displayUsername();
      String var6 = Integer.toString(this.displayedFps);
      String var7 = Integer.toString(this.previousFps);
      String var8 = Integer.toString(this.displayedPing);
      String var9 = Integer.toString(this.previousPing);
      float var10 = 26.0F * var1;
      float var11 = 13.0F * var1;
      float var12 = 12.0F * var1;
      float var13 = 9.0F * var1;
      float var14 = 9.5F * var1;
      float var15 = 4.0F * var1;
      float var16 = (HudPanelStyle.invertColors() ? 7.0F : 3.0F) * var1;
      float var17 = 5.5F * var1;
      float var18 = 3.0F * var1;
      float var19 = RecoveredMzClass.hudRegular().getWidth("*", var14);
      float var20 = 25.0F * var1;
      float var21 = 13.0F * var1;
      float var22 = 0.0F * var1;
      float var23 = 0.0F * var1;
      float var24 = 5.0F * var1;
      float var25 = var21;
      float var26 = RecoveredMzClass.clickGuiIcons().getWidth("g", var13);
      float var27 = RecoveredMzClass.clickGuiIcons().getWidth("k", var13);
      float var28 = RecoveredMzClass.hudRegular().getWidth(var5, var14);
      long var29 = System.nanoTime();
      float var31 = RecoveredLmClass.slotWidth(var7, var6, var14, 500, this.fpsTransitionAt, var29, 280L, true);
      float var32 = Math.max(RecoveredMzClass.hudRegular().getWidth(var7, var14), RecoveredMzClass.hudRegular().getWidth(var6, var14));
      float var33 = 0.0F * var1;
      float var34 = RecoveredLmClass.slotWidth(var9, var8, var14, 500, this.pingTransitionAt, var29, 280L, true);
      float var35 = RecoveredMzClass.hudRegular().getWidth("Fps", var14);
      float var36 = RecoveredMzClass.hudRegular().getWidth("Ms", var14);
      InterfaceModule var37 = SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
      int var38 = var37 != null && !var37.showWatermarkUser() ? 0 : 1;
      int var39 = var37 != null && !var37.showWatermarkFps() ? 0 : 1;
      int var40 = var37 != null && !var37.showWatermarkPing() ? 0 : 1;
      float var41 = var23
         + var20
         + (var38 != 0 ? var16 + var25 + var18 + var28 : 0.0F)
         + (var39 != 0 ? var15 + (var38 != 0 ? var17 + var19 : 0.0F) + var26 + var18 + var31 + var33 + var35 : 0.0F)
         + (var40 != 0 ? var15 + (var38 == 0 && var39 == 0 ? 0.0F : var17 + var19) + var27 + var18 + var34 + var22 + var36 : 0.0F)
         + var24;
      String var42 = var3.getCurrentServer() == null ? null : var3.getCurrentServer().ip;
      int var43 = var3.level != null ? 1 : 0;
      String[] var44 = var42 != null && !var42.isBlank() ? splitServerAddress(var42) : new String[]{"", "Singleplayer", ""};
      float var45 = RecoveredMzClass.clickGuiIcons().getWidth("k", var13);
      float var46 = RecoveredMzClass.hudRegular().getWidth(var44[0], var14);
      float var47 = RecoveredMzClass.hudRegular().getWidth(var44[1], var14);
      float var48 = RecoveredMzClass.hudRegular().getWidth(var44[2], var14);
      float var49 = var43 != 0 ? Math.min(20.0F, var3.level.tickRateManager().tickrate()) : 20.0F;
      String var50 = String.format(Locale.ROOT, "%.1f", var49);
      float var51 = RecoveredMzClass.hudRegular().getWidth(var50, var14);
      float var52 = RecoveredMzClass.hudRegular().getWidth("Tps", var14);
      float var53 = var20 + var16 + var46 + var47 + var48 + var15 + var19 + var17 + var45 + var18 + var51 + var52 + var24;
      boolean var54 = HudPanelStyle.transparent();
      float var55 = var54 ? 2.0F : 0.0F;
      float var56 = Math.max(var41, var43 != 0 ? var53 : 0.0F) + var55;
      float var57 = var10 + (var43 != 0 ? 4.0F * var1 + var10 : 0.0F);
      float var58 = var3.getWindow().getGuiScaledWidth();
      float var59 = this.draggable.defaultNormalizedX() * Math.max(0.0F, var58 - var56) + 3.0F * var1;
      float var60 = Math.max(0.0F, var3.getWindow().getGuiScaledHeight() - var57);
      float var61 = Math.min(var60, this.draggable.defaultNormalizedY() * var60 + 3.0F * var1);
      RecoveredMcClass var62 = RecoveredMcClass.fromMode(var37 == null ? "Left" : var37.watermarkPositionSetting().get());
      float var63 = var62.x(var58, var41 + var55, var59);
      float var64 = var62.x(var58, var53 + var55, var59);
      float var65 = var61 + var10 + 4.0F * var1;
      this.draggable.setBounds(var56, var57);
      this.draggable.setPosition(var62.x(var58, var56, var59), var61);
      this.drawBackground(var63, var61, var41, var10, var11, var1, var2, var54);
      int var66 = shade(var4.accent(), var2);
      byte var67 = -1;
      int var68 = shade(alpha(-1, 0.25F), var2);
      int var69 = alpha(-1, 0.1F * var2);
      float var70 = var61 + var10 * 0.5F;
      float var71 = var70 - var14 * 0.43F - 1.2F * var1;
      float var72 = var71;
      float var73 = var63 + var23;
      if (HudPanelStyle.invertColors()) {
         RecoveredMfClass.rect(var63 + 0.7F * var1, var61 + 0.7F * var1, var20 - 0.7F * var1, var10 - 1.4F * var1)
            .color(alpha(-1, 0.025F * var2))
            .radius(Math.max(0.0F, var11 - var1))
            .hudGlow(false)
            .draw();
      }

      RecoveredMfClass.text(
            RecoveredMzClass.watermarkLogo().inkCenteredX("a", var12, var73 + var20 * 0.5F),
            RecoveredMzClass.watermarkLogo().inkCenteredY("a", var12, var70),
            var12,
            "a"
         )
         .font(RecoveredMzClass.watermarkLogo())
         .color(var66)
         .draw();
      var73 += var20;
      if (var38 != 0) {
         var73 += var16;
         RecoveredMfClass.texture(var73, var70 - var21 * 0.5F, var21, var21, AVATAR).radius(var21 * 0.5F).draw();
         var73 += var25 + var18;
         RecoveredMfClass.text(var73, var71, var14, var5).font(RecoveredMzClass.hudRegular()).color(var67).draw();
         var73 += var28;
      }

      if (var39 != 0) {
         var73 += var15;
         if (var38 != 0) {
            this.drawSeparator(var73, var72, var14, var69);
            var73 += var19 + var17;
         }

         RecoveredMfClass.text(var73, RecoveredMzClass.clickGuiIcons().inkCenteredY("g", var13, var70), var13, "g")
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var66)
            .draw();
         var73 += var26 + var18;
         RecoveredMfClass.pushScissor(var73 - 2.0F * var1, var61, var32 + 4.0F * var1, var10);

         try {
            RecoveredLmClass.renderLeft(var73, var71, var14, var7, var6, this.fpsTransitionAt, var29, 280L, var67, 1.0F, 500, var14 * 0.85F, true);
         } finally {
            RecoveredMfClass.popScissor();
         }

         var73 += var31 + var33;
         RecoveredMfClass.text(var73, var71, var14, "Fps").font(RecoveredMzClass.hudRegular()).color(var68).draw();
         var73 += var35;
      }

      if (var40 != 0) {
         var73 += var15;
         if (var38 != 0 || var39 != 0) {
            this.drawSeparator(var73, var72, var14, var69);
            var73 += var19 + var17;
         }

         RecoveredMfClass.text(var73, RecoveredMzClass.clickGuiIcons().inkCenteredY("k", var13, var70), var13, "k")
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var66)
            .draw();
         var73 += var27 + var18;
         RecoveredMfClass.pushScissor(var73 - 2.0F * var1, var61, var34 + 4.0F * var1, var10);

         try {
            RecoveredLmClass.renderLeft(var73, var71, var14, var9, var8, this.pingTransitionAt, var29, 280L, var67, 1.0F, 500, var14 * 0.85F, true);
         } finally {
            RecoveredMfClass.popScissor();
         }

         var73 += var34 + var22;
         RecoveredMfClass.text(var73, var71, var14, "Ms").font(RecoveredMzClass.hudRegular()).color(var68).draw();
      }

      if (var43 != 0) {
         this.drawBackground(var64, var65, var53, var10, var11, var1, var2, var54);
         if (HudPanelStyle.invertColors()) {
            RecoveredMfClass.rect(var64 + 0.7F * var1, var65 + 0.7F * var1, var20 - 0.7F * var1, var10 - 1.4F * var1)
               .color(alpha(-1, 0.025F * var2))
               .radius(Math.max(0.0F, var11 - var1))
               .hudGlow(false)
               .draw();
         }

         float var74 = var64 + var20;
         float var75 = var65 + var71 - var61;
         RecoveredMfClass.text(
               RecoveredMzClass.clickGuiIcons().inkCenteredX("h", var13, var64 + var20 * 0.5F),
               RecoveredMzClass.clickGuiIcons().inkCenteredY("h", var13, var65 + var10 * 0.5F),
               var13,
               "h"
            )
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var66)
            .draw();
         var74 += var16;
         RecoveredMfClass.text(var74, var75, var14, var44[0]).font(RecoveredMzClass.hudRegular()).color(var68).draw();
         var74 += var46;
         RecoveredMfClass.text(var74, var75, var14, var44[1]).font(RecoveredMzClass.hudRegular()).color(var67).draw();
         var74 += var47;
         RecoveredMfClass.text(var74, var75, var14, var44[2]).font(RecoveredMzClass.hudRegular()).color(var68).draw();
         var74 += var48 + var15;
         this.drawSeparator(var74, var75, var14, var69);
         var74 += var19 + var17;
         RecoveredMfClass.text(var74, RecoveredMzClass.clickGuiIcons().inkCenteredY("m", var13, var65 + var10 * 0.5F), var13, "m")
            .font(RecoveredMzClass.clickGuiIcons())
            .color(var66)
            .draw();
         var74 += var45 + var18;
         RecoveredMfClass.text(var74, var75, var14, var50).font(RecoveredMzClass.hudRegular()).color(var67).draw();
         var74 += var51;
         RecoveredMfClass.text(var74, var75, var14, "Tps").font(RecoveredMzClass.hudRegular()).color(var68).draw();
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static int shade(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var4 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var5 = Math.round((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private void updatePing(Minecraft var1) {
      long var2 = System.nanoTime();
      long var4 = var2 / 1000000L;
      if (this.lastPingSampleAt == 0L || var4 - this.lastPingSampleAt >= 5000L) {
         int var6 = 0;
         if (var1.player != null && var1.player.connection != null) {
            PlayerInfo var7 = var1.player.connection.getPlayerInfo(var1.player.getUUID());
            if (var7 != null) {
               var6 = Math.max(0, var7.getLatency());
            }
         }

         if (this.lastPingSampleAt == 0L) {
            this.displayedPing = var6;
            this.previousPing = var6;
         } else if (var6 != this.displayedPing) {
            this.previousPing = this.displayedPing;
            this.displayedPing = var6;
            this.pingTransitionAt = var2;
         }

         this.lastPingSampleAt = var4;
      }
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }
}
