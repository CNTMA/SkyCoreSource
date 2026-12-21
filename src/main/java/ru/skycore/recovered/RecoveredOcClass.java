package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredOcClass extends RecoveredOjClass {
   private final float x1;
   private final float x0;
   private final float y1;
   private final float opacity;
   private final int tintColor;
   private final float radius;
   private final float y0;
   private final TextureSetup textureSetup;

   public RenderPipeline pipeline() {
      return RecoveredNqClass.MATTE_BLUR_RECT;
   }

   public TextureSetup textureSetup() {
      return this.textureSetup;
   }

   private void addVertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8, int var9) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), 0.0F)
         .setColor(this.tintColor)
         .setUv(var4, var5)
         .setUv1(var6, var7)
         .setUv2(var8, var9)
         .setNormal(0.0F, 0.0F, 1.0F)
         .setLineWidth(0.0F);
   }

   public RecoveredOcClass(
      Matrix3x2fc var1,
      float var2,
      float var3,
      float var4,
      float var5,
      int var6,
      float var7,
      float var8,
      float var9,
      GpuTextureView var10,
      ScreenRectangle var11
   ) {
      super(var1, var11, var2, var3, var4 - var2, var5 - var3);
      this.x0 = var2;
      this.y0 = var3;
      this.x1 = var4;
      this.y1 = var5;
      this.tintColor = var6;
      this.radius = var7;
      this.opacity = var9;
      this.textureSetup = TextureSetup.singleTexture(var10, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
      RecoveredMsClass.requestBlurRadius(var8);
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = (this.x1 - this.x0) * 0.5F;
      float var3 = (this.y1 - this.y0) * 0.5F;
      int var4 = RecoveredOkClass.packSize(var2 * 2.0F);
      int var5 = RecoveredOkClass.packSize(var3 * 2.0F);
      int var6 = RecoveredOkClass.packRadius(this.radius);
      int var7 = RecoveredPnClass.clampByte(Math.round(this.opacity * 255.0F));
      float var8 = 1.0F / Math.max(1, RecoveredMgClass.mc.getWindow().getGuiScale());
      this.addVertex(var1, this.x0 - var8, this.y0 - var8, -var2 - var8, -var3 - var8, var4, var5, var6, var7);
      this.addVertex(var1, this.x0 - var8, this.y1 + var8, -var2 - var8, var3 + var8, var4, var5, var6, var7);
      this.addVertex(var1, this.x1 + var8, this.y1 + var8, var2 + var8, var3 + var8, var4, var5, var6, var7);
      this.addVertex(var1, this.x1 + var8, this.y0 - var8, var2 + var8, -var3 - var8, var4, var5, var6, var7);
   }
}
