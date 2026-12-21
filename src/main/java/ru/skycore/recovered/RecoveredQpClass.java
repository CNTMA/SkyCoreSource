package ru.skycore.recovered;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.module.render.WorldTweaksModule;

public final class RecoveredQpClass {
   private static final long SIYANIE_START_NANOS = System.nanoTime();
   private final GpuBuffer skyUniforms;
   private static final int SKY_UNIFORM_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putVec4().putVec4().putVec4().get();
   private TextureTarget sceneCopy;
   private static final int SATURATION_UNIFORM_SIZE = new Std140SizeCalculator().putVec4().get();
   private TextureTarget skyClouds;
   private final GpuBuffer saturationUniforms;

   private void ensureSkyClouds(int var1, int var2) {
      int var3 = Math.max(1, var1 / 2);
      int var4 = Math.max(1, var2 / 2);
      if (this.skyClouds == null || this.skyClouds.width != var3 || this.skyClouds.height != var4) {
         if (this.skyClouds != null) {
            this.skyClouds.destroyBuffers();
         }

         this.skyClouds = new TextureTarget("gavs-world-tweaks-sky-clouds", var3, var4, false, RecoveredQmClass.SKY_CLOUDS_FORMAT);
      }
   }

   private static boolean valid(RenderTarget var0) {
      return var0 != null
         && var0.width > 0
         && var0.height > 0
         && var0.getColorTexture() != null
         && var0.getColorTextureView() != null
         && var0.getDepthTexture() != null
         && var0.getDepthTextureView() != null;
   }

   public void renderColorGrade(WorldTweaksModule var1) {
      Minecraft var2 = Minecraft.getInstance();
      RenderTarget var3 = var2.gameRenderer.mainRenderTarget();
      if (valid(var3)) {
         this.ensureSceneCopy(var3.width, var3.height);
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(var3.getColorTexture(), this.sceneCopy.getColorTexture(), 0, 0, 0, 0, 0, var3.width, var3.height);
         float var4 = var1.usesSaturation() ? Math.clamp(1.0F + var1.saturationAmount(), 0.0F, 3.0F) : 1.0F;
         float var5 = var1.usesTemperature() ? Math.clamp(var1.temperatureAmount(), -1.0F, 1.0F) : 0.0F;
         MemoryStack var6 = MemoryStack.stackPush();

         try {
            ByteBuffer var7 = Std140Builder.onStack(var6, SATURATION_UNIFORM_SIZE).putVec4(var4, var5, 0.0F, 0.0F).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.saturationUniforms.slice(), var7);
         } catch (Throwable var15) {
            if (var6 != null) {
               try {
                  var6.close();
               } catch (Throwable var13) {
                  var15.addSuppressed(var13);
               }
            }

            throw var15;
         }

         if (var6 != null) {
            var6.close();
         }

         RenderPass var16 = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Skycore WorldTweaks color grade", var3.getColorTextureView(), Optional.empty());

         try {
            var16.setPipeline(RecoveredQmClass.WORLD_SATURATION);
            RenderSystem.bindDefaultUniforms(var16);
            GpuSampler var17 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
            var16.setUniform("SaturationUniforms", this.saturationUniforms);
            var16.bindTexture("SceneSampler", this.sceneCopy.getColorTextureView(), var17);
            drawFullscreen(var16);
         } catch (Throwable var12) {
            if (var16 != null) {
               try {
                  var16.close();
               } catch (Throwable var10) {
                  var12.addSuppressed(var10);
               }
            }

            throw var12;
         }

         if (var16 != null) {
            var16.close();
         }
      }
   }

   public void release() {
      if (this.sceneCopy != null) {
         this.sceneCopy.destroyBuffers();
         this.sceneCopy = null;
      }

      if (this.skyClouds != null) {
         this.skyClouds.destroyBuffers();
         this.skyClouds = null;
      }

      this.skyUniforms.close();
      this.saturationUniforms.close();
   }

   public static float siyanieTime() {
      return (float)(System.nanoTime() - SIYANIE_START_NANOS) / 1.0E9F;
   }

   public static float shaderTime() {
      return (float)(System.nanoTime() % 1000000000000L) / 1.0E9F;
   }

   private void writeSkyUniforms(RecoveredQiClass var1, Matrix4f var2, int var3, int var4, float var5) {
      int var6 = var1.primarySkyColor();
      int var7 = var1.secondarySkyColor();
      WorldTweaksModule var8 = var1 instanceof WorldTweaksModule var9 && var9.skyEffect().equals("Aurora") ? var9 : null;
      float var18 = var8 == null ? shaderTime() : siyanieTime();
      MemoryStack var10 = MemoryStack.stackPush();

      try {
         ByteBuffer var11 = Std140Builder.onStack(var10, SKY_UNIFORM_SIZE)
            .putMat4f(var2)
            .putVec4(RecoveredPmClass.red(var6) / 255.0F, RecoveredPmClass.green(var6) / 255.0F, RecoveredPmClass.blue(var6) / 255.0F, 1.0F)
            .putVec4(RecoveredPmClass.red(var7) / 255.0F, RecoveredPmClass.green(var7) / 255.0F, RecoveredPmClass.blue(var7) / 255.0F, 1.0F)
            .putVec4(var18, var1.skyIntensity(), var1.skySpeed(), RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F)
            .putVec4(1.0F / var3, 1.0F / var4, var8 == null ? var5 : var8.siyanieSoftness(), var8 == null ? 0.0F : var8.siyanieCoverage())
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.skyUniforms.slice(), var11);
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
   }

   private static GpuBuffer uniformBuffer(String var0, int var1) {
      return RenderSystem.getDevice().createBuffer(() -> var0, 136, var1);
   }

   private void renderSkyOverlay(RecoveredQiClass var1, CameraRenderState var2, RenderPipeline var3, RenderPipeline var4) {
      Minecraft var5 = Minecraft.getInstance();
      RenderTarget var6 = var5.gameRenderer.mainRenderTarget();
      if (valid(var6) && var2 != null && var2.initialized) {
         Matrix4f var7 = RecoveredQnClass.levelProjectionCopy();
         if (var7 != null) {
            Matrix4f var8 = var7.mul(var2.viewRotationMatrix).invert();
            float var9 = var3 == null ? 1.0F : 2.0F;
            this.writeSkyUniforms(var1, var8, var6.width, var6.height, var9);
            GpuSampler var10 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
            if (var3 != null) {
               this.ensureSkyClouds(var6.width, var6.height);
               RenderPass var11 = RenderSystem.getDevice()
                  .createCommandEncoder()
                  .createRenderPass(() -> "Skycore WorldTweaks sky clouds", this.skyClouds.getColorTextureView(), Optional.empty());

               try {
                  var11.setPipeline(var3);
                  RenderSystem.bindDefaultUniforms(var11);
                  var11.setUniform("WorldSkyUniforms", this.skyUniforms);
                  var11.bindTexture("DepthSampler", var6.getDepthTextureView(), var10);
                  drawFullscreen(var11);
               } catch (Throwable var16) {
                  if (var11 != null) {
                     try {
                        var11.close();
                     } catch (Throwable var15) {
                        var16.addSuppressed(var15);
                     }
                  }

                  throw var16;
               }

               if (var11 != null) {
                  var11.close();
               }
            } else if (this.skyClouds != null) {
               this.skyClouds.destroyBuffers();
               this.skyClouds = null;
            }

            RenderPass var21 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "Skycore WorldTweaks sky", var6.getColorTextureView(), Optional.empty());

            try {
               var21.setPipeline(var4);
               RenderSystem.bindDefaultUniforms(var21);
               var21.setUniform("WorldSkyUniforms", this.skyUniforms);
               var21.bindTexture("DepthSampler", var6.getDepthTextureView(), var10);
               if (var3 != null) {
                  var21.bindTexture("CloudSampler", this.skyClouds.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
               }

               drawFullscreen(var21);
            } catch (Throwable var17) {
               if (var21 != null) {
                  try {
                     var21.close();
                  } catch (Throwable var14) {
                     var17.addSuppressed(var14);
                  }
               }

               throw var17;
            }

            if (var21 != null) {
               var21.close();
            }
         }
      }
   }

   public RecoveredQpClass() {
      this.skyUniforms = uniformBuffer("Skycore World Sky UBO", SKY_UNIFORM_SIZE);
      this.saturationUniforms = uniformBuffer("Skycore World Saturation UBO", SATURATION_UNIFORM_SIZE);
   }

   private void ensureSceneCopy(int var1, int var2) {
      if (this.sceneCopy == null || this.sceneCopy.width != var1 || this.sceneCopy.height != var2) {
         if (this.sceneCopy != null) {
            this.sceneCopy.destroyBuffers();
         }

         this.sceneCopy = new TextureTarget("gavs-world-tweaks-scene", var1, var2, false, RecoveredQmClass.EFFECT_FORMAT);
      }
   }

   public void renderSky(WorldTweaksModule var1, CameraRenderState var2) {
      RenderPipeline var3;
      RenderPipeline var4;
      switch (var1.skyEffect()) {
         case "Nebula":
            var3 = RecoveredQmClass.WORLD_SKY_CLOUDS_NEBULA;
            var4 = RecoveredQmClass.WORLD_SKY_NEBULA;
            break;
         case "Plasma":
            var3 = RecoveredQmClass.WORLD_SKY_CLOUDS_PLASMA;
            var4 = RecoveredQmClass.WORLD_SKY_PLASMA;
            break;
         case "Clouds":
            var3 = RecoveredQmClass.WORLD_SKY_CLOUDS_VOLUMETRIC;
            var4 = RecoveredQmClass.WORLD_SKY_VOLUMETRIC_CLOUDS;
            break;
         case "Aurora":
            var3 = null;
            var4 = RecoveredQmClass.WORLD_SKY_SIYANIE;
            break;
         default:
            var3 = RecoveredQmClass.WORLD_SKY_CLOUDS_DEEP_SPACE;
            var4 = RecoveredQmClass.WORLD_SKY_DEEP_SPACE;
      }

      this.renderSkyOverlay(var1, var2, var3, var4);
   }

   private static void drawFullscreen(RenderPass var0) {
      var0.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
      var0.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
   }
}
