package ru.skycore.ui.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.ViewModelModule;
import ru.skycore.recovered.RecoveredMfClass;
import ru.skycore.recovered.RecoveredMhClass;
import ru.skycore.recovered.RecoveredMzClass;
import ru.skycore.theme.ThemeManager;

public final class RecoveredWfClass extends Screen {
   private float dragAnimation;
   private HumanoidArm activeArm;
   private static final double SCROLL_STEP = 0.07;
   private static final double DRAG_SENS = 0.0048;
   private long lastAnimationAt;
   private final long openedAt = System.nanoTime();
   private float hoverAnimation;
   private final boolean showChrome;
   private double lastMx = Double.NaN;
   private double lastMy = Double.NaN;

   public void onClose() {
      ViewModelModule.INSTANCE.setWorldEditing(false);
      if (this.minecraft != null) {
         this.minecraft.setScreenAndShow(null);
      } else {
         super.onClose();
      }
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      ViewModelModule var6 = ViewModelModule.INSTANCE;
      if (var6.isDragging() && this.activeArm != null && var1.button() == 0) {
         double var7 = var2;
         double var9 = var4;
         if (Math.abs(var2) < 1.0E-4 && Math.abs(var4) < 1.0E-4 && !Double.isNaN(this.lastMx) && !Double.isNaN(this.lastMy)) {
            var7 = var1.x() - this.lastMx;
            var9 = var1.y() - this.lastMy;
         }

         var6.nudge(this.activeArm, var7 * 0.0048, -var9 * 0.0048, 0.0);
         this.lastMx = var1.x();
         this.lastMy = var1.y();
         return true;
      } else {
         return true;
      }
   }

   private void renderHint(int var1, int var2, ViewModelModule var3) {
      ThemeManager var4 = SkycoreClient.themes();
      float var5 = easeOutCubic(clamp((float)(System.nanoTime() - this.openedAt) / 2.2E8F, 0.0F, 1.0F));
      float var6 = 12.0F - (1.0F - var5) * 5.0F;
      String var7 = "ViewModel";
      String var8 = "Drag item   |   Wheel depth   |   Esc done";
      float var9 = 10.0F;
      float var10 = 9.0F;
      float var11 = 8.0F;
      float var12 = RecoveredMzClass.forWeight(600).getWidth(var7, var9);
      float var13 = RecoveredMzClass.forWeight(500).getWidth(var8, var10);
      float var14 = var12 + var11 + var13;
      float var15 = (this.width - var14) * 0.5F;
      RecoveredMfClass.text(var15, var6, var9, var7).font(RecoveredMzClass.forWeight(600)).color(alpha(var4.accent(), var5)).draw();
      RecoveredMfClass.text(var15 + var12 + var11, var6 + 0.5F, var10, var8)
         .font(RecoveredMzClass.forWeight(500))
         .color(alpha(var4.textSecondary(), 0.92F * var5))
         .draw();
      if (this.activeArm != null) {
         float var16 = smoothstep(this.hoverAnimation);
         float var17 = smoothstep(this.dragAnimation);
         float var18 = 8.0F + 4.0F * var17;
         float var19 = var1 - var18 * 0.5F;
         float var20 = var2 - var18 * 0.5F;
         RecoveredMfClass.rect(var19, var20, var18, var18)
            .color(alpha(var4.accent(), 0.025F * var5 * var16))
            .border(0.8F, alpha(var4.accent(), (0.38F + 0.42F * var17) * var5 * var16))
            .radius(var18 * 0.5F)
            .draw();
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      if (var1.button() == 0) {
         ViewModelModule.INSTANCE.setDragging(false);
         this.lastMx = Double.NaN;
         this.lastMy = Double.NaN;
         HumanoidArm var2 = this.hitTest(var1.x(), var1.y());
         ViewModelModule.INSTANCE.setHoveredArm(var2);
         this.activeArm = var2;
      }

      return true;
   }

   private boolean hasItem(HumanoidArm var1) {
      if (this.minecraft != null && this.minecraft.player != null) {
         HumanoidArm var2 = this.minecraft.player.getMainArm();
         InteractionHand var3 = var1 == var2 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
         ItemStack var4 = this.minecraft.player.getItemInHand(var3);
         return var4 != null && !var4.isEmpty();
      } else {
         return false;
      }
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      ViewModelModule var5 = ViewModelModule.INSTANCE;
      if (!var5.isEnabled()) {
         this.onClose();
      } else {
         HumanoidArm var6 = this.hitTest(var2, var3);
         if (!var5.isDragging()) {
            var5.setHoveredArm(var6);
            this.activeArm = var6;
         } else if (this.activeArm != null) {
            var5.setHoveredArm(this.activeArm);
         }

         this.updateAnimations(var5);
         if (this.showChrome && this.minecraft != null) {
            RecoveredMhClass.enter2D(var1, this.minecraft.getDeltaTracker());
            RecoveredMfClass.beginFrame();

            try {
               this.renderHint(var2, var3, var5);
               RecoveredMfClass.flush();
            } finally {
               RecoveredMhClass.exit2D();
            }
         }
      }
   }

   public void removed() {
      ViewModelModule.INSTANCE.setWorldEditing(false);
      super.removed();
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public boolean keyPressed(KeyEvent var1) {
      if (var1.key() == 256) {
         this.onClose();
         return true;
      } else {
         return true;
      }
   }

   public RecoveredWfClass() {
      this(true);
   }

   private static float approach(float var0, float var1, float var2, float var3) {
      float var4 = 1.0F - (float)Math.pow(var3, var2);
      float var5 = var0 + (var1 - var0) * var4;
      return Math.abs(var1 - var5) < 0.001F ? var1 : var5;
   }

   private static float easeOutCubic(float var0) {
      float var1 = 1.0F - clamp(var0, 0.0F, 1.0F);
      return 1.0F - var1 * var1 * var1;
   }

   private static float smoothstep(float var0) {
      var0 = clamp(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   private static int alpha(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = Math.round(var2 * clamp(var1, 0.0F, 1.0F));
      return var0 & 16777215 | var3 << 24;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (var1.button() != 0) {
         return true;
      }

      HumanoidArm var3 = this.hitTest(var1.x(), var1.y());
      if (var3 == null) {
         return true;
      }

      this.activeArm = var3;
      ViewModelModule.INSTANCE.setHoveredArm(var3);
      ViewModelModule.INSTANCE.setDragging(true);
      this.lastMx = var1.x();
      this.lastMy = var1.y();
      return true;
   }

   private void updateAnimations(ViewModelModule var1) {
      long var2 = System.nanoTime();
      float var4 = clamp((float)(var2 - this.lastAnimationAt) / 1.0E9F, 0.0F, 0.05F);
      this.lastAnimationAt = var2;
      float var5 = this.activeArm == null ? 0.0F : 1.0F;
      float var6 = var1.isDragging() && this.activeArm != null ? 1.0F : 0.0F;
      this.hoverAnimation = approach(this.hoverAnimation, var5, var4, 8.0E-5F);
      this.dragAnimation = approach(this.dragAnimation, var6, var4, 2.0E-5F);
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      HumanoidArm var9 = ViewModelModule.INSTANCE.isDragging() ? this.activeArm : this.hitTest(var1, var3);
      if (var9 != null && var7 != 0.0) {
         ViewModelModule.INSTANCE.setHoveredArm(var9);
         ViewModelModule.INSTANCE.nudgeZ(var9, var7 * 0.07);
         return true;
      } else {
         return true;
      }
   }

   private void forceFreeCursor() {
      Minecraft var1 = this.minecraft;
      if (var1 != null && var1.mouseHandler != null && var1.mouseHandler.isMouseGrabbed()) {
         var1.mouseHandler.releaseMouse();
      }
   }

   public RecoveredWfClass(boolean var1) {
      super(Component.literal("ViewModel Editor"));
      this.lastAnimationAt = System.nanoTime();
      this.showChrome = var1;
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   private HumanoidArm hitTest(double var1, double var3) {
      if (this.minecraft != null && this.minecraft.player != null) {
         HumanoidArm var5 = var1 < this.width * 0.5 ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
         return this.hasItem(var5) ? var5 : null;
      } else {
         return null;
      }
   }

   public void tick() {
      this.forceFreeCursor();
      ViewModelModule var1 = ViewModelModule.INSTANCE;
      if (!var1.isEnabled() || !var1.isWorldEditing()) {
         this.onClose();
      }
   }

   public void init() {
      super.init();
      this.forceFreeCursor();
   }
}
