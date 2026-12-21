package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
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
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class RecoveredQoClass {
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder().withSampler("ParticleSampler").build();
   private final RecoveredPqClass gpu = new RecoveredPqClass("Skycore WorldTweaks Particles");
   private static final RenderPipeline ADDITIVE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_tweaks_particle_additive"))
      .withVertexShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE)))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline TRANSLUCENT = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/world_tweaks_particle"))
      .withVertexShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline HEX_TOTEM = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/hex_totem_particle"))
      .withVertexShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/hex_totem_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE)))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final BindGroupLayout PARTICULAR_LAYOUT = BindGroupLayout.builder().withSampler("ParticleSampler").withSampler("LightmapSampler").build();
   private static final RenderPipeline PARTICULAR = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/particular"))
      .withVertexShader(Identifier.parse("skycore:core/particular"))
      .withFragmentShader(Identifier.parse("skycore:core/world_tweaks_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(PARTICULAR_LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();

   public RecoveredQoClass() {
   }

   private void addVertex(BufferBuilder var1, Vector4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
      float var10 = var3 * var5 - var4 * var6;
      float var11 = var3 * var6 + var4 * var5;
      var1.addVertex(var2.x + var10, var2.y + var11, var2.z).setUv(var7, var8).setColor(var9);
   }

   private void render(List<RecoveredQoClass.Sprite> var1, RenderPipeline var2) {
      if (!var1.isEmpty()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null) {
            RenderTarget var4 = var3.gameRenderer.mainRenderTarget();
            GpuTextureView var5 = var4 != null ? var4.getColorTextureView() : null;
            if (var5 != null) {
               HashMap<Identifier, List<RecoveredQoClass.Sprite>> var6 = new HashMap<>();

               for (RecoveredQoClass.Sprite var8 : var1) {
                  var6.computeIfAbsent(var8.texture(), var0 -> new ArrayList<>()).add(var8);
               }

               Camera var31 = var3.gameRenderer.mainCamera();
               Vec3 var32 = var31.position();
               Matrix4f var9 = RecoveredPaClass.cameraViewPose(var31);
               GpuSampler var10 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
               GpuTextureView var11 = var4.getDepthTextureView();

               for (Object recoveredElement116 : var6.entrySet()) {
                  Entry var13 = (Entry)recoveredElement116;
                  AbstractTexture var14 = var3.getTextureManager().getTexture((Identifier)var13.getKey());
                  GpuTextureView var15 = var14 != null ? var14.getTextureView() : null;
                  if (var15 != null) {
                     try (RecoveredPlClass var16 = RecoveredPlClass.build(
                           ((List)var13.getValue()).size() * 6 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
                           PrimitiveTopology.TRIANGLES,
                           DefaultVertexFormat.POSITION_TEX_COLOR,
                           var4x -> {
                              for (Object recoveredElement125 : (List)var13.getValue()) {
                                 RecoveredQoClass.Sprite var6x = (RecoveredQoClass.Sprite)recoveredElement125;
                                 Vector4f var7 = RecoveredPaClass.toViewSpace(var6x.position(), var32, var9);
                                 float var8x = var6x.halfSize();
                                 float var9x = var6x.rotationDegrees() * (float) (Math.PI / 180.0);
                                 float var10x = Mth.cos(var9x);
                                 float var11x = Mth.sin(var9x);
                                 this.addVertex(var4x, var7, -var8x, -var8x, var10x, var11x, 0.0F, 1.0F, var6x.color());
                                 this.addVertex(var4x, var7, var8x, -var8x, var10x, var11x, 1.0F, 1.0F, var6x.color());
                                 this.addVertex(var4x, var7, var8x, var8x, var10x, var11x, 1.0F, 0.0F, var6x.color());
                                 this.addVertex(var4x, var7, -var8x, -var8x, var10x, var11x, 0.0F, 1.0F, var6x.color());
                                 this.addVertex(var4x, var7, var8x, var8x, var10x, var11x, 1.0F, 0.0F, var6x.color());
                                 this.addVertex(var4x, var7, -var8x, var8x, var10x, var11x, 0.0F, 0.0F, var6x.color());
                              }
                           }
                        )) {
                        if (var16 != null) {
                           MeshData var17 = var16.mesh();
                           int var18 = var17.vertexBuffer().remaining();
                           GpuBuffer var19 = this.gpu.upload(var17);
                           RenderPass var20 = var11 != null
                              ? RenderSystem.getDevice()
                                 .createCommandEncoder()
                                 .createRenderPass(() -> "Skycore WorldTweaks Particles Pass", var5, Optional.empty(), var11, OptionalDouble.empty())
                              : RenderSystem.getDevice()
                                 .createCommandEncoder()
                                 .createRenderPass(() -> "Skycore WorldTweaks Particles Pass", var5, Optional.empty());

                           try {
                              var20.setPipeline(var2);
                              var20.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                              var20.bindTexture("ParticleSampler", var15, var10);
                              var20.setVertexBuffer(0, var19.slice(0L, var18));
                              var20.draw(((List)var13.getValue()).size() * 6, 1, 0, 0);
                           } finally {
                              var20.close();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void renderQuads(List<RecoveredQoClass.WorldQuad> var1) {
      if (!var1.isEmpty()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null) {
            RenderTarget var3 = var2.gameRenderer.mainRenderTarget();
            GpuTextureView var4 = var3 != null ? var3.getColorTextureView() : null;
            if (var4 != null) {
               LinkedHashMap<Identifier, List<RecoveredQoClass.WorldQuad>> var5 = new LinkedHashMap<>();

               for (RecoveredQoClass.WorldQuad var7 : var1) {
                  var5.computeIfAbsent(var7.texture(), var0 -> new ArrayList<>()).add(var7);
               }

               Camera var30 = var2.gameRenderer.mainCamera();
               Vec3 var31 = var30.position();
               Matrix4f var8 = RecoveredPaClass.cameraViewPose(var30);
               GpuSampler var9 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
               GpuTextureView var10 = var3.getDepthTextureView();

               for (Object recoveredElement189 : var5.entrySet()) {
                  Entry var12 = (Entry)recoveredElement189;
                  AbstractTexture var13 = var2.getTextureManager().getTexture((Identifier)var12.getKey());
                  GpuTextureView var14 = var13 != null ? var13.getTextureView() : null;
                  if (var14 != null) {
                     try (RecoveredPlClass var15 = RecoveredPlClass.build(
                           ((List)var12.getValue()).size() * 6 * DefaultVertexFormat.PARTICLE.getVertexSize(),
                           PrimitiveTopology.TRIANGLES,
                           DefaultVertexFormat.PARTICLE,
                           var3x -> {
                              for (Object recoveredElement198 : (List)var12.getValue()) {
                                 RecoveredQoClass.WorldQuad var5x = (RecoveredQoClass.WorldQuad)recoveredElement198;
                                 Vec3[] var6 = new Vec3[]{var5x.a(), var5x.b(), var5x.c(), var5x.d()};
                                 int[] var7x = new int[]{0, 1, 2, 0, 2, 3};
                                 float[] var8x = new float[]{var5x.minU(), var5x.maxU(), var5x.maxU(), var5x.minU()};
                                 float[] var9x = new float[]{1.0F, 1.0F, 0.0F, 0.0F};

                                 for (int var13x : var7x) {
                                    Vector4f var14x = RecoveredPaClass.toViewSpace(var6[var13x], var31, var8);
                                    var3x.addVertex(var14x.x, var14x.y, var14x.z)
                                       .setUv(var8x[var13x], var9x[var13x])
                                       .setColor(var5x.color())
                                       .setLight(var5x.light());
                                 }
                              }
                           }
                        )) {
                        if (var15 != null) {
                           MeshData var16 = var15.mesh();
                           int var17 = var16.vertexBuffer().remaining();
                           GpuBuffer var18 = this.gpu.upload(var16);
                           RenderPass var19 = var10 != null
                              ? RenderSystem.getDevice()
                                 .createCommandEncoder()
                                 .createRenderPass(() -> "Skycore WorldTweaks Particles Pass", var4, Optional.empty(), var10, OptionalDouble.empty())
                              : RenderSystem.getDevice()
                                 .createCommandEncoder()
                                 .createRenderPass(() -> "Skycore WorldTweaks Particles Pass", var4, Optional.empty());

                           try {
                              var19.setPipeline(PARTICULAR);
                              var19.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                              var19.bindTexture("ParticleSampler", var14, var9);
                              var19.bindTexture("LightmapSampler", var2.gameRenderer.levelLightmap(), var9);
                              var19.setVertexBuffer(0, var18.slice(0L, var17));
                              var19.draw(((List)var12.getValue()).size() * 6, 1, 0, 0);
                           } finally {
                              var19.close();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void render(List<RecoveredQoClass.Sprite> var1, boolean var2) {
      this.render(var1, var2 ? ADDITIVE : TRANSLUCENT);
   }

   public void release() {
      this.gpu.close();
   }

   public static RenderPipeline[] pipelines() {
      return new RenderPipeline[]{ADDITIVE, TRANSLUCENT, HEX_TOTEM, PARTICULAR};
   }

   public void renderHexTotem(List<RecoveredQoClass.Sprite> var1) {
      this.render(var1, HEX_TOTEM);
   }

   public record Sprite(Identifier texture, Vec3 position, float halfSize, float rotationDegrees, int color) {
      public Sprite {
      }
   }

   public record WorldQuad(Identifier texture, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float minU, float maxU, int color, int light) {
      public WorldQuad {
      }
   }
}
