package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredOaClass extends RecoveredOjClass implements RecoveredNuClass {
   private int[] characterColors;
   private final float size;
   private final float offsetY;
   private final float offsetX;
   private final float oblique;
   private final RecoveredNeClass.Paragraph paragraph;
   private final RecoveredNeClass font;
   private final int outlineColor;
   private final float x;
   private final RecoveredNhClass align;
   private final int color;
   private final float letterSpacing;
   private final float outlineThickness;
   private final float y;

   @Override
   public RecoveredNeClass font() {
      return this.font;
   }

   public RenderPipeline pipeline() {
      return RecoveredNqClass.TEXT;
   }

   public TextureSetup textureSetup() {
      return this.font.textureSetup();
   }

   public RecoveredOaClass(
      Matrix3x2fc var1,
      RecoveredNeClass var2,
      float var3,
      float var4,
      float var5,
      RecoveredNeClass.Paragraph var6,
      int var7,
      int var8,
      float var9,
      float var10,
      RecoveredNhClass var11,
      float var12,
      float var13,
      float var14,
      ScreenRectangle var15
   ) {
      super(
         var1,
         var15,
         boundsX(var3, var6.maxWidth(var5, var10), var11) + var12 - (var9 + 2.0F),
         var4 + var13 - (var9 + 2.0F),
         var6.maxWidth(var5, var10) + (var9 + 2.0F) * 2.0F,
         (var6.lines().isEmpty() ? 0.0F : var2.lineHeight(var5) * var6.lines().size()) + (var9 + 2.0F) * 2.0F
      );
      this.font = var2;
      this.x = var3;
      this.y = var4;
      this.size = var5;
      this.paragraph = var6;
      this.color = var7;
      this.outlineColor = var8;
      this.outlineThickness = var9;
      this.letterSpacing = var10;
      this.align = var11;
      this.offsetX = var12;
      this.offsetY = var13;
      this.oblique = var14;
      this.characterColors = null;
   }

   private float alignedX(float var1) {
      return switch (this.align) {
         case LEFT -> this.x;
         case CENTER -> this.x - var1 * 0.5F;
         case RIGHT -> this.x - var1;
      };
   }

   private void vertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, float var9, int var10) {
      float var11 = var2 + (this.baselineY(var3) - var3) * this.oblique;
      var1.addVertex(this.transformX(var11, var3), this.transformY(var11, var3), var9)
         .setColor(var10)
         .setUv(var4, var5)
         .setUv1(var6, var7)
         .setUv2(var8, 0)
         .setNormal(0.0F, 0.0F, 0.0F)
         .setLineWidth(this.outlineThickness);
   }

   public RecoveredOaClass(
      Matrix3x2fc var1,
      RecoveredNeClass var2,
      float var3,
      float var4,
      float var5,
      RecoveredNeClass.Paragraph var6,
      int var7,
      int var8,
      float var9,
      float var10,
      RecoveredNhClass var11,
      float var12,
      float var13,
      float var14,
      ScreenRectangle var15,
      int[] var16
   ) {
      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15);
      this.characterColors = var16 == null ? null : (int[])var16.clone();
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.y + this.offsetY + this.font.ascender(this.size);
      float var3 = this.font.lineHeight(this.size);
      int var4 = RecoveredOkClass.packU8Pair(this.outlineColor >> 16 & 0xFF, this.outlineColor >> 8 & 0xFF);
      int var5 = RecoveredOkClass.packU8Pair(this.outlineColor & 0xFF, this.outlineColor >>> 24 & 0xFF);
      int var6 = RecoveredOkClass.packRadius(this.font.distanceRange());
      float var7 = this.font.localPxPerSdfUnit(this.size);
      float var8 = this.outlineThickness > 0.0F ? this.outlineThickness : 0.0F;
      float var9 = var8 / this.size;
      float var10 = var8 * (this.font.atlasSize() / this.size) / this.font.atlasWidth();
      float var11 = var8 * (this.font.atlasSize() / this.size) / this.font.atlasHeight();
      List<RecoveredNeClass.Line> var12 = this.paragraph.lines();
      int var13 = 0;

      for (int var14 = 0; var14 < var12.size(); var14++) {
         RecoveredNeClass.Line var15 = var12.get(var14);
         float var16 = this.alignedX(var15.width(this.size, this.letterSpacing)) + this.offsetX;
         float var17 = var2 + var3 * var14;

         for (int var18 = 0; var18 < var15.glyphCount(); var18++) {
            RecoveredNgClass var19 = var15.glyphAt(var18);
            if (var19.hasGeometry()) {
               float var20 = var16 + var15.penX(var18, this.size, this.letterSpacing);
               float var21 = var20 + (var19.left() - var9) * this.size;
               float var22 = var20 + (var19.right() + var9) * this.size;
               float var23 = var17 - (var19.top() + var9) * this.size;
               float var24 = var17 - (var19.bottom() - var9) * this.size;
               float var25 = var19.minU() - var10;
               float var26 = var19.maxU() + var10;
               float var27 = var19.minV() - var11;
               float var28 = var19.maxV() + var11;
               int var29 = this.characterColors != null && var13 + var18 < this.characterColors.length ? this.characterColors[var13 + var18] : this.color;
               this.vertex(var1, var21, var23, var25, var27, var4, var5, var6, var7, var29);
               this.vertex(var1, var21, var24, var25, var28, var4, var5, var6, var7, var29);
               this.vertex(var1, var22, var24, var26, var28, var4, var5, var6, var7, var29);
               this.vertex(var1, var22, var23, var26, var27, var4, var5, var6, var7, var29);
            }
         }

         var13 += var15.glyphCount() + 1;
      }
   }

   private static float boundsX(float var0, float var1, RecoveredNhClass var2) {
      return switch (var2) {
         case LEFT -> var0;
         case CENTER -> var0 - var1 * 0.5F;
         case RIGHT -> var0 - var1;
      };
   }

   private float baselineY(float var1) {
      return this.y + this.offsetY + this.font.ascender(this.size);
   }
}
