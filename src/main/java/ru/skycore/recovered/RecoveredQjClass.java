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
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredQjClass implements AutoCloseable {
   private static final BindGroupLayout SKY_TEXTURE = BindGroupLayout.builder()
      .withUniform("SourceOverlayUniforms", UniformType.UNIFORM_BUFFER)
      .withSampler("DepthSampler")
      .build();
   private static final BlendFunction SOURCE_BLEND = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ZERO);
   private final GpuBuffer uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore source overlay uniforms", 136, 144L);
   public static final RenderPipeline BLOCK = pipeline("source_block_overlay", "world/source_overlay", "world/block_overlay", SKY_TEXTURE);
   public static final RenderPipeline PLASMA = pipeline("source_sky_plasma", "world/source_overlay", "world/sky/source_plasma", SKY_TEXTURE);
   public static final RenderPipeline SUMMER = pipeline("source_sky_summer", "world/source_overlay", "world/sky/source_summer", SKY_TEXTURE);
   private GpuBuffer cube;
   private GpuBuffer sphere;

   public RecoveredQjClass() {
   }

   public void renderSky(CameraRenderState var1, RecoveredQjClass.Settings var2, boolean var3) {
      RenderTarget var4 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      Matrix4f var5 = viewProjection(var4, var1);
      if (var5 != null) {
         if (this.sphere == null) {
            this.sphere = createSphere();
         }

         this.writeUniforms(var5, var2, var4.width, var4.height);
         RenderPass var6 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Skycore Ambience sky", var4.getColorTextureView(), Optional.empty());

         try {
            var6.setPipeline(var3 ? SUMMER : PLASMA);
            var6.setUniform("SourceOverlayUniforms", this.uniforms);
            var6.bindTexture("DepthSampler", var4.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            var6.setVertexBuffer(0, this.sphere.slice());
            var6.draw(6144, 1, 0, 0);
         } catch (Throwable var10) {
            if (var6 != null) {
               try {
                  var6.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }
            }

            throw var10;
         }

         if (var6 != null) {
            var6.close();
         }
      }
   }

   @Override
   public void close() {
      if (this.sphere != null) {
         this.sphere.close();
         this.sphere = null;
      }

      if (this.cube != null) {
         this.cube.close();
         this.cube = null;
      }

      this.uniforms.close();
   }

   private static RenderPipeline pipeline(String var0, String var1, String var2, BindGroupLayout var3) {
      return RenderPipeline.builder(new Snippet[0])
         .withLocation(Identifier.parse("skycore:pipeline/" + var0))
         .withVertexShader(Identifier.parse("skycore:" + var1))
         .withFragmentShader(Identifier.parse("skycore:" + var2))
         .withBindGroupLayout(var3)
         .withColorTargetState(new ColorTargetState(SOURCE_BLEND))
         .withDepthStencilState(Optional.empty())
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
         .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
         .withCull(var0.equals("source_block_overlay"))
         .build();
   }

   private static Matrix4f viewProjection(RenderTarget var0, CameraRenderState var1) {
      if (var0 != null
         && var0.width > 0
         && var0.height > 0
         && var0.getColorTextureView() != null
         && var0.getDepthTextureView() != null
         && var1 != null
         && var1.initialized) {
         Matrix4f var2 = RecoveredQnClass.levelProjectionCopy();
         return var2 == null ? null : var2.mul(var1.viewRotationMatrix);
      } else {
         return null;
      }
   }

   private static GpuBuffer createSphere() {
      ByteBufferBuilder var0 = ByteBufferBuilder.exactlySized(6144 * DefaultVertexFormat.POSITION_TEX.getVertexSize());

      GpuBuffer var10;
      try {
         BufferBuilder var1 = new BufferBuilder(var0, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX);

         for (int var2 = 0; var2 < 32; var2++) {
            for (int var3 = 0; var3 < 32; var3++) {
               sphereVertex(var1, var2, var3);
               sphereVertex(var1, var2 + 1, var3);
               sphereVertex(var1, var2 + 1, var3 + 1);
               sphereVertex(var1, var2, var3);
               sphereVertex(var1, var2 + 1, var3 + 1);
               sphereVertex(var1, var2, var3 + 1);
            }
         }

         MeshData var12 = var1.buildOrThrow();

         try {
            var10 = RenderSystem.getDevice().createBuffer(() -> "Skycore Ambience sphere", 32, var12.vertexBuffer());
         } catch (Throwable var7) {
            if (var12 != null) {
               try {
                  var12.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (var12 != null) {
            var12.close();
         }
      } catch (Throwable var8) {
         if (var0 != null) {
            try {
               var0.close();
            } catch (Throwable var5) {
               var8.addSuppressed(var5);
            }
         }

         throw var8;
      }

      if (var0 != null) {
         var0.close();
      }

      return var10;
   }

   public void renderBlock(AABB var1, CameraRenderState var2, int var3, float var4, float var5) {
      RenderTarget var6 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      Matrix4f var7 = viewProjection(var6, var2);
      if (var7 != null) {
         var1 = var1.inflate(0.001);
         var7.translate((float)(var1.minX - var2.pos.x), (float)(var1.minY - var2.pos.y), (float)(var1.minZ - var2.pos.z))
            .scale((float)var1.getXsize(), (float)var1.getYsize(), (float)var1.getZsize());
         this.writeUniforms(
            var7,
            new RecoveredQjClass.Settings(var3, 1.2F, Math.max(0.01F, var4), 0.1F, 10.0F, 0.6F, 2.0F * Math.clamp(var5, 0.0F, 1.0F), false),
            var6.width,
            var6.height
         );
         if (this.cube == null) {
            this.cube = createCube();
         }

         RenderPass var8 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Skycore block overlay plasma", var6.getColorTextureView(), Optional.empty());

         try {
            var8.setPipeline(BLOCK);
            var8.setUniform("SourceOverlayUniforms", this.uniforms);
            var8.bindTexture("DepthSampler", var6.getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
            var8.setVertexBuffer(0, this.cube.slice());
            var8.draw(36, 1, 0, 0);
         } catch (Throwable var12) {
            if (var8 != null) {
               try {
                  var8.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }
            }

            throw var12;
         }

         if (var8 != null) {
            var8.close();
         }
      }
   }

   private void writeUniforms(Matrix4f var1, RecoveredQjClass.Settings var2, int var3, int var4) {
      int var5 = var2.primary();
      int var6 = var5 >> 16 & 0xFF;
      int var7 = var5 >> 8 & 0xFF;
      int var8 = var5 & 0xFF;
      float[] var9 = Color.RGBtoHSB(var6, var7, var8, null);
      int var10 = Color.HSBtoRGB(var9[0], var9[1], Math.clamp(var9[2] * 0.65F, 0.0F, 1.0F));
      MemoryStack var11 = MemoryStack.stackPush();

      try {
         ByteBuffer var12 = Std140Builder.onStack(var11, 144)
            .putMat4f(var1)
            .putVec4(var6 / 255.0F, var7 / 255.0F, var8 / 255.0F, 1.0F)
            .putVec4((var10 >> 16 & 0xFF) / 255.0F, (var10 >> 8 & 0xFF) / 255.0F, (var10 & 0xFF) / 255.0F, 1.0F)
            .putVec4((float)(System.currentTimeMillis() % 100000L) / 1000.0F, var2.speed(), var2.scale(), var2.outline())
            .putVec4(var2.glow(), var2.fill(), var2.alpha(), var2.night() ? 1.0F : 0.0F)
            .putVec4(1.0F / var3, 1.0F / var4, 0.0F, 0.0F)
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var12);
      } catch (Throwable var18) {
         if (var11 != null) {
            try {
               var11.close();
            } catch (Throwable var17) {
               var18.addSuppressed(var17);
            }
         }

         throw var18;
      }

      if (var11 != null) {
         var11.close();
      }
   }

   private static void sphereVertex(BufferBuilder var0, int var1, int var2) {
      float var3 = (float) Math.PI * var1 / 32.0F;
      float var4 = (float) (Math.PI * 2) * var2 / 32.0F;
      float var5 = (float)Math.sin(var3);
      var0.addVertex(100.0F * var5 * (float)Math.cos(var4), 100.0F * (float)Math.cos(var3), 100.0F * var5 * (float)Math.sin(var4))
         .setUv(var2 / 32.0F, var1 / 32.0F);
   }

   private static GpuBuffer createCube() {
      int[][] var0 = new int[][]{{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
      float[][] var1 = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};
      ByteBufferBuilder var2 = ByteBufferBuilder.exactlySized(36 * DefaultVertexFormat.POSITION_TEX.getVertexSize());

      GpuBuffer var18;
      try {
         BufferBuilder var3 = new BufferBuilder(var2, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX);

         for (int[] var7 : var0) {
            for (int var11 : new int[]{0, 2, 1, 0, 3, 2}) {
               int var12 = var7[var11];
               var3.addVertex(var12 & 1, var12 >> 1 & 1, var12 >> 2 & 1).setUv(var1[var11][0], var1[var11][1]);
            }
         }

         MeshData var17 = var3.buildOrThrow();

         try {
            var18 = RenderSystem.getDevice().createBuffer(() -> "Skycore block overlay cube", 32, var17.vertexBuffer());
         } catch (Throwable var15) {
            if (var17 != null) {
               try {
                  var17.close();
               } catch (Throwable var14) {
                  var15.addSuppressed(var14);
               }
            }

            throw var15;
         }

         if (var17 != null) {
            var17.close();
         }
      } catch (Throwable var16) {
         if (var2 != null) {
            try {
               var2.close();
            } catch (Throwable var13) {
               var16.addSuppressed(var13);
            }
         }

         throw var16;
      }

      if (var2 != null) {
         var2.close();
      }

      return var18;
   }

   public record Settings(int primary, float speed, float scale, float outline, float glow, float fill, float alpha, boolean night) {
      public Settings {
      }

      public static RecoveredQjClass.Settings block(int var0, float var1) {
         return new RecoveredQjClass.Settings(var0, 1.2F, var1, 0.1F, 10.0F, 0.6F, 2.0F, false);
      }
   }
}
