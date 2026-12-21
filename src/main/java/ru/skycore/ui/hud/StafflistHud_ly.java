package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.misc.StaffListModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class StafflistHud_ly {
   private final DraggableElement draggable = new DraggableElement("stafflist", 0.0065F, 0.19F);
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float MOTION_BASE = 4.0E-6F;
   private float visibilityProgress;
   private static final float ROW_PITCH = 15.0F;
   private final Map<String, StafflistHud_ly.Row> rows = new HashMap<>();
   private float visualBodyHeight;
   private static final float HEADER_ICON_SIZE = 10.0F;
   private static final float ROW_TEXT_SIZE = 9.5F;
   private static final float CHIP_TEXT_SIZE = 7.5F;
   private float visualWidth;
   private static final float VISIBILITY_BASE = 1.0E-5F;
   private static final float BODY_PAD_Y = 6.0F;
   private static final float PAD_X = 8.0F;
   private static final float HEADER_TEXT_SIZE = 9.5F;
   private long lastFrameAt = System.nanoTime();
   private static final float MIN_WIDTH = 112.0F;
   private static final float BODY_REVEAL_BASE = 8.0E-5F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float RADIUS = 10.0F;
   private static final float CHIP_HEIGHT = 11.0F;

   public StafflistHud_ly() {
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private static float smoothstep(float var0) {
      float var1 = Math.max(0.0F, Math.min(1.0F, var0));
      return var1 * var1 * (3.0F - 2.0F * var1);
   }

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = Math.max(0.0F, Math.min(0.05F, (float)(var1 - this.lastFrameAt) / 1.0E9F));
      this.lastFrameAt = var1;
      return var3;
   }

   private static int shade(int var0, float var1) {
      float var2 = Math.max(0.0F, var1);
      int var3 = Math.min(255, Math.round((var0 >>> 16 & 0xFF) * var2));
      int var4 = Math.min(255, Math.round((var0 >>> 8 & 0xFF) * var2));
      int var5 = Math.min(255, Math.round((var0 & 0xFF) * var2));
      return var0 & 0xFF000000 | var3 << 16 | var4 << 8 | var5;
   }

   private float targetWidth(List<StafflistHud_ly.Row> var1, float var2) {
      float var3 = 16.0F * var2
         + RecoveredMzClass.forWeight(600).getWidth("StaffList", 9.5F * var2)
         + 28.0F * var2
         + RecoveredMzClass.csGuiIcons().getWidth("\ue00c", 10.0F * var2);
      float var4 = Math.max(112.0F * var2, var3);

      for (StafflistHud_ly.Row var6 : var1) {
         String var7 = var6.entry.status() == StaffListModule.Status.VANISH ? "VANISH" : "ONLINE";
         float var8 = RecoveredMzClass.forWeight(500).getWidth(var6.entry.name(), 9.5F * var2);
         float var9 = Math.max(29.0F * var2, 9.0F * var2 + RecoveredMzClass.forWeight(600).getWidth(var7, 7.5F * var2));
         var4 = Math.max(var4, 16.0F * var2 + var8 + 16.0F * var2 + var9);
      }

      return var4;
   }

   private List<StafflistHud_ly.Row> orderedRows() {
      ArrayList<StafflistHud_ly.Row> var1 = new ArrayList<>(this.rows.values());
      var1.sort(Comparator.comparingDouble(var0 -> var0.visualIndex));
      return var1;
   }

   private void sync(List<StaffListModule.Entry> var1, float var2) {
      for (StafflistHud_ly.Row var4 : this.rows.values()) {
         var4.target = false;
      }

      int var11 = 0;

      for (StaffListModule.Entry var5 : var1) {
         String var6 = var5.name().toLowerCase(Locale.ROOT);
         StafflistHud_ly.Row var7 = this.rows.get(var6);
         if (var7 == null) {
            var7 = new StafflistHud_ly.Row(var5, var11);
            this.rows.put(var6, var7);
         }

         var7.entry = var5;
         var7.target = true;
         var7.targetIndex = var11++;
      }

      Iterator<StafflistHud_ly.Row> var13 = this.rows.values().iterator();

      while (var13.hasNext()) {
         StafflistHud_ly.Row var14 = var13.next();
         var14.progress = approach(var14.progress, var14.target ? 1.0F : 0.0F, var2, 4.0E-6F);
         var14.visualIndex = approach(var14.visualIndex, var14.targetIndex, var2, 3.0E-5F);
         if (!var14.target && var14.progress < 0.005F) {
            var13.remove();
         }
      }
   }

   public void render(float var1, float var2, StaffListModule var3, boolean var4) {
      float var5 = this.deltaSeconds();
      List<StaffListModule.Entry> var6 = var3.isEnabled() ? var3.entries() : List.of();
      this.sync(var6, var5);
      List<StafflistHud_ly.Row> var7 = this.orderedRows();
      int var8 = !var4 && var6.isEmpty() ? 0 : 1;
      this.visibilityProgress = approach(this.visibilityProgress, var8 != 0 ? 1.0F : 0.0F, var5, 1.0E-5F);
      float var9 = smoothstep(this.visibilityProgress);
      if (var8 == 0 && var9 <= 0.001F) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         int var10 = 0;

         for (Object recoveredElement132 : var7) {
            StafflistHud_ly.Row var12 = (StafflistHud_ly.Row)recoveredElement132;
            if (var12.target) {
               var10++;
            }
         }

         float var42 = this.targetWidth(var7, var1);
         this.visualWidth = this.visualWidth <= 0.01F ? var42 : approach(this.visualWidth, var42, var5, 4.0E-6F);
         float var43 = 25.0F * var1;
         float var13 = var10 == 0 ? 0.0F : (22.0F + (var10 - 1) * 15.0F) * var1;
         this.visualBodyHeight = approach(this.visualBodyHeight, var13, var5, 8.0E-5F);
         if (Math.abs(this.visualBodyHeight - var13) < 0.01F) {
            this.visualBodyHeight = var13;
         }

         float var14 = var43 + this.visualBodyHeight;
         this.draggable.setBounds(this.visualWidth, var14);
         float var15 = this.draggable.x();
         float var16 = this.draggable.y();
         ThemeManager var17 = SkycoreClient.themes();
         shade(alpha(var17.textPrimary(), 0.75F * var9), var2);
         int var19 = shade(alpha(var17.accent(), var9), var2);
         int var20 = shade(alpha(-1, 0.5F * var9), var2);
         if (HudPanelStyle.transparent()) {
            RecoveredMfClass.rect(var15, var16, this.visualWidth, var14)
               .color(shade(HudPanelStyle.background(var9), var2))
               .radius(10.0F * var1)
               .hudGlow(false)
               .hudPanel(var1, var9)
               .blur(HudPanelStyle.blurRadius(var1), var9)
               .draw();
         } else {
            RecoveredMfClass.rect(var15, var16, this.visualWidth, var14)
               .color(shade(HudPanelStyle.solidBackground(var9), var2))
               .radius(10.0F * var1)
               .hudGlow(false)
               .hudPanel(var1, var9)
               .draw();
         }

         HudPanelStyle.drawListContrast(var15, var16, this.visualWidth, var43, var14, 10.0F * var1, var1, var9);
         RecoveredMfClass.text(
               RecoveredMzClass.hudRegular().inkLeftX("StaffList", 9.5F * var1, var15 + 8.0F * var1),
               var16 + (var43 - 9.5F * var1) * 0.5F,
               9.5F * var1,
               "StaffList"
            )
            .font(RecoveredMzClass.hudRegular())
            .color(shade(alpha(-1, var9), var2))
            .draw();
         String var21 = "\ue00c";
         RecoveredMzClass.csGuiIcons().getWidth(var21, 10.0F * var1);
         RecoveredMfClass.text(
               RecoveredMzClass.csGuiIcons().inkRightX(var21, 10.0F * var1, var15 + this.visualWidth - 8.0F * var1),
               var16 + (var43 - 10.0F * var1) * 0.5F,
               10.0F * var1,
               var21
            )
            .font(RecoveredMzClass.csGuiIcons())
            .color(var19)
            .draw();
         if (!(this.visualBodyHeight <= 0.01F)) {
            float var23 = var16 + var43;
            float var24 = var15 + this.visualWidth - 8.0F * var1;
            RecoveredMfClass.pushScissor(var15, var23, this.visualWidth, this.visualBodyHeight);

            try {
               for (Object recoveredElement199 : var7) {
                  StafflistHud_ly.Row var26 = (StafflistHud_ly.Row)recoveredElement199;
                  if (!(var26.progress <= 0.001F)) {
                     float var27 = smoothstep(var26.progress);
                     float var28 = var9 * var27;
                     float var29 = var23 + (6.0F + var26.visualIndex * 15.0F) * var1 - 1.5F;
                     float var30 = (1.0F - var27) * (var26.target ? 2.5F : -2.0F) * var1;
                     RecoveredMfClass.text(
                           RecoveredMzClass.forWeight(500).inkLeftX(var26.entry.name(), 9.5F * var1, var15 + 8.0F * var1),
                           var29 + 1.5F * var1 + var30,
                           9.5F * var1,
                           var26.entry.name()
                        )
                        .weight(500)
                        .color(alpha(var20, var28))
                        .draw();
                     String var31 = var26.entry.status() == StaffListModule.Status.VANISH ? "VANISH" : "ONLINE";
                     float var32 = 7.5F * var1;
                     float var33 = RecoveredMzClass.forWeight(600).getWidth(var31, var32);
                     float var34 = Math.max(29.0F * var1, 9.0F * var1 + var33);
                     float var35 = RecoveredMzClass.forWeight(600).inkRightX(var31, var32, var24);
                     float var36 = var35 - (var34 - var33) * 0.5F;
                     float var37 = var29 + 1.0F * var1 + var30 + 1.0F;
                     RecoveredMfClass.rect(var36, var37, var34, 11.0F * var1)
                        .color(alpha(shade(100663295, var2), var28))
                        .radius(5.5F * var1)
                        .hudGlow(false)
                        .draw();
                     int var38 = var26.entry.status() == StaffListModule.Status.VANISH ? -30327 : var17.accent();
                     RecoveredMfClass.text(var35, var37 + 2.15F * var1 - 0.7F, var32, var31).weight(600).color(shade(alpha(var38, var28), var2)).draw();
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }
         }
      }
   }

   private static int alpha(int var0, float var1) {
      return Math.round((var0 >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, var1))) << 24 | var0 & 16777215;
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      if (var0 == 0.0F && var1 > 0.0F) {
         return Math.min(var1, 0.08F);
      }

      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   public static final class Row {
      public StaffListModule.Entry entry;
      public boolean target;
      public float visualIndex;
      public float progress;
      public int targetIndex;

      public Row(StaffListModule.Entry var1, int var2) {
         this.entry = var1;
         this.targetIndex = var2;
         this.visualIndex = var2;
      }
   }
}
