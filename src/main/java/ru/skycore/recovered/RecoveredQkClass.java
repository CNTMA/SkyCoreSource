package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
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
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredQkClass {
   private static final BindGroupLayout THUNDER_UNIFORMS = BindGroupLayout.builder().withUniform("ThunderUniforms", UniformType.UNIFORM_BUFFER).build();
   private final RecoveredPqClass lightningGpu = new RecoveredPqClass("Skycore Thunder Filaments");
   private final List<RecoveredQkClass.Bolt> bolts;
   private final List<RecoveredQkClass.Glass> glass;
   private static final RenderPipeline LIGHTNING = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/thunder_shatter_lightning"))
      .withVertexShader(Identifier.parse("skycore:core/thunder_shatter"))
      .withFragmentShader(Identifier.parse("skycore:core/thunder_shatter_lightning"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(THUNDER_UNIFORMS)
      .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final int UNIFORM_SIZE = 16;
   private final RecoveredPqClass prismGpu = new RecoveredPqClass("Skycore Thunder Prisms");
   private static final RenderPipeline PRISM = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/thunder_shatter_prism"))
      .withVertexShader(Identifier.parse("skycore:core/thunder_shatter"))
      .withFragmentShader(Identifier.parse("skycore:core/thunder_shatter_prism"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(THUNDER_UNIFORMS)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private GpuBuffer uniformBuffer;

   public void release() {
      this.beginFrame();
      this.lightningGpu.close();
      this.prismGpu.close();
      if (this.uniformBuffer != null) {
         this.uniformBuffer.close();
         this.uniformBuffer = null;
      }
   }

   private static void glassVertex(BufferBuilder var0, Vector4f var1, float var2, float var3, int var4) {
      var0.addVertex(var1.x, var1.y, var1.z).setUv(var2, var3).setColor(var4);
   }

   public void beginFrame() {
      this.bolts.clear();
      this.glass.clear();
   }

   private void renderGlass(RenderTarget var1, Vec3 var2, Matrix4f var3) {
      if (!this.glass.isEmpty()) {
         try (RecoveredPlClass var4 = RecoveredPlClass.build(
               this.glass.size() * 3 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
               PrimitiveTopology.TRIANGLES,
               DefaultVertexFormat.POSITION_TEX_COLOR,
               var3xx -> {
                  for (RecoveredQkClass.Glass var5 : this.glass) {
                     Vector4f var6 = RecoveredPaClass.toViewSpace(var5.tip, var2, var3);
                     Vector4f var7 = RecoveredPaClass.toViewSpace(var5.left, var2, var3);
                     Vector4f var8x = RecoveredPaClass.toViewSpace(var5.right, var2, var3);
                     int var9 = Math.max(0, Math.min(255, (int)((var5.argb >>> 24) * var5.strength)));
                     int var10 = var5.argb & 16777215 | var9 << 24;
                     glassVertex(var3xx, var6, 0.5F, 0.0F, var10);
                     glassVertex(var3xx, var7, 0.0F, 1.0F, var10);
                     glassVertex(var3xx, var8x, 1.0F, 1.0F, var10);
                  }
               }
            )) {
            this.draw(var4, this.prismGpu, var1, PRISM, "Thunder Glass Prisms");
         }
      }
   }

   private static float fractSin(float var0) {
      double var1 = Math.sin(var0 * 12.9898) * 43758.5453;
      return (float)(var1 - Math.floor(var1));
   }

   private static void boltVertex(BufferBuilder var0, float var1, float var2, float var3, float var4, float var5, int var6) {
      var0.addVertex(var1, var2, var3).setUv(var4, var5).setColor(var6);
   }

   public static List<RenderPipeline> pipelines() {
      return List.of(LIGHTNING, PRISM);
   }

   public void bolt(Vec3 var1, Vec3 var2, double var3, double var5, float var7, int var8) {
      if (var1 != null && var2 != null && var1.distanceToSqr(var2) > 1.0E-7 && var7 > 0.005F && this.bolts.size() < 350) {
         this.bolts.add(new RecoveredQkClass.Bolt(var1, var2, (float)var3, (float)var5, var7, var8));
      }
   }

   public void render(long var1) {
      if (!this.bolts.isEmpty() || !this.glass.isEmpty()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null && var3.gameRenderer != null && RenderSystem.tryGetDevice() != null) {
            RenderTarget var4 = var3.gameRenderer.mainRenderTarget();
            if (var4 != null && var4.getColorTextureView() != null) {
               Camera var5 = var3.gameRenderer.mainCamera();
               Vec3 var6 = var5.position();
               Matrix4f var7 = RecoveredPaClass.cameraViewPose(var5);
               if (this.uniformBuffer == null) {
                  this.uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "Skycore Thunder UBO", 136, 16L);
               }

               double var8 = var1 / 1.0E9;
               MemoryStack var10 = MemoryStack.stackPush();

               try {
                  RenderSystem.getDevice()
                     .createCommandEncoder()
                     .writeToBuffer(this.uniformBuffer.slice(), Std140Builder.onStack(var10, 16).putVec4((float)(var8 % 4096.0), 0.0F, 0.0F, 0.0F).get());
               } catch (Throwable var17) {
                  if (var10 != null) {
                     try {
                        var10.close();
                     } catch (Throwable var16) {
                        var17.addSuppressed(var16);
                     }
                  }

                  throw var17;
               }

               if (var10 != null) {
                  var10.close();
               }

               this.renderGlass(var4, var6, var7);
               this.renderBolts(var4, var6, var7, var8);
            }
         }
      }
   }

   private void draw(RecoveredPlClass var1, RecoveredPqClass var2, RenderTarget var3, RenderPipeline var4, String var5) {
      if (var1 != null) {
         MeshData var6 = var1.mesh();
         int var7 = var6.vertexBuffer().remaining();
         GpuBuffer var8 = var2.upload(var6);
         CommandEncoder var9 = RenderSystem.getDevice().createCommandEncoder();
         RenderPass var10 = var3.getDepthTextureView() != null
            ? var9.createRenderPass(() -> var5, var3.getColorTextureView(), Optional.empty(), var3.getDepthTextureView(), OptionalDouble.empty())
            : var9.createRenderPass(() -> var5, var3.getColorTextureView(), Optional.empty());
         RenderPass var11 = var10;

         try {
            var10.setPipeline(var4);
            var10.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
            var10.setUniform("ThunderUniforms", this.uniformBuffer);
            var10.setVertexBuffer(0, var8.slice(0L, var7));
            var10.draw(var6.drawState().vertexCount(), 1, 0, 0);
         } catch (Throwable var15) {
            if (var11 != null) {
               try {
                  var11.close();
               } catch (Throwable var14) {
                  var15.addSuppressed(var14);
               }
            }

            throw var15;
         }

         if (var11 != null) {
            var11.close();
         }
      }
   }

   public RecoveredQkClass() {
      this.bolts = new ArrayList<>(128);
      this.glass = new ArrayList<>(48);
   }

   public void glass(Vec3 var1, Vec3 var2, Vec3 var3, int var4, float var5) {
      if (var5 > 0.002F && this.glass.size() < 110) {
         this.glass.add(new RecoveredQkClass.Glass(var1, var2, var3, var4, var5));
      }
   }

   private void renderBolts(RenderTarget var1, Vec3 var2, Matrix4f var3, double var4) {
      if (!this.bolts.isEmpty()) {
         try (RecoveredPlClass var7 = RecoveredPlClass.build(
               this.bolts.size() * 7 * 6 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
               PrimitiveTopology.TRIANGLES,
               DefaultVertexFormat.POSITION_TEX_COLOR,
               var5 -> {
                  for (RecoveredQkClass.Bolt var7x : this.bolts) {
                     Vector4f var8 = RecoveredPaClass.toViewSpace(var7x.from, var2, var3);
                     Vector4f var9 = RecoveredPaClass.toViewSpace(var7x.to, var2, var3);
                     float var10x = var9.x - var8.x;
                     float var11 = var9.y - var8.y;
                     float var12 = (float)Math.hypot(var10x, var11);
                     float var13 = var12 > 1.0E-5F ? -var11 / var12 : 1.0F;
                     float var14x = var12 > 1.0E-5F ? var10x / var12 : 0.0F;
                     float[] var15 = new float[8];
                     float[] var16 = new float[8];
                     float[] var17 = new float[8];
                     int var18 = (int)Math.floor(var4 * 16.0);

                     for (int var19 = 0; var19 <= 7; var19++) {
                        float var20 = var19 / 7.0F;
                        float var21 = fractSin(var7x.seed * 71.13F + var19 * 31.71F + var18 * 1.41F);
                        float var22 = var19 != 0 && var19 != 7 ? (var21 - 0.5F) * Math.min(0.17F, var12 * 0.19F) : 0.0F;
                        var15[var19] = var8.x + var10x * var20 + var13 * var22;
                        var16[var19] = var8.y + var11 * var20 + var14x * var22;
                        var17[var19] = var8.z + (var9.z - var8.z) * var20;
                     }

                     int var34 = Math.min(255, Math.max(0, Math.round((var7x.argb >>> 24 & 0xFF) * var7x.strength)));
                     int var35 = var7x.argb & 16777215 | var34 << 24;

                     for (int var36 = 0; var36 < 7; var36++) {
                        float var37 = var15[var36];
                        float var23 = var16[var36];
                        float var24 = var15[var36 + 1];
                        float var25 = var16[var36 + 1];
                        float var26 = var24 - var37;
                        float var27 = var25 - var23;
                        float var28 = (float)Math.hypot(var26, var27);
                        float var29 = var28 > 1.0E-5F ? -var27 / var28 : var13;
                        float var30 = var28 > 1.0E-5F ? var26 / var28 : var14x;
                        float var31 = var7x.width;
                        float var32 = var36 / 7.0F;
                        float var33 = (var36 + 1) / 7.0F;
                        boltVertex(var5, var37 + var29 * var31, var23 + var30 * var31, var17[var36], var32, 0.0F, var35);
                        boltVertex(var5, var37 - var29 * var31, var23 - var30 * var31, var17[var36], var32, 1.0F, var35);
                        boltVertex(var5, var24 - var29 * var31, var25 - var30 * var31, var17[var36 + 1], var33, 1.0F, var35);
                        boltVertex(var5, var37 + var29 * var31, var23 + var30 * var31, var17[var36], var32, 0.0F, var35);
                        boltVertex(var5, var24 - var29 * var31, var25 - var30 * var31, var17[var36 + 1], var33, 1.0F, var35);
                        boltVertex(var5, var24 + var29 * var31, var25 + var30 * var31, var17[var36 + 1], var33, 0.0F, var35);
                     }
                  }
               }
            )) {
            this.draw(var7, this.lightningGpu, var1, LIGHTNING, "Thunder GLSL Lightning");
         }
      }
   }

   public record Bolt(Vec3 from, Vec3 to, float width, float seed, float strength, int argb) {
      public Bolt {
      }
   }

   public record Glass(Vec3 tip, Vec3 left, Vec3 right, int argb, float strength) {
      public Glass {
      }
   }
}
