package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class RecoveredOmClass {
   private float alpha;
   private static final BindGroupLayout MARKER_LAYOUT = BindGroupLayout.builder().withSampler("texSampler").build();
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/aura_marker"))
      .withVertexShader(Identifier.parse("skycore:core/aura_marker"))
      .withFragmentShader(Identifier.parse("skycore:core/aura_marker"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(MARKER_LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
      .withCull(false)
      .build();
   private long lastFrameTime;
   private final RecoveredPqClass gpu = new RecoveredPqClass("Skycore Aura Marker Vertices");
   private LivingEntity lastTarget;
   private final Identifier textureId;

   public void render(LivingEntity var1, float var2, int var3, int var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5 != null && var5.player != null && var5.level != null && var5.gameRenderer != null) {
         this.updateAnimation(var1);
         LivingEntity var6 = this.lastTarget;
         if (var6 != null) {
            if (this.alpha <= 0.01F) {
               this.reset();
            } else {
               RecoveredOmClass.MarkerGeometry var7 = this.markerGeometry(var5, var6, var2);
               if (var7 != null) {
                  this.renderMarker(var5, var7, RecoveredOwClass.blend(var3, 0.0F, this.alpha), RecoveredOwClass.blend(var4, 0.0F, this.alpha));
               }
            }
         }
      } else {
         this.reset();
      }
   }

   public void renderAimPoint(Vec3 var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      Camera var4 = var3.gameRenderer.mainCamera();
      if (var4.isInitialized()) {
         Matrix4f var5 = RecoveredPaClass.buildBillboardPose(var4, var1, 0.0, markerRotation());
         int var6 = RecoveredPmClass.lerp(var2 | 0xFF000000, -1, 0.7F);
         this.renderMarker(var3, new RecoveredOmClass.MarkerGeometry(var5, 0.2F), var6, var6);
      }
   }

   public void release() {
      this.gpu.close();
   }

   public void reset() {
      this.lastTarget = null;
      this.alpha = 0.0F;
      this.lastFrameTime = 0L;
   }

   public static RenderPipeline pipeline() {
      return PIPELINE;
   }

   private void updateAnimation(LivingEntity var1) {
      long var2 = RecoveredPeClass.nowMillis();
      float var4 = this.lastFrameTime == 0L ? 0.016F : (float)Math.min(100L, var2 - this.lastFrameTime) / 1000.0F;
      this.lastFrameTime = var2;
      if (valid(var1)) {
         this.lastTarget = var1;
      }

      float var5 = valid(var1) ? 1.0F : -1.0F;
      this.alpha = Math.clamp(this.alpha + var5 * var4 / 0.3F, 0.0F, 1.0F);
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }

   private static float markerRotation() {
      float var0 = (float)(RecoveredPeClass.nowMillis() % 5500L);
      float var1 = var0 / 5500.0F * 2.0F - 1.0F;
      float var2 = Math.abs((var0 - 2750.0F) / 2750.0F);
      return Math.clamp(1500.0F * var1 * (1.0F - var2), -1500.0F, 1500.0F);
   }

   private void renderMarker(Minecraft var1, RecoveredOmClass.MarkerGeometry var2, int var3, int var4) {
      if (!RecoveredPeClass.skipDrawing()) {
         RenderTarget var5 = var1.gameRenderer.mainRenderTarget();
         GpuTextureView var6 = RecoveredPeClass.active() ? RecoveredPeClass.colorTarget() : (var5 != null ? var5.getColorTextureView() : null);
         if (var6 != null) {
            AbstractTexture var7 = var1.getTextureManager().getTexture(this.textureId);
            GpuTextureView var8 = var7 != null ? var7.getTextureView() : null;
            if (var8 != null) {
               try (RecoveredPlClass var9 = RecoveredPlClass.build(
                     4 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
                     PrimitiveTopology.TRIANGLE_STRIP,
                     DefaultVertexFormat.POSITION_TEX_COLOR,
                     var3xx -> {
                        float var4x = var2.halfSize;
                        var3xx.addVertex(var2.pose, -var4x, -var4x, 0.0F).setUv(0.0F, 1.0F).setColor(var3);
                        var3xx.addVertex(var2.pose, -var4x, var4x, 0.0F).setUv(0.0F, 0.0F).setColor(var4);
                        var3xx.addVertex(var2.pose, var4x, -var4x, 0.0F).setUv(1.0F, 1.0F).setColor(var3);
                        var3xx.addVertex(var2.pose, var4x, var4x, 0.0F).setUv(1.0F, 0.0F).setColor(var4);
                     }
                  )) {
                  if (var9 != null) {
                     MeshData var10 = var9.mesh();
                     int var11 = var10.vertexBuffer().remaining();
                     GpuBuffer var12 = this.gpu.upload(var10);
                     GpuSampler var13 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                     RenderPass var14 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore Aura Marker Pass", var6, Optional.empty());

                     try {
                        var14.setPipeline(PIPELINE);
                        var14.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                        var14.bindTexture("texSampler", var8, var13);
                        var14.setVertexBuffer(0, var12.slice(0L, var11));
                        var14.draw(4, 1, 0, 0);
                     } catch (Throwable var19) {
                        if (var14 != null) {
                           try {
                              var14.close();
                           } catch (Throwable var18) {
                              var19.addSuppressed(var18);
                           }
                        }

                        throw var19;
                     }

                     if (var14 != null) {
                        var14.close();
                     }

                     return;
                  }
               }

               return;
            }
         }
      }
   }

   private RecoveredOmClass.MarkerGeometry markerGeometry(Minecraft var1, LivingEntity var2, float var3) {
      Camera var4 = var1.gameRenderer.mainCamera();
      if (var4 != null && (RecoveredPeClass.active() || var4.isInitialized())) {
         Vec3 var5 = RecoveredPaClass.interpolatedPosition(var2, var3);
         float var6 = (7.0F - 3.5F * this.alpha) * 0.175F;
         if (var6 <= 0.001F) {
            return null;
         }

         Matrix4f var7 = RecoveredPaClass.buildBillboardPose(var4, var5, var2.getBbHeight() / 2.0, markerRotation());
         return new RecoveredOmClass.MarkerGeometry(var7, var6);
      } else {
         return null;
      }
   }

   public RecoveredOmClass(Identifier var1) {
      this.textureId = var1;
   }

   public RecoveredOmClass() {
      this(RecoveredPfClass.TARGET);
   }

   public record MarkerGeometry(Matrix4f pose, float halfSize) {
      public MarkerGeometry {
      }
   }
}
