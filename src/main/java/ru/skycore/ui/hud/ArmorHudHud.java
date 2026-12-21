package ru.skycore.ui.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.ui.DraggableElement;

public final class ArmorHudHud {
   private static final float ROW_RADIUS = 8.0F;
   private static final float SEPARATOR_HEIGHT = 10.0F;
   private static final float CHIP_RADIUS = 5.0F;
   private static final float ROW_HEIGHT = 24.0F;
   private static final String EMPTY_ARMOR_GLYPH = "k";
   private static final float CHIP_TEXT_RING_GAP = 3.0F;
   private static final float TEXT_SIZE = 7.0F;
   private static final float RING_SIZE = 7.0F;
   private static final float ROW_GAP = 6.0F;
   private static final float ITEM_SIZE = 12.0F;
   private static final float CHIP_LEFT_PAD = 4.0F;
   private static final float SEPARATOR_WIDTH = 1.0F;
   private static final float CHIP_HEIGHT = 10.0F;
   private static final float SEPARATOR_CHIP_GAP = 6.0F;
   private static final float CHIP_RIGHT_PAD = 3.0F;
   private static final float ITEM_SEPARATOR_GAP = 5.0F;
   private final DraggableElement draggable = new DraggableElement("armor_hud", 0.055F, 0.31F);
   private static final float PAD_RIGHT = 6.0F;
   private static final float RING_THICKNESS = 1.1F;
   private static final float PAD_LEFT = 6.0F;

   public ArmorHudHud() {
   }

   private static float rowWidth(ItemStack var0, float var1) {
      String var2 = durabilityText(var0);
      float var3 = RecoveredMzClass.hudRegular().getWidth(var2, 7.0F * var1);
      float var4 = 4.0F * var1 + var3 + 3.0F * var1 + 7.0F * var1 + 3.0F * var1;
      return 6.0F * var1 + 12.0F * var1 + 5.0F * var1 + 1.0F + 6.0F * var1 + var4 + 6.0F * var1;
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

   private static String durabilityText(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.getMaxDamage() > 0 ? Integer.toString(Math.max(0, var0.getMaxDamage() - var0.getDamageValue())) : "0";
   }

   private static float durabilityProgress(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = var0.getMaxDamage();
         return var1 <= 0 ? 0.0F : clamp((float)(var1 - var0.getDamageValue()) / var1, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public void render(float var1, float var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      LocalPlayer var5 = var4.player;
      if (var5 == null) {
         this.draggable.setBounds(0.0F, 0.0F);
      } else {
         ItemStack[] var6 = new ItemStack[]{
            var5.getItemBySlot(EquipmentSlot.HEAD),
            var5.getItemBySlot(EquipmentSlot.CHEST),
            var5.getItemBySlot(EquipmentSlot.LEGS),
            var5.getItemBySlot(EquipmentSlot.FEET)
         };
         InterfaceModule var7 = SkycoreClient.modules().get(InterfaceModule.class).orElse(null);
         int var8 = var7 != null && var7.armorStyleSetting().is("Horizontal") ? 1 : 0;
         this.draggable.movable(true);
         if (var8 != 0) {
            this.renderHorizontal(var6, var1, var2, var7, var3);
         } else {
            int var9 = 0;

            for (ItemStack var13 : var6) {
               if (var13 != null && !var13.isEmpty()) {
                  var9++;
               }
            }

            if (var9 == 0) {
               this.draggable.setBounds(0.0F, 0.0F);
            } else {
               ItemStack[] var24 = new ItemStack[var9];
               int var25 = 0;

               for (ItemStack var15 : var6) {
                  if (var15 != null && !var15.isEmpty()) {
                     var24[var25++] = var15;
                  }
               }

               float var27 = 24.0F * var1;
               float var29 = 6.0F * var1;
               float var30 = 0.0F;
               float[] var31 = new float[var24.length];

               for (int var16 = 0; var16 < var24.length; var16++) {
                  var31[var16] = rowWidth(var24[var16], var1);
                  var30 = Math.max(var30, var31[var16]);
               }

               float var32 = var27 * var24.length + var29 * (var24.length - 1);
               this.draggable.setBounds(var30, var32);
               float var17 = this.draggable.x();
               float var18 = this.draggable.y();
               float var19 = var4.getWindow().getGuiScaledWidth() * 0.5F;
               int var20 = var17 + var30 * 0.5F > var19 ? 1 : 0;

               for (int var21 = 0; var21 < var24.length; var21++) {
                  float var22 = var20 != 0 ? var17 + var30 - var31[var21] : var17;
                  drawRow(var24[var21], var22, var18 + var21 * (var27 + var29), var31[var21], var27, var1, var2);
               }
            }
         }
      }
   }

   private static void drawLowDurabilitySignal(ItemStack var0, float var1, float var2, float var3) {
      if (var0 != null && !var0.isEmpty() && var0.getMaxDamage() > 0 && !(durabilityProgress(var0) > 0.15F)) {
         double var4 = System.nanoTime() % 3000000000L / 1.0E9;
         if (!(var4 >= 1.2)) {
            float var6 = (float)Math.pow(Math.sin(Math.PI * var4 / 1.2), 2.0);
            float var7 = 3.0F * var3;
            RecoveredMfClass.rect(var1 - var3, var2 - var3, var7 + 2.0F * var3, var7 + 2.0F * var3)
               .color(alpha(-47803, var6 * 0.16F))
               .radius(var7)
               .hudGlow(false)
               .draw();
            RecoveredMfClass.rect(var1, var2, var7, var7).color(alpha(-47803, var6 * 0.95F)).radius(var7 * 0.5F).hudGlow(false).draw();
         }
      }
   }

   public DraggableElement draggable() {
      return this.draggable;
   }

   private void renderHorizontal(ItemStack[] var1, float var2, float var3, InterfaceModule var4, boolean var5) {
      Minecraft var6 = Minecraft.getInstance();
      float var7 = 20.0F * var2;
      float var8 = 3.0F * var2;
      float var9 = var7 * 4.0F + var8 * 2.0F;
      float var10 = var7 + var8 * 2.0F;
      this.draggable.setBounds(var9, var10);
      float var11 = Math.max(0.0F, Math.min(this.draggable.x(), var6.getWindow().getGuiScaledWidth() - var9));
      float var12 = Math.max(0.0F, Math.min(this.draggable.y(), var6.getWindow().getGuiScaledHeight() - var10));
      drawBlock(var11, var12, var9, var10, 7.0F * var2, var2, var3);
      GuiGraphicsExtractor var13 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var13 != null) {
         for (int var14 = 0; var14 < var1.length; var14++) {
            ItemStack var15 = var1[var14];
            float var16 = var11 + var8 + var14 * var7;
            float var17 = var12 + var8;
            RecoveredMfClass.rect(var16 + var2, var17 + var2, var7 - 2.0F * var2, var7 - 2.0F * var2)
               .color(alpha(-1, 0.045F))
               .radius(4.0F * var2)
               .hudGlow(false)
               .draw();
            if (!var15.isEmpty()) {
               float var18 = 16.0F * var2;
               float var19 = var11 + var8 + var14 * var7 + (var7 - var18) * 0.5F;
               float var20 = var12 + var8 + (var7 - var18) * 0.5F;
               RecoveredMfClass.flush();
               drawItem(var13, var15, var19, var20, var18);
               Matrix3x2fStack var21 = var13.pose();
               var21.pushMatrix();
               var21.translate(var19, var20);
               var21.scale(var18 / 16.0F);
               var13.itemDecorations(var6.font, var15, 0, 0);
               var21.popMatrix();
               drawLowDurabilitySignal(var15, var16 + var7 - 4.5F * var2, var17 + 1.5F * var2, var2);
            }
         }
      }
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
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
      var6.pushMatrix();
      var6.translate(var9, var10);
      var6.scale(var8);
      var0.item(var1, 0, 0);
      var6.popMatrix();
   }

   private static void drawRow(ItemStack var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      drawBlock(var1, var2, var3, var4, 8.0F * var5, var5, var6);
      float var7 = 12.0F * var5;
      float var8 = var1 + 6.0F * var5;
      float var9 = var2 + (var4 - var7) * 0.5F;
      GuiGraphicsExtractor var10 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var10 != null && var0 != null && !var0.isEmpty()) {
         RecoveredMfClass.flush();
         drawItem(var10, var0, var8, var9, var7);
      } else {
         float var11 = RecoveredMzClass.skycoreIcons().getWidth("k", var7 - 1.0F * var5);
         RecoveredMfClass.text(var8 + (var7 - var11) * 0.5F, var9 + 0.2F * var5, var7 - 1.0F * var5, "k")
            .font(RecoveredMzClass.skycoreIcons())
            .color(shade(alpha(-1, 0.1F), var6))
            .draw();
      }

      float var27 = var8 + var7 + 5.0F * var5;
      float var12 = 10.0F * var5;
      float var13 = var2 + (var4 - var12) * 0.5F;
      RecoveredMfClass.rect(var27, var13, 1.0F, var12).color(shade(alpha(-1, 0.03F), var6)).radius(10.0F).hudGlow(false).draw();
      String var14 = durabilityText(var0);
      float var15 = 7.0F * var5;
      float var16 = RecoveredMzClass.hudRegular().getWidth(var14, var15);
      float var17 = 7.0F * var5;
      float var18 = 4.0F * var5 + var16 + 3.0F * var5 + var17 + 3.0F * var5;
      float var19 = 10.0F * var5;
      float var20 = var27 + 1.0F + 6.0F * var5;
      float var21 = var2 + (var4 - var19) * 0.5F;
      RecoveredMfClass.rect(var20, var21, var18, var19).color(shade(alpha(-1, 0.02F), var6)).radius(5.0F * var5).hudGlow(false).draw();
      float var22 = var20 + 4.0F * var5;
      float var23 = var21 + (var19 - var15) * 0.5F - 0.6F * var5;
      RecoveredMfClass.text(var22, var23, var15, var14).font(RecoveredMzClass.hudRegular()).color(shade(alpha(-1, 0.5F), var6)).draw();
      float var24 = var22 + var16 + 3.0F * var5;
      float var25 = var21 + (var19 - var17) * 0.5F;
      float var26 = durabilityProgress(var0);
      drawLowDurabilitySignal(var0, var8 + var7 - 2.0F * var5, var9 - 2.0F * var5, var5);
      RecoveredMfClass.ring(var24, var25, var17).thickness(Math.max(1.0F, 1.1F * var5)).color(shade(alpha(-1, 0.03F), var6)).progress(1.0F).draw();
      if (var26 > 0.0F) {
         RecoveredMfClass.ring(var24, var25, var17)
            .thickness(Math.max(1.0F, 1.1F * var5))
            .color(shade(SkycoreClient.themes().accent(), var6))
            .progress(var26)
            .draw();
      }
   }
}
