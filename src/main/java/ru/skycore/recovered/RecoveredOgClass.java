package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fc;

public final class RecoveredOgClass implements GuiElementRenderState {
   private final RenderPipeline pipeline;
   private final GuiElementRenderState geometry;

   public ScreenRectangle bounds() {
      return this.geometry.bounds();
   }

   public static RecoveredOgClass gradient(
      Matrix3x2fc var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, ScreenRectangle var8
   ) {
      return new RecoveredOgClass(
         new RecoveredOeClass(var0, var1, var2, var1 + var3, var2 + var4, var6, var6, var7, var7, var5, var5, var5, var5, 0.0F, 0, var8),
         RecoveredNqClass.SKYCORE_TAG_RECT
      );
   }

   public static RecoveredOgClass rect(Matrix3x2fc var0, float var1, float var2, float var3, float var4, float var5, int var6, ScreenRectangle var7) {
      return new RecoveredOgClass(
         new RecoveredOeClass(var0, var1, var2, var1 + var3, var2 + var4, var6, var5, 0.0F, 0, var7), RecoveredNqClass.SKYCORE_TAG_RECT
      );
   }

   public ScreenRectangle scissorArea() {
      return this.geometry.scissorArea();
   }

   public static RecoveredOgClass head(Matrix3x2fc var0, float var1, float var2, float var3, Identifier var4, float var5, ScreenRectangle var6) {
      return head(var0, var1, var2, var3, var4, 1, Math.clamp(var5, 0.0F, 0.25F), -1, var6);
   }

   public static RecoveredOgClass head(
      Matrix3x2fc var0, float var1, float var2, float var3, Identifier var4, int var5, float var6, int var7, ScreenRectangle var8
   ) {
      return new RecoveredOgClass(
         new RecoveredOiClass(var0, var4, true, var1, var2, var3, var3, 0.0F, 0.0F, 1.0F, 1.0F, var7, var5 + Math.clamp(var6, 0.0F, 0.5F), var8),
         RecoveredNqClass.SKYCORE_TAG_HEAD
      );
   }

   public TextureSetup textureSetup() {
      return this.geometry.textureSetup();
   }

   public RenderPipeline pipeline() {
      return this.pipeline;
   }

   public void buildVertices(VertexConsumer var1) {
      this.geometry.buildVertices(var1);
   }

   private RecoveredOgClass(GuiElementRenderState var1, RenderPipeline var2) {
      this.geometry = var1;
      this.pipeline = var2;
   }
}
