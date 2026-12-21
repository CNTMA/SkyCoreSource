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
import org.lwjgl.system.MemoryStack;
import ru.skycore.module.render.MotionBlurModule;

public final class RecoveredQeClass {
   private TextureTarget scratch;
   private int fullHeight;
   private int fullWidth;
   private boolean hasHistory;
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putVec4().get();
   private final MotionBlurModule module;
   private TextureTarget history;
   private GpuBuffer uniforms;

   public RecoveredQeClass(MotionBlurModule var1) {
      this.module = var1;
   }

   public void release() {
      this.hasHistory = false;
      this.fullWidth = 0;
      this.fullHeight = 0;
      this.history = destroy(this.history);
      this.scratch = destroy(this.scratch);
      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   private void ensureTargets(int var1, int var2, int var3, int var4) {
      if (this.fullWidth != var1 || this.fullHeight != var2) {
         this.hasHistory = false;
         this.fullWidth = var1;
         this.fullHeight = var2;
      }

      this.scratch = this.ensureTarget(this.scratch, "skycore-motion-blur-scratch", var1, var2);
      this.history = this.ensureTarget(this.history, "skycore-motion-blur-history", var3, var4);
   }

   private TextureTarget ensureTarget(TextureTarget var1, String var2, int var3, int var4) {
      if (var1 == null) {
         return new TextureTarget(var2, var3, var4, false, RecoveredQmClass.EFFECT_FORMAT);
      }

      if (var1.width != var3 || var1.height != var4) {
         var1.resize(var3, var4);
      }

      return var1;
   }

   private static TextureTarget destroy(TextureTarget var0) {
      if (var0 != null) {
         var0.destroyBuffers();
      }

      return null;
   }

   public void resetHistory() {
      this.hasHistory = false;
   }

   private void blit(GpuTextureView var1, GpuTextureView var2, GpuSampler var3) {
      RenderPass var4 = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Skycore MotionBlur Blit", var1, Optional.empty());

      try {
         var4.setPipeline(RecoveredQdClass.MOTION_BLUR_BLIT);
         RenderSystem.bindDefaultUniforms(var4);
         var4.bindTexture("CurrentSampler", var2, var3);
         var4.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var4.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
      } catch (Throwable var8) {
         if (var4 != null) {
            try {
               var4.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }
         }

         throw var8;
      }

      if (var4 != null) {
         var4.close();
      }
   }

   public void render() {
      if (this.module.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null && var1.level != null && var1.player != null && RenderSystem.tryGetDevice() != null) {
            RenderTarget var2 = var1.gameRenderer.mainRenderTarget();
            if (var2 != null && var2.width > 0 && var2.height > 0 && var2.getColorTexture() != null && var2.getColorTextureView() != null) {
               int var3 = Math.max(1, (var2.width + 1) / 2);
               int var4 = Math.max(1, (var2.height + 1) / 2);
               this.ensureTargets(var2.width, var2.height, var3, var4);
               this.ensureUniforms();
               float var5 = Math.max(0.0F, Math.min(0.98F, this.module.strength().floatValue() / 100.0F * 0.95F));
               GpuSampler var6 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
               if (!this.hasHistory) {
                  this.blit(this.history.getColorTextureView(), var2.getColorTextureView(), var6);
                  this.hasHistory = true;
               } else {
                  this.drawBlend(this.scratch.getColorTextureView(), var2.getColorTextureView(), this.history.getColorTextureView(), var5, var6);
                  this.blit(var2.getColorTextureView(), this.scratch.getColorTextureView(), var6);
                  this.blit(this.history.getColorTextureView(), this.scratch.getColorTextureView(), var6);
               }
            }
         } else {
            this.release();
         }
      }
   }

   private void ensureUniforms() {
      if (this.uniforms == null) {
         this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Skycore MotionBlur UBO", 136, UNIFORM_SIZE);
      }
   }

   private void drawBlend(GpuTextureView var1, GpuTextureView var2, GpuTextureView var3, float var4, GpuSampler var5) {
      MemoryStack var6 = MemoryStack.stackPush();

      try {
         ByteBuffer var7 = Std140Builder.onStack(var6, UNIFORM_SIZE).putVec4(var4, 0.0F, 0.0F, 0.0F).get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.uniforms.slice(), var7);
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

      RenderPass var16 = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Skycore MotionBlur", var1, Optional.empty());

      try {
         var16.setPipeline(RecoveredQdClass.MOTION_BLUR);
         RenderSystem.bindDefaultUniforms(var16);
         var16.setUniform("MotionBlurParams", this.uniforms);
         var16.bindTexture("CurrentSampler", var2, var5);
         var16.bindTexture("HistorySampler", var3, var5);
         var16.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var16.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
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
