package ru.skycore.ui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.mixin.CooldownInstanceMixin_l;
import ru.skycore.mixin.ItemCooldownsMixin_m;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredPhClass;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.DraggableElement;

public final class CooldownsHud {
   private static final float TIME_RING_GAP = 3.0F;
   private static final float TIME_CHIP_MIN_WIDTH = 28.0F;
   private static final float PAD_X = 8.0F;
   private static final float HEADER_HEIGHT = 25.0F;
   private float visualWidth;
   private static final float MIN_WIDTH = 112.0F;
   private static final float RADIUS = 10.0F;
   private static final float RING_SIZE = 7.0F;
   private float visibilityProgress;
   private static final float BODY_REVEAL_BASE = 8.0E-5F;
   private static final float TIME_RIGHT_PAD = 4.0F;
   private static final float MOTION_BASE = 4.0E-6F;
   private static final float RING_THICKNESS = 1.0F;
   private static final float ROW_PITCH = 15.0F;
   private static final float ITEM_SIZE = 10.0F;
   private static final float ITEM_TEXT_GAP = 5.0F;
   private static final float ROW_HEIGHT = 10.0F;
   private static final float HEADER_TEXT_SIZE = 9.5F;
   private final Map<Identifier, ItemStack> representativeStacks;
   private static final float HEADER_ICON_SIZE = 10.0F;
   private final Map<Identifier, CooldownsHud.RowState> rows;
   private static final float TIME_CHIP_RADIUS = 5.5F;
   private static final float BODY_PAD_Y = 6.0F;
   private static final float TIME_CHIP_HEIGHT = 11.0F;
   private static final float ROW_TEXT_SIZE = 9.5F;
   private long lastFrameAt;
   private float visualBodyHeight;
   private static final float TIME_LEFT_PAD = 4.0F;
   private static final float TIME_TEXT_SIZE = 10.0F;
   private boolean representativeStacksReady;
   private final DraggableElement draggable = new DraggableElement("cooldowns", 0.0065F, 0.205F);
   private static final float VISIBILITY_BASE = 1.0E-5F;

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = clamp((float)(var1 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastFrameAt = var1;
      return var3;
   }

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private List<CooldownsHud.CooldownSnapshot> collectActiveCooldowns(Minecraft var1) {
      if (var1.player == null) {
         return List.of();
      }

      ItemCooldowns var2 = var1.player.getCooldowns();
      ItemCooldownsMixin_m var3 = (ItemCooldownsMixin_m)var2;
      Map<Identifier, ?> var4 = var3.skycore$getCooldowns();
      if (var4.isEmpty()) {
         return List.of();
      }

      this.ensureRepresentativeStacks(var3);
      HashMap var5 = new HashMap();
      Set<Identifier> var6 = var4.keySet();

      for (int var7 = 0; var7 < 36; var7++) {
         this.registerPreferredStack(var3, var6, var5, var1.player.getInventory().getItem(var7));
      }

      this.registerPreferredStack(var3, var6, var5, var1.player.getOffhandItem());
      int var18 = var3.skycore$getTickCount();
      ArrayList<CooldownsHud.CooldownSnapshot> var8 = new ArrayList<>(var4.size());

      for (Object recoveredElement101 : var4.entrySet()) {
         Entry var10 = (Entry)recoveredElement101;
         if (var10.getValue() instanceof CooldownInstanceMixin_l var12) {
            int var13 = Math.max(0, var12.skycore$getEndTime() - var18);
            if (var13 > 0) {
               ItemStack var14 = (ItemStack)var5.get(var10.getKey());
               if (var14 == null || var14.isEmpty()) {
                  var14 = this.representativeStacks.get(var10.getKey());
               }

               if (var14 != null && !var14.isEmpty()) {
                  var8.add(new CooldownsHud.CooldownSnapshot((Identifier)var10.getKey(), var14.copy(), var13));
               }
            }
         }
      }

      var8.sort(Comparator.comparing(var0 -> var0.stack().getHoverName().getString(), String.CASE_INSENSITIVE_ORDER));
      return var8;
   }

   private void ensureRepresentativeStacks(ItemCooldownsMixin_m var1) {
      if (!this.representativeStacksReady) {
         this.representativeStacksReady = true;

         for (Item var3 : BuiltInRegistries.ITEM) {
            ItemStack var4 = var3.getDefaultInstance();
            if (!var4.isEmpty()) {
               Identifier var5 = var1.skycore$invokeGetCooldownGroup(var4);
               if (var5 != null) {
                  this.representativeStacks.putIfAbsent(var5, var4.copy());
               }
            }
         }
      }
   }

   private float targetWidth(List<CooldownsHud.RowState> var1, float var2) {
      float var3 = 16.0F * var2
         + RecoveredMzClass.hudRegular().getWidth("Cooldowns", 9.5F * var2)
         + 28.0F * var2
         + RecoveredMzClass.skycoreIcons().getWidth("g", 10.0F * var2);
      float var4 = Math.max(112.0F * var2, var3);
      float var5 = 10.0F * var2;
      float var6 = 7.0F * var2;

      for (CooldownsHud.RowState var8 : var1) {
         if (var8.snapshot != null) {
            String var9 = var8.currentDuration != null && !var8.currentDuration.isEmpty() ? var8.currentDuration : durationText(var8.snapshot.remainingTicks());
            float var10 = RecoveredMzClass.hudRegular().getWidth(var9, var5);
            float var11 = Math.max(28.0F * var2, 4.0F * var2 + var10 + 3.0F * var2 + var6 + 4.0F * var2);
            float var12 = 8.0F * var2
               + 10.0F * var2
               + 5.0F * var2
               + RecoveredMzClass.hudRegular().getWidth(var8.snapshot.stack().getHoverName().getString(), 9.5F * var2)
               + 10.0F * var2
               + var11
               + 8.0F * var2;
            var4 = Math.max(var4, var12);
         }
      }

      return var4;
   }

   private void syncRows(List<CooldownsHud.CooldownSnapshot> var1, float var2) {
      for (CooldownsHud.RowState var4 : this.rows.values()) {
         var4.target = false;
      }

      int var10 = 0;

      for (CooldownsHud.CooldownSnapshot var5 : var1) {
         CooldownsHud.RowState var6 = this.rows.get(var5.key());
         if (var6 == null) {
            var6 = new CooldownsHud.RowState(var10, var5);
            this.rows.put(var5.key(), var6);
         }

         var6.target = true;
         var6.targetIndex = var10++;
         var6.snapshot = var5;
         var6.currentDuration = durationText(var5.remainingTicks());
         var6.maxRemainingTicks = Math.max(var6.maxRemainingTicks, var5.remainingTicks());
      }

      Iterator<CooldownsHud.RowState> var12 = this.rows.values().iterator();

      while (var12.hasNext()) {
         CooldownsHud.RowState var13 = var12.next();
         var13.progress = approach(var13.progress, var13.target ? 1.0F : 0.0F, var2, 4.0E-6F);
         var13.visualIndex = approach(var13.visualIndex, var13.targetIndex, var2, 3.0E-5F);
         if (!var13.target && var13.progress < 0.005F) {
            var12.remove();
         }
      }
   }

   private static void drawItem(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4) {
      if (!var1.isEmpty()) {
         RecoveredMfClass.hudItemGlow(var2, var3, var4);
      }

      Minecraft var5 = Minecraft.getInstance();
      Matrix3x2fStack var6 = var0.pose();
      float var7 = var5.getWindow().getGuiScale();
      float var8 = var4 / 16.0F;
      float var9 = Math.round(var2 * var7) / var7;
      float var10 = Math.round(var3 * var7) / var7;
      ScreenRectangle var11 = RecoveredMfClass.activeScissor();
      if (var11 != null) {
         var0.enableScissor(var11.left(), var11.top(), var11.right(), var11.bottom());
      }

      var6.pushMatrix();

      try {
         var6.translate(var9, var10);
         var6.scale(var8);
         var0.item(var1, 0, 0);
      } finally {
         var6.popMatrix();
         if (var11 != null) {
            var0.disableScissor();
         }
      }
   }

   private static String durationText(int var0) {
      int var1 = Math.max(0, (int)Math.ceil(var0 / 20.0));
      int var2 = var1 / 3600;
      int var3 = var1 % 3600 / 60;
      int var4 = var1 % 60;
      return var2 > 0 ? String.format("%d:%02d:%02d", var2, var3, var4) : String.format("%d:%02d", var3, var4);
   }

   public void render(float var1, float var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      ThemeManager var5 = SkycoreClient.themes();
      float var6 = this.deltaSeconds();
      List<CooldownsHud.CooldownSnapshot> var7 = this.collectActiveCooldowns(var4);
      int var8 = !var7.isEmpty() ? 1 : 0;
      this.syncRows(var7, var6);
      List<CooldownsHud.RowState> var9 = this.orderedRows();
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

         for (Object recoveredElement256 : var9) {
            CooldownsHud.RowState var17 = (CooldownsHud.RowState)recoveredElement256;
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
         RecoveredMfClass.text(RecoveredMzClass.hudRegular().inkLeftX("Cooldowns", 9.5F * var1, var12 + 8.0F * var1), var26, 9.5F * var1, "Cooldowns")
            .font(RecoveredMzClass.hudRegular())
            .color(var20)
            .draw();
         String var27 = "g";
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
            GuiGraphicsExtractor var31 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var31 != null && var9.stream().anyMatch(var0 -> var0.progress > 0.001F && var0.snapshot != null)) {
               RecoveredMfClass.flush();
            }

            float var32 = 9.5F * var1;
            float var10000 = 11.0F * var1;
            float var34 = var12 + this.visualWidth - 8.0F * var1;
            RecoveredMfClass.pushScissor(var12, var30, this.visualWidth, this.visualBodyHeight);

            try {
               for (Object recoveredElement306 : var9) {
                  CooldownsHud.RowState var36 = (CooldownsHud.RowState)recoveredElement306;
                  if (!(var36.progress <= 0.001F) && var36.snapshot != null) {
                     float var37 = smoothstep(var36.progress);
                     float var38 = var37 * var11;
                     float var39 = var30 + (6.0F + var36.visualIndex * 15.0F) * var1 - 1.5F;
                     float var40 = (1.0F - var37) * (var36.target ? 2.5F : -2.0F) * var1;
                     var10000 = var39 + var40;
                     float var42 = var12 + 7.0F * var1;
                     float var43 = var39 + 2.0F * var1 + var40;
                     if (var31 != null && var38 > 0.001F) {
                        RecoveredPhClass.withAlpha(var38, () -> drawItem(var31, var36.snapshot.stack(), var42, var43, 10.0F * var1));
                     }

                     String var44 = var36.snapshot.stack().getHoverName().getString();
                     float var45 = var42 + 15.0F * var1;
                     RecoveredMfClass.text(var45, var39 + 1.5F * var1 + var40, var32, var44)
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(var22, var38))
                        .draw();
                     float var46 = 10.0F * var1;
                     String var47 = var36.currentDuration;
                     float var48 = RecoveredMzClass.hudRegular().getWidth(var47, var46);
                     float var49 = 7.0F * var1;
                     float var50 = Math.max(28.0F * var1, 4.0F * var1 + var48 + 3.0F * var1 + var49 + 4.0F * var1);
                     var10000 = var34 - var50;
                     float var52 = var12 + this.visualWidth - 8.0F * var1 - var49;
                     RecoveredMfClass.text(var52 - 3.0F * var1 - var48, var39 + 1.5F * var1 + var40, var46, var47)
                        .font(RecoveredMzClass.hudRegular())
                        .color(alpha(var23, var38))
                        .draw();
                     float var53 = var39 + var40 + (var32 - var49) * 0.5F + 1.5F * var1;
                     RecoveredMfClass.ring(var52, var53, var49).thickness(Math.max(1.0F, 1.0F * var1)).color(alpha(var25, var38)).progress(1.0F).draw();
                     float var54 = var36.cooldownProgress();
                     if (var54 > 0.0F) {
                        RecoveredMfClass.ring(var52, var53, var49).thickness(Math.max(1.0F, 1.0F * var1)).color(alpha(var21, var38)).progress(var54).draw();
                     }
                  }
               }
            } finally {
               RecoveredMfClass.popScissor();
            }
         }
      }
   }

   private static int shade(int var0, float var1) {
      var1 = clamp(var1, 0.0F, 1.0F);
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round((var0 >>> 16 & 0xFF) * var1);
      int var4 = Math.round((var0 >>> 8 & 0xFF) * var1);
      int var5 = Math.round((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   public CooldownsHud() {
      this.rows = new HashMap<>();
      this.representativeStacks = new HashMap<>();
      this.lastFrameAt = System.nanoTime();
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

   private void registerPreferredStack(ItemCooldownsMixin_m var1, Set<Identifier> var2, Map<Identifier, ItemStack> var3, ItemStack var4) {
      if (var4 != null && !var4.isEmpty()) {
         Identifier var5 = var1.skycore$invokeGetCooldownGroup(var4);
         if (var5 != null && var2.contains(var5)) {
            var3.putIfAbsent(var5, var4.copy());
         }
      }
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      if (var0 == 0.0F && var1 > 0.0F) {
         return Math.min(var1, 0.08F);
      }

      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   private List<CooldownsHud.RowState> orderedRows() {
      ArrayList<CooldownsHud.RowState> var1 = new ArrayList<>(this.rows.values());
      var1.sort(Comparator.comparingDouble(var0 -> var0.visualIndex));
      return var1;
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   public static boolean hasActiveCooldown(LocalPlayer var0) {
      if (var0 == null) {
         return false;
      }

      ItemCooldownsMixin_m var1 = (ItemCooldownsMixin_m)var0.getCooldowns();
      int var2 = var1.skycore$getTickCount();

      for (Object var4 : var1.skycore$getCooldowns().values()) {
         if (var4 instanceof CooldownInstanceMixin_l var5 && var5.skycore$getEndTime() > var2) {
            return true;
         }
      }

      return false;
   }

   public record CooldownSnapshot(Identifier key, ItemStack stack, int remainingTicks) {
      public CooldownSnapshot {
      }
   }

   public static final class RowState {
      private String currentDuration;
      private float visualIndex;
      private float progress;
      private int maxRemainingTicks;
      private boolean target = true;
      private CooldownsHud.CooldownSnapshot snapshot;
      private int targetIndex;

      private float cooldownProgress() {
         return this.snapshot == null ? 0.0F : CooldownsHud.clamp((float)this.snapshot.remainingTicks() / Math.max(1, this.maxRemainingTicks), 0.0F, 1.0F);
      }

      private RowState(int var1, CooldownsHud.CooldownSnapshot var2) {
         this.currentDuration = "";
         this.visualIndex = var1;
         this.targetIndex = var1;
         this.snapshot = var2;
         this.maxRemainingTicks = Math.max(1, var2.remainingTicks());
      }
   }
}
