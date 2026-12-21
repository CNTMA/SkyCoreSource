package ru.skycore.recovered;

import com.mojang.blaze3d.GpuFormat;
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
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import org.lwjgl.system.MemoryStack;

public final class RecoveredMsClass {
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putVec2().putVec2().putFloat().get();
   private static float requestedRadius;
   private static final int PASS_COUNT = 6;
   private static float activeRadius = 14.0F;
   private static TextureTarget pingTarget;
   private static TextureTarget pongTarget;
   private static GpuBuffer[] passUniforms;

   public static void captureNow() {
      if (pingTarget != null && pongTarget != null) {
         Minecraft var0 = RecoveredMgClass.mc;
         if (var0 != null && RenderSystem.tryGetDevice() != null) {
            RenderTarget var1 = var0.gameRenderer.mainRenderTarget();
            if (var1 != null
               && var1.getColorTexture() != null
               && pingTarget.width == Math.max(1, var1.width / 2)
               && pingTarget.height == Math.max(1, var1.height / 2)) {
               if (requestedRadius > 0.0F) {
                  activeRadius = requestedRadius;
                  requestedRadius = 0.0F;
               }

               ensureStaticResources();
               float var2 = RecoveredPnClass.clamp(activeRadius / 14.0F, 0.65F, 2.5F);
               GpuSampler var3 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
               runPass(0, RecoveredNqClass.GUI_MATTE_BLUR_DOWN, var1.getColorTextureView(), var1.width, var1.height, pingTarget, var2, var3);
               runPass(1, RecoveredNqClass.GUI_MATTE_BLUR_DOWN, pingTarget.getColorTextureView(), pingTarget.width, pingTarget.height, pongTarget, var2, var3);
               runPass(2, RecoveredNqClass.GUI_MATTE_BLUR_DOWN, pongTarget.getColorTextureView(), pongTarget.width, pongTarget.height, pingTarget, var2, var3);
               runPass(3, RecoveredNqClass.GUI_MATTE_BLUR_UP, pingTarget.getColorTextureView(), pingTarget.width, pingTarget.height, pongTarget, var2, var3);
               runPass(4, RecoveredNqClass.GUI_MATTE_BLUR_UP, pongTarget.getColorTextureView(), pongTarget.width, pongTarget.height, pingTarget, var2, var3);
               runPass(5, RecoveredNqClass.GUI_MATTE_BLUR_UP, pingTarget.getColorTextureView(), pingTarget.width, pingTarget.height, pongTarget, var2, var3);
            }
         }
      }
   }

   public static GpuTextureView acquireView() {
      Minecraft var0 = RecoveredMgClass.mc;
      if (var0 != null && RenderSystem.tryGetDevice() != null) {
         RenderTarget var1 = var0.gameRenderer.mainRenderTarget();
         if (var1 != null && var1.getColorTexture() != null && var1.width > 1 && var1.height > 1) {
            int var2 = Math.max(1, var1.width / 2);
            int var3 = Math.max(1, var1.height / 2);
            if (pingTarget == null || pongTarget == null || pingTarget.width != var2 || pingTarget.height != var3) {
               destroyTargets();
               pingTarget = new TextureTarget("gavs-matte-blur-ping", var2, var3, false, GpuFormat.RGBA8_UNORM);
               pongTarget = new TextureTarget("gavs-matte-blur-pong", var2, var3, false, GpuFormat.RGBA8_UNORM);
            }

            return pongTarget.getColorTextureView();
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void runPass(int var0, RenderPipeline var1, GpuTextureView var2, int var3, int var4, TextureTarget var5, float var6, GpuSampler var7) {
      GpuBuffer var8 = passUniforms[var0];
      MemoryStack var9 = MemoryStack.stackPush();

      try {
         ByteBuffer var10 = Std140Builder.onStack(var9, UNIFORM_SIZE)
            .putFloat(1.0F / var3)
            .putFloat(1.0F / var4)
            .putFloat(0.0F)
            .putFloat(0.0F)
            .putFloat(var6)
            .get();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(var8.slice(), var10);
      } catch (Throwable var18) {
         if (var9 != null) {
            try {
               var9.close();
            } catch (Throwable var16) {
               var18.addSuppressed(var16);
            }
         }

         throw var18;
      }

      if (var9 != null) {
         var9.close();
      }

      RenderPass var19 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "Skycore matte backdrop blur", var5.getColorTextureView(), Optional.empty());

      try {
         var19.setPipeline(var1);
         RenderSystem.bindDefaultUniforms(var19);
         var19.setUniform("GuiKawaseUniforms", var8);
         var19.bindTexture("CurrentInput", var2, var7);
         var19.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var19.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
      } catch (Throwable var15) {
         if (var19 != null) {
            try {
               var19.close();
            } catch (Throwable var13) {
               var15.addSuppressed(var13);
            }
         }

         throw var15;
      }

      if (var19 != null) {
         var19.close();
      }
   }

   private RecoveredMsClass() {
   }

   private static void ensureStaticResources() {
      if (passUniforms == null) {
         passUniforms = new GpuBuffer[6];

         for (int var0 = 0; var0 < 6; var0++) {
            int var1 = var0;
            passUniforms[var0] = RenderSystem.getDevice().createBuffer(() -> "Skycore matte backdrop UBO " + var1, 136, UNIFORM_SIZE);
         }
      }
   }

   public static void requestBlurRadius(float var0) {
      requestedRadius = Math.max(requestedRadius, var0);
   }

   private static void destroyTargets() {
      if (pingTarget != null) {
         pingTarget.destroyBuffers();
         pingTarget = null;
      }

      if (pongTarget != null) {
         pongTarget.destroyBuffers();
         pongTarget = null;
      }
   }
}
