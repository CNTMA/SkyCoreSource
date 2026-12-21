package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class PotionsHud {
   private static final float VISIBILITY_BASE = 1.0E-5F;
   private static final float BODY_REVEAL_BASE = 8.0E-5F;
   private float visibilityProgress;
   private static final float TIME_CHIP_RADIUS = 5.5F;
   private static final float ROW_PITCH = 15.0F;
   private static final float MIN_WIDTH = 112.0F;
   private static final float EFFECT_ICON_SIZE = 7.0F;
   private static final float HEADER_TEXT_SIZE = 9.5F;
   private static final float TIME_CHIP_MIN_WIDTH = 28.0F;
   private final Map<String, PotionsHud.RowState> rows;
   private long lastFrameAt;
   private static final float BODY_PAD_Y = 6.0F;
   private static final float TIME_LEFT_PAD = 4.0F;
   private static final float MOTION_BASE = 4.0E-6F;
   private static final float TIME_TEXT_SIZE = 10.0F;
   private float visualBodyHeight;
   private float visualWidth;
   private static final float TIME_RING_GAP = 3.0F;
   private final DraggableElement draggable = new DraggableElement("potions", 0.0065F, 0.14F);
   private static final float RADIUS = 10.0F;
   private static final float PAD_X = 8.0F;
   private static final float HEADER_ICON_SIZE = 10.0F;
   private static final float EFFECT_TEXT_GAP = 5.0F;
   private static final float HEADER_HEIGHT = 25.0F;
   private static final float ROW_TEXT_SIZE = 9.5F;
   private static final float TIME_CHIP_HEIGHT = 11.0F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float RING_THICKNESS = 1.0F;
   private static final float TIME_RIGHT_PAD = 4.0F;
   private static final float RING_SIZE = 7.0F;

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   public void render(float var1, float var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      ThemeManager var5 = SkycoreClient.themes();
      float var6 = this.deltaSeconds();
      List<MobEffectInstance> var7 = this.collectActiveEffects(var4);
      int var8 = !var7.isEmpty() ? 1 : 0;
      this.syncRows(var7, var6);
      List<PotionsHud.RowState> var9 = this.orderedRows();
      int var10 = !var3 && var8 == 0 ? 0 : 1;
      this.visibilityProgress = approach(this.visibilityProgress, var10 != 0 ? 1.0F : 0.0F, var6, 1.0E-5F);
      float var11 = smoothstep(this.visibilityProgress);
      if (var10 == 0 && var11 <= 0.001F) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         float var12 = this.draggable.x();
         float var13 = this.draggable.y();
         float var14 = this.targetWidth(var9, var1);
         this.visualWidth = this.visualWidth <= 0.01F ? var14 : approach(this.visualWidth, var14, var6, 4.0E-6F);
         int var15 = 0;

         for (Object recoveredElement81 : var9) {
            PotionsHud.RowState var17 = (PotionsHud.RowState)recoveredElement81;
            if (var17.target) {
               var15++;
            }
         }

         int var58 = var8 != 0 && var15 > 0 ? 1 : 0;
         float var59 = 25.0F * var1;
         float var18 = var58 != 0 ? (22.0F + Math.max(0, var15 - 1) * 15.0F) * var1 : 0.0F;
         this.visualBodyHeight = approach(this.visualBodyHeight, var18, var6, 8.0E-5F);
         if (Math.abs(this.visualBodyHeight - var18) < 0.01F) {
            this.visualBodyHeight = var18;
         }

         float var19 = var59 + this.visualBodyHeight;
         this.draggable.setBounds(this.visualWidth, var19);
         int var20 = alpha(-1, var11);
         int var21 = shade(alpha(var5.accent(), var11), var2);
         byte var22 = -1;
         int var23 = alpha(-1, 0.6F);
         shade(alpha(-1, 0.02F * var11), var2);
         int var25 = shade(alpha(-1, 0.03F * var11), var2);
         this.drawPanel(var12, var13, this.visualWidth, var59, var19, 10.0F * var1, var1, var2, var11);
         float var26 = var13 + (var59 - 9.5F * var1) * 0.5F;
         RecoveredMfClass.text(RecoveredMzClass.hudRegular().inkLeftX("Potions", 9.5F * var1, var12 + 8.0F * var1), var26, 9.5F * var1, "Potions")
            .font(RecoveredMzClass.hudRegular())
            .color(var20)
            .draw();
         String var27 = "e";
         float var28 = 10.0F * var1;
         RecoveredMzClass.skycoreIcons().getWidth(var27, var28);
         RecoveredMfClass.text(
               RecoveredMzClass.skycoreIcons().inkRightX(var27, var28, var12 + this.visualWidth - 8.0F * var1), var13 + (var59 - var28) * 0.5F, var28, var27
            )
            .font(RecoveredMzClass.skycoreIcons())
            .color(var21)
            .draw();
         if (!(this.visualBodyHeight <= 0.01F)) {
            float var30 = var13 + var59;
            float var31 = 9.5F * var1;
            float var10000 = 11.0F * var1;
            float var33 = var12 + this.visualWidth - 8.0F * var1;
            RecoveredMfClass.pushScissor(var12, var30, this.visualWidth, this.visualBodyHeight);

            try {
               for (Object recoveredElement126 : var9) {
                  PotionsHud.RowState var35 = (PotionsHud.RowState)recoveredElement126;
                  if (!(var35.progress <= 0.001F) && var35.snapshot != null) {
                     float var36 = smoothstep(var35.progress);
                     float var37 = var36 * var11;
                     float var38 = var30 + (6.0F + var35.visualIndex * 15.0F) * var1 - 1.5F;
                     float var39 = (1.0F - var36) * (var35.target ? 2.5F : -2.0F) * var1;
                     var10000 = var38 + var39;
                     Identifier var41 = this.effectSprite(var35.snapshot);
                     float var42 = var12 + 8.0F * var1;
                     float var43 = var38 + 1.7F * var1 + var39;
                     if (var41 != null) {
                        RecoveredMfClass.texture(var42, var43 + 2.0F, 7.0F * var1, 7.0F * var1, var41)
                           .iconGlow(0.32F, 0.55F)
                           .color(alpha(shade(-1, var2), var37))
                           .draw();
                     }

                     String var44 = this.effectDisplayName(var35.snapshot);
                     float var45 = var42 + 12.0F * var1;
                     RecoveredMfClass.text(var45, var38 + 1.5F * var1 + var39, var31, var44)
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(var22, var37))
                        .draw();
                     float var46 = 10.0F * var1;
                     String var47 = var35.currentDuration;
                     float var48 = RecoveredMzClass.hudRegular().getWidth(var47, var46);
                     float var49 = 7.0F * var1;
                     float var50 = Math.max(28.0F * var1, 4.0F * var1 + var48 + 3.0F * var1 + var49 + 4.0F * var1);
                     var10000 = var33 - var50;
                     float var52 = var12 + this.visualWidth - 8.0F * var1 - var49;
                     RecoveredMfClass.text(var52 - 3.0F * var1 - var48, var38 + 1.5F * var1 + var39, var46, var47)
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(var23, var37))
                        .draw();
                     float var53 = var38 + var39 + (var31 - var49) * 0.5F + 1.5F * var1;
                     RecoveredMfClass.ring(var52, var53, var49).thickness(Math.max(1.0F, 1.0F * var1)).color(alpha(var25, var37)).progress(1.0F).draw();
                     float var54 = var35.durationProgress();
                     if (var54 > 0.0F) {
                        RecoveredMfClass.ring(var52, var53, var49).thickness(Math.max(1.0F, 1.0F * var1)).color(alpha(var21, var37)).progress(var54).draw();
                     }
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }
         }
      }
   }

   private String effectKey(MobEffectInstance var1) {
      return var1.getEffect().unwrapKey().map(var0 -> var0.identifier().toString()).orElse(var1.getDescriptionId());
   }

   private void syncRows(List<MobEffectInstance> var1, float var2) {
      for (PotionsHud.RowState var4 : this.rows.values()) {
         var4.target = false;
      }

      int var11 = 0;

      for (MobEffectInstance var5 : var1) {
         String var6 = this.effectKey(var5);
         PotionsHud.RowState var7 = this.rows.get(var6);
         if (var7 == null) {
            var7 = new PotionsHud.RowState(var11, var5);
            this.rows.put(var6, var7);
         }

         var7.target = true;
         var7.targetIndex = var11++;
         var7.snapshot = var5;
         var7.currentDuration = this.durationText(var5);
         if (!var5.isInfiniteDuration()) {
            var7.maxDurationTicks = Math.max(var7.maxDurationTicks, Math.max(1, var5.getDuration()));
         }
      }

      Iterator<PotionsHud.RowState> var13 = this.rows.values().iterator();

      while (var13.hasNext()) {
         PotionsHud.RowState var14 = var13.next();
         var14.progress = approach(var14.progress, var14.target ? 1.0F : 0.0F, var2, 4.0E-6F);
         var14.visualIndex = approach(var14.visualIndex, var14.targetIndex, var2, 3.0E-5F);
         if (!var14.target && var14.progress < 0.005F) {
            var13.remove();
         }
      }
   }

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private Identifier effectSprite(MobEffectInstance var1) {
      return var1.getEffect()
         .unwrapKey()
         .map(var0 -> var0.identifier())
         .map(var0 -> Identifier.fromNamespaceAndPath(var0.getNamespace(), "textures/mob_effect/" + var0.getPath() + ".png"))
         .orElse(null);
   }

   private String effectDisplayName(MobEffectInstance var1) {
      String var2 = this.effectName(var1);
      int var3 = var1.getAmplifier() + 1;
      return var3 > 1 ? var2 + " " + var3 : var2;
   }

   private float targetWidth(List<PotionsHud.RowState> var1, float var2) {
      float var3 = 16.0F * var2
         + RecoveredMzClass.hudRegular().getWidth("Potions", 9.5F * var2)
         + 28.0F * var2
         + RecoveredMzClass.skycoreIcons().getWidth("e", 10.0F * var2);
      float var4 = Math.max(112.0F * var2, var3);
      float var5 = 10.0F * var2;
      float var6 = 7.0F * var2;

      for (PotionsHud.RowState var8 : var1) {
         if (var8.snapshot != null) {
            String var9 = var8.currentDuration != null && !var8.currentDuration.isEmpty() ? var8.currentDuration : this.durationText(var8.snapshot);
            float var10 = RecoveredMzClass.hudRegular().getWidth(var9, var5);
            float var11 = Math.max(28.0F * var2, 4.0F * var2 + var10 + 3.0F * var2 + var6 + 4.0F * var2);
            float var12 = 8.0F * var2
               + 7.0F * var2
               + 5.0F * var2
               + RecoveredMzClass.hudRegular().getWidth(this.effectDisplayName(var8.snapshot), 9.5F * var2)
               + 10.0F * var2
               + var11
               + 8.0F * var2;
            var4 = Math.max(var4, var12);
         }
      }

      return var4;
   }

   private List<MobEffectInstance> collectActiveEffects(Minecraft var1) {
      if (var1.player == null) {
         return List.of();
      }

      ArrayList<MobEffectInstance> var2 = new ArrayList<>(var1.player.getActiveEffects());
      var2.sort(Comparator.comparing(this::effectName));
      return var2;
   }

   public PotionsHud() {
      this.rows = new HashMap<>();
      this.lastFrameAt = System.nanoTime();
   }

   private String durationText(MobEffectInstance var1) {
      if (var1.isInfiniteDuration()) {
         return "**:**";
      }

      int var2 = Math.max(0, (int)Math.ceil(var1.getDuration() / 20.0));
      int var3 = var2 / 3600;
      int var4 = var2 % 3600 / 60;
      int var5 = var2 % 60;
      return var3 > 0 ? String.format("%d:%02d:%02d", var3, var4, var5) : String.format("%d:%02d", var4, var5);
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      if (var0 == 0.0F && var1 > 0.0F) {
         return Math.min(var1, 0.08F);
      }

      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   private static int shade(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var4 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var5 = Math.round((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = clamp((float)(var1 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastFrameAt = var1;
      return var3;
   }

   private String effectName(MobEffectInstance var1) {
      return Component.translatable(var1.getDescriptionId()).getString();
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private List<PotionsHud.RowState> orderedRows() {
      ArrayList<PotionsHud.RowState> var1 = new ArrayList<>(this.rows.values());
      var1.sort(Comparator.comparingDouble(var0 -> var0.visualIndex));
      return var1;
   }

   private void drawPanel(float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
      if (HudPanelStyle.transparent()) {
         RecoveredMfClass.rect(var1, var2, var3, var5)
            .color(shade(HudPanelStyle.background(var9), var8))
            .radius(var6)
            .hudGlow(false)
            .hudPanel(var7, var9)
            .blur(HudPanelStyle.blurRadius(var7), var9)
            .draw();
      } else {
         RecoveredMfClass.rect(var1, var2, var3, var5)
            .color(shade(HudPanelStyle.solidBackground(var9), var8))
            .radius(var6)
            .hudGlow(false)
            .hudPanel(var7, var9)
            .draw();
      }

      HudPanelStyle.drawListContrast(var1, var2, var3, var4, var5, var6, var7, var9);
   }

   public static final class RowState {
      private int maxDurationTicks;
      private String currentDuration;
      private float progress;
      private int targetIndex;
      private boolean target = true;
      private MobEffectInstance snapshot;
      private float visualIndex;

      private float durationProgress() {
         if (this.snapshot == null) {
            return 0.0F;
         } else {
            return this.snapshot.isInfiniteDuration()
               ? 1.0F
               : PotionsHud.clamp((float)this.snapshot.getDuration() / Math.max(1, this.maxDurationTicks), 0.0F, 1.0F);
         }
      }

      private RowState(int var1, MobEffectInstance var2) {
         this.currentDuration = "";
         this.visualIndex = var1;
         this.targetIndex = var1;
         this.snapshot = var2;
         this.maxDurationTicks = var2.isInfiniteDuration() ? 1 : Math.max(1, var2.getDuration());
      }
   }
}
