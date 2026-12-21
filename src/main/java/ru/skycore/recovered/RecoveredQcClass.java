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
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredQcClass {
   private final GpuBuffer[] circleUniforms;
   private static final Identifier FREQUENCY = Identifier.parse("skycore:textures/shader/jump_frequency.png");
   private TextureTarget sceneSnapshot;
   private final Map<RecoveredQcClass.Circle, RecoveredQcClass.Surface> terrain;
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder()
      .withSampler("SceneSampler")
      .withSampler("FrequencySampler")
      .withUniform("JumpCircleUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final int TERRAIN_VERTICES = 29;
   private Object terrainLevel;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/jump_circles"))
      .withVertexShader(Identifier.parse("skycore:core/jump_circles"))
      .withFragmentShader(Identifier.parse("skycore:core/jump_circles"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final double MAX_DROP = 3.8;
   private static final int UNIFORM_SIZE = 48;
   private static final int MAX_INSTANCES = 8;
   private static final int TERRAIN_STEPS = 28;
   private final RecoveredPqClass meshGpu = new RecoveredPqClass("Skycore JumpCircles Disk Mesh");

   public void release() {
      this.terrain.clear();
      this.terrainLevel = null;
      this.meshGpu.close();
      if (this.sceneSnapshot != null) {
         this.sceneSnapshot.destroyBuffers();
         this.sceneSnapshot = null;
      }

      for (int var1 = 0; var1 < this.circleUniforms.length; var1++) {
         if (this.circleUniforms[var1] != null) {
            this.circleUniforms[var1].close();
            this.circleUniforms[var1] = null;
         }
      }
   }

   private RecoveredQcClass.Surface sampleSurface(Minecraft var1, RecoveredQcClass.Circle var2, float var3) {
      Vec3 var4 = var2.position();
      double var5 = var3 / 0.83;
      Vec3[][] var7 = new Vec3[29][29];

      for (int var8 = 0; var8 < 29; var8++) {
         double var9 = var8 * 2.0 / 28.0 - 1.0;

         for (int var11 = 0; var11 < 29; var11++) {
            double var12 = var11 * 2.0 / 28.0 - 1.0;
            if (!(var12 * var12 + var9 * var9 > 1.1)) {
               double var14 = var4.x + var12 * var5;
               double var16 = var4.z + var9 * var5;
               Vec3 var18 = new Vec3(var14, var4.y + 0.76, var16);
               Vec3 var19 = new Vec3(var14, var4.y - 3.8, var16);
               BlockHitResult var20 = var1.level.clip(new ClipContext(var18, var19, Block.COLLIDER, Fluid.NONE, var1.player));
               if (var20.getType() == Type.BLOCK && var20.getDirection() == Direction.UP) {
                  var7[var8][var11] = new Vec3(var14, var20.getLocation().y + 0.024, var16);
               }
            }
         }
      }

      return new RecoveredQcClass.Surface(var3, var7);
   }

   private void ensureSnapshot(int var1, int var2) {
      if (this.sceneSnapshot == null) {
         this.sceneSnapshot = new TextureTarget("skycore-jump-circles-scene", var1, var2, false, RecoveredQmClass.EFFECT_FORMAT);
      } else if (this.sceneSnapshot.width != var1 || this.sceneSnapshot.height != var2) {
         this.sceneSnapshot.resize(var1, var2);
      }
   }

   public static RenderPipeline pipeline() {
      return PIPELINE;
   }

   public RecoveredQcClass() {
      this.circleUniforms = new GpuBuffer[8];
      this.terrain = new IdentityHashMap<>();
   }

   private static void vertex(BufferBuilder var0, Vector4f var1, float var2, float var3) {
      var0.addVertex(var1.x, var1.y, var1.z).setUv(var2, var3);
   }

   public void render(List<RecoveredQcClass.Instance> var1, int var2, float var3, boolean var4, long var5) {
      if (var1 != null && !var1.isEmpty() && RenderSystem.tryGetDevice() != null) {
         Minecraft var7 = Minecraft.getInstance();
         if (var7.level != null && var7.gameRenderer != null) {
            RenderTarget var8 = var7.gameRenderer.mainRenderTarget();
            if (var8 != null && var8.width > 0 && var8.height > 0 && var8.getColorTextureView() != null && var8.getDepthTextureView() != null) {
               int var9 = Math.min(var1.size(), 8);
               if (this.terrainLevel != var7.level) {
                  this.terrain.clear();
                  this.terrainLevel = var7.level;
               }

               this.terrain.keySet().removeIf(var1xx -> var1.stream().noneMatch(var1xxxx -> var1xxxx.circle() == var1xx));
               RecoveredQcClass.Surface[] var10 = new RecoveredQcClass.Surface[var9];

               for (int var11 = 0; var11 < var9; var11++) {
                  RecoveredQcClass.Instance var12 = var1.get(var11);
                  RecoveredQcClass.Surface var13 = this.terrain.get(var12.circle());
                  if (var13 == null || Float.compare(var13.radius(), var12.radius()) != 0) {
                     var13 = this.sampleSurface(var7, var12.circle(), var12.radius());
                     this.terrain.put(var12.circle(), var13);
                  }

                  var10[var11] = var13;
               }

               this.ensureSnapshot(var8.width, var8.height);
               GpuSampler var38 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
               RenderPass var39 = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(() -> "Skycore JumpCircles Scene Capture", this.sceneSnapshot.getColorTextureView(), Optional.empty());

               try {
                  var39.setPipeline(RecoveredQdClass.MOTION_BLUR_BLIT);
                  RenderSystem.bindDefaultUniforms(var39);
                  var39.bindTexture("CurrentSampler", var8.getColorTextureView(), var38);
                  var39.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                  var39.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
               } catch (Throwable var35) {
                  if (var39 != null) {
                     try {
                        var39.close();
                     } catch (Throwable var33) {
                        var35.addSuppressed(var33);
                     }
                  }

                  throw var35;
               }

               if (var39 != null) {
                  var39.close();
               }

               Camera var40 = var7.gameRenderer.mainCamera();
               Vec3 var41 = var40.position();
               Matrix4f var14 = RecoveredPaClass.cameraViewPose(var40);
               float var15 = (var2 >>> 16 & 0xFF) / 255.0F;
               float var16 = (var2 >>> 8 & 0xFF) / 255.0F;
               float var17 = (var2 & 0xFF) / 255.0F;
               float var18 = Math.max(0.0F, Math.min(1.0F, var3)) * 9.0F;

               for (int var19 = 0; var19 < var9; var19++) {
                  if (this.circleUniforms[var19] == null) {
                     int var20 = var19;
                     this.circleUniforms[var19] = RenderSystem.getDevice().createBuffer(() -> "Skycore JumpCircle UBO " + var20, 136, 48L);
                  }

                  RecoveredQcClass.Instance var43 = var1.get(var19);
                  MemoryStack var21 = MemoryStack.stackPush();

                  try {
                     RenderSystem.getDevice()
                        .createCommandEncoder()
                        .writeToBuffer(
                           this.circleUniforms[var19].slice(),
                           Std140Builder.onStack(var21, 48)
                              .putVec4(var43.age(), var4 ? -1.0F : var18, var43.circle().seed(), (float)(var5 / 1.0E9 % 4096.0))
                              .putVec4(var15, var16, var17, var43.opacity())
                              .putVec4(var8.width, var8.height, 1.0F / var8.width, 1.0F / var8.height)
                              .get()
                        );
                  } catch (Throwable var34) {
                     if (var21 != null) {
                        try {
                           var21.close();
                        } catch (Throwable var32) {
                           var34.addSuppressed(var32);
                        }
                     }

                     throw var34;
                  }

                  if (var21 != null) {
                     var21.close();
                  }
               }

               int[] var42 = new int[var9];
               int[] var44 = new int[var9];
               int[] var45 = new int[]{0};
               int var22 = var9 * 28 * 28 * 6 * DefaultVertexFormat.POSITION_TEX.getVertexSize();

               try (RecoveredPlClass var23 = RecoveredPlClass.build(var22, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX, var7x -> {
                     for (int var8x = 0; var8x < var9; var8x++) {
                        var42[var8x] = var45[0];
                        Vec3[][] var9x = var10[var8x].points();
                        Vector4f[][] var10x = new Vector4f[29][29];

                        for (int var11x = 0; var11x < 29; var11x++) {
                           for (int var12x = 0; var12x < 29; var12x++) {
                              if (var9x[var11x][var12x] != null) {
                                 var10x[var11x][var12x] = RecoveredPaClass.toViewSpace(var9x[var11x][var12x], var41, var14);
                              }
                           }
                        }

                        for (int var24x = 0; var24x < 28; var24x++) {
                           float var25x = var24x * 2.0F / 28.0F - 1.0F;
                           float var13x = (var24x + 1) * 2.0F / 28.0F - 1.0F;

                           for (int var14x = 0; var14x < 28; var14x++) {
                              float var15x = var14x * 2.0F / 28.0F - 1.0F;
                              float var16x = (var14x + 1) * 2.0F / 28.0F - 1.0F;
                              Vector4f var17x = var10x[var24x][var14x];
                              Vector4f var18x = var10x[var24x][var14x + 1];
                              Vector4f var19x = var10x[var24x + 1][var14x + 1];
                              Vector4f var20x = var10x[var24x + 1][var14x];
                              if (var17x != null && var18x != null && var19x != null) {
                                 vertex(var7x, var17x, var15x, var25x);
                                 vertex(var7x, var18x, var16x, var25x);
                                 vertex(var7x, var19x, var16x, var13x);
                                 var45[0] += 3;
                              }

                              if (var17x != null && var19x != null && var20x != null) {
                                 vertex(var7x, var17x, var15x, var25x);
                                 vertex(var7x, var19x, var16x, var13x);
                                 vertex(var7x, var20x, var15x, var13x);
                                 var45[0] += 3;
                              }
                           }
                        }

                        var44[var8x] = var45[0] - var42[var8x];
                     }
                  })) {
                  if (var23 != null) {
                     MeshData var24 = var23.mesh();
                     int var25 = var24.vertexBuffer().remaining();
                     GpuBuffer var26 = this.meshGpu.upload(var24);
                     RenderPass var27 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(
                           () -> "Skycore Hand-Drawn Jump Circles",
                           var8.getColorTextureView(),
                           Optional.empty(),
                           var8.getDepthTextureView(),
                           OptionalDouble.empty()
                        );

                     try {
                        var27.setPipeline(PIPELINE);
                        var27.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                        var27.bindTexture("SceneSampler", this.sceneSnapshot.getColorTextureView(), var38);
                        var27.bindTexture("FrequencySampler", Minecraft.getInstance().getTextureManager().getTexture(FREQUENCY).getTextureView(), var38);
                        var27.setVertexBuffer(0, var26.slice(0L, var25));

                        for (int var28 = 0; var28 < var9; var28++) {
                           if (var44[var28] != 0) {
                              var27.setUniform("JumpCircleUniforms", this.circleUniforms[var28]);
                              var27.draw(var44[var28], 1, var42[var28], 0);
                           }
                        }
                     } catch (Throwable var36) {
                        if (var27 != null) {
                           try {
                              var27.close();
                           } catch (Throwable var31) {
                              var36.addSuppressed(var31);
                           }
                        }

                        throw var36;
                     }

                     if (var27 != null) {
                        var27.close();
                     }

                     return;
                  }
               }

               return;
            }
         }
      }
   }

   public record Circle(Vec3 position, long startedNanos, float seed) {
      public Circle {
      }
   }

   public record Instance(RecoveredQcClass.Circle circle, float radius, float age, float opacity) {
      public Instance {
      }
   }

   public record Surface(float radius, Vec3[][] points) {
      public Surface {
      }
   }
}
