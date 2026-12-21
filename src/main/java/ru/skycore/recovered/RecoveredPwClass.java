package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class RecoveredPwClass {
   private final RecoveredPqClass gpu = new RecoveredPqClass("Skycore Cubes Lines");
   private static final Identifier BLOOM = Identifier.parse("skycore:icons/world_render/bloom.png");
   private static final float[][] CORNERS = new float[][]{
      {-0.5F, -0.5F, -0.5F},
      {0.5F, -0.5F, -0.5F},
      {0.5F, -0.5F, 0.5F},
      {-0.5F, -0.5F, 0.5F},
      {-0.5F, 0.5F, -0.5F},
      {0.5F, 0.5F, -0.5F},
      {0.5F, 0.5F, 0.5F},
      {-0.5F, 0.5F, 0.5F}
   };
   private final RecoveredQoClass glowRenderer = new RecoveredQoClass();
   private static final int[][] EDGES = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   private static final int[][] DIAGONALS = new int[][]{{0, 6}, {1, 7}, {3, 5}, {2, 4}};
   private static final int[][] FACES = new int[][]{{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {1, 2, 6, 5}, {2, 3, 7, 6}, {3, 0, 4, 7}};
   private static final RenderPipeline LINES = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/cubes_lines"))
      .withVertexShader(Identifier.parse("skycore:core/world_color"))
      .withFragmentShader(Identifier.parse("skycore:core/world_color"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final float HALF_LINE_WIDTH = 0.006F;

   public RecoveredPwClass() {
   }

   private static void addWire(BufferBuilder var0, Vector4f[] var1, int var2) {
      for (int[] var6 : EDGES) {
         appendLine(var0, var1[var6[0]], var1[var6[1]], var2);
      }
   }

   private void renderGeometry(List<RecoveredPwClass.Cube> var1, int var2, RecoveredPwClass.Style var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.gameRenderer != null && var4.level != null) {
         RenderTarget var5 = var4.gameRenderer.mainRenderTarget();
         if (var5 != null && var5.getColorTextureView() != null && var5.getDepthTextureView() != null) {
            Camera var6 = var4.gameRenderer.mainCamera();
            Vec3 var7 = var6.position();
            Matrix4f var8 = RecoveredPaClass.cameraViewPose(var6);
            int var9 = var1.size() * 430 + 1550;

            try (RecoveredPlClass var10 = RecoveredPlClass.build(
                  var9 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(), PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_COLOR, var5x -> {
                     for (RecoveredPwClass.Cube var7x : var1) {
                        Quaternionf var8x = new Quaternionf().rotationXYZ((float)var7x.rotation().x, (float)var7x.rotation().y, (float)var7x.rotation().z);
                        Vector4f[] var9x = cubeCorners(var7x.position(), var7x.size(), var8x, var7, var8);
                        float var10x = var7x.alpha();
                        switch (var3) {
                           case GRAVITY:
                              addFaces(var5x, var9x, withAlpha(var2, var10x * 0.085F));
                              addWire(var5x, var9x, withAlpha(var2, var10x * 0.96F));
                              Vector4f[] var18 = cubeCorners(var7x.position(), var7x.size() * 0.67F, new Quaternionf(var8x).rotateY(0.45F), var7, var8);
                              addWire(var5x, var18, withAlpha(var2, var10x * 0.42F));
                              addDiagonals(var5x, var9x, withAlpha(var2, var10x * 0.13F));
                              break;
                           case GLASS:
                              addFaces(var5x, var9x, withAlpha(var2, var10x * 0.07F));
                              addWire(var5x, var9x, withAlpha(var2, var10x * 0.72F));
                              addDiagonals(var5x, var9x, withAlpha(var2, var10x * 0.08F));
                              double var11x = Math.sin(System.nanoTime() * 1.8E-9 + var7x.id() * 2.39996323);
                              float var13x = (float)Math.pow(Math.max(0.0, var11x), 12.0);
                              float var14x = Math.min(0.65F, var7x.impact() * 0.34F + var13x * 0.23F);
                              if (var14x > 0.045F) {
                                 addStarGlint(var5x, var7x.position().add(0.0, var7x.size() * 0.25, 0.0), var7x.size(), var10x * var14x, var2, var7, var8);
                              }
                        }
                     }
                  }
               )) {
               if (var10 == null) {
                  return;
               }

               MeshData var11 = var10.mesh();
               int var12 = var11.drawState().vertexCount();
               int var13 = var11.vertexBuffer().remaining();
               if (var12 == 0 || var13 == 0) {
                  return;
               }

               GpuBuffer var14 = this.gpu.upload(var11);
               RenderPass var15 = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(
                     () -> "Skycore Cubes Geometry", var5.getColorTextureView(), Optional.empty(), var5.getDepthTextureView(), OptionalDouble.empty()
                  );

               try {
                  var15.setPipeline(LINES);
                  var15.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                  var15.setVertexBuffer(0, var14.slice(0L, var13));
                  var15.draw(var12, 1, 0, 0);
               } catch (Throwable var20) {
                  if (var15 != null) {
                     try {
                        var15.close();
                     } catch (Throwable var19) {
                        var20.addSuppressed(var19);
                     }
                  }

                  throw var20;
               }

               if (var15 != null) {
                  var15.close();
               }
            }

            return;
         }
      }
   }

   private static void appendLine(BufferBuilder var0, Vector4f var1, Vector4f var2, int var3) {
      float var4 = var2.x - var1.x;
      float var5 = var2.y - var1.y;
      float var6 = (float)Math.sqrt(var4 * var4 + var5 * var5);
      if (!(var6 < 1.0E-5F)) {
         float var7 = -var5 / var6 * 0.006F;
         float var8 = var4 / var6 * 0.006F;
         vertex(var0, var1.x + var7, var1.y + var8, var1.z, var3);
         vertex(var0, var1.x - var7, var1.y - var8, var1.z, var3);
         vertex(var0, var2.x - var7, var2.y - var8, var2.z, var3);
         vertex(var0, var1.x + var7, var1.y + var8, var1.z, var3);
         vertex(var0, var2.x - var7, var2.y - var8, var2.z, var3);
         vertex(var0, var2.x + var7, var2.y + var8, var2.z, var3);
      }
   }

   private static void addStarGlint(BufferBuilder var0, Vec3 var1, float var2, float var3, int var4, Vec3 var5, Matrix4f var6) {
      Vector4f var7 = RecoveredPaClass.toViewSpace(var1, var5, var6);
      float var8 = var2 * (0.29F + 0.3F * var3);
      float var9 = var8 * 0.42F;
      int var10 = withAlpha(var4, var3 * 0.55F);
      int var11 = withAlpha(var4, var3 * 0.24F);
      appendLine(var0, new Vector4f(var7.x - var8, var7.y, var7.z, var7.w), new Vector4f(var7.x + var8, var7.y, var7.z, var7.w), var10);
      appendLine(var0, new Vector4f(var7.x, var7.y - var8, var7.z, var7.w), new Vector4f(var7.x, var7.y + var8, var7.z, var7.w), var10);
      appendLine(var0, new Vector4f(var7.x - var9, var7.y - var9, var7.z, var7.w), new Vector4f(var7.x + var9, var7.y + var9, var7.z, var7.w), var11);
      appendLine(var0, new Vector4f(var7.x - var9, var7.y + var9, var7.z, var7.w), new Vector4f(var7.x + var9, var7.y - var9, var7.z, var7.w), var11);
   }

   private static Vector4f[] cubeCorners(Vec3 var0, float var1, Quaternionf var2, Vec3 var3, Matrix4f var4) {
      Vector4f[] var5 = new Vector4f[8];

      for (int var6 = 0; var6 < 8; var6++) {
         float[] var7 = CORNERS[var6];
         Vector3f var8 = new Vector3f(var7[0], var7[1], var7[2]).rotate(var2).mul(var1);
         var5[var6] = RecoveredPaClass.toViewSpace(var0.add(var8.x, var8.y, var8.z), var3, var4);
      }

      return var5;
   }

   private static void addFaces(BufferBuilder var0, Vector4f[] var1, int var2) {
      for (int[] var6 : FACES) {
         vertex(var0, var1[var6[0]], var2);
         vertex(var0, var1[var6[1]], var2);
         vertex(var0, var1[var6[2]], var2);
         vertex(var0, var1[var6[0]], var2);
         vertex(var0, var1[var6[2]], var2);
         vertex(var0, var1[var6[3]], var2);
      }
   }

   private static void vertex(BufferBuilder var0, Vector4f var1, int var2) {
      vertex(var0, var1.x, var1.y, var1.z, var2);
   }

   public void render(List<RecoveredPwClass.Cube> var1, int var2, RecoveredPwClass.Style var3) {
      if (!var1.isEmpty()) {
         ArrayList var4 = new ArrayList(var1.size() + 10);

         for (RecoveredPwClass.Cube var6 : var1) {
            float var7 = switch (var3) {
               case GRAVITY -> 0.32F;
               case GLASS -> 0.035F + var6.impact() * 0.1F;
            };
            var4.add(
               new RecoveredQoClass.Sprite(
                  BLOOM, var6.position(), var6.size() * (var3 == RecoveredPwClass.Style.GRAVITY ? 0.72F : 2.0F), 0.0F, withAlpha(var2, var6.alpha() * var7)
               )
            );
         }

         this.glowRenderer.render(var4, true);
         this.renderGeometry(var1, var2, var3);
      }
   }

   private static int withAlpha(int var0, float var1) {
      int var2 = Math.min(255, Math.max(0, Math.round(var1 * 255.0F)));
      return var2 << 24 | var0 & 16777215;
   }

   private static void appendWorldLine(BufferBuilder var0, Vec3 var1, Vec3 var2, int var3, Vec3 var4, Matrix4f var5) {
      if (!(var1.distanceToSqr(var2) < 1.0E-6)) {
         appendLine(var0, RecoveredPaClass.toViewSpace(var1, var4, var5), RecoveredPaClass.toViewSpace(var2, var4, var5), var3);
      }
   }

   private static void vertex(BufferBuilder var0, float var1, float var2, float var3, int var4) {
      var0.addVertex(var1, var2, var3).setColor(var4);
   }

   private static void addDiagonals(BufferBuilder var0, Vector4f[] var1, int var2) {
      for (int[] var6 : DIAGONALS) {
         appendLine(var0, var1[var6[0]], var1[var6[1]], var2);
      }
   }

   public static RenderPipeline pipeline() {
      return LINES;
   }

   public record Cube(Vec3 position, Vec3 previous, Vec3 rotation, float size, float alpha, float impact, int id) {
      public Cube {
      }
   }

   public enum Style {
      GRAVITY,
      GLASS;

      Style() {
      }
   }
}
