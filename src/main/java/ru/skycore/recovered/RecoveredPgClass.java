package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredPgClass {
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putVec4().get();
   private final RecoveredPqClass gpu = new RecoveredPqClass("Skycore Target Particles Vertices");
   private GpuBuffer uniformBuffer;
   private final boolean pureTint;
   private final boolean useTextureColor;
   private final Identifier texture;
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder()
      .withSampler("BloomSampler")
      .withUniform("WorldParticleUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_particle"))
      .withVertexShader(Identifier.parse("skycore:core/world_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline THROUGH_WALLS_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_particle_through_walls"))
      .withVertexShader(Identifier.parse("skycore:core/world_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline ALPHA_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_particle_alpha"))
      .withVertexShader(Identifier.parse("skycore:core/world_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline ALPHA_THROUGH_WALLS_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_particle_alpha_through_walls"))
      .withVertexShader(Identifier.parse("skycore:core/world_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();

   public RecoveredPgClass(Identifier var1, boolean var2, boolean var3) {
      this.texture = var1;
      this.useTextureColor = var2;
      this.pureTint = var3;
   }

   private void ensureUniform(float var1) {
      if (this.uniformBuffer == null) {
         this.uniformBuffer = RenderSystem.getDevice().createBuffer(() -> "Skycore Target Particles UBO", 136, UNIFORM_SIZE);
      }

      MemoryStack var2 = MemoryStack.stackPush();

      try {
         ByteBuffer var3 = Std140Builder.onStack(var2, UNIFORM_SIZE).putVec4(var1, this.useTextureColor ? 1.0F : 0.0F, this.pureTint ? 1.0F : 0.0F, 0.0F).get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniformBuffer.slice(), var3);
      } catch (Throwable var9) {
         if (var2 != null) {
            try {
               var2.close();
            } catch (Throwable var8) {
               var9.addSuppressed(var8);
            }
         }

         throw var9;
      }

      if (var2 != null) {
         var2.close();
      }
   }

   public static RenderPipeline[] pipelines() {
      return new RenderPipeline[]{PIPELINE, THROUGH_WALLS_PIPELINE, ALPHA_PIPELINE, ALPHA_THROUGH_WALLS_PIPELINE};
   }

   private void addVertex(BufferBuilder var1, Vector4f var2, float var3, float var4, float var5, float var6, int var7) {
      var1.addVertex(var2.x + var3, var2.y + var4, var2.z).setUv(var5, var6).setColor(var7);
   }

   public RecoveredPgClass() {
      this(RecoveredPfClass.BLOOM, false, false);
   }

   public void render(List<RecoveredPgClass.Sprite> var1, float var2, boolean var3, boolean var4) {
      if (!RecoveredPeClass.skipDrawing()) {
         RecoveredPeClass.track(this);
         Minecraft var5 = Minecraft.getInstance();
         if (!var1.isEmpty() && var5.level != null) {
            RenderTarget var6 = var5.gameRenderer.mainRenderTarget();
            GpuTextureView var7 = RecoveredPeClass.active() ? RecoveredPeClass.colorTarget() : (var6 != null ? var6.getColorTextureView() : null);
            if (var7 != null) {
               AbstractTexture var8 = var5.getTextureManager().getTexture(this.texture);
               GpuTextureView var9 = var8 != null ? var8.getTextureView() : null;
               if (var9 != null) {
                  try (RecoveredPlClass var10 = RecoveredPlClass.build(
                        var1.size() * 6 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
                        PrimitiveTopology.TRIANGLES,
                        DefaultVertexFormat.POSITION_TEX_COLOR,
                        var3x -> {
                           Camera var4x = var5.gameRenderer.mainCamera();
                           Vec3 var5x = RecoveredPeClass.cameraPosition(var4x.position());
                           Matrix4f var6x = RecoveredPaClass.cameraViewPose(var4x);

                           for (RecoveredPgClass.Sprite var8x : var1) {
                              Vector4f var9x = RecoveredPaClass.toViewSpace(var8x.position(), var5x, var6x);
                              float var10x = RecoveredPeClass.size(var8x.halfSize());
                              int var11x = var8x.color();
                              this.addVertex(var3x, var9x, -var10x, -var10x, 0.0F, 0.0F, var11x);
                              this.addVertex(var3x, var9x, -var10x, var10x, 0.0F, 1.0F, var11x);
                              this.addVertex(var3x, var9x, var10x, var10x, 1.0F, 1.0F, var11x);
                              this.addVertex(var3x, var9x, -var10x, -var10x, 0.0F, 0.0F, var11x);
                              this.addVertex(var3x, var9x, var10x, var10x, 1.0F, 1.0F, var11x);
                              this.addVertex(var3x, var9x, var10x, -var10x, 1.0F, 0.0F, var11x);
                           }
                        }
                     )) {
                     if (var10 != null) {
                        MeshData var11 = var10.mesh();
                        int var12 = var11.vertexBuffer().remaining();
                        GpuBuffer var13 = this.gpu.upload(var11);
                        this.ensureUniform(var2);
                        GpuSampler var14 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                        GpuTextureView var15 = RecoveredPeClass.active() ? RecoveredPeClass.depthTarget() : var6.getDepthTextureView();
                        RenderPass var16 = !var3 && var15 != null
                           ? RenderSystem.getDevice()
                              .createCommandEncoder()
                              .createRenderPass(() -> "Skycore Target Particles Pass", var7, Optional.empty(), var15, OptionalDouble.empty())
                           : RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Skycore Target Particles Pass", var7, Optional.empty());

                        try {
                           RenderPipeline var17 = var4 ? (var3 ? THROUGH_WALLS_PIPELINE : PIPELINE) : (var3 ? ALPHA_THROUGH_WALLS_PIPELINE : ALPHA_PIPELINE);
                           var16.setPipeline(var17);
                           var16.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                           var16.setUniform("WorldParticleUniforms", this.uniformBuffer);
                           var16.bindTexture("BloomSampler", var9, var14);
                           var16.setVertexBuffer(0, var13.slice(0L, var12));
                           var16.draw(var1.size() * 6, 1, 0, 0);
                           return;
                        } finally {
                           var16.close();
                        }
                     }
                  }

                  return;
               }
            }
         }
      }
   }

   public RecoveredPgClass(Identifier var1, boolean var2) {
      this(var1, var2, false);
   }

   public void release() {
      this.gpu.close();
      if (this.uniformBuffer != null) {
         this.uniformBuffer.close();
         this.uniformBuffer = null;
      }
   }

   public void render(List<RecoveredPgClass.Sprite> var1, float var2, boolean var3) {
      this.render(var1, var2, var3, true);
   }

   public void render(List<RecoveredPgClass.Sprite> var1, float var2) {
      this.render(var1, var2, false, true);
   }

   public record Sprite(Vec3 position, float halfSize, int color) {
      public Sprite {
      }
   }
}
