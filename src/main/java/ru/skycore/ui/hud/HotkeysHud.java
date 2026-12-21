package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import ru.skycore.client.SkycoreClient;
import ru.skycore.input.KeyInput;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredUhClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class HotkeysHud {
   public static final float ROW_PITCH = 15.0F;
   private final Map<Module, HotkeysHud.RowState> rows;
   private static final float KEY_CHIP_HEIGHT = 14.0F;
   private static final float VISIBILITY_BASE = 1.0E-5F;
   public static final float RADIUS = 10.0F;
   public static final float ROW_HEIGHT = 10.0F;
   public static final float HEADER_HEIGHT = 25.0F;
   private static final float HEADER_ICON_SIZE = 10.0F;
   private static final float KEY_ICON_SIZE = 7.0F;
   private static final float KEY_LEFT_PAD = 4.0F;
   private static final float ROW_TEXT_SIZE = 9.5F;
   private float visualWidth;
   private static final float ROW_ICON_GAP = 3.0F;
   private static final float ROW_ICON_SIZE = 8.0F;
   private float visibilityProgress;
   public static final float BODY_PAD_Y = 6.0F;
   public static final float MIN_WIDTH = 112.0F;
   private long lastFrameAt;
   private static final float KEY_CHIP_RADIUS = 7.0F;
   private static final float KEY_CHIP_MIN_WIDTH = 0.0F;
   private static final float BODY_REVEAL_BASE = 8.0E-5F;
   private static final float HEADER_TEXT_SIZE = 9.5F;
   private static final float KEY_TEXT_SIZE = 9.5F;
   public static final float PAD_X = 8.0F;
   private static final float KEY_RIGHT_PAD = 4.0F;
   private static final float MOTION_BASE = 4.0E-6F;
   private float visualBodyHeight;
   private static final float KEY_ICON_GAP = 2.0F;
   private final DraggableElement draggable = new DraggableElement("hotkeys", 0.0065F, 0.075F);

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = clamp((float)(var1 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastFrameAt = var1;
      return var3;
   }

   public static void drawPanel(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      if (HudPanelStyle.transparent()) {
         RecoveredMfClass.rect(var0, var1, var2, var4)
            .color(shade(HudPanelStyle.background(var8), var7))
            .radius(var5)
            .hudGlow(false)
            .hudPanel(var6, var8)
            .blur(HudPanelStyle.blurRadius(var6), var8)
            .draw();
      } else {
         RecoveredMfClass.rect(var0, var1, var2, var4)
            .color(shade(HudPanelStyle.solidBackground(var8), var7))
            .radius(var5)
            .hudGlow(false)
            .hudPanel(var6, var8)
            .draw();
      }

      HudPanelStyle.drawListContrast(var0, var1, var2, var3, var4, var5, var6, var8);
   }

   private void syncRows(List<Module> var1, float var2) {
      for (HotkeysHud.RowState var4 : this.rows.values()) {
         var4.target = false;
      }

      int var11 = 0;

      for (Module var5 : var1) {
         int var6 = var5.isEnabled() && var5.getKeyBind() != -1 ? 1 : 0;
         HotkeysHud.RowState var7 = this.rows.get(var5);
         if (var6 != 0) {
            if (var7 == null) {
               var7 = new HotkeysHud.RowState(var11);
               this.rows.put(var5, var7);
            }

            var7.target = true;
            var7.targetIndex = var11++;
         }
      }

      Iterator<Entry<Module, HotkeysHud.RowState>> var13 = this.rows.entrySet().iterator();

      while (var13.hasNext()) {
         HotkeysHud.RowState var14 = var13.next().getValue();
         var14.progress = approach(var14.progress, var14.target ? 1.0F : 0.0F, var2, 4.0E-6F);
         var14.visualIndex = approach(var14.visualIndex, var14.targetIndex, var2, 3.0E-5F);
         if (!var14.target && var14.progress < 0.005F) {
            var13.remove();
         }
      }
   }

   private float targetWidth(List<Module> var1, float var2, boolean var3) {
      float var4 = 23.0F * var2
         + RecoveredMzClass.sfRoundedSemibold().getWidth("Keybinds", 9.5F * var2)
         + 8.0F * var2
         + RecoveredMzClass.csGuiIcons().getWidth("\ue004", 10.0F * var2);
      float var5 = Math.max(112.0F * var2, var4);

      for (Module var7 : var1) {
         HotkeysHud.RowState var8 = this.rows.get(var7);
         if (var8 != null && var8.target) {
            String var9 = KeyInput.name(var7.getKeyBind());
            float var10 = 9.5F * var2;
            float var11 = RecoveredMzClass.hudRegular().getWidth(var9, var10);
            float var12 = var3 ? RecoveredMzClass.clickGuiIcons().getWidth(RecoveredUhClass.category(var7.getCategory()), 8.0F * var2) + 3.0F * var2 : 0.0F;
            float var13 = 16.0F * var2 + var12 + RecoveredMzClass.hudRegular().getWidth(var7.getName(), 9.5F * var2) + 6.0F * var2 + var11;
            var5 = Math.max(var5, var13);
         }
      }

      return var5;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public void render(float var1, float var2, List<Module> var3, boolean var4, boolean var5) {
      ThemeManager var6 = SkycoreClient.themes();
      float var7 = this.deltaSeconds();
      boolean var8 = var3.stream().anyMatch(var0 -> var0.isEnabled() && var0.getKeyBind() != -1);
      this.syncRows(var3, var7);
      List<Module> var9 = this.orderedRows(var3);
      int var10 = !var4 && !var8 ? 0 : 1;
      this.visibilityProgress = approach(this.visibilityProgress, var10 != 0 ? 1.0F : 0.0F, var7, 1.0E-5F);
      float var11 = smoothstep(this.visibilityProgress);
      if (var10 == 0 && var11 <= 0.001F) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         float var12 = this.draggable.x();
         float var13 = this.draggable.y();
         float var14 = this.targetWidth(var9, var1, var5);
         this.visualWidth = this.visualWidth <= 0.01F ? var14 : approach(this.visualWidth, var14, var7, 4.0E-6F);
         int var15 = 0;

         for (Object recoveredElement159 : var9) {
            Module var17 = (Module)recoveredElement159;
            HotkeysHud.RowState var18 = this.rows.get(var17);
            if (var18 != null && var18.target) {
               var15++;
            }
         }

         int var46 = var8 && var15 > 0 ? 1 : 0;
         float var47 = 25.0F * var1;
         float var48 = var46 != 0 ? (22.0F + Math.max(0, var15 - 1) * 15.0F) * var1 : 0.0F;
         this.visualBodyHeight = approach(this.visualBodyHeight, var48, var7, 8.0E-5F);
         if (Math.abs(this.visualBodyHeight - var48) < 0.01F) {
            this.visualBodyHeight = var48;
         }

         float var19 = var47 + this.visualBodyHeight;
         this.draggable.setBounds(this.visualWidth, var19);
         int var20 = alpha(-1, var11);
         int var21 = shade(alpha(var6.accent(), var11), var2);
         byte var22 = -1;
         drawPanel(var12, var13, this.visualWidth, var47, var19, 10.0F * var1, var1, var2, var11);
         String var23 = "\ue004";
         float var24 = 10.0F * var1;
         float var25 = var12 + 8.0F * var1;
         float var26 = var12 + this.visualWidth - 8.0F * var1;
         RecoveredMfClass.text(
               RecoveredMzClass.sfRoundedSemibold().inkLeftX("Keybinds", 9.5F * var1, var25), var13 + (var47 - 9.5F * var1) * 0.5F, 9.5F * var1, "Keybinds"
            )
            .font(RecoveredMzClass.sfRoundedSemibold())
            .color(var20)
            .draw();
         RecoveredMfClass.text(RecoveredMzClass.csGuiIcons().inkRightX(var23, var24, var26), var13 + (var47 - var24) * 0.5F, var24, var23)
            .font(RecoveredMzClass.csGuiIcons())
            .color(var21)
            .draw();
         if (!(this.visualBodyHeight <= 0.01F)) {
            float var27 = var13 + var47;
            float var28 = 9.5F * var1;
            float var29 = var26;
            RecoveredMfClass.pushScissor(var12, var27, this.visualWidth, this.visualBodyHeight);

            try {
               for (Object recoveredElement201 : var9) {
                  Module var31 = (Module)recoveredElement201;
                  HotkeysHud.RowState var32 = this.rows.get(var31);
                  if (var32 != null && !(var32.progress <= 0.001F)) {
                     float var33 = smoothstep(var32.progress);
                     float var34 = var33 * var11;
                     float var35 = var27 + (6.0F + var32.visualIndex * 15.0F) * var1 - 1.5F;
                     float var36 = (1.0F - var33) * (var32.target ? 2.5F : -2.0F) * var1;
                     float var37 = var35 + 1.5F * var1 + var36;
                     float var38 = var25;
                     if (var5) {
                        String var39 = RecoveredUhClass.category(var31.getCategory());
                        float var40 = 8.0F * var1;
                        float[] var41 = RecoveredMzClass.hudRegular().inkBounds(var31.getName(), var28);
                        float var42 = var37 + (var41[1] + var41[3]) * 0.5F;
                        RecoveredMfClass.text(
                              RecoveredMzClass.clickGuiIcons().inkLeftX(var39, var40, var25),
                              RecoveredMzClass.clickGuiIcons().inkCenteredY(var39, var40, var42),
                              var40,
                              var39
                           )
                           .font(RecoveredMzClass.clickGuiIcons())
                           .color(alpha(shade(var6.accent(), var2), var34))
                           .draw();
                        var38 += RecoveredMzClass.clickGuiIcons().getWidth(var39, var40) + 3.0F * var1;
                     }

                     RecoveredMfClass.text(RecoveredMzClass.hudRegular().inkLeftX(var31.getName(), var28, var38), var37, var28, var31.getName())
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(var22, var34))
                        .draw();
                     String var49 = KeyInput.name(var31.getKeyBind());
                     float var50 = 9.5F * var1;
                     float var51 = var35 + 1.5F * var1 + var36 + var28 * 0.5F;
                     RecoveredMfClass.text(RecoveredMzClass.hudRegular().inkRightX(var49, var50, var29), var51 - var50 * 0.5F, var50, var49)
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(shade(var6.accent(), var2), var34))
                        .draw();
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }
         }
      }
   }

   public HotkeysHud() {
      this.rows = new IdentityHashMap<>();
      this.lastFrameAt = System.nanoTime();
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

   private List<Module> orderedRows(List<Module> var1) {
      ArrayList var2 = new ArrayList();

      for (Module var4 : var1) {
         if (this.rows.containsKey(var4)) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      if (var0 == 0.0F && var1 > 0.0F) {
         return Math.min(var1, 0.08F);
      }

      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   public static final class RowState {
      private float visualIndex;
      private float progress;
      private int targetIndex;
      private boolean target = true;

      private RowState(int var1) {
         this.visualIndex = var1;
         this.targetIndex = var1;
      }
   }
}
