package ru.skycore.recovered;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;
import ru.skycore.mixin.GuiGraphicsExtractorMixin_j;

public final class RecoveredMfClass {
   private static boolean hudSuperellipse;
   private static final float ICON_GLOW_STRENGTH = 0.48F;
   private static final float ICON_GLOW_BLUR = 8.0F;
   private static int hudGlowColor;
   private static int hudIconGlowColor;
   private static boolean hudPanelGlow;
   private static final RecoveredMfClass.FrameState FRAME_STATE = new RecoveredMfClass.FrameState();
   private static final Deque<ScreenRectangle> SCISSORS = new ArrayDeque<>();
   private static boolean hudPanelOutline = true;
   private static float backdropBlurScale = 1.0F;
   private static final float ICON_GLOW_GLYPH_PAD = 0.25F;
   private static final float ICON_GLOW_TEXTURE_PAD = 0.4F;

   public static void hudIconGlow(float var0, float var1, float var2, float var3, float var4, float var5) {
      if (hudIconGlowColor != 0 && !(var2 <= 0.0F) && !(var3 <= 0.0F) && !(var4 <= 0.0F) && !(var5 <= 0.0F)) {
         GuiGraphicsExtractor var6 = RecoveredMhClass.currentGuiGraphicsExtractor();
         if (var6 != null) {
            queueHudIconHalo(var6, var0, var1, var2, 0.25F * var5, clamp(var3, 0.0F, 1.0F) * clamp(var4, 0.0F, 1.0F), var5);
         }
      }
   }

   private static boolean hasEmptyScissor() {
      ScreenRectangle var0 = currentScissor();
      return var0 != null && (var0.width() <= 0 || var0.height() <= 0);
   }

   public static void beginFrame() {
      RecoveredMfClass.FrameState var0 = FRAME_STATE;
      var0.queued.clear();
      var0.pendingCount = 0;
      SCISSORS.clear();
   }

   public static void setBackdropBlurScale(float var0) {
      backdropBlurScale = Math.max(0.0F, Math.min(1.0F, var0));
   }

   public static ScreenRectangle activeScissor() {
      return currentScissor();
   }

   public static RecoveredMfClass.ColorGridBuilder colorGrid(float var0, float var1, float var2, int var3, int[] var4) {
      return new RecoveredMfClass.ColorGridBuilder(var0, var1, var2, var3, var4);
   }

   public static int pendingDrawCount() {
      return FRAME_STATE.pendingCount;
   }

   public static void setHudPanelStyle(boolean var0, boolean var1) {
      hudPanelOutline = var0;
      hudPanelGlow = var1;
   }

   public static RecoveredMfClass.RingBuilder ring(float var0, float var1, float var2) {
      return new RecoveredMfClass.RingBuilder(var0, var1, var2);
   }

   private static void drawVanillaGlyph(float var0, float var1, RecoveredMtClass var2, RecoveredMtClass.Glyph var3) {
      flush();
      GuiGraphicsExtractor var4 = RecoveredMhClass.currentGuiGraphicsExtractor();
      Font var5 = RecoveredMgClass.mc.font;
      float var6 = var2.size() / 9.0F;
      float var7 = var2.font().ascender(var2.size()) - 7.0F * var6;
      Matrix3x2fStack var8 = var4.pose();
      ScreenRectangle var9 = currentScissor();
      if (var9 != null) {
         var4.enableScissor(var9.left(), var9.top(), var9.right(), var9.bottom());
      }

      var8.pushMatrix();

      try {
         var8.translate(var0, var1 + var7);
         var8.scale(var6, var6);
         var4.text(var5, var3.vanillaText(), 0, 0, var3.color(), false);
      } finally {
         var8.popMatrix();
         if (var9 != null) {
            var4.disableScissor();
         }
      }
   }

   private static float clamp(float var0, float var1, float var2) {
      return Math.max(var1, Math.min(var2, var0));
   }

   public static void setHudGlowColor(int var0) {
      hudGlowColor = var0;
   }

   public static void popScissor() {
      if (SCISSORS.isEmpty()) {
         throw new IllegalStateException("No active render scissor");
      }

      SCISSORS.pop();
   }

   private static void queueHudIconHalo(GuiGraphicsExtractor var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      float var7 = (hudIconGlowColor >>> 24 & 0xFF) / 255.0F;
      int var8 = Math.round(26.4F * var7 * var5);
      float var9 = var3 * var4;
      if (var8 > 0 && !(var9 <= 0.01F)) {
         int var10 = hudIconGlowColor & 16777215 | var8 << 24;
         FRAME_STATE.queued
            .add(
               RecoveredOeClass.shadow(
                  var0.pose(), var1 - var9, var2 - var9, var1 + var9, var2 + var9, var9, var9, var9, var9, 8.0F * var6, var10, currentScissor()
               )
            );
         FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
      }
   }

   public static int lastFlushedDrawCount() {
      return FRAME_STATE.lastFlushedCount;
   }

   public static boolean isPointScissored(float var0, float var1) {
      if (SCISSORS.isEmpty()) {
         return false;
      }

      ScreenRectangle var2 = SCISSORS.peek();
      return var0 < var2.left() || var0 >= var2.right() || var1 < var2.top() || var1 >= var2.bottom();
   }

   public static void hudItemGlow(float var0, float var1, float var2) {
      if (hudIconGlowColor != 0 && !(var2 <= 0.0F)) {
         GuiGraphicsExtractor var3 = RecoveredMhClass.currentGuiGraphicsExtractor();
         if (var3 != null) {
            queueHudIconHalo(var3, var0 + var2 * 0.5F, var1 + var2 * 0.5F, var2, 0.4F, 1.0F, 1.0F);
         }
      }
   }

   public static RecoveredMfClass.RectBuilder rect(float var0, float var1, float var2, float var3) {
      return new RecoveredMfClass.RectBuilder(var0, var1, var2, var3);
   }

   public static void skycoreTagHead(float var0, float var1, float var2, Identifier var3, int var4, float var5, int var6) {
      if (!(var2 <= 0.0F) && !hasEmptyScissor()) {
         GuiGraphicsExtractor var7 = RecoveredMhClass.currentGuiGraphicsExtractor();
         FRAME_STATE.queued.add(RecoveredOgClass.head(var7.pose(), var0, var1, var2, var3, var4, var5, var6, currentScissor()));
         FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
      }
   }

   public static void setHudSuperellipse(boolean var0) {
      hudSuperellipse = var0;
   }

   public static void pushScissor(float var0, float var1, float var2, float var3) {
      if (Float.isFinite(var0) && Float.isFinite(var1) && Float.isFinite(var2) && Float.isFinite(var3) && !(var2 <= 0.0F) && !(var3 <= 0.0F)) {
         int var4 = (int)Math.floor(var0);
         int var5 = (int)Math.floor(var1);
         int var6 = (int)Math.ceil((double)var0 + var2);
         int var7 = (int)Math.ceil((double)var1 + var3);
         Window var8 = RecoveredMgClass.mc.getWindow();
         ScreenRectangle var9 = new ScreenRectangle(0, 0, var8.getGuiScaledWidth(), var8.getGuiScaledHeight());
         ScreenRectangle var10 = new ScreenRectangle(var4, var5, Math.max(0, var6 - var4), Math.max(0, var7 - var5));
         var10 = var10.intersection(var9);
         if (var10 != null && !SCISSORS.isEmpty()) {
            var10 = var10.intersection(SCISSORS.peek());
         }

         SCISSORS.push(var10 != null && var10.width() > 0 && var10.height() > 0 ? var10 : ScreenRectangle.empty());
      } else {
         SCISSORS.push(ScreenRectangle.empty());
      }
   }

   public static void skycoreTagGradient(float var0, float var1, float var2, float var3, float var4, int var5, int var6) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F) && !hasEmptyScissor()) {
         GuiGraphicsExtractor var7 = RecoveredMhClass.currentGuiGraphicsExtractor();
         FRAME_STATE.queued.add(RecoveredOgClass.gradient(var7.pose(), var0, var1, var2, var3, var4, var5, var6, currentScissor()));
         FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
      }
   }

   public static void skycoreTagRect(float var0, float var1, float var2, float var3, float var4, int var5) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F) && !hasEmptyScissor()) {
         GuiGraphicsExtractor var6 = RecoveredMhClass.currentGuiGraphicsExtractor();
         FRAME_STATE.queued.add(RecoveredOgClass.rect(var6.pose(), var0, var1, var2, var3, var4, var5, currentScissor()));
         FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
      }
   }

   private static ScreenRectangle currentScissor() {
      return SCISSORS.peek();
   }

   public static void menuBackground(float var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
      if (!(var2 <= 0.0F) && !(var3 <= 0.0F) && !hasEmptyScissor() && RecoveredMhClass.isIn2D()) {
         GuiGraphicsExtractor var9 = RecoveredMhClass.currentGuiGraphicsExtractor();
         if (var9 != null) {
            RecoveredMfClass.FrameState var10 = FRAME_STATE;
            var10.queued.add(new RecoveredOdClass(var9.pose(), var0, var1, var0 + var2, var1 + var3, var5, var6, var4, var7, var8, currentScissor()));
            var10.pendingCount = var10.queued.size();
         }
      }
   }

   public static void coloredText(float var0, float var1, RecoveredMtClass var2) {
      if (!var2.glyphs().isEmpty() && !(var2.size() <= 0.0F) && !hasEmptyScissor()) {
         if (!RecoveredMhClass.isIn2D()) {
            throw new IllegalStateException("Render2D.coloredText requires a 2D render context");
         }

         if (var2.needsFallback()) {
            for (RecoveredMtClass.Glyph var4 : var2.glyphs()) {
               if (var4.vanillaText() != null) {
                  drawVanillaGlyph(var0 + var4.x(), var1, var2, var4);
               } else {
                  text(var0 + var4.x(), var1, var2.size(), var4.text()).font(var2.font()).color(var4.color()).draw();
               }
            }
         } else {
            GuiGraphicsExtractor var3 = RecoveredMhClass.currentGuiGraphicsExtractor();
            FRAME_STATE.queued.add(new RecoveredNxClass(var3.pose(), var0, var1, var2, currentScissor()));
            FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
         }
      }
   }

   private RecoveredMfClass() {
   }

   public static RecoveredMfClass.TextureBuilder texture(float var0, float var1, float var2, float var3, Identifier var4) {
      return new RecoveredMfClass.TextureBuilder(var0, var1, var2, var3, var4);
   }

   public static RecoveredMfClass.TextBuilder text(float var0, float var1, float var2, String var3) {
      return new RecoveredMfClass.TextBuilder(var0, var1, var2, var3);
   }

   public static void skycoreTagHead(float var0, float var1, float var2, Identifier var3, float var4) {
      if (!(var2 <= 0.0F) && !hasEmptyScissor()) {
         GuiGraphicsExtractor var5 = RecoveredMhClass.currentGuiGraphicsExtractor();
         FRAME_STATE.queued.add(RecoveredOgClass.head(var5.pose(), var0, var1, var2, var3, var4, currentScissor()));
         FRAME_STATE.pendingCount = FRAME_STATE.queued.size();
      }
   }

   public static void setHudIconGlowColor(int var0) {
      hudIconGlowColor = var0;
   }

   public static int flush() {
      RecoveredMfClass.FrameState var0 = FRAME_STATE;
      GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
      if (var1 == null) {
         var0.queued.clear();
         var0.lastFlushedCount = 0;
         var0.pendingCount = 0;
         return 0;
      }

      GuiGraphicsExtractorMixin_j var2 = (GuiGraphicsExtractorMixin_j)var1;
      int var3 = 0;
      int var4 = 0;

      while (var4 < var0.queued.size()) {
         GuiElementRenderState var5 = var0.queued.get(var4);
         int var6 = var4 + 1;
         if (var5 instanceof RecoveredNuClass var7) {
            while (var6 < var0.queued.size() && var6 - var4 < 64 && RecoveredOhClass.compatible(var7, var0.queued.get(var6))) {
               var6++;
            }

            if (var6 - var4 > 1) {
               var5 = new RecoveredOhClass(var0.queued.subList(var4, var6));
            }
         }

         var2.getGuiRenderState().addGuiElement(var5);
         var3++;
         var4 = var6;
      }

      var0.queued.clear();
      var0.pendingCount = 0;
      var0.lastFlushedCount = var3;
      return var3;
   }

   public static final class ColorGridBuilder {
      private final int[] colors;
      private float selectedThickness;
      private final float x;
      private final float cellSize;
      private int color = -1;
      private float radius;
      private float hoveredThickness;
      private int hoveredIndex;
      private final int columns;
      private final float y;
      private int selectedIndex = -1;

      private ColorGridBuilder(float var1, float var2, float var3, int var4, int[] var5) {
         this.hoveredIndex = -1;
         this.x = var1;
         this.y = var2;
         this.cellSize = var3;
         this.columns = var4;
         this.colors = Objects.requireNonNull(var5, "colors");
      }

      public RecoveredMfClass.ColorGridBuilder color(int var1) {
         this.color = var1;
         return this;
      }

      public RecoveredMfClass.ColorGridBuilder radius(float var1) {
         this.radius = Math.max(0.0F, var1);
         return this;
      }

      public RecoveredMfClass.ColorGridBuilder selected(int var1, float var2) {
         this.selectedIndex = var1;
         this.selectedThickness = Math.max(0.0F, var2);
         return this;
      }

      public void draw() {
         if (!(this.cellSize <= 0.0F) && this.columns > 0 && this.colors.length != 0 && !RecoveredMfClass.hasEmptyScissor()) {
            if (!RecoveredMhClass.isIn2D()) {
               throw new IllegalStateException("Render2D.colorGrid().draw() can only be used inside a 2D render context");
            }

            GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var1 == null) {
               throw new IllegalStateException("Render2D.colorGrid().draw() requires an active GuiGraphicsExtractor");
            }

            RecoveredMfClass.FrameState var2 = RecoveredMfClass.FRAME_STATE;
            var2.queued
               .add(
                  new RecoveredNwClass(
                     var1.pose(),
                     this.x,
                     this.y,
                     this.cellSize,
                     this.columns,
                     this.radius,
                     this.color,
                     this.selectedIndex,
                     this.selectedThickness,
                     this.hoveredIndex,
                     this.hoveredThickness,
                     this.colors,
                     RecoveredMfClass.currentScissor()
                  )
               );
            var2.pendingCount = var2.queued.size();
         }
      }

      public RecoveredMfClass.ColorGridBuilder hovered(int var1, float var2) {
         this.hoveredIndex = var1;
         this.hoveredThickness = Math.max(0.0F, var2);
         return this;
      }
   }

   public static final class FrameState {
      private int pendingCount;
      private int lastFlushedCount;
      private final List<GuiElementRenderState> queued = new ArrayList<>(128);

      private FrameState() {
      }
   }

   public static final class RectBuilder {
      private float bottomRightRadius;
      private final float y;
      private float backdropBlurOpacity;
      private final float height;
      private final float x;
      private float borderThickness;
      private int shadowColor;
      private float backdropBlurRadius;
      private int topRightColor;
      private float bottomLeftRadius;
      private final float width;
      private int borderColor;
      private float topLeftRadius;
      private float hudPanelScale;
      private static final float BLUR_TINT_SCALE = 0.8F;
      private boolean hudGlow;
      private float shadowBlur;
      private float topRightRadius;
      private int topLeftColor = -1;
      private float hudPanelOpacity;
      private int bottomRightColor;
      private int bottomLeftColor;
      private boolean matteBackdropBlur;
      private boolean hudPanel;

      public RecoveredMfClass.RectBuilder blur(float var1, float var2) {
         this.matteBackdropBlur = true;
         return this.blurInternal(var1, var2);
      }

      public RecoveredMfClass.RectBuilder radius(float var1) {
         return this.radius(var1, var1, var1, var1);
      }

      public RecoveredMfClass.RectBuilder border(float var1, int var2) {
         this.borderThickness = Math.max(0.0F, var1);
         this.borderColor = var2;
         return this;
      }

      private boolean queueBackdropBlur(RecoveredMfClass.FrameState var1, GuiGraphicsExtractor var2) {
         float var3 = this.backdropBlurRadius * RecoveredMfClass.backdropBlurScale;
         if (!(var3 <= 0.05F) && !(this.backdropBlurOpacity <= 0.01F)) {
            GpuTextureView var4 = this.matteBackdropBlur ? RecoveredMsClass.acquireView() : RecoveredMqClass.acquireView();
            if (var4 == null) {
               return false;
            }

            int var5 = Math.max(1, RecoveredMgClass.mc.getWindow().getGuiScale());
            int var6 = Math.round((this.topLeftColor >>> 24 & 0xFF) * 0.8F);
            RecoveredOjClass var7 = this.matteBackdropBlur
               ? new RecoveredOcClass(
                  var2.pose(),
                  this.x,
                  this.y,
                  this.x + this.width,
                  this.y + this.height,
                  this.topLeftColor & 16777215 | var6 << 24,
                  this.topLeftRadius + (RecoveredMfClass.hudSuperellipse && this.topLeftRadius > 0.0F && this.topLeftRadius < 512.0F ? 512.0F : 0.0F),
                  var3 * var5,
                  this.backdropBlurOpacity,
                  var4,
                  RecoveredMfClass.currentScissor()
               )
               : new RecoveredNvClass(
                  var2.pose(),
                  this.x,
                  this.y,
                  this.x + this.width,
                  this.y + this.height,
                  this.topLeftColor & 16777215 | var6 << 24,
                  this.topLeftRadius + (RecoveredMfClass.hudSuperellipse && this.topLeftRadius > 0.0F && this.topLeftRadius < 512.0F ? 512.0F : 0.0F),
                  var3 * var5,
                  this.backdropBlurOpacity,
                  var4,
                  RecoveredMfClass.currentScissor()
               );
            var1.queued.add(var7);
            if (this.borderThickness > 0.0F && this.borderColor >>> 24 != 0) {
               var1.queued
                  .add(
                     new RecoveredOeClass(
                        var2.pose(),
                        this.x,
                        this.y,
                        this.x + this.width,
                        this.y + this.height,
                        0,
                        this.topLeftRadius + (RecoveredMfClass.hudSuperellipse && this.topLeftRadius > 0.0F && this.topLeftRadius < 512.0F ? 512.0F : 0.0F),
                        this.borderThickness,
                        this.borderColor,
                        RecoveredMfClass.currentScissor()
                     )
                  );
            }

            var1.pendingCount = var1.queued.size();
            return true;
         } else {
            return false;
         }
      }

      public RecoveredMfClass.RectBuilder shadow(int var1, float var2) {
         this.shadowColor = var1;
         this.shadowBlur = Math.max(0.0F, var2);
         return this;
      }

      public RecoveredMfClass.RectBuilder color(int var1, int var2, int var3, int var4) {
         this.topLeftColor = var1;
         this.topRightColor = var2;
         this.bottomRightColor = var3;
         this.bottomLeftColor = var4;
         return this;
      }

      public RecoveredMfClass.RectBuilder color(int var1) {
         return this.color(var1, var1, var1, var1);
      }

      private void queueShadow(RecoveredMfClass.FrameState var1, GuiGraphicsExtractor var2) {
         int var3 = this.shadowColor;
         float var4 = this.shadowBlur;
         if (this.hudGlow
            && var3 >>> 24 == 0
            && RecoveredMfClass.hudGlowColor != 0
            && this.matteBackdropBlur
            && this.backdropBlurRadius * RecoveredMfClass.backdropBlurScale > 0.05F
            && this.backdropBlurOpacity > 0.01F) {
            float var5 = (this.topLeftColor >>> 24 & 0xFF) / 255.0F;
            int var6 = Math.round(68.0F * this.backdropBlurOpacity * var5);
            var3 = RecoveredMfClass.hudGlowColor & 16777215 | var6 << 24;
            var4 = Math.max(6.0F, Math.min(11.0F, this.topLeftRadius * 0.9F));
         }

         if (var3 >>> 24 != 0 && !(var4 <= 0.0F)) {
            int var10 = this.backdropBlurRadius * RecoveredMfClass.backdropBlurScale > 0.05F && this.backdropBlurOpacity > 0.01F ? 1 : 0;
            RecoveredOeClass var11 = var10 != 0
               ? RecoveredOeClass.glassShadow(
                  var2.pose(),
                  this.x,
                  this.y,
                  this.x + this.width,
                  this.y + this.height,
                  this.topLeftRadius,
                  this.topRightRadius,
                  this.bottomRightRadius,
                  this.bottomLeftRadius,
                  var4,
                  var3,
                  RecoveredMfClass.currentScissor()
               )
               : RecoveredOeClass.shadow(
                  var2.pose(),
                  this.x,
                  this.y,
                  this.x + this.width,
                  this.y + this.height,
                  this.topLeftRadius,
                  this.topRightRadius,
                  this.bottomRightRadius,
                  this.bottomLeftRadius,
                  var4,
                  var3,
                  RecoveredMfClass.currentScissor()
               );
            var1.queued.add(var11);
         }
      }

      public RecoveredMfClass.RectBuilder radius(float var1, float var2, float var3, float var4) {
         this.topLeftRadius = Math.max(0.0F, var1);
         this.topRightRadius = Math.max(0.0F, var2);
         this.bottomRightRadius = Math.max(0.0F, var3);
         this.bottomLeftRadius = Math.max(0.0F, var4);
         return this;
      }

      public RecoveredMfClass.RectBuilder blur(float var1) {
         return this.blur(var1, 1.0F);
      }

      public void draw() {
         if (!(this.width <= 0.0F) && !(this.height <= 0.0F) && !RecoveredMfClass.hasEmptyScissor()) {
            if (!RecoveredMhClass.isIn2D()) {
               throw new IllegalStateException("Render2D.draw() can only be used inside a 2D render context");
            }

            GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var1 == null) {
               throw new IllegalStateException("Render2D.draw() requires an active GuiGraphicsExtractor");
            }

            RecoveredMfClass.FrameState var2 = RecoveredMfClass.FRAME_STATE;
            this.queueShadow(var2, var1);
            if (this.queueBackdropBlur(var2, var1)) {
               if (this.hudPanel) {
                  this.drawHudPanelOutline();
               }
            } else {
               RecoveredOeClass var3 = new RecoveredOeClass(
                  var1.pose(),
                  this.x,
                  this.y,
                  this.x + this.width,
                  this.y + this.height,
                  this.topLeftColor,
                  this.bottomLeftColor,
                  this.bottomRightColor,
                  this.topRightColor,
                  this.topLeftRadius + (RecoveredMfClass.hudSuperellipse && this.topLeftRadius > 0.0F && this.topLeftRadius < 512.0F ? 512.0F : 0.0F),
                  this.topRightRadius,
                  this.bottomRightRadius,
                  this.bottomLeftRadius,
                  this.borderThickness,
                  this.borderColor,
                  RecoveredMfClass.currentScissor()
               );
               var2.queued.add(var3);
               var2.pendingCount = var2.queued.size();
               if (this.hudPanel) {
                  this.drawHudPanelOutline();
               }
            }
         }
      }

      private void drawHudPanelOutline() {
         if (!(this.hudPanelOpacity <= 0.01F)) {
            float var1 = this.hudPanelScale;
            if (RecoveredMfClass.hudPanelGlow) {
               int var2 = this.topLeftColor >>> 24 & 0xFF;
               int var3 = this.topLeftColor & 16777215;

               for (int var4 = 3; var4 >= 1; var4--) {
                  float var5 = (var4 == 1 ? 0.25F : (var4 == 2 ? 0.75F : 1.5F)) * var1;
                  int var6 = Math.round(var2 * (var4 == 1 ? 0.35F : (var4 == 2 ? 0.22F : 0.12F)) * this.hudPanelOpacity);
                  RecoveredMfClass.rect(this.x - var5, this.y - var5, this.width + 2.0F * var5, this.height + 2.0F * var5)
                     .color(0)
                     .radius(this.topLeftRadius + var5, this.topRightRadius + var5, this.bottomRightRadius + var5, this.bottomLeftRadius + var5)
                     .border(Math.max(0.8F, 2.0F * var1), var3 | var6 << 24)
                     .hudGlow(false)
                     .draw();
               }
            }

            if (RecoveredMfClass.hudPanelOutline) {
               RecoveredMfClass.rect(this.x, this.y, this.width, this.height)
                  .color(0)
                  .radius(this.topLeftRadius, this.topRightRadius, this.bottomRightRadius, this.bottomLeftRadius)
                  .border(Math.max(0.5F, 0.6F * var1), Math.round(13.0F * this.hudPanelOpacity) << 24 | 16777215)
                  .hudGlow(false)
                  .draw();
            }
         }
      }

      public RecoveredMfClass.RectBuilder hudGlow(boolean var1) {
         this.hudGlow = var1;
         return this;
      }

      private RectBuilder(float var1, float var2, float var3, float var4) {
         this.topRightColor = -1;
         this.bottomRightColor = -1;
         this.bottomLeftColor = -1;
         this.borderColor = 0;
         this.shadowColor = 0;
         this.backdropBlurOpacity = 1.0F;
         this.hudGlow = true;
         this.hudPanelScale = 1.0F;
         this.hudPanelOpacity = 1.0F;
         this.x = var1;
         this.y = var2;
         this.width = var3;
         this.height = var4;
      }

      public RecoveredMfClass.RectBuilder glass(float var1, float var2, float var3) {
         this.matteBackdropBlur = false;
         return this.color(RecoveredPmClass.multiplyAlpha(RecoveredPpClass.BACKGROUND_PRIMARY_50, var1))
            .border(Math.max(0.5F, var2), RecoveredPmClass.multiplyAlpha(RecoveredPpClass.OUTLINES_MEDIUM, var1))
            .blurInternal(var3, var1);
      }

      private RecoveredMfClass.RectBuilder blurInternal(float var1, float var2) {
         this.backdropBlurRadius = Math.max(0.0F, var1);
         this.backdropBlurOpacity = Math.max(0.0F, Math.min(1.0F, var2));
         return this;
      }

      public RecoveredMfClass.RectBuilder hudPanel(float var1, float var2) {
         this.hudPanel = true;
         this.hudPanelScale = Math.max(0.1F, var1);
         this.hudPanelOpacity = RecoveredMfClass.clamp(var2, 0.0F, 1.0F);
         return this;
      }
   }

   public static final class RingBuilder {
      private int color;
      private float progress;
      private int bottomColor;
      private int waveStyle;
      private final float size;
      private final float x;
      private float thickness = 1.0F;
      private final float y;

      public RecoveredMfClass.RingBuilder color(int var1, int var2) {
         this.color = var1;
         this.bottomColor = var2;
         return this;
      }

      public RecoveredMfClass.RingBuilder thickness(float var1) {
         this.thickness = Math.max(0.0F, var1);
         return this;
      }

      public void draw() {
         if (!(this.size <= 0.0F) && !(this.thickness <= 0.0F) && this.color >>> 24 != 0 && !RecoveredMfClass.hasEmptyScissor()) {
            if (!RecoveredMhClass.isIn2D()) {
               throw new IllegalStateException("Render2D.ring().draw() can only be used inside a 2D render context");
            }

            GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var1 == null) {
               throw new IllegalStateException("Render2D.ring().draw() requires an active GuiGraphicsExtractor");
            }

            RecoveredMfClass.FrameState var2 = RecoveredMfClass.FRAME_STATE;
            var2.queued
               .add(
                  new RecoveredOfClass(
                     var1.pose(),
                     this.x,
                     this.y,
                     this.size,
                     this.thickness,
                     this.color,
                     this.bottomColor,
                     this.progress,
                     this.waveStyle,
                     RecoveredMfClass.currentScissor()
                  )
               );
            var2.pendingCount = var2.queued.size();
         }
      }

      public RecoveredMfClass.RingBuilder wavy(boolean var1) {
         this.waveStyle = var1 ? 2 : 0;
         return this;
      }

      public RecoveredMfClass.RingBuilder color(int var1) {
         return this.color(var1, var1);
      }

      public RecoveredMfClass.RingBuilder wavyTrack(boolean var1) {
         this.waveStyle = var1 ? 1 : 0;
         return this;
      }

      private RingBuilder(float var1, float var2, float var3) {
         this.color = -1;
         this.bottomColor = -1;
         this.progress = 1.0F;
         this.x = var1;
         this.y = var2;
         this.size = var3;
      }

      public RecoveredMfClass.RingBuilder progress(float var1) {
         this.progress = Math.max(0.0F, Math.min(1.0F, var1));
         return this;
      }
   }

   public static final class TextBuilder {
      private float scale;
      private int color;
      private int outlineColor;
      private float offsetX;
      private float outlineThickness;
      private RecoveredNeClass font;
      private float oblique;
      private RecoveredNhClass align;
      private float letterSpacing;
      private final float x;
      private float offsetY;
      private final float y;
      private final float size;
      private final String text;
      private int weight = 500;

      public RecoveredMfClass.TextBuilder font(Identifier var1) {
         this.font = RecoveredNeClass.load(var1);
         return this;
      }

      public RecoveredMfClass.TextBuilder oblique(float var1) {
         this.oblique = var1;
         return this;
      }

      public void draw() {
         if (!this.text.isEmpty() && !(this.size <= 0.0F) && !(this.scale <= 0.001F) && !RecoveredMfClass.hasEmptyScissor()) {
            if (!RecoveredMhClass.isIn2D()) {
               throw new IllegalStateException("Render2D.text().draw() can only be used inside a 2D render context");
            }

            GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var1 == null) {
               throw new IllegalStateException("Render2D.text().draw() requires an active GuiGraphicsExtractor");
            }

            RecoveredNeClass var2 = this.resolveFont();
            float var3 = this.size * this.scale;
            String var4 = normalizeCommonPunctuation(this.text);
            RecoveredNcClass.Parsed var5 = !var4.contains("${") && var4.indexOf(167) < 0 ? null : RecoveredNcClass.parse(var4, this.color);
            if (var5 != null) {
               var4 = var5.text();
            }

            RecoveredNeClass.Paragraph var6 = var2.shape(var4);
            if (var6.missingGlyphs()) {
               this.drawVanillaFallback(var1, var2, var3);
            } else {
               float var7 = this.offsetY - (var3 - this.size) * 0.5F;
               RecoveredMfClass.FrameState var8 = RecoveredMfClass.FRAME_STATE;
               if (RecoveredMfClass.hudIconGlowColor != 0
                  && (
                     var2 == RecoveredMzClass.csGuiIcons()
                        || var2 == RecoveredMzClass.clickGuiIcons()
                        || var2 == RecoveredMzClass.skycore()
                        || var2 == RecoveredMzClass.skycoreNew()
                  )) {
                  float var9 = (this.color >>> 24 & 0xFF) / 255.0F;
                  float var10 = (RecoveredMfClass.hudIconGlowColor >>> 24 & 0xFF) / 255.0F;
                  float var11 = this.letterSpacing * this.scale;
                  float var12 = Float.POSITIVE_INFINITY;
                  float var13 = Float.POSITIVE_INFINITY;
                  float var14 = Float.NEGATIVE_INFINITY;
                  float var15 = Float.NEGATIVE_INFINITY;
                  float var16 = this.y + var7 + var2.ascender(var3);
                  float var17 = var2.lineHeight(var3);

                  for (int var18 = 0; var18 < var6.lines().size(); var18++) {
                     RecoveredNeClass.Line var19 = var6.lines().get(var18);
                     float var20 = var19.width(var3, var11);

                     float var21 = switch (this.align) {
                        case LEFT -> this.x;
                        case CENTER -> this.x - var20 * 0.5F;
                        case RIGHT -> this.x - var20;
                     };
                     var21 += this.offsetX;
                     float var22 = var16 + var17 * var18;

                     for (int var23 = 0; var23 < var19.glyphCount(); var23++) {
                        RecoveredNgClass var24 = var19.glyphAt(var23);
                        if (var24.hasGeometry()) {
                           float var25 = var21 + var19.penX(var23, var3, var11);
                           var12 = Math.min(var12, var25 + var24.left() * var3);
                           var14 = Math.max(var14, var25 + var24.right() * var3);
                           var13 = Math.min(var13, var22 - var24.top() * var3);
                           var15 = Math.max(var15, var22 - var24.bottom() * var3);
                        }
                     }
                  }

                  if (var12 <= var14 && var13 <= var15) {
                     RecoveredMfClass.queueHudIconHalo(var1, (var12 + var14) * 0.5F, (var13 + var15) * 0.5F, var3, 0.25F, var9, 1.0F);
                  }

                  int var27 = Math.round(33.6F * var10 * var9);
                  if (var27 > 0) {
                     int var28 = RecoveredMfClass.hudIconGlowColor & 16777215 | var27 << 24;
                     var8.queued
                        .add(
                           new RecoveredOaClass(
                              var1.pose(),
                              var2,
                              this.x,
                              this.y,
                              var3,
                              var6,
                              var28,
                              0,
                              0.0F,
                              this.letterSpacing * this.scale,
                              this.align,
                              this.offsetX,
                              var7,
                              this.oblique,
                              RecoveredMfClass.currentScissor()
                           )
                        );
                  }
               }

               RecoveredOjClass var26 = var2.isExpensive()
                  ? new RecoveredNzClass(
                     var1.pose(),
                     var2,
                     this.x,
                     this.y,
                     var3,
                     var6,
                     this.color,
                     this.outlineColor,
                     this.outlineThickness * this.scale,
                     this.letterSpacing * this.scale,
                     this.align,
                     this.offsetX,
                     var7,
                     this.oblique,
                     RecoveredMfClass.currentScissor(),
                     var5 == null ? null : var5.colors()
                  )
                  : new RecoveredOaClass(
                     var1.pose(),
                     var2,
                     this.x,
                     this.y,
                     var3,
                     var6,
                     this.color,
                     this.outlineColor,
                     this.outlineThickness * this.scale,
                     this.letterSpacing * this.scale,
                     this.align,
                     this.offsetX,
                     var7,
                     this.oblique,
                     RecoveredMfClass.currentScissor(),
                     var5 == null ? null : var5.colors()
                  );
               var8.queued.add(var26);
               var8.pendingCount = var8.queued.size();
            }
         }
      }

      public RecoveredMfClass.TextBuilder weight(int var1) {
         if (var1 >= 1 && var1 <= 1000) {
            this.weight = var1;
            return this;
         } else {
            throw new IllegalArgumentException("Font weight out of range: " + var1);
         }
      }

      private RecoveredNeClass resolveFont() {
         return this.font != null ? this.font : RecoveredMzClass.forWeight(this.weight);
      }

      public RecoveredMfClass.TextBuilder offset(float var1, float var2) {
         this.offsetX = var1;
         this.offsetY = var2;
         return this;
      }

      private static String normalizeCommonPunctuation(String var0) {
         return var0.replace('—', '-')
            .replace('–', '-')
            .replace('−', '-')
            .replace(' ', ' ')
            .replace('‘', '\'')
            .replace('’', '\'')
            .replace('“', '"')
            .replace('”', '"')
            .replace("…", "...");
      }

      public RecoveredMfClass.TextBuilder outline(int var1, float var2) {
         this.outlineColor = var1;
         this.outlineThickness = Math.max(0.0F, var2);
         return this;
      }

      private TextBuilder(float var1, float var2, float var3, String var4) {
         this.color = -1;
         this.outlineColor = 0;
         this.align = RecoveredNhClass.LEFT;
         this.scale = 1.0F;
         this.x = var1;
         this.y = var2;
         this.size = var3;
         this.text = Objects.requireNonNull(var4, "text");
      }

      private void drawVanillaFallback(GuiGraphicsExtractor var1, RecoveredNeClass var2, float var3) {
         RecoveredMfClass.flush();
         Font var4 = RecoveredMgClass.mc.font;
         float var5 = var3 / 9.0F;
         int var6 = var4.width(this.text);

         int var7 = switch (this.align) {
            case LEFT -> 0;
            case CENTER -> -var6 / 2;
            case RIGHT -> -var6;
         };
         float var8 = var2.ascender(var3) - 7.0F * var5;
         Matrix3x2fStack var9 = var1.pose();
         ScreenRectangle var10 = RecoveredMfClass.currentScissor();
         if (var10 != null) {
            var1.enableScissor(var10.left(), var10.top(), var10.right(), var10.bottom());
         }

         var9.pushMatrix();

         try {
            var9.translate(this.x + this.offsetX, this.y + this.offsetY + var8);
            var9.scale(var5, var5);
            var1.text(var4, this.text, var7, 0, this.color, false);
         } finally {
            var9.popMatrix();
            if (var10 != null) {
               var1.disableScissor();
            }
         }
      }

      public RecoveredMfClass.TextBuilder color(int var1) {
         this.color = var1;
         return this;
      }

      public RecoveredMfClass.TextBuilder align(RecoveredNhClass var1) {
         this.align = Objects.requireNonNull(var1, "align");
         return this;
      }

      public RecoveredMfClass.TextBuilder scale(float var1) {
         this.scale = Math.max(1.0E-4F, var1);
         return this;
      }

      public RecoveredMfClass.TextBuilder letterSpacing(float var1) {
         this.letterSpacing = var1;
         return this;
      }

      public RecoveredMfClass.TextBuilder font(RecoveredNeClass var1) {
         this.font = Objects.requireNonNull(var1, "font");
         return this;
      }
   }

   public static final class TextureBuilder {
      private final float x;
      private float v0;
      private int color = -1;
      private float v1;
      private float iconGlowSize;
      private final float width;
      private float u1 = 1.0F;
      private float u0;
      private final float height;
      private float radius;
      private boolean iconGlow;
      private final float y;
      private final Identifier textureId;
      private boolean managed;
      private float iconGlowStrength;

      public RecoveredMfClass.TextureBuilder uv(float var1, float var2, float var3, float var4) {
         this.u0 = var1;
         this.v0 = var2;
         this.u1 = var3;
         this.v1 = var4;
         return this;
      }

      public RecoveredMfClass.TextureBuilder managed() {
         this.managed = true;
         return this;
      }

      public RecoveredMfClass.TextureBuilder color(int var1) {
         this.color = var1;
         return this;
      }

      public void draw() {
         if (!(this.width <= 0.0F) && !(this.height <= 0.0F) && !RecoveredMfClass.hasEmptyScissor()) {
            if (!RecoveredMhClass.isIn2D()) {
               throw new IllegalStateException("Render2D.texture().draw() can only be used inside a 2D render context");
            }

            GuiGraphicsExtractor var1 = RecoveredMhClass.currentGuiGraphicsExtractor();
            if (var1 == null) {
               throw new IllegalStateException("Render2D.texture().draw() requires an active GuiGraphicsExtractor");
            }

            RecoveredMfClass.FrameState var2 = RecoveredMfClass.FRAME_STATE;
            if (this.iconGlow && RecoveredMfClass.hudIconGlowColor != 0) {
               float var3 = (this.color >>> 24 & 0xFF) / 255.0F;
               float var4 = (RecoveredMfClass.hudIconGlowColor >>> 24 & 0xFF) / 255.0F;
               float var5 = Math.max(this.width, this.height);
               RecoveredMfClass.queueHudIconHalo(
                  var1,
                  this.x + this.width * 0.5F,
                  this.y + this.height * 0.5F,
                  var5,
                  0.4F * this.iconGlowSize,
                  var3 * this.iconGlowStrength,
                  this.iconGlowSize
               );
               int var6 = Math.round(33.6F * var3 * var4 * this.iconGlowStrength);
               if (var6 > 0) {
                  int var7 = RecoveredMfClass.hudIconGlowColor & 16777215 | var6 << 24;
                  var2.queued
                     .add(
                        new RecoveredOiClass(
                           var1.pose(),
                           this.textureId,
                           this.managed,
                           this.x,
                           this.y,
                           this.width,
                           this.height,
                           this.u0,
                           this.v0,
                           this.u1,
                           this.v1,
                           var7,
                           this.radius,
                           RecoveredMfClass.currentScissor()
                        )
                     );
               }
            }

            RecoveredOiClass var11 = new RecoveredOiClass(
               var1.pose(),
               this.textureId,
               this.managed,
               this.x,
               this.y,
               this.width,
               this.height,
               this.u0,
               this.v0,
               this.u1,
               this.v1,
               this.color,
               this.radius,
               RecoveredMfClass.currentScissor()
            );
            var2.queued.add(var11);
            var2.pendingCount = var2.queued.size();
         }
      }

      public RecoveredMfClass.TextureBuilder radius(float var1) {
         this.radius = var1;
         return this;
      }

      private TextureBuilder(float var1, float var2, float var3, float var4, Identifier var5) {
         this.v1 = 1.0F;
         this.iconGlowStrength = 1.0F;
         this.iconGlowSize = 1.0F;
         this.x = var1;
         this.y = var2;
         this.width = var3;
         this.height = var4;
         this.textureId = Objects.requireNonNull(var5, "textureId");
      }

      public RecoveredMfClass.TextureBuilder iconGlow(float var1, float var2) {
         this.iconGlow = true;
         this.iconGlowStrength = RecoveredMfClass.clamp(var1, 0.0F, 1.0F);
         this.iconGlowSize = Math.max(0.0F, var2);
         return this;
      }

      public RecoveredMfClass.TextureBuilder iconGlow() {
         this.iconGlow = true;
         return this;
      }
   }
}
