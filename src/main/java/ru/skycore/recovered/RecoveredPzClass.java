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
import ru.skycore.module.render.FogModule;

public final class RecoveredPzClass {
   private GpuBuffer uniforms;
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putMat4f().putVec4().putVec4().putVec4().putVec4().putVec4().putVec4().get();
   private final FogModule module;
   private final Matrix4f inverseViewProjection = new Matrix4f();
   private TextureTarget sceneCopy;

   private void ensureTargets(int var1, int var2) {
      if (this.sceneCopy == null || this.sceneCopy.width != var1 || this.sceneCopy.height != var2) {
         if (this.sceneCopy != null) {
            this.sceneCopy.destroyBuffers();
         }

         this.sceneCopy = new TextureTarget("skycore-fog-scene", var1, var2, false, RecoveredQmClass.EFFECT_FORMAT);
      }
   }

   private static float renderDistanceBlocks(Minecraft var0) {
      return var0.options.getEffectiveRenderDistance() * 16.0F;
   }

   private void ensureUniforms() {
      if (this.uniforms == null) {
         this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore FogBlur UBO", 136, UNIFORM_SIZE);
      }
   }

   public void render(CameraRenderState var1) {
      if (this.module.usesFogBlur()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null && RenderSystem.tryGetDevice() != null && var1 != null && var1.initialized) {
            Matrix4f var3 = RecoveredQnClass.levelProjectionCopy();
            if (var3 != null) {
               RenderTarget var4 = var2.gameRenderer.mainRenderTarget();
               if (var4 != null
                  && var4.width > 0
                  && var4.height > 0
                  && var4.getColorTexture() != null
                  && var4.getColorTextureView() != null
                  && var4.getDepthTextureView() != null) {
                  this.ensureTargets(var4.width, var4.height);
                  this.ensureUniforms();
                  RenderSystem.getDevice()
                     .createCommandEncoder()
                     .copyTextureToTexture(var4.getColorTexture(), this.sceneCopy.getColorTexture(), 0, 0, 0, 0, 0, var4.width, var4.height);
                  float var5 = this.module.blurStrength().floatValue();
                  float var6 = RecoveredPnClass.clamp(var5 * 2.2F, 2.0F, 28.0F);
                  RecoveredMqClass.acquireView();
                  RecoveredMqClass.requestBlurRadius(var6);
                  RecoveredMqClass.captureNow();
                  GpuTextureView var7 = RecoveredMqClass.acquireView();
                  if (var7 != null) {
                     GpuSampler var8 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                     GpuSampler var9 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
                     this.inverseViewProjection.set(var3).mul(var1.viewRotationMatrix).invert();
                     float var10 = Math.max(64.0F, renderDistanceBlocks(var2));
                     float var11 = Math.min(this.module.blurDistance().floatValue(), var10 * 0.85F);
                     float var12 = Math.min(var10 * 0.92F, Math.max(var11 + 24.0F, var11 * 2.4F));
                     int var13 = this.module.resolveBlurTint();
                     boolean var14 = this.module.blurTint().get();
                     float var15 = var2.level != null ? (float)(var2.level.getGameTime() % 7200L) / 20.0F * 2.5F : 0.0F;
                     float var16 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 1.0F : 0.0F;
                     float var17 = var14 ? 0.45F : 0.0F;
                     float var18 = var14 ? 1.0F : 0.0F;
                     float var19 = RecoveredPmClass.red(var13) / 255.0F;
                     float var20 = RecoveredPmClass.green(var13) / 255.0F;
                     float var21 = RecoveredPmClass.blue(var13) / 255.0F;
                     MemoryStack var22 = MemoryStack.stackPush();

                     try {
                        ByteBuffer var23 = Std140Builder.onStack(var22, UNIFORM_SIZE)
                           .putMat4f(this.inverseViewProjection)
                           .putVec4(var5, var11, var12, var16)
                           .putVec4(var19, var20, var21, 1.0F)
                           .putVec4(1.0F, 1.0F, 1.0F, 1.0F)
                           .putVec4(1.0F, 1.0F, 1.0F, 1.0F)
                           .putVec4(var19, var20, var21, 1.0F)
                           .putVec4(var17, var15, var18, 0.0F)
                           .get();
                        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var23);
                     } catch (Throwable var28) {
                        if (var22 != null) {
                           try {
                              var22.close();
                           } catch (Throwable var26) {
                              var28.addSuppressed(var26);
                           }
                        }

                        throw var28;
                     }

                     if (var22 != null) {
                        var22.close();
                     }

                     RenderPass var29 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore FogBlur", var4.getColorTextureView(), Optional.empty());

                     try {
                        var29.setPipeline(RecoveredQaClass.FOG_BLUR);
                        RenderSystem.bindDefaultUniforms(var29);
                        var29.setUniform("FogBlurUniforms", this.uniforms);
                        var29.bindTexture("SceneSampler", this.sceneCopy.getColorTextureView(), var8);
                        var29.bindTexture("BlurSampler", var7, var8);
                        var29.bindTexture("DepthSampler", var4.getDepthTextureView(), var9);
                        var29.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
                        var29.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
                     } catch (Throwable var28) {
                        if (var29 != null) {
                           try {
                              var29.close();
                           } catch (Throwable var26) {
                              var28.addSuppressed(var26);
                           }
                        }

                        throw var28;
                     }

                     if (var29 != null) {
                        var29.close();
                     }
                  }
               }
            }
         }
      }
   }

   public void release() {
      if (this.sceneCopy != null) {
         this.sceneCopy.destroyBuffers();
         this.sceneCopy = null;
      }

      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   public RecoveredPzClass(FogModule var1) {
      this.module = var1;
   }
}
