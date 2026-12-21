package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredNzClass extends RecoveredOjClass implements RecoveredNuClass {
   private final float x;
   private final RecoveredNeClass.Paragraph paragraph;
   private final float letterSpacing;
   private final float offsetY;
   private final float y;
   private final float outlineThickness;
   private final RecoveredNhClass alignment;
   private final int[] characterColors;
   private final float size;
   private final RecoveredNeClass font;
   private final float oblique;
   private final int outlineColor;
   private final RecoveredMvClass glyphLayout;
   private final float offsetX;
   private final int color;

   public RenderPipeline pipeline() {
      return RecoveredNqClass.TEXT;
   }

   @Override
   public RecoveredNeClass font() {
      return this.font;
   }

   private static float left(float var0, float var1, RecoveredNhClass var2) {
      return switch (var2) {
         case LEFT -> var0;
         case CENTER -> var0 - var1 * 0.5F;
         case RIGHT -> var0 - var1;
      };
   }

   private void vertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, int var9, float var10) {
      float var11 = this.y + this.offsetY + this.font.ascender(this.size);
      float var12 = var2 + (var11 - var3) * this.oblique;
      var1.addVertex(this.transformX(var12, var3), this.transformY(var12, var3), var10)
         .setColor(var6)
         .setUv(var4, var5)
         .setUv1(var7, var8)
         .setUv2(var9, 3)
         .setNormal(0.0F, 0.0F, 0.0F)
         .setLineWidth(this.outlineThickness);
   }

   public TextureSetup textureSetup() {
      return this.font.textureSetup();
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.y + this.offsetY + this.font.ascender(this.size);
      float var3 = this.font.lineHeight(this.size);
      int var4 = RecoveredOkClass.packU8Pair(this.outlineColor >>> 16 & 0xFF, this.outlineColor >>> 8 & 0xFF);
      int var5 = RecoveredOkClass.packU8Pair(this.outlineColor & 0xFF, this.outlineColor >>> 24 & 0xFF);
      int var6 = RecoveredOkClass.packRadius(this.font.distanceRange());
      float var7 = this.font.localPxPerSdfUnit(this.size);
      int var8 = 0;
      List<RecoveredNeClass.Line> var9 = this.paragraph.lines();

      for (int var10 = 0; var10 < var9.size(); var10++) {
         RecoveredNeClass.Line var11 = var9.get(var10);
         float var12 = left(this.x, var11.width(this.size, this.letterSpacing), this.alignment) + this.offsetX;
         float var13 = var2 + var10 * var3;

         for (int var14 = 0; var14 < var11.glyphCount(); var14++) {
            RecoveredNgClass var15 = var11.glyphAt(var14);
            int var16 = this.glyphLayout.index(var15.code());
            if (var16 >= 0 && !(this.glyphLayout.width(var16) <= 0.0F) && !(this.glyphLayout.height(var16) <= 0.0F)) {
               float var17 = var12 + var11.penX(var14, this.size, this.letterSpacing);
               float var18 = var17 + this.glyphLayout.width(var16) * this.size;
               float var19 = var13 - this.glyphLayout.bearingY(var16) * this.size;
               float var20 = var19 + this.glyphLayout.height(var16) * this.size;
               int var21 = this.characterColors != null && var8 + var14 < this.characterColors.length ? this.characterColors[var8 + var14] : this.color;
               float var22 = this.glyphLayout.u0(var16);
               float var23 = this.glyphLayout.v0(var16);
               float var24 = this.glyphLayout.u1(var16);
               float var25 = this.glyphLayout.v1(var16);
               this.vertex(var1, var17, var19, var22, var23, var21, var4, var5, var6, var7);
               this.vertex(var1, var17, var20, var22, var25, var21, var4, var5, var6, var7);
               this.vertex(var1, var18, var20, var24, var25, var21, var4, var5, var6, var7);
               this.vertex(var1, var18, var19, var24, var23, var21, var4, var5, var6, var7);
            }
         }

         var8 += var11.glyphCount() + 1;
      }
   }

   public RecoveredNzClass(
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
      super(
         var1,
         var15,
         left(var3, var6.maxWidth(var5, var10), var11) + var12 - (var9 + 2.0F),
         var4 + var13 - (var9 + 2.0F),
         var6.maxWidth(var5, var10) + 2.0F * (var9 + 2.0F),
         (var6.lines().isEmpty() ? 0.0F : var2.lineHeight(var5) * var6.lines().size()) + 2.0F * (var9 + 2.0F)
      );
      if (!var2.isExpensive()) {
         throw new IllegalArgumentException("Expected an Expensive MSDF font");
      }

      this.font = var2;
      this.glyphLayout = var2.expensiveGlyphLayout();
      this.x = var3;
      this.y = var4;
      this.size = var5;
      this.paragraph = var6;
      this.color = var7;
      this.outlineColor = var8;
      this.outlineThickness = var9;
      this.letterSpacing = var10;
      this.alignment = var11;
      this.offsetX = var12;
      this.offsetY = var13;
      this.oblique = var14;
      this.characterColors = var16 == null ? null : (int[])var16.clone();
   }
}
