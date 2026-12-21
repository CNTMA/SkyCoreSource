package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2fc;

public final class RecoveredNxClass extends RecoveredOjClass implements RecoveredNuClass {
   private final float y;
   private final RecoveredMtClass layout;
   private final float x;

   public RecoveredNxClass(Matrix3x2fc var1, float var2, float var3, RecoveredMtClass var4, ScreenRectangle var5) {
      super(var1, var5, var2 - 2.0F, var3 - 2.0F, var4.width() + 4.0F, var4.font().lineHeight(var4.size()) + 4.0F);
      this.layout = var4;
      this.x = var2;
      this.y = var3;
   }

   private void vertex(VertexConsumer var1, float var2, float var3, float var4, float var5, int var6, int var7, float var8, int var9) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), var8)
         .setColor(var6)
         .setUv(var4, var5)
         .setUv1(0, 0)
         .setUv2(var7, var9)
         .setNormal(0.0F, 0.0F, 0.0F)
         .setLineWidth(0.0F);
   }

   public RenderPipeline pipeline() {
      return RecoveredNqClass.TEXT;
   }

   public TextureSetup textureSetup() {
      return this.layout.font().textureSetup();
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.layout.size();
      float var3 = this.y + this.layout.font().ascender(var2);
      float var4 = this.layout.font().localPxPerSdfUnit(var2);
      int var5 = RecoveredOkClass.packRadius(this.layout.font().distanceRange());
      boolean var6 = this.layout.font().isExpensive();
      RecoveredMvClass var7 = var6 ? this.layout.font().expensiveGlyphLayout() : null;

      for (RecoveredMtClass.Glyph var9 : this.layout.glyphs()) {
         RecoveredNgClass var10 = var9.rendered();
         if (var10 != null && var10.hasGeometry()) {
            float var11 = this.x + var9.x();
            float var12;
            float var13;
            float var14;
            float var15;
            float var16;
            float var17;
            float var18;
            float var19;
            if (var6) {
               int var20 = var7.index(var10.code());
               if (var20 < 0) {
                  continue;
               }

               var12 = var11;
               var13 = var12 + var7.width(var20) * var2;
               var14 = var3 - var7.bearingY(var20) * var2;
               var15 = var14 + var7.height(var20) * var2;
               var16 = var7.u0(var20);
               var18 = var7.u1(var20);
               var17 = var7.v0(var20);
               var19 = var7.v1(var20);
            } else {
               var12 = var11 + var10.left() * var2;
               var13 = var11 + var10.right() * var2;
               var14 = var3 - var10.top() * var2;
               var15 = var3 - var10.bottom() * var2;
               var16 = var10.minU();
               var18 = var10.maxU();
               var17 = var10.minV();
               var19 = var10.maxV();
            }

            int var24 = var6 ? 3 : 0;
            this.vertex(var1, var12, var14, var16, var17, var9.color(), var5, var4, var24);
            this.vertex(var1, var12, var15, var16, var19, var9.color(), var5, var4, var24);
            this.vertex(var1, var13, var15, var18, var19, var9.color(), var5, var4, var24);
            this.vertex(var1, var13, var14, var18, var17, var9.color(), var5, var4, var24);
         }
      }
   }

   @Override
   public RecoveredNeClass font() {
      return this.layout.font();
   }
}
