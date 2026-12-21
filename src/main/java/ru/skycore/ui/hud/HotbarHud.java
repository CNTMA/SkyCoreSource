package ru.skycore.ui.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.ui.DraggableElement;

public final class HotbarHud {
   private final DraggableElement draggable = new DraggableElement("hotbar", 0.5F, 0.975F).lockAxis(DraggableElement.AxisLock.VERTICAL);
   private static final float INDICATOR_BOTTOM = 1.5F;
   private float lastMainCenterX;
   private static final float INDICATOR_WIDTH = 11.5F;
   private static final float INDICATOR_HEIGHT = 1.5F;
   private static final float OFFHAND_WIDTH = 29.5F;
   private static final float SLOT_GAP = 3.75F;
   private static final float RADIUS = 8.0F;
   private float animatedSelectedSlot = -1.0F;
   private static final float SLOT_SIZE = 21.0F;
   private static final float ITEM_SIZE = 17.0F;
   private static final float COUNT_SIZE = 7.25F;
   private long lastFrameAt;
   private static final float SLOT_ANIMATION_BASE = 2.0E-5F;
   private static final float MAIN_PAD_X = 5.5F;
   private static final float SLOT_RADIUS = 5.75F;
   private float lastMainRight;
   private static final float GROUP_GAP = 5.75F;
   private static final float HEIGHT = 29.5F;
   private static final float SIZE_SCALE = 1.35F;

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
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

   private static void drawStack(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4, float var5, float var6) {
      if (var1 != null && !var1.isEmpty()) {
         float var7 = 17.0F * var5;
         float var8 = var2 + (var4 - var7) * 0.5F;
         float var9 = var3 + (var4 - var7) * 0.5F - 0.5F * var5;
         RecoveredMfClass.flush();
         drawItem(var0, var1, var8, var9, var7);
         int var10 = var1.getCount();
         if (var10 > 1) {
            String var11 = Integer.toString(var10);
            float var12 = 7.25F * var5;
            float var13 = RecoveredMzClass.hudRegular().getWidth(var11, var12);
            RecoveredMfClass.text(var2 + var4 - var13 - 1.0F * var5, var3 + var4 - var12 - 0.3F * var5, var12, var11)
               .font(RecoveredMzClass.hudRegular())
               .color(shade(alpha(-1, 0.75F), var6))
               .draw();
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

   public static boolean shouldReplaceVanilla() {
      return SkycoreClient.modules().get(InterfaceModule.class).map(InterfaceModule::isHotbarEnabled).orElse(false);
   }

   public static float vanillaHudOffsetX() {
      Minecraft var0 = Minecraft.getInstance();
      return var0.getWindow() == null
         ? 0.0F
         : SkycoreClient.modules()
            .get(InterfaceModule.class)
            .filter(InterfaceModule::isHotbarEnabled)
            .map(var1 -> var1.hotbar().hudOffsetX(var0.getWindow().getGuiScaledWidth()))
            .orElse(0.0F);
   }

   public float mainRight() {
      return this.lastMainRight;
   }

   public HotbarHud() {
      this.lastMainCenterX = Float.NaN;
      this.lastFrameAt = System.nanoTime();
   }

   private static void drawItem(GuiGraphicsExtractor var0, ItemStack var1, float var2, float var3, float var4) {
      Minecraft var5 = Minecraft.getInstance();
      Matrix3x2fStack var6 = var0.pose();
      float var7 = var5.getWindow().getGuiScale();
      float var8 = var4 / 16.0F;
      float var9 = Math.round(var2 * var7) / var7;
      float var10 = Math.round(var3 * var7) / var7;
      var6.pushMatrix();
      var6.translate(var9, var10);
      var6.scale(var8);
      var0.item(var1, 0, 0);
      var6.popMatrix();
   }

   private float hudOffsetX(int var1) {
      return Float.isNaN(this.lastMainCenterX) ? 0.0F : this.lastMainCenterX - var1 * 0.5F;
   }

   private float hudOffsetY(int var1) {
      if (this.draggable.height() <= 0.0F) {
         return 0.0F;
      }

      float var2 = Math.max(0.0F, var1 - this.draggable.height());
      float var3 = this.draggable.defaultNormalizedY() * var2;
      return this.draggable.y() - var3 - 17.0F;
   }

   private static void drawIndicator(float var0, float var1, float var2, float var3, float var4) {
      float var5 = 11.5F * var3;
      float var6 = Math.max(1.0F, 1.5F * var3);
      float var7 = var0 + (var2 - var5) * 0.5F;
      float var8 = var1 + var2 - 1.5F * var3;
      RecoveredMfClass.rect(var7, var8, var5, var6).color(shade(SkycoreClient.themes().accent(), var4)).radius(var6 * 0.5F).hudGlow(false).draw();
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   public static float vanillaHudOffsetY() {
      Minecraft var0 = Minecraft.getInstance();
      return var0.getWindow() == null
         ? 0.0F
         : SkycoreClient.modules()
            .get(InterfaceModule.class)
            .filter(InterfaceModule::isHotbarEnabled)
            .map(var1 -> var1.hotbar().hudOffsetY(var0.getWindow().getGuiScaledHeight()))
            .orElse(0.0F);
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   private static void drawSlot(float var0, float var1, float var2, float var3, float var4, boolean var5) {
      int var6 = shade(alpha(-1, var5 ? 0.03F : 0.01F), var4);
      RecoveredMfClass.rect(var0, var1, var2, var2).color(var6).radius(5.75F * var3).hudGlow(false).draw();
   }

   public void render(float var1, float var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var4 == null) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         var1 *= 1.35F;
         float var5 = 29.5F * var1;
         float var6 = 29.5F * var1;
         float var7 = 5.75F * var1;
         float var8 = 21.0F * var1;
         float var9 = 3.75F * var1;
         float var10 = 5.5F * var1;
         float var11 = var10 * 2.0F + var8 * 9.0F + var9 * 8.0F;
         float var12 = var6 + var7 + var11;
         this.draggable.setBounds(var12, var5);
         float var13 = this.draggable.x() - (var6 + var7) * 0.5F;
         float var14 = this.draggable.y();
         drawBlock(var13, var14, var6, var5, 8.0F * var1, var1, var2);
         float var15 = var13 + var6 + var7;
         this.lastMainCenterX = var15 + var11 * 0.5F;
         this.lastMainRight = var15 + var11;
         drawBlock(var15, var14, var11, var5, 8.0F * var1, var1, var2);
         GuiGraphicsExtractor var16 = RecoveredMhClass.currentGuiGraphicsExtractor();
         if (var16 != null) {
            ItemStack var17 = var4.getOffhandItem();
            float var18 = var13 + (var6 - var8) * 0.5F;
            float var19 = var14 + (var5 - var8) * 0.5F;
            drawSlot(var18, var19, var8, var1, var2, !var17.isEmpty());
            drawStack(var16, var17, var18, var19, var8, var1, var2);
            if (!var17.isEmpty()) {
               drawIndicator(var18, var19, var8, var1, var2);
            }

            int var20 = RecoveredRoClass.getVisualSlot();
            int var21 = var20 >= 0 && var20 <= 8 ? var20 : var4.getInventory().getSelectedSlot();
            long var22 = System.nanoTime();
            float var24 = clamp((float)(var22 - this.lastFrameAt) / 1.0E9F, 0.0F, 0.05F);
            this.lastFrameAt = var22;
            if (this.animatedSelectedSlot < 0.0F) {
               this.animatedSelectedSlot = var21;
            } else {
               this.animatedSelectedSlot = approach(this.animatedSelectedSlot, var21, var24, 2.0E-5F);
            }

            for (int var25 = 0; var25 < 9; var25++) {
               float var26 = var15 + var10 + var25 * (var8 + var9);
               int var27 = var25 == var21 ? 1 : 0;
               drawSlot(var26, var19, var8, var1, var2, var27 != 0);
               ItemStack var28 = var4.getInventory().getItem(var25);
               ItemStack var29 = RecoveredRoClass.getHotbarSpoofStack(var25, var28);
               drawStack(var16, var29, var26, var19, var8, var1, var2);
            }

            float var31 = var15 + var10 + this.animatedSelectedSlot * (var8 + var9);
            drawIndicator(var31, var19, var8, var1, var2);
         }
      }
   }
}
