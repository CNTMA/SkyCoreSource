package ru.skycore.recovered;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Cube;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.mixin.LivingEntityRendererMixin_q;
import ru.skycore.mixin.ModelPartMixin_t;

public final class RecoveredPbClass {
   private TextureTarget maskTarget;
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putVec4().putVec4().putVec4().get();
   private final List<RecoveredPbClass.ScanVertex> vertices;
   private static final BindGroupLayout COMPOSITE_LAYOUT = BindGroupLayout.builder()
      .withSampler("MaskSampler")
      .withSampler("DepthSampler")
      .withUniform("ScanUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private GpuBuffer uniforms;
   private final Matrix4f inverseViewProjection;
   private static final RenderPipeline MASK_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/target_scan_mask"))
      .withVertexShader(Identifier.parse("skycore:core/world_color"))
      .withFragmentShader(Identifier.parse("skycore:core/world_color"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private final RecoveredOlClass appear = new RecoveredOlClass(300L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   private LivingEntity lastTarget;
   private static final RenderPipeline COMPOSITE_PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/target_scan"))
      .withVertexShader(Identifier.parse("skycore:core/target_scan"))
      .withFragmentShader(Identifier.parse("skycore:core/target_scan"))
      .withBindGroupLayout(COMPOSITE_LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private boolean animationTarget;

   private MeshData buildModelMesh() {
      BufferBuilder var1 = new BufferBuilder(
         ByteBufferBuilder.exactlySized(this.vertices.size() * DefaultVertexFormat.POSITION_COLOR.getVertexSize()),
         PrimitiveTopology.TRIANGLES,
         DefaultVertexFormat.POSITION_COLOR
      );

      for (RecoveredPbClass.ScanVertex var3 : this.vertices) {
         var1.addVertex(var3.x, var3.y, var3.z).setColor(-1);
      }

      return var1.build();
   }

   public static List<RenderPipeline> pipelines() {
      return List.of(MASK_PIPELINE, COMPOSITE_PIPELINE);
   }

   private void appendCube(Cube var1, Pose var2, Vec3 var3, Vec3 var4, Matrix4f var5) {
      for (Polygon var9 : var1.polygons) {
         Vertex[] var10 = var9.vertices();
         if (var10.length >= 3) {
            RecoveredPbClass.ScanVertex var11 = this.transform(var10[0], var2, var3, var4, var5);

            for (int var12 = 1; var12 + 1 < var10.length; var12++) {
               this.vertices.add(var11);
               this.vertices.add(this.transform(var10[var12], var2, var3, var4, var5));
               this.vertices.add(this.transform(var10[var12 + 1], var2, var3, var4, var5));
            }
         }
      }
   }

   public void render(LivingEntity var1, float var2, int var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null && var4.gameRenderer != null && RenderSystem.tryGetDevice() != null) {
         boolean var5 = valid(var1);
         if (var5) {
            this.lastTarget = var1;
         }

         this.updateAnimation(var5);
         float var6 = this.appear.getValue();
         LivingEntity var7 = this.lastTarget;
         if (var7 != null && !(var6 <= 0.01F)) {
            if (!RecoveredPeClass.skipDrawing()) {
               GpuTextureView var8 = RecoveredPeClass.colorTarget();
               if (var8 != null && var8.getWidth(0) > 0 && var8.getHeight(0) > 0) {
                  Matrix4f var9 = RecoveredPeClass.projection(RecoveredQnClass.levelProjectionCopy());
                  if (var9 != null) {
                     EntityRenderer var10 = var4.getEntityRenderDispatcher().getRenderer(var7);
                     if (var10 instanceof LivingEntityRenderer var11
                        && RecoveredPeClass.entityState(var10.createRenderState(var7, var2)) instanceof LivingEntityRenderState var13) {
                        EntityModel var14 = var11.getModel();
                        var14.setupAnim(var13);
                        Vec3 var15 = RecoveredPaClass.interpolatedPosition(var7, var2);
                        Camera var16 = var4.gameRenderer.mainCamera();
                        Vec3 var17 = RecoveredPeClass.cameraPosition(var16.position());
                        Matrix4f var18 = RecoveredPaClass.cameraViewPose(var16);
                        this.inverseViewProjection.set(var9).mul(var18).invert();
                        float var19 = 1.0F;
                        float var20 = (var7.tickCount + var2) / 20.0F * var19;
                        float var21 = (float)(var20 % 2.0F * Math.PI);
                        float var22 = var7.getBbHeight();
                        float var23 = (float)(var15.y + var22 * 0.5F + Math.sin(var21) * (var22 * 0.5F + 0.1F));
                        float var24 = (float)Math.cos(var21);
                        float var25 = var24 > 0.0F ? 1.0F : -1.0F;
                        float var26 = Math.abs(var24);
                        float var27 = (float)(var20 % (Math.PI * 10));
                        float var28 = (float)(var15.x - var17.x);
                        float var29 = (float)(var15.y - var17.y);
                        float var30 = (float)(var15.z - var17.z);
                        float var31 = (float)(var23 - var17.y);
                        PoseStack var32 = new PoseStack();
                        if (var13.hasPose(net.minecraft.world.entity.Pose.SLEEPING) && var13.bedOrientation != null) {
                           float var33 = var13.eyeHeight - 0.1F;
                           var32.translate(-var13.bedOrientation.getStepX() * var33, 0.0F, -var13.bedOrientation.getStepZ() * var33);
                        }

                        float var58 = var13.scale;
                        var32.scale(var58, var58, var58);
                        LivingEntityRendererMixin_q var34 = (LivingEntityRendererMixin_q)var11;
                        var34.skycore$invokeSetupRotations(var13, var32, var13.bodyRot, var58);
                        var32.scale(-1.0F, -1.0F, 1.0F);
                        var34.skycore$invokeScale(var13, var32);
                        var32.translate(0.0F, -1.501F, 0.0F);
                        this.vertices.clear();
                        this.appendPart(var14.root(), var32, var15, var17, var18);
                        if (!this.vertices.isEmpty()) {
                           MeshData var35 = this.buildModelMesh();
                           if (var35 != null) {
                              this.ensureMaskTarget(var8.getWidth(0), var8.getHeight(0));
                              if (this.maskTarget != null
                                 && this.maskTarget.getColorTexture() != null
                                 && this.maskTarget.getDepthTexture() != null
                                 && this.maskTarget.getColorTextureView() != null
                                 && this.maskTarget.getDepthTextureView() != null) {
                                 GpuBuffer var36 = null;

                                 try {
                                    var36 = RenderSystem.getDevice().createBuffer(() -> "Skycore Target Scan Mask Vertices", 32, var35.vertexBuffer());
                                    RenderSystem.getDevice()
                                       .createCommandEncoder()
                                       .clearColorAndDepthTextures(
                                          this.maskTarget.getColorTexture(), new Vector4f(0.0F, 0.0F, 0.0F, 0.0F), this.maskTarget.getDepthTexture(), 0.0
                                       );
                                    RenderPass var38 = RenderSystem.getDevice()
                                       .createCommandEncoder()
                                       .createRenderPass(
                                          () -> "Skycore Target Scan Mask",
                                          this.maskTarget.getColorTextureView(),
                                          Optional.empty(),
                                          this.maskTarget.getDepthTextureView(),
                                          OptionalDouble.empty()
                                       );

                                    try {
                                       var38.setPipeline(MASK_PIPELINE);
                                       var38.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                                       var38.setVertexBuffer(0, var36.slice());
                                       var38.draw(var35.drawState().vertexCount(), 1, 0, 0);
                                    } catch (Throwable var56) {
                                       if (var38 != null) {
                                          try {
                                             var38.close();
                                          } catch (Throwable var53) {
                                             var56.addSuppressed(var53);
                                          }
                                       }

                                       throw var56;
                                    }

                                    if (var38 != null) {
                                       var38.close();
                                    }
                                 } finally {
                                    if (var36 != null) {
                                       var36.close();
                                    }

                                    var35.close();
                                 }

                                 this.ensureUniforms();
                                 float var37 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
                                 int var59 = var3 | 0xFF000000;
                                 MemoryStack var39 = MemoryStack.stackPush();

                                 try {
                                    ByteBuffer var40 = Std140Builder.onStack(var39, UNIFORM_SIZE)
                                       .putMat4f(this.inverseViewProjection)
                                       .putVec4(var28, var29, var30, var31)
                                       .putVec4(var25, var26, var27, var6)
                                       .putVec4(1.0F, 1.0F, var37, 0.0F)
                                       .putVec4(
                                          RecoveredPmClass.red(var59) / 255.0F,
                                          RecoveredPmClass.green(var59) / 255.0F,
                                          RecoveredPmClass.blue(var59) / 255.0F,
                                          1.0F
                                       )
                                       .get();
                                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var40);
                                 } catch (Throwable var55) {
                                    if (var39 != null) {
                                       try {
                                          var39.close();
                                       } catch (Throwable var52) {
                                          var55.addSuppressed(var52);
                                       }
                                    }

                                    throw var55;
                                 }

                                 if (var39 != null) {
                                    var39.close();
                                 }

                                 GpuSampler var60 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                                 GpuSampler var61 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                                 RenderPass var41 = RenderSystem.getDevice()
                                    .createCommandEncoder()
                                    .createRenderPass(() -> "Skycore Target Scan Composite", var8, Optional.empty());

                                 try {
                                    var41.setPipeline(COMPOSITE_PIPELINE);
                                    var41.setUniform("ScanUniforms", this.uniforms);
                                    var41.bindTexture("MaskSampler", this.maskTarget.getColorTextureView(), var60);
                                    var41.bindTexture("DepthSampler", this.maskTarget.getDepthTextureView(), var61);
                                    var41.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                                    var41.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
                                 } catch (Throwable var54) {
                                    if (var41 != null) {
                                       try {
                                          var41.close();
                                       } catch (Throwable var51) {
                                          var54.addSuppressed(var51);
                                       }
                                    }

                                    throw var54;
                                 }

                                 if (var41 != null) {
                                    var41.close();
                                 }
                              } else {
                                 var35.close();
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else if (!var5) {
            this.lastTarget = null;
         }
      } else {
         this.reset();
      }
   }

   private void updateAnimation(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         this.appear.animate(this.appear.getValue(), var1 ? 1.0F : 0.0F, var1 ? 300L : 240L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
      }
   }

   private void appendPart(ModelPart var1, PoseStack var2, Vec3 var3, Vec3 var4, Matrix4f var5) {
      if (var1.visible) {
         ModelPartMixin_t var6 = (ModelPartMixin_t)(Object)var1;
         List<Cube> var7 = var6.skycore$getCubes();
         Map<String, ModelPart> var8 = var6.skycore$getChildren();
         if (!var7.isEmpty() || !var8.isEmpty()) {
            var2.pushPose();
            var1.translateAndRotate(var2);
            if (!var1.skipDraw) {
               Pose var9 = var2.last();

               for (Object recoveredElement306 : var7) {
                  Cube var11 = (Cube)recoveredElement306;
                  this.appendCube(var11, var9, var3, var4, var5);
               }
            }

            for (Object recoveredElement311 : var8.values()) {
               ModelPart var16 = (ModelPart)recoveredElement311;
               this.appendPart(var16, var2, var3, var4, var5);
            }

            var2.popPose();
         }
      }
   }

   private void ensureMaskTarget(int var1, int var2) {
      if (this.maskTarget == null || this.maskTarget.width != var1 || this.maskTarget.height != var2) {
         if (this.maskTarget != null) {
            this.maskTarget.destroyBuffers();
         }

         this.maskTarget = new TextureTarget("skycore-target-scan-mask", var1, var2, true, GpuFormat.RGBA8_UNORM);
      }
   }

   public void release() {
      this.reset();
      if (this.maskTarget != null) {
         this.maskTarget.destroyBuffers();
         this.maskTarget = null;
      }

      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   private void ensureUniforms() {
      if (this.uniforms == null) {
         this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore Target Scan UBO", 136, UNIFORM_SIZE);
      }
   }

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.vertices.clear();
      this.appear.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_QUAD);
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }

   public RecoveredPbClass() {
      this.inverseViewProjection = new Matrix4f();
      this.vertices = new ArrayList<>(4096);
   }

   private RecoveredPbClass.ScanVertex transform(Vertex var1, Pose var2, Vec3 var3, Vec3 var4, Matrix4f var5) {
      Vector3f var6 = var2.pose().transformPosition(var1.worldX(), var1.worldY(), var1.worldZ(), new Vector3f());
      Vec3 var7 = var3.add(var6.x, var6.y, var6.z);
      Vector4f var8 = RecoveredPaClass.toViewSpace(var7, var4, var5);
      return new RecoveredPbClass.ScanVertex(var8.x, var8.y, var8.z);
   }

   public record ScanVertex(float x, float y, float z) {
      public ScanVertex {
      }
   }
}
