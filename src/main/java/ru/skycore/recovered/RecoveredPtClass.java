package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.module.render.AtmosphereModule;
import ru.skycore.module.render.WorldTweaksModule;

public final class RecoveredPtClass {
   private GpuTextureView reflectedSky;
   private boolean rainFailed;
   private static final int GRID = 12;
   private final Matrix4f view;
   private static final int FOG_UBO_SIZE = new Std140SizeCalculator()
         .putMat4f()
         .putMat4f()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .get()
      + 48;
   private final Matrix4f proj;
   private GpuBuffer rainGroundUniforms;
   private final Matrix4f viewProj;
   private static final int RAIN_GROUND_UBO_SIZE = new Std140SizeCalculator()
         .putMat4f()
         .putMat4f()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .putVec4()
         .get()
      + 48;
   private int streakCapacity;
   private final RecoveredQhClass skyEnvironment;
   private GpuBuffer fogUniforms;
   private static final int LAYERS = 2;
   private GpuBuffer streakVertexBuffer;
   private static final int MAX_QUADS = 288;
   private TextureTarget sceneCopy;
   private final Matrix4f invViewProj = new Matrix4f();
   private final AtmosphereModule module;

   public void render(CameraRenderState var1) {
      if (this.module.needsWorldCapture()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null
            && var2.level != null
            && var2.player != null
            && RenderSystem.tryGetDevice() != null
            && var1 != null
            && var1.initialized
            && var1.fogType == FogType.NONE) {
            Matrix4f var3 = RecoveredQnClass.levelProjectionCopy();
            if (var3 != null) {
               RenderTarget var4 = var2.gameRenderer.mainRenderTarget();
               if (valid(var4)) {
                  this.proj.set(var3);
                  this.view.set(var1.viewRotationMatrix);
                  this.viewProj.set(this.proj).mul(this.view);
                  this.invViewProj.set(this.viewProj).invert();
                  WorldTweaksModule var5 = WorldTweaksModule.enabled();
                  this.reflectedSky = null;
                  if (this.module.skyReflections() && var5 != null && var5.reflectsSky()) {
                     this.reflectedSky = this.skyEnvironment.render(var5);
                  } else {
                     this.skyEnvironment.close();
                  }

                  boolean var6 = this.module.needsFogPass();
                  boolean var7 = this.module.needsBlurCapture();
                  int var8 = this.module.shouldRenderCustomRain() && !this.rainFailed ? 1 : 0;
                  if (var6 || var7 || var8 != 0 && (this.module.wetReflections() || this.module.rainSplashes())) {
                     this.ensureSceneCopy(var4.width, var4.height);
                     this.copyScene(var4);
                  }

                  if (var6) {
                     this.renderFog(var2, var4, var1, var7);
                  }

                  if (var8 != 0) {
                     try {
                        this.renderRain(var2, var4, var1);
                     } catch (Throwable var13) {
                        this.rainFailed = true;
                     }
                  }
               }
            }
         }
      }
   }

   public void resetFailure() {
      this.rainFailed = false;
   }

   private void renderRainGround(Minecraft var1, RenderTarget var2, CameraRenderState var3, float var4, float var5, boolean var6, boolean var7, float[] var8) {
      this.ensureRainGroundUniforms();
      var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      float var10 = skyAngle(var1) * (float) (Math.PI * 2);
      float var11 = Math.max(0.08F, (float)Math.sin(var10));
      float var12 = (float)Math.cos(var10) * 0.55F;
      float var13 = (float)Math.sin(var10 * 0.35) * 0.25F;
      int var14 = this.module.resolveFogColor();
      float var15 = mixF(0.32F, RecoveredPmClass.red(var14) / 255.0F, 0.72F);
      float var16 = mixF(0.42F, RecoveredPmClass.green(var14) / 255.0F, 0.72F);
      float var17 = mixF(0.7F, RecoveredPmClass.blue(var14) / 255.0F, 0.72F);
      float var18 = Math.max(this.module.wetBlocks(), this.module.wetWater());
      float var19 = 0.55F + 0.35F * var18;
      float var20 = 0.28F + 0.25F * var18;
      float var21 = 0.4F + 0.35F * var18;
      float var22 = mixF(0.18F, 0.28F, var4);
      float var23 = this.module.rainSplashSize() * mixF(0.32F, 0.55F, var4);
      float var24 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
      Vec3 var25 = var3.pos;
      MemoryStack var26 = MemoryStack.stackPush();

      try {
         ByteBuffer var27 = this.appendSkyReflection(
               Std140Builder.onStack(var26, RAIN_GROUND_UBO_SIZE)
                  .putMat4f(this.viewProj)
                  .putMat4f(this.invViewProj)
                  .putVec4((float)var25.x(), (float)var25.y(), (float)var25.z(), var5)
                  .putVec4(var15, var16, var17, 0.0F)
                  .putVec4(var12, var11, var13, 0.0F)
                  .putVec4(Mth.clamp(var18, 0.0F, 1.0F), Mth.clamp(var19, 0.0F, 1.0F), 1.0F, Mth.clamp(this.module.wetSlope(), 0.2F, 0.9F))
                  .putVec4(Mth.clamp(var20, 0.0F, 1.0F), Mth.clamp(var21, 0.0F, 1.0F), 1.0F / var2.width, 1.0F / var2.height)
                  .putVec4(8.0F, 0.55F, 28.0F, var6 ? 1.0F : 0.0F)
                  .putVec4(var5, var7 ? var4 : 0.0F, var22, var23)
                  .putVec4(var8[0], var8[1], var8[2], 0.85F)
                  .putVec4(var24, 0.0F, 0.0F, 0.0F)
            )
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.rainGroundUniforms.slice(), var27);
      } catch (Throwable var34) {
         if (var26 != null) {
            try {
               var26.close();
            } catch (Throwable var32) {
               var34.addSuppressed(var32);
            }
         }

         throw var34;
      }

      if (var26 != null) {
         var26.close();
      }

      GpuSampler var35 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuSampler var36 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
      RenderPass var28 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "Skycore Atmosphere Rain Ground", var2.getColorTextureView(), Optional.empty());

      try {
         var28.setPipeline(RecoveredPsClass.RAIN_GROUND);
         RenderSystem.bindDefaultUniforms(var28);
         var28.setUniform("RainGroundUniforms", this.rainGroundUniforms);
         var28.bindTexture("SkyEnvironmentSampler", this.reflectedSky != null ? this.reflectedSky : this.sceneCopy.getColorTextureView(), var35);
         var28.bindTexture("SceneSampler", this.sceneCopy.getColorTextureView(), var35);
         var28.bindTexture("DepthSampler", var2.getDepthTextureView(), var36);
         var28.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var28.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
      } catch (Throwable var33) {
         if (var28 != null) {
            try {
               var28.close();
            } catch (Throwable var31) {
               var33.addSuppressed(var31);
            }
         }

         throw var33;
      }

      if (var28 != null) {
         var28.close();
      }
   }

   private static float skyAngle(Minecraft var0) {
      long var1 = var0.level.getGameTime();
      WorldTweaksModule var3 = WorldTweaksModule.enabled();
      if (var3 != null && var3.changesTime()) {
         var1 = var3.getCustomTime();
      }

      return (float)(var1 % 24000L) / 24000.0F;
   }

   private void renderRainStreaks(Minecraft var1, RenderTarget var2, CameraRenderState var3, float var4, float[] var5, float var6) {
      Camera var7 = var1.gameRenderer.mainCamera();
      float var8 = this.module.rainStreakSize();
      float var9 = 40.0F;
      float var10 = 28.0F;
      float var11 = var9 * 2.0F / 12.0F;
      double var12 = var7.position().x;
      double var14 = var7.position().z;
      float var16 = (float)(Math.floor(var12 / var11) * var11 - var9);
      float var17 = (float)(Math.floor(var14 / var11) * var11 - var9);
      float var18 = var6 * (8.5F + var4 * 6.0F);
      float var19 = 0.079F;
      float var20 = -0.996F;
      float var21 = 0.03F;
      Quaternionf var22 = var7.rotation();
      float var23 = var22.x;
      float var24 = var22.y;
      float var25 = var22.z;
      float var26 = var22.w;
      float var27 = 1.0F - 2.0F * (var24 * var24 + var25 * var25);
      float var28 = 2.0F * (var23 * var24 + var25 * var26);
      float var29 = 2.0F * (var23 * var25 - var24 * var26);
      Matrix4f var30 = RecoveredPaClass.cameraViewPose(var7);
      Vec3 var31 = var7.position();
      float var32 = mixF(0.42F, 0.72F, var4 / 0.46F) * 0.92F;
      ByteBufferBuilder var33 = ByteBufferBuilder.exactlySized(1728 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize());

      try {
         BufferBuilder var34 = new BufferBuilder(var33, PrimitiveTopology.TRIANGLES, DefaultVertexFormat.POSITION_TEX_COLOR);
         int var35 = 0;

         for (int var36 = 0; var36 < 2; var36++) {
            for (int var37 = 0; var37 < 12; var37++) {
               for (int var38 = 0; var38 < 12; var38++) {
                  float var39 = hash(var38 * 1.618F + var36 * 19.1F, var37 * 2.718F + var36 * 7.3F);
                  if (!(var39 > var4)) {
                     float var40 = hash(var38 + 13.7F + var36, var37 + 29.3F);
                     float var41 = hash(var38 + 41.1F + var36, var37 + 3.9F);
                     float var42 = mod(var18 + var39 * var10 + var36 * var10 * 0.5F, var10);
                     float var43 = var16 + (var38 + var40) * var11 - (float)var12;
                     float var44 = var10 * 0.5F - var42;
                     float var45 = var17 + (var37 + var41) * var11 - (float)var14;
                     float var46 = var43 * var43 + var45 * var45;
                     if (!(var46 > var9 * var9)) {
                        float var47 = (float)Math.sqrt(var46);
                        float var48 = (1.0F - smooth(var9 * 0.55F, var9, var47)) * (1.0F - smooth(var10 * 0.42F, var10 * 0.5F, Math.abs(var44)));
                        if (!(var48 <= 0.001F)) {
                           float var49 = var8 * (0.75F + var39 * 0.5F);
                           float var50 = 0.014F * var49;
                           float var51 = 0.42F * var49;
                           float var52 = (float)Math.sqrt(var46 + var44 * var44);
                           float var53 = var52 > 1.0E-4F ? -var43 / var52 : 0.0F;
                           float var54 = var52 > 1.0E-4F ? -var44 / var52 : 0.0F;
                           float var55 = var52 > 1.0E-4F ? -var45 / var52 : 0.0F;
                           float var56 = var20 * var55 - var21 * var54;
                           float var57 = var21 * var53 - var19 * var55;
                           float var58 = var19 * var54 - var20 * var53;
                           float var59 = var56 * var56 + var57 * var57 + var58 * var58;
                           if (var59 < 1.0E-8F) {
                              var56 = var27;
                              var57 = var28;
                              var58 = var29;
                           } else {
                              float var60 = 1.0F / (float)Math.sqrt(var59);
                              var56 *= var60;
                              var57 *= var60;
                              var58 *= var60;
                           }

                           float var81 = var32 * var48;
                           if (!(var81 <= 0.002F)) {
                              int var61 = RecoveredPmClass.pack(
                                 (int)(var5[0] * 255.0F), (int)(var5[1] * 255.0F), (int)(var5[2] * 255.0F), (int)(var81 * 255.0F)
                              );
                              emitQuad(var34, var31, var30, var43, var44, var45, var56, var57, var58, var19, var20, var21, var50, var51, var61);
                              if (++var35 >= 288) {
                                 break;
                              }
                           }
                        }
                     }
                  }
               }

               if (var35 >= 288) {
                  break;
               }
            }

            if (var35 >= 288) {
               break;
            }
         }

         if (var35 != 0) {
            MeshData var73 = var34.build();

            try {
               if (var73 != null) {
                  ByteBuffer var74 = var73.vertexBuffer();
                  int var75 = var74.remaining();
                  this.ensureStreakBuffer(var75);
                  RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.streakVertexBuffer.slice(0L, var75), var74);
                  GpuTextureView var76 = var2.getDepthTextureView();
                  RenderPass var77 = var76 != null
                     ? RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore Atmosphere Rain Streaks", var2.getColorTextureView(), Optional.empty(), var76, OptionalDouble.empty())
                     : RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore Atmosphere Rain Streaks", var2.getColorTextureView(), Optional.empty());

                  try {
                     var77.setPipeline(RecoveredPsClass.RAIN_STREAK);
                     var77.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                     var77.setVertexBuffer(0, this.streakVertexBuffer.slice(0L, var75));
                     var77.draw(var73.drawState().vertexCount(), 1, 0, 0);
                  } finally {
                     var77.close();
                  }
               }
            } catch (Throwable var71) {
               if (var73 != null) {
                  try {
                     var73.close();
                  } catch (Throwable var69) {
                     var71.addSuppressed(var69);
                  }
               }

               throw var71;
            }

            if (var73 != null) {
               var73.close();
            }
         }
      } catch (Throwable var72) {
         if (var33 != null) {
            try {
               var33.close();
            } catch (Throwable var68) {
               var72.addSuppressed(var68);
            }
         }

         throw var72;
      }

      if (var33 != null) {
         var33.close();
      }
   }

   private static boolean valid(RenderTarget var0) {
      return var0 != null
         && var0.width > 0
         && var0.height > 0
         && var0.getColorTexture() != null
         && var0.getColorTextureView() != null
         && var0.getDepthTextureView() != null;
   }

   private Std140Builder appendSkyReflection(Std140Builder var1) {
      return var1.putVec4(0.0F, 0.0F, 0.0F, this.reflectedSky != null ? 1.0F : 0.0F).putVec4(0.0F, 0.0F, 0.0F, 0.0F).putVec4(0.0F, 0.0F, 0.0F, 0.0F);
   }

   private void ensureStreakBuffer(int var1) {
      if (this.streakVertexBuffer == null || this.streakCapacity < var1) {
         if (this.streakVertexBuffer != null) {
            this.streakVertexBuffer.close();
         }

         this.streakCapacity = Math.max(var1, 4096);
         this.streakVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "Skycore Atmosphere Rain Streaks", 40, this.streakCapacity);
      }
   }

   private static float hash(float var0, float var1) {
      int var2 = Float.floatToIntBits(var0 * 12.9898F + var1 * 78.233F);
      var2 ^= var2 >>> 16;
      var2 *= 2146121005;
      var2 ^= var2 >>> 15;
      return (var2 & 65535) * 1.5259022E-5F;
   }

   private static float mix(int var0, int var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private void renderRain(Minecraft var1, RenderTarget var2, CameraRenderState var3) {
      float var4 = visualDensity(this.module.rainIntensity());
      if (this.module.rainAlways()) {
         var4 = Math.max(var4, 0.32F);
      } else {
         float var5 = Mth.clamp(var1.level.getRainLevel(var1.getDeltaTracker().getGameTimeDeltaPartialTick(false)), 0.0F, 1.0F);
         var4 *= var5;
      }

      int var15 = this.module.wetReflections() && (this.module.wetBlocks() > 0.001F || this.module.wetWater() > 0.001F) ? 1 : 0;
      int var6 = this.module.rainSplashes() && var4 > 0.02F ? 1 : 0;
      int var7 = var4 > 0.02F ? 1 : 0;
      if (var15 != 0 || var6 != 0 || var7 != 0) {
         float var8 = (float)(System.currentTimeMillis() % 100000L) / 1000.0F * 1.65F;
         int var9 = this.module.resolveFogColor();
         float[] var10 = new float[]{
            mix(232, RecoveredPmClass.red(var9), 0.72F) / 255.0F,
            mix(244, RecoveredPmClass.green(var9), 0.72F) / 255.0F,
            mix(255, RecoveredPmClass.blue(var9), 0.72F) / 255.0F
         };
         if (var15 != 0 || var6 != 0) {
            this.copyScene(var2);
            this.renderRainGround(var1, var2, var3, var4, var8, var15 != 0, var6 != 0, var10);
         }

         if (var7 != 0) {
            this.renderRainStreaks(var1, var2, var3, var4, var10, var8);
         }
      }
   }

   private static float mod(float var0, float var1) {
      return var0 - var1 * (float)Math.floor(var0 / var1);
   }

   private void renderFog(Minecraft var1, RenderTarget var2, CameraRenderState var3, boolean var4) {
      this.ensureFogUniforms();
      GpuTextureView var5 = this.sceneCopy.getColorTextureView();
      if (var4) {
         float var6 = Math.max(2.0F, this.module.distanceBlur() * 12.0F);
         RecoveredMqClass.acquireView();
         RecoveredMqClass.requestBlurRadius(var6);
         RecoveredMqClass.captureNow();
         GpuTextureView var7 = RecoveredMqClass.acquireView();
         if (var7 != null) {
            var5 = var7;
         }
      }

      float var31 = 0.0F;
      if (this.module.duskVeil()) {
         float var32 = skyAngle(var1);
         float var8 = Mth.clamp(1.0F - Math.abs(var32 - 0.5F) * 2.0F, 0.0F, 1.0F);
         var31 = (1.0F - var8) * this.module.duskStrength();
      }

      float var33 = this.module.volumetricFog() ? this.module.density() : (this.module.duskVeil() ? 0.35F * var31 : 0.0F);
      float var34 = Math.max(48.0F, var1.options.getEffectiveRenderDistance() * 16.0F);
      float var9 = Math.min(this.module.fogEnd(), var34 * 0.78F);
      float var10 = Math.min(this.module.fogStart(), var9 * 0.42F);
      var9 = Math.max(var10 + 10.0F, var9);
      float var11 = 0.0F;
      float var12 = 0.0F;
      float var13 = 0.35F;
      float var14 = 0.0F;
      float var15 = 0.0F;
      float var16 = 0.0F;
      if (this.module.wetReflections() && !this.module.rainOwnsWet()) {
         var11 = this.module.wetBlocks();
         var12 = this.module.wetWater();
         var13 = this.module.wetSlope();
         float var17 = Math.max(var11, var12);
         var14 = 0.55F + 0.35F * var17;
         var15 = 0.28F + 0.25F * var17;
         var16 = 0.4F + 0.35F * var17;
      }

      int var36 = this.module.resolveFogColor();
      float[] var18 = this.module.autumn() ? new float[]{0.92F, 0.28F, 0.27F} : this.lightDirection(var1);
      Vec3 var19 = var3.pos;
      float var20 = (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
      float var21 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
      MemoryStack var22 = MemoryStack.stackPush();

      try {
         ByteBuffer var23 = this.appendSkyReflection(
               Std140Builder.onStack(var22, FOG_UBO_SIZE)
                  .putMat4f(this.invViewProj)
                  .putMat4f(this.viewProj)
                  .putVec4(RecoveredPmClass.red(var36) / 255.0F, RecoveredPmClass.green(var36) / 255.0F, RecoveredPmClass.blue(var36) / 255.0F, 1.0F)
                  .putVec4(var18[0], var18[1], var18[2], var21)
                  .putVec4((float)var19.x(), (float)var19.y(), (float)var19.z(), var20)
                  .putVec4(1.0F / var2.width, 1.0F / var2.height, 0.0F, 0.0F)
                  .putVec4(var33, this.module.softness(), this.module.autumn() ? 2.0F : (this.module.winter() ? 1.0F : 0.0F), var21)
                  .putVec4(var10, var9, var31, this.module.distanceBlur())
                  .putVec4(var11, this.module.height(), var12, var13)
                  .putVec4(0.05F, var34, 0.0F, 0.0F)
                  .putVec4(var14, var15, var16, 1.0F)
                  .putVec4(8.0F, 0.6F, 24.0F, var20)
            )
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.fogUniforms.slice(), var23);
      } catch (Throwable var30) {
         if (var22 != null) {
            try {
               var22.close();
            } catch (Throwable var28) {
               var30.addSuppressed(var28);
            }
         }

         throw var30;
      }

      if (var22 != null) {
         var22.close();
      }

      GpuSampler var37 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      GpuSampler var38 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
      RenderPass var24 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "Skycore Atmosphere Fog", var2.getColorTextureView(), Optional.empty());

      try {
         var24.setPipeline(RecoveredPsClass.FOG);
         RenderSystem.bindDefaultUniforms(var24);
         var24.setUniform("AtmosphereUniforms", this.fogUniforms);
         var24.bindTexture("SkyEnvironmentSampler", this.reflectedSky != null ? this.reflectedSky : this.sceneCopy.getColorTextureView(), var37);
         var24.bindTexture("SceneSampler", this.sceneCopy.getColorTextureView(), var37);
         var24.bindTexture("DepthSampler", var2.getDepthTextureView(), var38);
         var24.bindTexture("BlurSampler", var5, var37);
         var24.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var24.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
      } catch (Throwable var30) {
         if (var24 != null) {
            try {
               var24.close();
            } catch (Throwable var28) {
               var30.addSuppressed(var28);
            }
         }

         throw var30;
      }

      if (var24 != null) {
         var24.close();
      }
   }

   private static float smooth(float var0, float var1, float var2) {
      float var3 = Math.max(0.0F, Math.min(1.0F, (var2 - var0) / (var1 - var0)));
      return var3 * var3 * (3.0F - 2.0F * var3);
   }

   public RecoveredPtClass(AtmosphereModule var1) {
      this.viewProj = new Matrix4f();
      this.view = new Matrix4f();
      this.proj = new Matrix4f();
      this.skyEnvironment = new RecoveredQhClass();
      this.module = var1;
   }

   private void ensureRainGroundUniforms() {
      if (this.rainGroundUniforms == null) {
         this.rainGroundUniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore Atmosphere Rain Ground UBO", 136, RAIN_GROUND_UBO_SIZE);
      }
   }

   public void release() {
      this.reflectedSky = null;
      this.skyEnvironment.close();
      if (this.sceneCopy != null) {
         this.sceneCopy.destroyBuffers();
         this.sceneCopy = null;
      }

      if (this.fogUniforms != null) {
         this.fogUniforms.close();
         this.fogUniforms = null;
      }

      if (this.rainGroundUniforms != null) {
         this.rainGroundUniforms.close();
         this.rainGroundUniforms = null;
      }

      if (this.streakVertexBuffer != null) {
         this.streakVertexBuffer.close();
         this.streakVertexBuffer = null;
         this.streakCapacity = 0;
      }

      this.rainFailed = false;
   }

   private static float mixF(float var0, float var1, float var2) {
      return var0 + (var1 - var0) * var2;
   }

   private float[] lightDirection(Minecraft var1) {
      float var2 = skyAngle(var1) * (float) (Math.PI * 2);
      float var3 = -Mth.sin(var2);
      float var4 = Mth.cos(var2);
      float var5 = var1.gameRenderer.mainCamera().yRot() * (float) (Math.PI / 180.0);
      float var6 = var3 * Mth.cos(var5);
      float var7 = var3 * Mth.sin(var5);
      float var8 = Mth.sqrt(var6 * var6 + var4 * var4 + var7 * var7);
      return var8 < 1.0E-4F ? new float[]{0.0F, 1.0F, 0.0F} : new float[]{var6 / var8, var4 / var8, var7 / var8};
   }

   private static float visualDensity(float var0) {
      float var1 = Mth.clamp(var0, 0.0F, 1.0F);
      float var2 = var1 * var1 * (3.0F - 2.0F * var1);
      return Mth.lerp(var2, 0.16F, 0.46F);
   }

   private void copyScene(RenderTarget var1) {
      RenderSystem.getDevice()
         .createCommandEncoder()
         .copyTextureToTexture(var1.getColorTexture(), this.sceneCopy.getColorTexture(), 0, 0, 0, 0, 0, var1.width, var1.height);
   }

   private void ensureFogUniforms() {
      if (this.fogUniforms == null) {
         this.fogUniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore Atmosphere Fog UBO", 136, FOG_UBO_SIZE);
      }
   }

   private static void emitQuad(
      BufferBuilder var0,
      Vec3 var1,
      Matrix4f var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      int var14
   ) {
      float var15 = var6 * var12;
      float var16 = var7 * var12;
      float var17 = var8 * var12;
      float var18 = var9 * var13;
      float var19 = var10 * var13;
      float var20 = var11 * var13;
      putVert(var0, var1, var2, var3 - var15 - var18, var4 - var16 - var19, var5 - var17 - var20, 0.0F, 0.0F, var14);
      putVert(var0, var1, var2, var3 + var15 - var18, var4 + var16 - var19, var5 + var17 - var20, 1.0F, 0.0F, var14);
      putVert(var0, var1, var2, var3 + var15 + var18, var4 + var16 + var19, var5 + var17 + var20, 1.0F, 1.0F, var14);
      putVert(var0, var1, var2, var3 - var15 - var18, var4 - var16 - var19, var5 - var17 - var20, 0.0F, 0.0F, var14);
      putVert(var0, var1, var2, var3 + var15 + var18, var4 + var16 + var19, var5 + var17 + var20, 1.0F, 1.0F, var14);
      putVert(var0, var1, var2, var3 - var15 + var18, var4 - var16 + var19, var5 - var17 + var20, 0.0F, 1.0F, var14);
   }

   private static void putVert(BufferBuilder var0, Vec3 var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      Vector4f var9 = new Vector4f(var3, var4, var5, 1.0F).mul(var2);
      var0.addVertex(var9.x, var9.y, var9.z).setUv(var6, var7).setColor(var8);
   }

   private void ensureSceneCopy(int var1, int var2) {
      if (this.sceneCopy == null || this.sceneCopy.width != var1 || this.sceneCopy.height != var2) {
         if (this.sceneCopy != null) {
            this.sceneCopy.destroyBuffers();
         }

         this.sceneCopy = new TextureTarget("skycore-atmosphere-scene", var1, var2, false, RecoveredQmClass.EFFECT_FORMAT);
      }
   }
}
