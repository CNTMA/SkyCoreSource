package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.nio.ByteBuffer;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;
import ru.skycore.module.render.WorldTweaksModule;

public final class RecoveredQhClass implements AutoCloseable {
   private GpuBuffer uniforms;
   private TextureTarget panorama;
   public static final RenderPipeline PIPELINE = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/sky_environment"))
      .withVertexShader(Identifier.parse("skycore:post/blurs/kawase_common"))
      .withFragmentShader(Identifier.parse("skycore:world/sky/environment"))
      .withBindGroupLayout(BindGroupLayout.builder().withUniform("SkyEnvironmentUniforms", UniformType.UNIFORM_BUFFER).build())
      .withColorTargetState(ColorTargetState.DEFAULT)
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();

   public RecoveredQhClass() {
   }

   public static int mode(String var0) {
      return switch (var0) {
         case "Deep Space" -> 0;
         case "Nebula" -> 1;
         case "Plasma" -> 2;
         case "Clouds" -> 3;
         case "Aurora" -> 4;
         case "SkyCore Plasma" -> 5;
         case "SkyCore Summer" -> 6;
         default -> -1;
      };
   }

   @Override
   public void close() {
      if (this.panorama != null) {
         this.panorama.destroyBuffers();
         this.panorama = null;
      }

      if (this.uniforms != null) {
         this.uniforms.close();
         this.uniforms = null;
      }
   }

   public GpuTextureView render(WorldTweaksModule var1) {
      int var2 = mode(var1.skyEffect());
      if (var2 < 0) {
         return null;
      }

      if (this.panorama == null) {
         this.panorama = new TextureTarget("Sky reflection panorama", 256, 128, false, RecoveredQmClass.EFFECT_FORMAT);
      }

      if (this.uniforms == null) {
         this.uniforms = RenderSystem.getDevice().createBuffer(() -> "Sky environment uniforms", 136, 96L);
      }

      int var3 = var1.primarySkyColor();
      int var4 = var1.secondarySkyColor();
      RecoveredQjClass.Settings var5 = var1.sourceSkySettings();
      MemoryStack var6 = MemoryStack.stackPush();

      try {
         ByteBuffer var7 = Std140Builder.onStack(var6, 96)
            .putVec4(RecoveredPmClass.red(var3) / 255.0F, RecoveredPmClass.green(var3) / 255.0F, RecoveredPmClass.blue(var3) / 255.0F, 1.0F)
            .putVec4(RecoveredPmClass.red(var4) / 255.0F, RecoveredPmClass.green(var4) / 255.0F, RecoveredPmClass.blue(var4) / 255.0F, 1.0F)
            .putVec4(var2 == 4 ? RecoveredQpClass.siyanieTime() : RecoveredQpClass.shaderTime(), var1.skyIntensity(), var1.skySpeed(), var2)
            .putVec4(var1.siyanieSoftness(), var1.siyanieCoverage(), var5.scale(), var5.night() ? 1.0F : 0.0F)
            .putVec4(var5.speed(), var5.outline(), var5.glow(), var5.fill())
            .putVec4((float)(System.currentTimeMillis() % 100000L) / 1000.0F, var5.alpha(), 0.0F, 0.0F)
            .get();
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

      RenderPass var16 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "Sky reflection panorama", this.panorama.getColorTextureView(), Optional.empty());

      try {
         var16.setPipeline(PIPELINE);
         var16.setUniform("SkyEnvironmentUniforms", this.uniforms);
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

      return this.panorama.getColorTextureView();
   }
}
