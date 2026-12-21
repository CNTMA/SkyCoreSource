package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredOfClass extends RecoveredOjClass {
   private final float thickness;
   private final int topColor;
   private final float x;
   private final float progress;
   private final float size;
   private static final int PROGRESS_SCALE = 32767;
   private final int waveStyle;
   private final float y;
   private final int bottomColor;

   public RenderPipeline pipeline() {
      return RecoveredNqClass.RING;
   }

   public RecoveredOfClass(Matrix3x2fc var1, float var2, float var3, float var4, float var5, int var6, float var7, ScreenRectangle var8) {
      this(var1, var2, var3, var4, var5, var6, var6, var7, 0, var8);
   }

   private void addVertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, int var8) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), 0.0F)
         .setColor(var8)
         .setUv(var4, var5)
         .setUv1(var6, var6)
         .setUv2(var7, this.waveStyle)
         .setNormal(0.0F, 0.0F, 0.0F)
         .setLineWidth(this.thickness);
   }

   public RecoveredOfClass(Matrix3x2fc var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, int var9, ScreenRectangle var10) {
      super(var1, var10, var2, var3, var4, var4);
      this.x = var2;
      this.y = var3;
      this.size = Math.max(0.0F, var4);
      this.thickness = Math.max(0.0F, var5);
      this.topColor = var6;
      this.bottomColor = var7;
      this.progress = Math.max(0.0F, Math.min(1.0F, var8));
      this.waveStyle = Math.clamp(var9, 0, 3);
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.size * 0.5F;
      int var3 = RecoveredOkClass.packSize(this.size);
      int var4 = Math.round(this.progress * 32767.0F);
      this.addVertex(var1, this.x, this.y, -var2, -var2, var3, var4, this.topColor);
      this.addVertex(var1, this.x, this.y + this.size, -var2, var2, var3, var4, this.bottomColor);
      this.addVertex(var1, this.x + this.size, this.y + this.size, var2, var2, var3, var4, this.bottomColor);
      this.addVertex(var1, this.x + this.size, this.y, var2, -var2, var3, var4, this.topColor);
   }

   public TextureSetup textureSetup() {
      return TextureSetup.noTexture();
   }
}
