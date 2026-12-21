package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.NativeImage.Format;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fc;

public final class RecoveredNwClass extends RecoveredOjClass {
   private final RecoveredNwClass.ColorGridTexture texture;
   private final int rows;
   private final float cellSize;
   private final int selectedIndex;
   private final int hoveredIndex;
   private final float y;
   private final int columns;
   private final float selectedThickness;
   private final int color;
   private final float radius;
   private final float x;
   private final float hoveredThickness;

   private void addVertex(VertexConsumer var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9, int var10) {
      var1.addVertex(this.transformX(var2, var3), this.transformY(var2, var3), var6)
         .setColor(this.color)
         .setUv(var4, var5)
         .setUv1(var9, var10)
         .setUv2(var7, var8)
         .setNormal(0.0F, 0.0F, 1.0F)
         .setLineWidth(this.radius);
   }

   public TextureSetup textureSetup() {
      return this.texture.textureSetup();
   }

   public void buildVertices(VertexConsumer var1) {
      float var2 = this.cellSize * this.columns;
      float var3 = this.cellSize * this.rows;
      float var4 = RecoveredOkClass.packDual12Raw(this.selectedIndex + 1, this.hoveredIndex + 1);
      int var5 = RecoveredOkClass.packU8Pair(Math.round(this.selectedThickness * 8.0F), Math.round(this.hoveredThickness * 8.0F));
      int var6 = RecoveredOkClass.packU8Pair(this.columns, this.rows);
      int var7 = RecoveredOkClass.packSize(var2);
      int var8 = RecoveredOkClass.packSize(var3);
      this.addVertex(var1, this.x, this.y, 0.0F, 0.0F, var4, var5, var6, var7, var8);
      this.addVertex(var1, this.x, this.y + var3, 0.0F, var3, var4, var5, var6, var7, var8);
      this.addVertex(var1, this.x + var2, this.y + var3, var2, var3, var4, var5, var6, var7, var8);
      this.addVertex(var1, this.x + var2, this.y, var2, 0.0F, var4, var5, var6, var7, var8);
   }

   public RenderPipeline pipeline() {
      return RecoveredNqClass.COLOR_GRID;
   }

   public RecoveredNwClass(
      Matrix3x2fc var1,
      float var2,
      float var3,
      float var4,
      int var5,
      float var6,
      int var7,
      int var8,
      float var9,
      int var10,
      float var11,
      int[] var12,
      ScreenRectangle var13
   ) {
      super(var1, var13, var2, var3, Math.max(1.0F, var4) * Math.max(1, var5), Math.max(1.0F, var4) * Math.max(1, var12.length / Math.max(1, var5)));
      this.texture = RecoveredNwClass.ColorGridTexture.load(var5, var12);
      this.x = var2;
      this.y = var3;
      this.cellSize = Math.max(1.0F, var4);
      this.columns = Math.max(1, var5);
      this.rows = Math.max(1, var12.length / this.columns);
      this.radius = Math.max(0.0F, var6);
      this.color = var7;
      this.selectedIndex = var8;
      this.selectedThickness = Math.max(0.0F, var9);
      this.hoveredIndex = var10;
      this.hoveredThickness = Math.max(0.0F, var11);
   }

   public static final class ColorGridTexture {
      private final RecoveredNwClass.ColorGridTexture.Key key;
      private TextureSetup textureSetup;
      private static final Map<RecoveredNwClass.ColorGridTexture.Key, RecoveredNwClass.ColorGridTexture> CACHE = new ConcurrentHashMap<>();

      private ColorGridTexture(RecoveredNwClass.ColorGridTexture.Key var1) {
         this.key = var1;
      }

      private static RecoveredNwClass.ColorGridTexture load(int var0, int[] var1) {
         return CACHE.computeIfAbsent(new RecoveredNwClass.ColorGridTexture.Key(var0, var1), RecoveredNwClass.ColorGridTexture::new);
      }

      private static NativeImage createImage(int var0, int[] var1) {
         int var2 = Math.max(1, var0);
         int var3 = Math.max(1, var1.length / var2);
         NativeImage var4 = new NativeImage(Format.RGBA, var2, var3, false);

         for (int var5 = 0; var5 < var1.length; var5++) {
            var4.setPixel(var5 % var2, var5 / var2, var1[var5]);
         }

         return var4;
      }

      private TextureSetup textureSetup() {
         if (this.textureSetup == null) {
            Identifier var1 = Identifier.parse("skycore:generated/color_grid/" + Integer.toHexString(this.key.hashCode()));
            DynamicTexture var2 = new DynamicTexture(() -> var1.toString(), createImage(this.key.columns, this.key.colors));
            RecoveredMgClass.mc.getTextureManager().register(var1, var2);
            this.textureSetup = TextureSetup.singleTexture(var2.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST, false));
         }

         return this.textureSetup;
      }

      public record Key(int columns, int[] colors) {
         public Key {
            columns = Math.max(1, columns);
            colors = Arrays.copyOf(colors, colors.length);
         }

         @Override
         public boolean equals(Object var1) {
            return var1 instanceof RecoveredNwClass.ColorGridTexture.Key var2 && this.columns == var2.columns && Arrays.equals(this.colors, var2.colors);
         }

         @Override
         public int hashCode() {
            return 31 * this.columns + Arrays.hashCode(this.colors);
         }
      }
   }
}
