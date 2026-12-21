package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredOeClass extends RecoveredOjClass {
   private final int bottomLeftColor;
   private final float x0;
   private boolean glassShadow;
   private final int shadowColor;
   private final float topLeftRadius;
   private final float bottomLeftRadius;
   private final boolean shadow;
   private final int topLeftColor;
   private final float y0;
   private final float bottomRightRadius;
   private final int topRightColor;
   private final float y1;
   private final int borderColor;
   private final float shadowBlur;
   private final int bottomRightColor;
   private final float borderThickness;
   private final float topRightRadius;
   private final float x1;

   public RenderPipeline pipeline() {
      return this.glassShadow ? RecoveredNqClass.GLASS_SHADOW : RecoveredNqClass.RECT;
   }

   public RecoveredOeClass(Matrix3x2fc var1, float var2, float var3, float var4, float var5, int var6, float var7, float var8, int var9, ScreenRectangle var10) {
      this(
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var6,
         var6,
         var6,
         var7,
         var7 >= 512.0F && var7 < 700.0F ? var7 - 512.0F : var7,
         var7 >= 512.0F && var7 < 700.0F ? var7 - 512.0F : var7,
         var7 >= 512.0F && var7 < 700.0F ? var7 - 512.0F : var7,
         var8,
         var9,
         0.0F,
         0,
         false,
         var10
      );
   }

   private static float clampRadius(float var0) {
      return RecoveredPnClass.clamp(var0, 0.0F, 255.9375F);
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = (this.x1 - this.x0) * 0.5F;
      float var3 = (this.y1 - this.y0) * 0.5F;
      float var4 = this.shadow ? spread(this.shadowBlur) : (this.borderThickness > 0.0F && this.borderColor >>> 24 != 0 ? 1.0F : 0.0F);
      int var5 = this.shadow ? this.shadowColor : this.borderColor;
      float var6 = RecoveredOkClass.packZ(this.shadow ? this.shadowBlur : this.borderThickness, var5 >>> 24 & 0xFF, this.shadow);
      int var7 = RecoveredOkClass.packSize(var2 * 2.0F);
      int var8 = RecoveredOkClass.packSize(var3 * 2.0F);
      int var9 = RecoveredOkClass.packRadius(this.topLeftRadius);
      int var10 = RecoveredOkClass.packRadius(this.topRightRadius);
      float var11 = RecoveredOkClass.packDual12(this.bottomRightRadius, this.bottomLeftRadius);
      float var12 = RecoveredOkClass.snormChannel(var5 >> 16 & 0xFF);
      float var13 = RecoveredOkClass.snormChannel(var5 >> 8 & 0xFF);
      float var14 = RecoveredOkClass.snormChannel(var5 & 0xFF);
      float var15 = var2 + var4;
      float var16 = var3 + var4;
      this.addVertex(var1, this.x0 - var4, this.y0 - var4, -var15, -var16, var6, var7, var8, var9, var10, var11, var12, var13, var14, this.topLeftColor);
      this.addVertex(var1, this.x0 - var4, this.y1 + var4, -var15, var16, var6, var7, var8, var9, var10, var11, var12, var13, var14, this.bottomLeftColor);
      this.addVertex(var1, this.x1 + var4, this.y1 + var4, var15, var16, var6, var7, var8, var9, var10, var11, var12, var13, var14, this.bottomRightColor);
      this.addVertex(var1, this.x1 + var4, this.y0 - var4, var15, -var16, var6, var7, var8, var9, var10, var11, var12, var13, var14, this.topRightColor);
   }

   public static RecoveredOeClass shadow(
      Matrix3x2fc var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      ScreenRectangle var11
   ) {
      return new RecoveredOeClass(var0, var1, var2, var3, var4, 0, 0, 0, 0, var5, var6, var7, var8, 0.0F, 0, Math.max(var9, 1.0F), var10, true, var11);
   }

   private void addVertex(
      VertexConsumer var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      int var7,
      int var8,
      int var9,
      int var10,
      float var11,
      float var12,
      float var13,
      float var14,
      int var15
   ) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), var6)
         .setColor(var15)
         .setUv(var4, var5)
         .setUv1(var7, var8)
         .setUv2(var9, var10)
         .setNormal(var12, var13, var14)
         .setLineWidth(var11);
   }

   public TextureSetup textureSetup() {
      return TextureSetup.noTexture();
   }

   private static float spread(float var0) {
      return Math.max(var0, 1.0F);
   }

   public RecoveredOeClass(
      Matrix3x2fc var1,
      float var2,
      float var3,
      float var4,
      float var5,
      int var6,
      int var7,
      int var8,
      int var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      int var15,
      ScreenRectangle var16
   ) {
      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, 0.0F, 0, false, var16);
   }

   public RecoveredOeClass(
      Matrix3x2fc var1,
      float var2,
      float var3,
      float var4,
      float var5,
      int var6,
      int var7,
      int var8,
      int var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      int var15,
      float var16,
      int var17,
      boolean var18,
      ScreenRectangle var19
   ) {
      super(
         var1,
         var19,
         var18 ? var2 - spread(var16) : var2,
         var18 ? var3 - spread(var16) : var3,
         var4 - var2 + (var18 ? spread(var16) * 2.0F : 0.0F),
         var5 - var3 + (var18 ? spread(var16) * 2.0F : 0.0F)
      );
      this.x0 = var2;
      this.y0 = var3;
      this.x1 = var4;
      this.y1 = var5;
      this.topLeftColor = var6;
      this.bottomLeftColor = var7;
      this.bottomRightColor = var8;
      this.topRightColor = var9;
      this.topLeftRadius = var10 >= 512.0F ? 512.0F + clampRadius(var10 - 512.0F) : clampRadius(var10);
      this.topRightRadius = clampRadius(var11);
      this.bottomRightRadius = clampRadius(var12);
      this.bottomLeftRadius = clampRadius(var13);
      this.borderThickness = var14;
      this.borderColor = var15;
      this.shadowBlur = var16;
      this.shadowColor = var17;
      this.shadow = var18;
   }

   public static RecoveredOeClass glassShadow(
      Matrix3x2fc var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      int var10,
      ScreenRectangle var11
   ) {
      RecoveredOeClass var12 = shadow(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
      var12.glassShadow = true;
      return var12;
   }
}
