package ru.skycore.recovered;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import ru.skycore.client.SkycoreClient;
import ru.skycore.config.ConfigManager;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.ui.hud.HudPanelStyle;

public final class RecoveredLpClass {
   private static final float MENU_SCALE = 0.5F;
   private float animatedRatio;
   private float panelWidth = 126.0F;
   private float watermarkPositionBlend;
   private float editX;
   private final InterfaceModule interfaceModule;
   private float editOpen;
   private static final float PANEL_BOTTOM_INSET = 8.0F;
   private final ConfigManager config;
   private boolean menuClosing;
   private static final float PANEL_BOTTOM_PADDING = 10.0F;
   private String editElement;
   private boolean sizeDragging;
   private final float[] watermarkToggleAnimation;
   private float editY;
   private float positionRows = 1.0F;
   private float selectorBlend;

   public boolean dismissEditorOnEscape() {
      if (this.editElement == null) {
         return false;
      }

      this.menuClosing = true;
      this.sizeDragging = false;
      return true;
   }

   private float menuY() {
      return this.editY - this.menuHeight() * (this.menuUnit() - 0.5F) * 0.5F;
   }

   private void toggle(float var1, float var2, int var3, float var4) {
      float var5 = this.menuUnit();
      float var6 = this.menuX();
      float var7 = this.menuY();
      float var8 = this.contentRight() - 14.0F;
      float var9 = var1 + labelCenter(11.0F) - 7.0F;
      RecoveredMfClass.rect(var6 + var8 * var5, var7 + var9 * var5, 14.0F * var5, 14.0F * var5).color(opacity(436207615, var4)).radius(7.0F * var5).draw();
      if (var2 > 0.001F) {
         RecoveredMfClass.rect(
               var6 + (var8 + (1.0F - var2) * 7.0F) * var5, var7 + (var9 + (1.0F - var2) * 7.0F) * var5, 14.0F * var2 * var5, 14.0F * var2 * var5
            )
            .color(opacity(var3, var4 * var2))
            .radius(7.0F * var2 * var5)
            .draw();
      }
   }

   private static float labelCenter(float var0) {
      float[] var1 = RecoveredMzClass.hudRegular().inkBounds("H", var0);
      return (var1[1] + var1[3]) * 0.5F;
   }

   private void menuLabel(String var1, float var2, float var3, float var4, int var5, int var6) {
      float var7 = this.menuItemProgress(var6);
      if (!(var7 <= 0.001F)) {
         RecoveredMfClass.text(this.menuX() + var2 * this.menuUnit(), this.menuY() + var3 * this.menuUnit(), var4 * this.menuUnit(), var1)
            .font(RecoveredMzClass.hudRegular())
            .color(opacity(var5, var7))
            .draw();
      }
   }

   private void stateLabel(boolean var1, float var2, int var3) {
      String var4 = var1 ? "On" : "Off";
      float var5 = RecoveredMzClass.hudRegular().getWidth(var4, 11.0F);
      this.menuLabel(var4, this.contentRight() - 14.0F - 6.0F - var5, var2, 11.0F, var1 ? -1426063361 : 1157627903, var3);
   }

   public boolean isVisible() {
      return this.editElement != null;
   }

   public void click(double var1, double var3) {
      this.menuClick(var1, var3);
   }

   private float positionButtonWidth(String var1) {
      return RecoveredMgClass.mc == null
         ? Math.max(32.0F, var1.length() * 5.0F + 16.0F)
         : Math.max(32.0F, RecoveredMzClass.hudRegular().getWidth(var1, 9.0F) + 16.0F);
   }

   private float menuHeight() {
      return this.panelHeight() + 8.0F;
   }

   private float menuUnit() {
      return 0.5F;
   }

   public boolean isDraggingSize() {
      return this.sizeDragging;
   }

   public boolean contains(double var1, double var3) {
      return this.inMenu(var1, var3);
   }

   private float panelHeight() {
      return this.contentBottom() + 24.0F + 10.0F;
   }

   public void releaseSize() {
      this.sizeDragging = false;
   }

   public void close() {
      this.menuClosing = true;
   }

   private String elementFor(String var1) {
      return switch (var1) {
         case "watermark" -> "Watermark";
         case "information" -> "Information";
         case "hotkeys" -> "Hotkeys";
         case "stafflist" -> "StaffList";
         case "binds" -> "Binds";
         case "hotbar" -> "Hotbar";
         case "potions" -> "Potions";
         case "cooldowns" -> "Cooldowns";
         case "staff_list" -> "StaffList";
         case "media_player" -> "MediaPlayer";
         case "armor_hud" -> "ArmorHUD";
         case "target_hud" -> "TargetHUD";
         case "notifications" -> "Notifications";
         default -> null;
      };
   }

   private float contentRight() {
      return this.panelWidth - 10.0F;
   }

   private float menuItemProgress(int var1) {
      return ease(this.editOpen);
   }

   private void setMenuScale(double var1) {
      NumberSetting var3 = this.interfaceModule.sizeSetting(this.editElement);
      if (var3 != null) {
         var3.setRatio((var1 - 10.0) / (this.contentRight() - 10.0));
         this.config.save();
      }
   }

   public RecoveredLpClass(InterfaceModule var1, ConfigManager var2) {
      this.animatedRatio = -1.0F;
      this.selectorBlend = -1.0F;
      this.watermarkPositionBlend = -1.0F;
      this.watermarkToggleAnimation = new float[]{-1.0F, -1.0F, -1.0F};
      this.interfaceModule = var1;
      this.config = var2;
   }

   private float contentBottom() {
      if ("Watermark".equals(this.editElement)) {
         return 154.0F + this.positionRows * 23.0F;
      } else {
         return !"TargetHUD".equals(this.editElement) && !"ArmorHUD".equals(this.editElement) ? 52.0F : 101.0F;
      }
   }

   public void render(float var1, int var2, int var3) {
      if (this.editElement != null) {
         Minecraft var4 = Minecraft.getInstance();
         if (this.sizeDragging) {
            this.setMenuScale((var4.mouseHandler.getScaledXPos(var4.getWindow()) - this.editX) / 0.5);
         }

         this.editOpen = this.editOpen
            + ((this.menuClosing ? 0.0F : 1.0F) - this.editOpen) * (1.0F - (float)Math.exp(-var1 * (this.menuClosing ? 10.0F : 9.0F)));
         if (this.menuClosing && this.editOpen < 0.008F) {
            this.editElement = null;
            this.menuClosing = false;
         } else {
            float var5 = this.menuUnit();
            float var6 = this.menuX();
            float var7 = this.menuY();
            int var8 = SkycoreClient.themes().accent();
            float var9 = ease(this.editOpen);
            int var10 = -855638017;
            int var11 = 0xFF000000 | var8 & 16777215;
            RecoveredMfClass.RectBuilder var12 = RecoveredMfClass.rect(var6, var7, this.panelWidth * var5, this.panelHeight() * var5)
               .color(opacity(HudPanelStyle.transparent() ? HudPanelStyle.background(1.0F) : HudPanelStyle.solidBackground(1.0F), var9))
               .radius(10.0F * var5);
            if (HudPanelStyle.blur()) {
               var12.blur(HudPanelStyle.blurRadius(var5), var9);
            }

            var12.draw();
            HudPanelStyle.drawInvertedPanel(var6, var7, this.panelWidth * var5, this.panelHeight() * var5, 10.0F * var5, var9);
            float var13 = this.contentRight();
            this.menuLabel("Edit", 10.0F, 9.0F, 11.0F, var10, 0);
            String var14 = "e";
            RecoveredNeClass var15 = RecoveredMzClass.clickGuiIcons();
            RecoveredMfClass.text(
                  var15.inkRightX(var14, 13.0F * var5, var6 + var13 * var5),
                  var15.inkCenteredY(var14, 13.0F * var5, var7 + (9.0F + labelCenter(11.0F)) * var5),
                  13.0F * var5,
                  var14
               )
               .font(var15)
               .color(opacity(var11, var9))
               .draw();
            this.menuLabel("Size", 10.0F, 27.0F, 11.0F, -1996488705, 1);
            boolean var16 = this.interfaceModule.customSizeSetting(this.editElement).get();
            String var17 = String.format(Locale.ROOT, "%.2f", this.interfaceModule.size(this.editElement));
            this.menuLabel(var17, var13 - RecoveredMzClass.hudRegular().getWidth(var17, 11.0F), 27.0F, 11.0F, var11, 1);
            float var18 = this.menuItemProgress(1);
            if (var18 > 0.001F) {
               float var19 = (float)(var16 ? this.interfaceModule.sizeSetting(this.editElement).ratio() : this.interfaceModule.globalSizeSetting().ratio());
               if (this.animatedRatio < 0.0F) {
                  this.animatedRatio = var19;
               }

               this.animatedRatio = this.animatedRatio + (var19 - this.animatedRatio) * (1.0F - (float)Math.exp(-var1 * 18.0F));
               float var20 = this.animatedRatio;
               float var21 = var13 - 10.0F;
               RecoveredMfClass.rect(var6 + 10.0F * var5, var7 + 46.0F * var5, var21 * var5, 4.0F * var5)
                  .color(opacity(436207615, var18 * var9))
                  .radius(2.0F * var5)
                  .draw();
               RecoveredMfClass.rect(var6 + 10.0F * var5, var7 + 46.0F * var5, var21 * var20 * var5, 4.0F * var5)
                  .color(opacity(var16 ? var11 : 1728053247, var18 * var9))
                  .radius(2.0F * var5)
                  .draw();
               RecoveredMfClass.rect(var6 + (6.0F + var21 * var20) * var5, var7 + 44.0F * var5, 8.0F * var5, 8.0F * var5)
                  .color(opacity(var16 ? -2500135 : 1719105399, var18 * var9))
                  .radius(4.0F * var5)
                  .draw();
            }

            float var29 = this.contentBottom() + 3.0F;
            this.menuLabel("Custom size", 10.0F, var29, 11.0F, var10, 2);
            RecoveredMfClass.rect(var6 + (var13 - 14.0F) * var5, var7 + (var29 + labelCenter(11.0F) - 7.0F) * var5, 14.0F * var5, 14.0F * var5)
               .color(opacity(var16 ? var11 : 872415231, var9))
               .radius(4.0F * var5)
               .draw();
            if ("Watermark".equals(this.editElement)) {
               String[] var30 = new String[]{"User", "FPS", "MS"};

               for (int var32 = 0; var32 < var30.length; var32++) {
                  float var22 = this.menuItemProgress(var32 + 2);
                  if (!(var22 <= 0.001F)) {
                     boolean var23 = this.interfaceModule.watermarkSetting(var30[var32]).get();
                     float var24 = 64 + var32 * 24;
                     this.menuLabel(var30[var32], 10.0F, 64 + var32 * 24, 11.0F, var10, var32 + 2);
                     float var25 = var23 ? 1.0F : 0.0F;
                     if (this.watermarkToggleAnimation[var32] < 0.0F) {
                        this.watermarkToggleAnimation[var32] = var25;
                     }

                     this.watermarkToggleAnimation[var32] = this.watermarkToggleAnimation[var32]
                        + (var25 - this.watermarkToggleAnimation[var32]) * (1.0F - (float)Math.exp(-var1 * 15.0F));
                     float var26 = this.watermarkToggleAnimation[var32];
                     this.stateLabel(var23, var24, var32 + 2);
                     this.toggle(var24, var26, var11, var9 * var22);
                  }
               }

               this.menuLabel("Position", 10.0F, 136.0F, 11.0F, var10, 5);
               ModeSetting var33 = this.interfaceModule.watermarkPositionSetting();
               List<String> var35 = var33.getModes();
               int var37 = var35.indexOf(var33.get());
               if (this.watermarkPositionBlend < 0.0F) {
                  this.watermarkPositionBlend = var37;
               }

               this.watermarkPositionBlend = this.watermarkPositionBlend + (var37 - this.watermarkPositionBlend) * (1.0F - (float)Math.exp(-var1 * 15.0F));
               float var40 = 10.0F;
               float var41 = 154.0F;

               for (int var42 = 0; var42 < var35.size(); var42++) {
                  String var27 = var35.get(var42);
                  float var28 = this.positionButtonWidth(var27);
                  if (var40 > 10.0F && var40 + var28 > this.panelWidth - 10.0F) {
                     var40 = 10.0F;
                     var41 += 23.0F;
                  }

                  RecoveredMfClass.rect(var6 + var40 * var5, var7 + var41 * var5, var28 * var5, 18.0F * var5)
                     .color(opacity(var42 == var37 ? var11 : 436207615, var9))
                     .radius(6.0F * var5)
                     .draw();
                  this.centeredText(var27, var40, var41, var28, 18.0F, 9.0F, opacity(var42 == var37 ? -16777216 : -1, var9));
                  var40 += var28 + 5.0F;
               }
            } else if ("TargetHUD".equals(this.editElement) || "ArmorHUD".equals(this.editElement)) {
               this.menuLabel("Style", 10.0F, 62.0F, 11.0F, var10, 2);
               ModeSetting var31 = "ArmorHUD".equals(this.editElement) ? this.interfaceModule.armorStyleSetting() : this.interfaceModule.targetStyleSetting();
               List<String> var34 = var31.getModes();
               int var36 = var34.indexOf(var31.get());
               if (this.selectorBlend < 0.0F) {
                  this.selectorBlend = var36;
               }

               this.selectorBlend = this.selectorBlend + (var36 - this.selectorBlend) * (1.0F - (float)Math.exp(-var1 * 15.0F));

               for (int var38 = 0; var38 < var34.size(); var38++) {
                  RecoveredMfClass.rect(var6 + (10 + var38 * 55) * var5, var7 + 81.0F * var5, 51.0F * var5, 18.0F * var5)
                     .color(opacity(436207615, var9))
                     .radius(6.0F * var5)
                     .draw();
               }

               RecoveredMfClass.rect(var6 + (10.0F + this.selectorBlend * 55.0F) * var5, var7 + 81.0F * var5, 51.0F * var5, 18.0F * var5)
                  .color(opacity(var11, var9))
                  .radius(6.0F * var5)
                  .draw();

               for (int var39 = 0; var39 < var34.size(); var39++) {
                  this.centeredText(
                     var34.get(var39),
                     10 + var39 * 55,
                     81.0F,
                     51.0F,
                     18.0F,
                     "ArmorHUD".equals(this.editElement) ? 8.0F : 11.0F,
                     opacity(var39 == var36 ? -16777216 : -1, var9)
                  );
               }
            }
         }
      }
   }

   private float menuX() {
      return this.editX - 63.0F * (this.menuUnit() - 0.5F);
   }

   private static float ease(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   public boolean scrollSize(double var1, double var3, double var5) {
      if (this.editElement != null && !this.menuClosing && !(this.editOpen < 0.85F) && var5 != 0.0 && Double.isFinite(var5)) {
         double var7 = (var1 - this.editX) / 0.5;
         double var9 = (var3 - this.editY) / 0.5;
         if (var7 < 6.0 || var7 > this.contentRight() + 4.0 || var9 < 40.0 || var9 > 56.0) {
            return false;
         }

         if (!this.interfaceModule.customSizeSetting(this.editElement).get()) {
            return false;
         }

         NumberSetting var11 = this.interfaceModule.sizeSetting(this.editElement);
         if (var11 == null) {
            return false;
         }

         var11.set(var11.get() + Math.copySign(var11.getStep(), var5));
         this.config.save();
         return true;
      } else {
         return false;
      }
   }

   private static int opacity(int var0, float var1) {
      return Math.round((var0 >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, var1))) << 24 | var0 & 16777215;
   }

   private boolean inMenu(double var1, double var3) {
      return var1 >= this.editX && var3 >= this.editY && var1 <= this.editX + this.panelWidth * 0.5F && var3 <= this.editY + this.panelHeight() * 0.5F;
   }

   public void open(String var1, double var2, double var4, int var6, int var7) {
      this.editElement = this.elementFor(var1);
      if (this.editElement != null) {
         this.panelWidth = 126.0F;
         this.positionRows = 1.0F;
         if ("Watermark".equals(this.editElement)) {
            List<String> var8 = this.interfaceModule.watermarkPositionSetting().getModes();
            float var9 = 20.0F;

            for (Object recoveredElement395 : var8) {
               String var11 = (String)recoveredElement395;
               var9 += this.positionButtonWidth(var11) + 5.0F;
            }

            this.panelWidth = Math.max(126.0F, var9 - 5.0F);
            this.panelWidth = Math.min(this.panelWidth, Math.max(70.0F, (var6 - 8.0F) / 0.5F));
            float var17 = 10.0F;

            for (Object recoveredElement403 : var8) {
               String var12 = (String)recoveredElement403;
               float var13 = this.positionButtonWidth(var12);
               if (var17 > 10.0F && var17 + var13 > this.panelWidth - 10.0F) {
                  this.positionRows++;
                  var17 = 10.0F;
               }

               var17 += var13 + 5.0F;
            }
         }

         this.editX = Math.max(2.0F, Math.min(var6 - this.panelWidth * 0.5F - 4.0F, (float)var2 + 6.0F));
         this.editY = Math.max(2.0F, Math.min(var7 - this.menuHeight() * 0.5F - 4.0F, (float)var4 + 6.0F));
         this.editOpen = 0.0F;
         this.menuClosing = false;
         this.animatedRatio = -1.0F;
         this.selectorBlend = -1.0F;
         this.watermarkPositionBlend = -1.0F;
         Arrays.fill(this.watermarkToggleAnimation, -1.0F);
      }
   }

   private void menuClick(double var1, double var3) {
      if (this.editElement != null && !(this.editOpen < 0.85F)) {
         double var5 = (var1 - this.editX) / 0.5;
         double var7 = (var3 - this.editY) / 0.5;
         if (var7 >= this.contentBottom() + 2.0F && var7 <= this.contentBottom() + 22.0F) {
            BooleanSetting var17 = this.interfaceModule.customSizeSetting(this.editElement);
            var17.set(!var17.get());
            this.config.save();
         } else if (var7 >= 43.0 && var7 <= 56.0 && this.interfaceModule.customSizeSetting(this.editElement).get()) {
            this.sizeDragging = true;
            this.setMenuScale(var5);
         } else if ("Watermark".equals(this.editElement)) {
            if (var7 >= 154.0 && var7 < 154.0F + this.positionRows * 23.0F) {
               ModeSetting var15 = this.interfaceModule.watermarkPositionSetting();
               float var18 = 10.0F;
               float var11 = 154.0F;

               for (String var13 : var15.getModes()) {
                  float var14 = this.positionButtonWidth(var13);
                  if (var18 > 10.0F && var18 + var14 > this.panelWidth - 10.0F) {
                     var18 = 10.0F;
                     var11 += 23.0F;
                  }

                  if (var5 >= var18 && var5 <= var18 + var14 && var7 >= var11 && var7 <= var11 + 18.0F) {
                     var15.set(var13);
                     this.config.save();
                     break;
                  }

                  var18 += var14 + 5.0F;
               }

               return;
            }

            String var9 = var7 >= 60.0 && var7 < 84.0 ? "User" : (var7 < 108.0 && var7 >= 84.0 ? "FPS" : (var7 >= 108.0 && var7 < 132.0 ? "MS" : null));
            if (var9 != null) {
               BooleanSetting var10 = this.interfaceModule.watermarkSetting(var9);
               var10.set(!var10.get());
               this.config.save();
            }
         } else if (("TargetHUD".equals(this.editElement) || "ArmorHUD".equals(this.editElement))
            && var7 >= 81.0
            && var7 < 99.0
            && (var5 >= 10.0 && var5 < 61.0 || var5 >= 65.0 && var5 < 116.0)) {
            ModeSetting var16 = "ArmorHUD".equals(this.editElement) ? this.interfaceModule.armorStyleSetting() : this.interfaceModule.targetStyleSetting();
            var16.set(var16.getModes().get(var5 >= 65.0 ? 1 : 0));
            this.config.save();
         }
      }
   }

   public void reset() {
      this.editElement = null;
      this.editOpen = 0.0F;
      this.sizeDragging = false;
      this.menuClosing = false;
   }

   private void centeredText(String var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      RecoveredNeClass var8 = RecoveredMzClass.hudRegular();
      float var9 = this.menuUnit();
      float var10 = var8.getWidth(var1, var6 * var9);
      RecoveredMfClass.text(
            this.menuX() + (var2 + var4 * 0.5F) * var9 - var10 * 0.5F,
            var8.inkCenteredY("H", var6 * var9, this.menuY() + (var3 + var5 * 0.5F) * var9),
            var6 * var9,
            var1
         )
         .font(var8)
         .color(var7)
         .draw();
   }
}
