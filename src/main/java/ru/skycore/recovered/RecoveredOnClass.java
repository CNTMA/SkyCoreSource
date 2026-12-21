package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class RecoveredOnClass {
   private static final float RING_LAYER_OFFSET = 0.0025F;
   private static final float APPEAR_ALPHA = 0.65F;
   private static final float SECOND_RING_ALPHA = 0.85F;
   private static final int SEGMENTS = 72;
   private final RecoveredOlClass appear = new RecoveredOlClass(650L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
   private boolean animationTarget;
   private LivingEntity lastTarget;
   private static final float RADIUS_MARGIN = 0.25F;
   private static final double WALL_HEIGHT_SCALE = 0.2875;
   private static final int ANGLE_STEP = 5;
   private static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/target_circle"))
      .withVertexShader(Identifier.parse("skycore:core/world_color"))
      .withFragmentShader(Identifier.parse("skycore:core/world_color"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();
   private static final double PERIOD_MILLIS = 1550.0;

   public RecoveredOnClass() {
   }

   public void reset() {
      this.lastTarget = null;
      this.animationTarget = false;
      this.appear.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
   }

   private void updateAnimation(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         this.appear
            .animate(
               this.appear.getValue(),
               var1 ? 1.0F : 0.0F,
               var1 ? 650L : 450L,
               var1 ? RecoveredOlClass.Easing.EASE_OUT_EXPO : RecoveredOlClass.Easing.EASE_OUT_QUAD
            );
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
               Camera var8 = var4.gameRenderer.mainCamera();
               if (var8 != null && (RecoveredPeClass.active() || var8.isInitialized())) {
                  RenderTarget var9 = var4.gameRenderer.mainRenderTarget();
                  GpuTextureView var10 = RecoveredPeClass.active() ? RecoveredPeClass.colorTarget() : (var9 != null ? var9.getColorTextureView() : null);
                  if (var10 != null) {
                     Vec3 var11 = RecoveredPaClass.interpolatedPosition(var7, var2);
                     Vec3 var12 = RecoveredPeClass.cameraPosition(var8.position());
                     Matrix4f var13 = RecoveredPaClass.cameraViewPose(var8);
                     double var14 = RecoveredPeClass.nowMillis() % 1550L / 1550.0;
                     double var16 = var14 * Math.PI * 2.0;
                     float var18 = var7.getBbHeight();
                     double var19 = var11.y + var18 * (0.5 + 0.5 * Math.cos(var16));
                     double var21 = Math.sin(var16) * var18 * 0.2875;
                     float var23 = var6 * 0.65F;
                     float var24 = var7.getBbWidth();
                     float var25 = var24 * 0.25F;
                     float var26 = var24 + var25 - var25 * var23;
                     float var27 = Math.max(0.006F, var24 * 0.0125F);
                     int var28 = RecoveredOwClass.blend(var3, var7, 1.0F);
                     int var29 = RecoveredPmClass.withAlpha(var28, var23);
                     int var30 = RecoveredPmClass.withAlpha(var28, var23 * 0.85F);
                     int var31 = RecoveredPmClass.withAlpha(var28, 0.0F);
                     short var32 = 1296;
                     GpuBuffer var33 = null;

                     try (RecoveredPlClass var34 = RecoveredPlClass.build(
                           var32 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(),
                           PrimitiveTopology.TRIANGLES,
                           DefaultVertexFormat.POSITION_COLOR,
                           var12xx -> {
                              for (byte var13x = 0; var13x < 360; var13x = (byte)(var13x + 5)) {
                                 double var14x = Math.toRadians(var13x);
                                 double var16x = Math.toRadians(var13x + 5);
                                 double var18x = Math.cos(var14x);
                                 double var20 = Math.sin(var14x);
                                 double var22 = Math.cos(var16x);
                                 double var24x = Math.sin(var16x);
                                 Vec3 var26x = new Vec3(var11.x + var18x * var26, var19, var11.z + var20 * var26);
                                 Vec3 var27x = new Vec3(var11.x + var22 * var26, var19, var11.z + var24x * var26);
                                 Vec3 var28x = new Vec3(var26x.x, var19 + var21, var26x.z);
                                 Vec3 var29x = new Vec3(var27x.x, var19 + var21, var27x.z);
                                 addQuad(var12xx, var26x, var27x, var29x, var28x, var12, var13, var29, var29, var31, var31);

                                 for (int var30x = 0; var30x < 2; var30x++) {
                                    float var31x = (float)var19 + 0.0025F * var30x;
                                    int var32x = var30x == 0 ? var29 : var30;
                                    float var33x = var26 - var27;
                                    float var34x = var26 + var27;
                                    Vec3 var35x = new Vec3(var11.x + var18x * var33x, var31x, var11.z + var20 * var33x);
                                    Vec3 var36x = new Vec3(var11.x + var18x * var34x, var31x, var11.z + var20 * var34x);
                                    Vec3 var37x = new Vec3(var11.x + var22 * var33x, var31x, var11.z + var24x * var33x);
                                    Vec3 var38 = new Vec3(var11.x + var22 * var34x, var31x, var11.z + var24x * var34x);
                                    addQuad(var12xx, var35x, var37x, var38, var36x, var12, var13, var32x, var32x, var32x, var32x);
                                 }
                              }
                           }
                        )) {
                        if (var34 != null) {
                           MeshData var35 = var34.mesh();
                           int var36 = var35.vertexBuffer().remaining();
                           var33 = RenderSystem.getDevice().createBuffer(() -> "Skycore Target Circle Vertices", 32, var35.vertexBuffer());
                           RenderPass var37 = RenderSystem.getDevice()
                              .createCommandEncoder()
                              .createRenderPass(() -> "Skycore Target Circle Pass", var10, Optional.empty());

                           try {
                              var37.setPipeline(PIPELINE);
                              var37.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                              var37.setVertexBuffer(0, var33.slice(0L, var36));
                              var37.draw(var32, 1, 0, 0);
                           } catch (Throwable var48) {
                              if (var37 != null) {
                                 try {
                                    var37.close();
                                 } catch (Throwable var47) {
                                    var48.addSuppressed(var47);
                                 }
                              }

                              throw var48;
                           }

                           if (var37 != null) {
                              var37.close();
                           }

                           return;
                        }

                        return;
                     } finally {
                        if (var33 != null) {
                           var33.close();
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

   private static void addQuad(
      VertexConsumer var0, Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, Vec3 var5, Matrix4f var6, int var7, int var8, int var9, int var10
   ) {
      Vector4f var11 = RecoveredPaClass.toViewSpace(var1, var5, var6);
      Vector4f var12 = RecoveredPaClass.toViewSpace(var2, var5, var6);
      Vector4f var13 = RecoveredPaClass.toViewSpace(var3, var5, var6);
      Vector4f var14 = RecoveredPaClass.toViewSpace(var4, var5, var6);
      var0.addVertex(var11.x, var11.y, var11.z).setColor(var7);
      var0.addVertex(var12.x, var12.y, var12.z).setColor(var8);
      var0.addVertex(var13.x, var13.y, var13.z).setColor(var9);
      var0.addVertex(var11.x, var11.y, var11.z).setColor(var7);
      var0.addVertex(var13.x, var13.y, var13.z).setColor(var9);
      var0.addVertex(var14.x, var14.y, var14.z).setColor(var10);
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }

   public static RenderPipeline pipeline() {
      return PIPELINE;
   }
}
