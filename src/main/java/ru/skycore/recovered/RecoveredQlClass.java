package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredQlClass {
   private static final List<RecoveredQlClass.Quad> QUADS = new ArrayList<>(64);
   private static final List<RecoveredQlClass.Segment> SCREEN_SEGMENTS = new ArrayList<>(128);
   private static final RecoveredPqClass GPU = new RecoveredPqClass("Skycore World Box Vertices");
   private static final float OUTLINE_HALF_PIXELS = 0.85F;
   private static final RenderPipeline FILL_THROUGH_WALLS = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/box_fill_through_walls"))
      .withVertexShader(Identifier.parse("skycore:core/world_color"))
      .withFragmentShader(Identifier.parse("skycore:core/world_color"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final int[][] BOX_EDGES = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   private static GpuBuffer crystalParams;
   private static final RenderPipeline CRYSTAL_SHADER = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/crystal_animation"))
      .withVertexShader(Identifier.parse("skycore:core/crystal_animation"))
      .withFragmentShader(Identifier.parse("skycore:core/crystal_animation"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(BindGroupLayout.builder().withUniform("CrystalParams", UniformType.UNIFORM_BUFFER).build())
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline CRYSTAL_GLOW = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/crystal_glow"))
      .withVertexShader(Identifier.parse("skycore:core/world_color"))
      .withFragmentShader(Identifier.parse("skycore:core/world_color"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();

   private static void appendScreenSegment(
      BufferBuilder var0, RecoveredQlClass.Segment var1, Vec3 var2, Matrix4f var3, Matrix4f var4, int var5, int var6, boolean var7
   ) {
      if (var5 > 0 && var6 > 0 && !(Math.abs(var4.m00()) < 1.0E-5F) && !(Math.abs(var4.m11()) < 1.0E-5F)) {
         Vector4f var8 = RecoveredPaClass.toViewSpace(var1.a, var2, var3);
         Vector4f var9 = RecoveredPaClass.toViewSpace(var1.b, var2, var3);
         Vector4f var10 = new Vector4f(var8).mul(var4);
         Vector4f var11 = new Vector4f(var9).mul(var4);
         float var12 = var10.z + (var7 ? 0.0F : var10.w);
         float var13 = var11.z + (var7 ? 0.0F : var11.w);
         if (!(var12 < 0.0F) || !(var13 < 0.0F)) {
            if (var12 < 0.0F) {
               var8.lerp(var9, var12 / (var12 - var13));
               var10.set(var8).mul(var4);
            } else if (var13 < 0.0F) {
               var9.lerp(var8, var13 / (var13 - var12));
               var11.set(var9).mul(var4);
            }

            if (!(var10.w <= 1.0E-4F) && !(var11.w <= 1.0E-4F)) {
               float var14 = (var11.x / var11.w - var10.x / var10.w) * var5 * 0.5F;
               float var15 = (var11.y / var11.w - var10.y / var10.w) * var6 * 0.5F;
               float var16 = (float)Math.sqrt(var14 * var14 + var15 * var15);
               if (!(var16 < 0.001F) && Float.isFinite(var16)) {
                  float var17 = -var15 / var16 * (2.0F * var1.halfPixels / var5);
                  float var18 = var14 / var16 * (2.0F * var1.halfPixels / var6);
                  float var19 = var17 * var10.w / var4.m00();
                  float var20 = var18 * var10.w / var4.m11();
                  float var21 = var17 * var11.w / var4.m00();
                  float var22 = var18 * var11.w / var4.m11();
                  addViewTriangle(
                     var0, var8.x + var19, var8.y + var20, var8.z, var8.x - var19, var8.y - var20, var8.z, var9.x - var21, var9.y - var22, var9.z, var1.color
                  );
                  addViewTriangle(
                     var0, var8.x + var19, var8.y + var20, var8.z, var9.x - var21, var9.y - var22, var9.z, var9.x + var21, var9.y + var22, var9.z, var1.color
                  );
               }
            }
         }
      }
   }

   public static void addSurface(Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, int var4) {
      QUADS.add(new RecoveredQlClass.Quad(var0, var1, var2, var3, var4));
   }

   public static void addPredictionBoxOutline(AABB var0, Vec3 var1, int var2, float var3) {
      double var4 = var0.minX;
      double var6 = var0.minY;
      double var8 = var0.minZ;
      double var10 = var0.maxX;
      double var12 = var0.maxY;
      double var14 = var0.maxZ;
      double var16 = Math.max(0.008, var3 * 0.01);
      addEdge(var4, var6, var8, var10, var6, var8, var16, var2);
      addEdge(var10, var6, var8, var10, var6, var14, var16, var2);
      addEdge(var10, var6, var14, var4, var6, var14, var16, var2);
      addEdge(var4, var6, var14, var4, var6, var8, var16, var2);
      addEdge(var4, var12, var8, var10, var12, var8, var16, var2);
      addEdge(var10, var12, var8, var10, var12, var14, var16, var2);
      addEdge(var10, var12, var14, var4, var12, var14, var16, var2);
      addEdge(var4, var12, var14, var4, var12, var8, var16, var2);
      double[] var18 = new double[]{var4, var10, var10, var4};
      double[] var19 = new double[]{var8, var8, var14, var14};
      int var20 = 0;
      int var21 = 0;
      double var22 = Double.POSITIVE_INFINITY;
      double var24 = Double.NEGATIVE_INFINITY;

      for (int var26 = 0; var26 < 4; var26++) {
         double var27 = var18[var26] - var1.x;
         double var29 = var19[var26] - var1.z;
         double var31 = var27 * var27 + var29 * var29;
         if (var31 < var22) {
            var22 = var31;
            var20 = var26;
         }

         if (var31 > var24) {
            var24 = var31;
            var21 = var26;
         }
      }

      for (int var36 = 0; var36 < 4; var36++) {
         if (var36 != var20 && var36 != var21) {
            addEdge(var18[var36], var6, var19[var36], var18[var36], var12, var19[var36], var16, var2);
         }
      }
   }

   public static void addFacet(Vec3 var0, Vec3 var1, Vec3 var2, int var3, int var4, int var5) {
      QUADS.add(new RecoveredQlClass.Quad(var0, var1, var2, var2, var3, var4, var5, var5));
   }

   public static void addBoxOutline(AABB var0, int var1, float var2) {
      double var3 = var0.minX;
      double var5 = var0.minY;
      double var7 = var0.minZ;
      double var9 = var0.maxX;
      double var11 = var0.maxY;
      double var13 = var0.maxZ;
      double var15 = Math.max(0.008, var2 * 0.01);
      addEdge(var3, var5, var7, var9, var5, var7, var15, var1);
      addEdge(var9, var5, var7, var9, var5, var13, var15, var1);
      addEdge(var9, var5, var13, var3, var5, var13, var15, var1);
      addEdge(var3, var5, var13, var3, var5, var7, var15, var1);
      addEdge(var3, var11, var7, var9, var11, var7, var15, var1);
      addEdge(var9, var11, var7, var9, var11, var13, var15, var1);
      addEdge(var9, var11, var13, var3, var11, var13, var15, var1);
      addEdge(var3, var11, var13, var3, var11, var7, var15, var1);
      addEdge(var3, var5, var7, var3, var11, var7, var15, var1);
      addEdge(var9, var5, var7, var9, var11, var7, var15, var1);
      addEdge(var9, var5, var13, var9, var11, var13, var15, var1);
      addEdge(var3, var5, var13, var3, var11, var13, var15, var1);
   }

   public static void addScreenSpaceBoxOutline(AABB var0, int var1) {
      Vec3[] var2 = new Vec3[]{
         new Vec3(var0.minX, var0.minY, var0.minZ),
         new Vec3(var0.maxX, var0.minY, var0.minZ),
         new Vec3(var0.maxX, var0.minY, var0.maxZ),
         new Vec3(var0.minX, var0.minY, var0.maxZ),
         new Vec3(var0.minX, var0.maxY, var0.minZ),
         new Vec3(var0.maxX, var0.maxY, var0.minZ),
         new Vec3(var0.maxX, var0.maxY, var0.maxZ),
         new Vec3(var0.minX, var0.maxY, var0.maxZ)
      };

      for (int[] var6 : BOX_EDGES) {
         SCREEN_SEGMENTS.add(new RecoveredQlClass.Segment(var2[var6[0]], var2[var6[1]], var1));
      }
   }

   private static void addQuad(
      double var0,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22,
      int var24
   ) {
      QUADS.add(
         new RecoveredQlClass.Quad(new Vec3(var0, var2, var4), new Vec3(var6, var8, var10), new Vec3(var12, var14, var16), new Vec3(var18, var20, var22), var24)
      );
   }

   private static void addEdge(double var0, double var2, double var4, double var6, double var8, double var10, double var12, int var14) {
      Vec3 var15 = new Vec3(var0, var2, var4);
      Vec3 var16 = new Vec3(var6, var8, var10);
      Vec3 var17 = var16.subtract(var15);
      double var18 = var17.length();
      if (!(var18 < 1.0E-4)) {
         Vec3 var20 = var17.scale(1.0 / var18);
         Vec3 var21 = Math.abs(var20.y) < 0.9
            ? var20.cross(new Vec3(0.0, 1.0, 0.0)).normalize().scale(var12)
            : var20.cross(new Vec3(1.0, 0.0, 0.0)).normalize().scale(var12);
         Vec3 var22 = var20.cross(var21).normalize().scale(var12);
         Vec3 var23 = var15.add(var21).add(var22);
         Vec3 var24 = var15.subtract(var21).add(var22);
         Vec3 var25 = var16.subtract(var21).add(var22);
         Vec3 var26 = var16.add(var21).add(var22);
         QUADS.add(new RecoveredQlClass.Quad(var23, var24, var25, var26, var14));
         Vec3 var27 = var15.add(var21).subtract(var22);
         Vec3 var28 = var16.add(var21).subtract(var22);
         Vec3 var29 = var16.subtract(var21).subtract(var22);
         Vec3 var30 = var15.subtract(var21).subtract(var22);
         QUADS.add(new RecoveredQlClass.Quad(var27, var28, var29, var30, var14));
      }
   }

   public static void addFacet(Vec3 var0, Vec3 var1, Vec3 var2, int var3) {
      QUADS.add(new RecoveredQlClass.Quad(var0, var1, var2, var2, var3));
   }

   private RecoveredQlClass() {
   }

   public static RenderPipeline pipeline() {
      return FILL_THROUGH_WALLS;
   }

   public static void addBodyDiagonals(AABB var0, int var1, float var2) {
      double var3 = Math.max(0.008, var2 * 0.01);
      addEdge(var0.minX, var0.minY, var0.minZ, var0.maxX, var0.maxY, var0.maxZ, var3, var1);
      addEdge(var0.maxX, var0.minY, var0.minZ, var0.minX, var0.maxY, var0.maxZ, var3, var1);
      addEdge(var0.minX, var0.minY, var0.maxZ, var0.maxX, var0.maxY, var0.minZ, var3, var1);
      addEdge(var0.maxX, var0.minY, var0.maxZ, var0.minX, var0.maxY, var0.minZ, var3, var1);
   }

   public static void endFrame() {
      endFrame(false, false);
   }

   public static RenderPipeline crystalPipeline() {
      return CRYSTAL_SHADER;
   }

   public static RenderPipeline crystalGlowPipeline() {
      return CRYSTAL_GLOW;
   }

   private static void endFrame(boolean var0, boolean var1) {
      if (!QUADS.isEmpty() || !SCREEN_SEGMENTS.isEmpty()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null && var2.gameRenderer != null) {
            RenderTarget var3 = var2.gameRenderer.mainRenderTarget();
            GpuTextureView var4 = var3 != null ? var3.getColorTextureView() : null;
            if (var4 == null) {
               QUADS.clear();
               SCREEN_SEGMENTS.clear();
            } else {
               Camera var5 = var2.gameRenderer.mainCamera();
               Vec3 var6 = var5.position();
               Matrix4f var7 = RecoveredPaClass.cameraViewPose(var5);
               int var8 = QUADS.size();
               int var9 = SCREEN_SEGMENTS.size();
               List<RecoveredQlClass.Quad> var10 = List.copyOf(QUADS);
               List<RecoveredQlClass.Segment> var11 = List.copyOf(SCREEN_SEGMENTS);
               QUADS.clear();
               SCREEN_SEGMENTS.clear();
               Matrix4f var12 = RecoveredQnClass.levelProjectionCopy();
               int var13 = var12 != null && RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1 : 0;
               int var14 = var3.width;
               int var15 = var3.height;
               VertexFormat var16 = var0 ? DefaultVertexFormat.POSITION_TEX_COLOR : DefaultVertexFormat.POSITION_COLOR;

               try (RecoveredPlClass var17 = RecoveredPlClass.build((var8 + var9) * 6 * var16.getVertexSize(), PrimitiveTopology.TRIANGLES, var16, var9x -> {
                     for (Object recoveredElement310 : var10) {
                        RecoveredQlClass.Quad var11x = (RecoveredQlClass.Quad)recoveredElement310;
                        Vector4f var12x = RecoveredPaClass.toViewSpace(var11x.p0, var6, var7);
                        Vector4f var13x = RecoveredPaClass.toViewSpace(var11x.p1, var6, var7);
                        Vector4f var14x = RecoveredPaClass.toViewSpace(var11x.p2, var6, var7);
                        Vector4f var15x = RecoveredPaClass.toViewSpace(var11x.p3, var6, var7);
                        if (var0) {
                           var9x.addVertex(var12x.x, var12x.y, var12x.z).setUv(0.0F, 0.0F).setColor(var11x.color0);
                           var9x.addVertex(var13x.x, var13x.y, var13x.z).setUv(1.0F, 0.0F).setColor(var11x.color1);
                           var9x.addVertex(var14x.x, var14x.y, var14x.z).setUv(1.0F, 1.0F).setColor(var11x.color2);
                           var9x.addVertex(var12x.x, var12x.y, var12x.z).setUv(0.0F, 0.0F).setColor(var11x.color0);
                           var9x.addVertex(var14x.x, var14x.y, var14x.z).setUv(1.0F, 1.0F).setColor(var11x.color2);
                           var9x.addVertex(var15x.x, var15x.y, var15x.z).setUv(0.0F, 1.0F).setColor(var11x.color3);
                        } else {
                           var9x.addVertex(var12x.x, var12x.y, var12x.z).setColor(var11x.color0);
                           var9x.addVertex(var13x.x, var13x.y, var13x.z).setColor(var11x.color1);
                           var9x.addVertex(var14x.x, var14x.y, var14x.z).setColor(var11x.color2);
                           var9x.addVertex(var12x.x, var12x.y, var12x.z).setColor(var11x.color0);
                           var9x.addVertex(var14x.x, var14x.y, var14x.z).setColor(var11x.color2);
                           var9x.addVertex(var15x.x, var15x.y, var15x.z).setColor(var11x.color3);
                        }
                     }

                     if (var12 != null && !var11.isEmpty()) {
                        for (Object recoveredElement333 : var11) {
                           RecoveredQlClass.Segment var20x = (RecoveredQlClass.Segment)recoveredElement333;
                           appendScreenSegment(var9x, var20x, var6, var7, var12, var14, var15, var13 != 0);
                        }
                     }
                  })) {
                  if (var17 != null) {
                     MeshData var18 = var17.mesh();
                     int var19 = var18.drawState().vertexCount();
                     int var20 = var18.vertexBuffer().remaining();
                     GpuBuffer var21 = GPU.upload(var18);
                     if (var0) {
                        if (crystalParams == null) {
                           crystalParams = RenderSystem.getDevice().createBuffer(() -> "Crystal animation params", 136, 16L);
                        }

                        MemoryStack var22 = MemoryStack.stackPush();

                        try {
                           ByteBuffer var23 = Std140Builder.onStack(var22, 16)
                              .putVec4((float)(System.nanoTime() % 1000000000000L) / 1.0E9F, var14, var15, 0.0F)
                              .get();
                           RenderSystem.getDevice().createCommandEncoder().writeToBuffer(crystalParams.slice(), var23);
                        } catch (Throwable var28) {
                           if (var22 != null) {
                              try {
                                 var22.close();
                              } catch (Throwable var27) {
                                 var28.addSuppressed(var27);
                              }
                           }

                           throw var28;
                        }

                        if (var22 != null) {
                           var22.close();
                        }
                     }

                     RenderPass var31 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore World Box Pass", var4, Optional.empty());

                     try {
                        var31.setPipeline(var0 ? CRYSTAL_SHADER : (var1 ? CRYSTAL_GLOW : FILL_THROUGH_WALLS));
                        if (var0) {
                           var31.setUniform("CrystalParams", crystalParams);
                        }

                        var31.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                        var31.setVertexBuffer(0, var21.slice(0L, var20));
                        var31.draw(var19, 1, 0, 0);
                     } catch (Throwable var29) {
                        if (var31 != null) {
                           try {
                              var31.close();
                           } catch (Throwable var26) {
                              var29.addSuppressed(var26);
                           }
                        }

                        throw var29;
                     }

                     if (var31 != null) {
                        var31.close();
                     }

                     return;
                  }
               }

               return;
            }
         } else {
            QUADS.clear();
            SCREEN_SEGMENTS.clear();
         }
      }
   }

   public static void addScreenSpaceLine(Vec3 var0, Vec3 var1, int var2) {
      if (var0 != null && var1 != null && !(var0.distanceToSqr(var1) < 1.0E-10)) {
         SCREEN_SEGMENTS.add(new RecoveredQlClass.Segment(var0, var1, var2));
      }
   }

   private static void addViewTriangle(
      BufferBuilder var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10
   ) {
      var0.addVertex(var1, var2, var3).setColor(var10);
      var0.addVertex(var4, var5, var6).setColor(var10);
      var0.addVertex(var7, var8, var9).setColor(var10);
   }

   public static void addPredictionLine(Vec3 var0, Vec3 var1, int var2) {
      if (var0 != null && var1 != null && !(var0.distanceToSqr(var1) < 1.0E-10)) {
         int var3 = var2 & 16777215 | 1073741824;
         SCREEN_SEGMENTS.add(new RecoveredQlClass.Segment(var0, var1, var3, 1.15F));
         SCREEN_SEGMENTS.add(new RecoveredQlClass.Segment(var0, var1, var2, 0.75F));
      }
   }

   public static void endCrystalFrame() {
      endFrame(true, false);
   }

   public static void endCrystalGlowFrame() {
      endFrame(false, true);
   }

   public static void addBeam(Vec3 var0, Vec3 var1, double var2, int var4) {
      if (var0 != null && var1 != null && !(var0.distanceToSqr(var1) < 1.0E-8)) {
         addEdge(var0.x, var0.y, var0.z, var1.x, var1.y, var1.z, Math.max(0.001, Math.min(0.06, var2)), var4);
      }
   }

   public static void addFilledBox(AABB var0, int var1) {
      double var2 = var0.minX;
      double var4 = var0.minY;
      double var6 = var0.minZ;
      double var8 = var0.maxX;
      double var10 = var0.maxY;
      double var12 = var0.maxZ;
      addQuad(var2, var4, var6, var8, var4, var6, var8, var4, var12, var2, var4, var12, var1);
      addQuad(var2, var10, var6, var2, var10, var12, var8, var10, var12, var8, var10, var6, var1);
      addQuad(var2, var4, var6, var2, var10, var6, var8, var10, var6, var8, var4, var6, var1);
      addQuad(var8, var4, var6, var8, var10, var6, var8, var10, var12, var8, var4, var12, var1);
      addQuad(var2, var4, var12, var8, var4, var12, var8, var10, var12, var2, var10, var12, var1);
      addQuad(var2, var4, var6, var2, var4, var12, var2, var10, var12, var2, var10, var6, var1);
   }

   public static void beginFrame() {
      QUADS.clear();
      SCREEN_SEGMENTS.clear();
   }

   public record Quad(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, int color0, int color1, int color2, int color3) {
      private Quad(Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, int var5) {
         this(var1, var2, var3, var4, var5, var5, var5, var5);
      }

      public Quad {
      }
   }

   public record Segment(Vec3 a, Vec3 b, int color, float halfPixels) {
      private Segment(Vec3 var1, Vec3 var2, int var3) {
         this(var1, var2, var3, 0.85F);
      }

      public Segment {
      }
   }
}
