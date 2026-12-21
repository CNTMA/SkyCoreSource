package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fc;

public final class RecoveredOiClass extends RecoveredOjClass {
   private final float deviceScale;
   private final float u1;
   private final float y;
   private final float width;
   private final float v0;
   private final Identifier managedTextureId;
   private final float x;
   private final float cornerRadius;
   private final float v1;
   private final RecoveredPjClass texture;
   private final float height;
   private final int color;
   private final float u0;

   public RecoveredOiClass(Matrix3x2fc var1, Identifier var2, float var3, float var4, float var5, float var6, int var7, ScreenRectangle var8) {
      this(var1, var2, false, var3, var4, var5, var6, 0.0F, 0.0F, 1.0F, 1.0F, var7, 0.0F, var8);
   }

   private void addVertex(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, int var9) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), Math.max(this.cornerRadius, 0.0F))
         .setColor(this.color)
         .setUv(var4, var5)
         .setUv1(RecoveredOkClass.packSignedSize(var6), RecoveredOkClass.packSignedSize(var7))
         .setUv2(var8, var9)
         .setNormal(0.0F, 0.0F, 1.0F)
         .setLineWidth(0.0F);
   }

   public RenderPipeline pipeline() {
      return RecoveredNqClass.TEXTURE;
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.width * 0.5F;
      float var3 = this.height * 0.5F;
      int var4 = RecoveredOkClass.packSize(this.width);
      int var5 = RecoveredOkClass.packSize(this.height);
      this.addVertex(var1, this.x, this.y, this.u0, this.v0, -var2, -var3, var4, var5);
      this.addVertex(var1, this.x, this.y + this.height, this.u0, this.v1, -var2, var3, var4, var5);
      this.addVertex(var1, this.x + this.width, this.y + this.height, this.u1, this.v1, var2, var3, var4, var5);
      this.addVertex(var1, this.x + this.width, this.y, this.u1, this.v0, var2, -var3, var4, var5);
   }

   public TextureSetup textureSetup() {
      if (this.texture != null) {
         float var1 = Math.max(Math.abs(this.u1 - this.u0), 0.01F);
         float var2 = Math.max(Math.abs(this.v1 - this.v0), 0.01F);
         return this.texture.textureSetup(this.width * this.deviceScale / var1, this.height * this.deviceScale / var2);
      } else {
         return TextureSetup.singleTexture(
            RecoveredMgClass.mc.getTextureManager().getTexture(this.managedTextureId).getTextureView(),
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, false)
         );
      }
   }

   public RecoveredOiClass(
      Matrix3x2fc var1,
      Identifier var2,
      boolean var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      int var12,
      float var13,
      ScreenRectangle var14
   ) {
      super(var1, var14, var4, var5, var6, var7);
      this.texture = var3 ? null : RecoveredPjClass.load(var2);
      this.managedTextureId = var3 ? var2 : null;
      this.x = var4;
      this.y = var5;
      this.width = var6;
      this.height = var7;
      this.u0 = var8;
      this.v0 = var9;
      this.u1 = var10;
      this.v1 = var11;
      this.color = var12;
      this.cornerRadius = var13;
      float var15 = Math.max((float)Math.hypot(var1.m00(), var1.m01()), (float)Math.hypot(var1.m10(), var1.m11()));
      this.deviceScale = Math.max(1, RecoveredMgClass.mc.getWindow().getGuiScale()) * Math.max(var15, 0.01F);
   }
}
