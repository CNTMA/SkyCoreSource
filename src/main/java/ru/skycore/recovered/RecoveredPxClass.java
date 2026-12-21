package ru.skycore.recovered;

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
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.module.render.FocusModule;

public final class RecoveredPxClass {
   private TextureTarget sceneCopy;
   private long lastFrameAt;
   private float blend;
   private float visualDepth;
   private final FocusModule module;
   private float lastRadius;
   private GpuBuffer uniforms;
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putVec4().get();
   private final Matrix4f inverseViewProjection = new Matrix4f();

   private void ensureTargets(int var1, int var2) {
      if (this.sceneCopy == null || this.sceneCopy.width != var1 || this.sceneCopy.height != var2) {
         if (this.sceneCopy != null) {
            this.sceneCopy.destroyBuffers();
         }

         this.sceneCopy = new TextureTarget("skycore-focus-scene", var1, var2, false, RecoveredQmClass.EFFECT_FORMAT);
      }
   }

   public void reset() {
      this.blend = 0.0F;
      this.visualDepth = 0.0F;
      this.lastRadius = 0.18F;
      this.lastFrameAt = System.nanoTime();
   }

   private void ensureUniforms() {
      if (this.uniforms == null) {
         this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore FocusBlur UBO", 136, UNIFORM_SIZE);
      }
   }

   public void release() {
      this.reset();
      if (this.sceneCopy != null) {
         this.sceneCopy.destroyBuffers();
         this.sceneCopy = null;
      }

      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   public void render(CameraRenderState var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2 != null && RenderSystem.tryGetDevice() != null && var1 != null && var1.initialized) {
         float var3 = this.deltaSeconds();
         float var4 = this.module.focusReady() ? 1.0F : 0.0F;
         float var5 = var4 > this.blend ? 8.0F : 10.0F;
         this.blend = this.blend + (var4 - this.blend) * (1.0F - (float)Math.exp(-var5 * var3));
         if (Math.abs(var4 - this.blend) < 0.001F) {
            this.blend = var4;
         }

         if (!(this.blend <= 0.002F)) {
            Matrix4f var6 = RecoveredQnClass.levelProjectionCopy();
            if (var6 != null) {
               RenderTarget var7 = var2.gameRenderer.mainRenderTarget();
               if (var7 != null
                  && var7.width > 0
                  && var7.height > 0
                  && var7.getColorTexture() != null
                  && var7.getColorTextureView() != null
                  && var7.getDepthTextureView() != null) {
                  this.ensureTargets(var7.width, var7.height);
                  this.ensureUniforms();
                  RenderSystem.getDevice()
                     .createCommandEncoder()
                     .copyTextureToTexture(var7.getColorTexture(), this.sceneCopy.getColorTexture(), 0, 0, 0, 0, 0, var7.width, var7.height);
                  RecoveredMqClass.acquireView();
                  RecoveredMqClass.requestBlurRadius(32.0F);
                  RecoveredMqClass.captureNow();
                  GpuTextureView var8 = RecoveredMqClass.acquireView();
                  if (var8 != null) {
                     float var9 = Math.max(0.1F, this.module.focusDistance());
                     if (this.visualDepth <= 0.01F || this.blend <= 0.05F) {
                        this.visualDepth = var9;
                        this.lastRadius = this.module.focusRadius();
                     } else if (var4 > 0.5F) {
                        this.visualDepth = this.visualDepth + (var9 - this.visualDepth) * (1.0F - (float)Math.exp(-8.0F * var3));
                        this.lastRadius = this.lastRadius + (this.module.focusRadius() - this.lastRadius) * (1.0F - (float)Math.exp(-7.0F * var3));
                     }

                     float var10 = Math.max(0.32F, this.visualDepth * 0.055F);
                     float var11 = var7.height <= 0 ? 1.0F : (float)var7.width / var7.height;
                     float var12 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
                     this.inverseViewProjection.set(var6).mul(var1.viewRotationMatrix).invert();
                     MemoryStack var13 = MemoryStack.stackPush();

                     try {
                        ByteBuffer var14 = Std140Builder.onStack(var13, UNIFORM_SIZE)
                           .putMat4f(this.inverseViewProjection)
                           .putVec4(this.visualDepth, var10, this.blend, var12)
                           .putVec4(this.lastRadius, var11, 0.0F, 0.0F)
                           .get();
                        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var14);
                     } catch (Throwable var21) {
                        if (var13 != null) {
                           try {
                              var13.close();
                           } catch (Throwable var19) {
                              var21.addSuppressed(var19);
                           }
                        }

                        throw var21;
                     }

                     if (var13 != null) {
                        var13.close();
                     }

                     GpuSampler var22 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                     GpuSampler var23 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                     RenderPass var15 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore Focus Blur", var7.getColorTextureView(), Optional.empty());

                     try {
                        var15.setPipeline(RecoveredPyClass.FOCUS_BLUR);
                        RenderSystem.bindDefaultUniforms(var15);
                        var15.setUniform("FocusBlurUniforms", this.uniforms);
                        var15.bindTexture("SceneSampler", this.sceneCopy.getColorTextureView(), var22);
                        var15.bindTexture("BlurSampler", var8, var22);
                        var15.bindTexture("DepthSampler", var7.getDepthTextureView(), var23);
                        var15.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                        var15.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
                     } catch (Throwable var21) {
                        if (var15 != null) {
                           try {
                              var15.close();
                           } catch (Throwable var19) {
                              var21.addSuppressed(var19);
                           }
                        }

                        throw var21;
                     }

                     if (var15 != null) {
                        var15.close();
                     }
                  }
               }
            }
         }
      }
   }

   private float deltaSeconds() {
      long var1 = System.nanoTime();
      float var3 = Math.max(0.0F, Math.min(0.05F, (float)(var1 - this.lastFrameAt) / 1.0E9F));
      this.lastFrameAt = var1;
      return var3;
   }

   public RecoveredPxClass(FocusModule var1) {
      this.lastRadius = 0.18F;
      this.lastFrameAt = System.nanoTime();
      this.module = var1;
   }
}
