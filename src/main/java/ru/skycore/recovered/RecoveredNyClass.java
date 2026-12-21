package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fc;

public final class RecoveredNyClass extends RecoveredOjClass {
   private final float[] vertices;
   private final Identifier texture;
   private final int color;

   public RenderPipeline pipeline() {
      return RecoveredNqClass.TEXTURE_TRIANGLES;
   }

   public void buildVertices(VertexConsumer var1) {
      for (byte var2 = 0; var2 + 3 < this.vertices.length; var2 = (byte)(var2 + 4)) {
         float var3 = this.vertices[var2];
         float var4 = this.vertices[var2 + 1];
         float var5 = this.vertices[var2 + 2];
         float var6 = this.vertices[var2 + 3];
         var1.addVertex(this.transformX(var3, var4), this.transformY(var3, var4), 0.0F)
            .setColor(this.color)
            .setUv(var5, var6)
            .setUv1(0, 0)
            .setUv2(0, 0)
            .setNormal(0.0F, 0.0F, 1.0F)
            .setLineWidth(0.0F);
      }
   }

   public TextureSetup textureSetup() {
      return TextureSetup.singleTexture(
         RecoveredMgClass.mc.getTextureManager().getTexture(this.texture).getTextureView(),
         RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, false)
      );
   }

   public RecoveredNyClass(Matrix3x2fc var1, Identifier var2, float[] var3, int var4, float var5, float var6, float var7, float var8, ScreenRectangle var9) {
      super(var1, var9, var5, var6, var7, var8);
      this.texture = var2;
      this.vertices = var3;
      this.color = var4;
   }
}
