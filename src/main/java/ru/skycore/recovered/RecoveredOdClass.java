package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredOdClass extends RecoveredOjClass {
   private final float radius;
   private final float x1;
   private final int mode;
   private final float y1;
   private final int primaryColor;
   private final float seconds;
   private final float y0;
   private final float x0;
   private final int secondaryColor;

   public void buildVertices(VertexConsumer var1) {
      int var2 = RecoveredOkClass.packU8Pair(this.secondaryColor >> 16 & 0xFF, this.secondaryColor >> 8 & 0xFF);
      int var3 = RecoveredOkClass.packU8Pair(this.secondaryColor & 0xFF, this.secondaryColor >>> 24 & 0xFF);
      float var4 = Math.max(1.0F, this.x1 - this.x0);
      float var5 = Math.max(1.0F, this.y1 - this.y0);
      int var6 = RecoveredOkClass.packRadius(var4 / var5);
      float var7 = Math.min(0.5F, this.radius / var5);
      this.addVertex(var1, this.x0, this.y0, 0.0F, 0.0F, var2, var3, var6, var7);
      this.addVertex(var1, this.x0, this.y1, 0.0F, 1.0F, var2, var3, var6, var7);
      this.addVertex(var1, this.x1, this.y1, 1.0F, 1.0F, var2, var3, var6, var7);
      this.addVertex(var1, this.x1, this.y0, 1.0F, 0.0F, var2, var3, var6, var7);
   }

   public RecoveredOdClass(
      Matrix3x2fc var1, float var2, float var3, float var4, float var5, float var6, int var7, float var8, int var9, int var10, ScreenRectangle var11
   ) {
      super(var1, var11, var2, var3, var4 - var2, var5 - var3);
      this.x0 = var2;
      this.y0 = var3;
      this.x1 = var4;
      this.y1 = var5;
      this.seconds = var6;
      this.mode = var7;
      this.radius = var8;
      this.primaryColor = var9;
      this.secondaryColor = var10;
   }

   private void addVertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, float var9) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), this.seconds)
         .setColor(this.primaryColor)
         .setUv(var4, var5)
         .setUv1(var6, var7)
         .setUv2(this.mode, var8)
         .setNormal(0.0F, 0.0F, 1.0F)
         .setLineWidth(var9);
   }

   public TextureSetup textureSetup() {
      return TextureSetup.noTexture();
   }

   public RenderPipeline pipeline() {
      return RecoveredNqClass.MENU_BACKGROUND;
   }
}
