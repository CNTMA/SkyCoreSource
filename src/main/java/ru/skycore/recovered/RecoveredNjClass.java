package ru.skycore.recovered;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.HandsModule;
import ru.skycore.module.render.ViewModelModule;
import ru.skycore.setting.NumberSetting;

public final class RecoveredNjClass {
   private float smoothFlameSway;
   private final Map<RecoveredNiClass.Effect, GpuBuffer> uniforms = new IdentityHashMap<>();
   private float smoothDt;
   private int historyMode;
   private TextureTarget glassQuarter;
   private long lastFlameTime;
   private TextureTarget glassBlur;
   private int height;
   private boolean capturing;
   private boolean wasSwinging;
   private TextureTarget glassHalf;
   private TextureTarget mask;
   private long lastSwingMs;
   private TextureTarget flameRead;
   private final long shaderSessionStart;
   private boolean flameHistoryActive;
   private TextureTarget after;
   private final HandsModule module;
   private float smoothBurst;
   private int width;
   private float smoothFlameRise;
   private long lastTrailNanos;
   private final TextureTarget[] bloom = new TextureTarget[11];
   private TextureTarget before;
   private TextureTarget flameWrite;

   public void afterHands() {
      if (this.capturing) {
         this.capturing = false;
         if (!this.ready()) {
            this.resetHistory();
         } else {
            RenderTarget var1 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            if (var1.width == this.width && var1.height == this.height) {
               this.copy(var1.getColorTexture(), this.after.getColorTexture());
               this.copy(var1.getDepthTexture(), this.after.getDepthTexture());
               this.pass(RecoveredNiClass.MASK, this.mask, views(this.before, this.after, true), 1.0F);
               int var2 = SkycoreClient.themes().accent();
               float[] var3 = rgb(var2);
               if (ViewModelModule.INSTANCE.isWorldEditing() && ViewModelModule.INSTANCE.hoveredArm() != null) {
                  float[] var10 = new float[]{
                     Math.min(1.0F, var3[0] * 0.45F + 0.55F), Math.min(1.0F, var3[1] * 0.45F + 0.55F), Math.min(1.0F, var3[2] * 0.45F + 0.55F)
                  };
                  this.flameMode3(var1, this.runBloom(this.mask, 4), new float[][]{var3, var10});
               } else {
                  this.renderOverlay(var1, var3);
                  float[][] var4 = this.glowColors(var3);
                  TextureTarget var5 = null;
                  if (this.module.shouldRenderGlow() && this.module.outerGlow.get()) {
                     TextureTarget var6 = this.runBloom(this.mask, (int)f(this.module.glowRadius));
                     this.clearFlameState();
                     this.renderGlow(var1, var6, var4);
                  } else if (this.module.flameEnabled.get()) {
                     this.renderFlames(var1, var4);
                  } else {
                     this.clearFlameState();
                  }

                  if (this.module.outlineEnabled.get() && !this.module.shouldRenderGlow() && !this.module.flameEnabled.get()) {
                     var5 = this.runBloom(this.mask, 3);
                  }

                  if (this.module.outlineEnabled.get()) {
                     this.renderOutline(var1, var5, var3, (var2 >>> 24 & 0xFF) / 255.0F);
                  }
               }
            } else {
               this.resetHistory();
            }
         }
      }
   }

   private void clearFlameState() {
      this.lastFlameTime = this.lastTrailNanos = 0L;
      this.flameHistoryActive = false;
      this.smoothFlameRise = this.smoothFlameSway = this.smoothBurst = 0.0F;
      clear(this.flameRead);
      clear(this.flameWrite);
   }

   private void renderOutline(RenderTarget var1, TextureTarget var2, float[] var3, float var4) {
      int var5 = this.module.fillRainbow.get() && this.module.mode.is("Заливка") ? 1 : 0;
      int var6 = var5 != 0 ? 1 : (var2 != null ? 2 : 0);
      this.pass(
         RecoveredNiClass.OUTLINE,
         var1,
         views(this.mask, var2 == null ? this.mask : var2),
         1.0F / this.width,
         1.0F / this.height,
         f(this.module.outlineWidth),
         var4,
         rainbowTime(),
         f(this.module.rainbowSpeed),
         f(this.module.rainbowScale),
         this.height,
         f(this.module.saturation),
         var6,
         var3[0],
         var3[1],
         var3[2]
      );
   }

   private float time() {
      return (float)(System.currentTimeMillis() - this.shaderSessionStart) / 1000.0F;
   }

   private TextureTarget runBloom(TextureTarget var1, int var2) {
      var2 = Math.max(1, Math.min(this.bloom.length, var2));
      TextureTarget var3 = var1;

      for (int var4 = 0; var4 < var2; var4++) {
         if (this.bloom[var4] == null) {
            this.bloom[var4] = this.target("bloom_" + var4, false, Math.max(2, this.width >> var4 + 1), Math.max(2, this.height >> var4 + 1));
         }

         TextureTarget var5 = this.bloom[var4];
         float var6 = 1.0F + var4;
         this.pass(RecoveredNiClass.DOWN, var5, views(var3), var6, var6, 0.5F / var5.width, 0.5F / var5.height, var5.width, var5.height);
         var3 = var5;
      }

      for (int var11 = var2 - 1; var11 >= 1; var11--) {
         TextureTarget var12 = this.bloom[var11 - 1];
         float var13 = 1.0F + var11;
         this.pass(RecoveredNiClass.UP, var12, views(var3), var13, var13, 0.5F / var12.width, 0.5F / var12.height, var12.width, var12.height, 1.0F, 1.0F, 1.0F);
         var3 = var12;
      }

      return var3;
   }

   private void pass(RecoveredNiClass.Effect var1, RenderTarget var2, GpuTextureView[] var3, float... var4) {
      String[] var5 = var1.uniforms();
      if (var3.length != var1.samplers().length) {
         throw new IllegalArgumentException("Hands sampler count");
      }

      GpuBuffer var6 = null;
      if (var5.length > 0) {
         int var7 = var5.length * 16;
         var6 = this.uniforms.computeIfAbsent(var1, var1x -> RenderSystem.getDevice().createBuffer(() -> "injectdlc Hands uniforms", 136, var7));
         MemoryStack var8 = MemoryStack.stackPush();

         try {
            ByteBuffer var9 = var8.calloc(var7).order(ByteOrder.nativeOrder());
            int var10 = 0;

            for (int var11 = 0; var11 < var5.length; var11++) {
               String var12 = var5[var11].substring(0, var5[var11].indexOf(58));
               int var13 = var12.startsWith("vec") ? var12.charAt(3) - '0' : 1;

               for (int var14 = 0; var14 < var13; var14++) {
                  if (var12.equals("int")) {
                     var9.putInt(var11 * 16 + var14 * 4, (int)var4[var10++]);
                  } else {
                     var9.putFloat(var11 * 16 + var14 * 4, var4[var10++]);
                  }
               }
            }

            if (var10 != var4.length) {
               throw new IllegalArgumentException("Hands uniform count: " + var1.pipeline().getLocation());
            }

            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(var6.slice(), var9);
         } catch (Throwable var19) {
            if (var8 != null) {
               try {
                  var8.close();
               } catch (Throwable var17) {
                  var19.addSuppressed(var17);
               }
            }

            throw var19;
         }

         if (var8 != null) {
            var8.close();
         }
      }

      RenderPass var20 = RenderSystem.getDevice()
         .createCommandEncoder()
         .createRenderPass(() -> "injectdlc Hands " + var1.pipeline().getLocation(), var2.getColorTextureView(), Optional.empty());

      try {
         var20.setPipeline(var1.pipeline());
         if (var6 != null) {
            var20.setUniform("HandsData", var6);
         }

         for (int var21 = 0; var21 < var3.length; var21++) {
            int var22 = var1 != RecoveredNiClass.MASK && var3[var21] != this.mask.getColorTextureView() && var3[var21] != this.after.getColorTextureView()
               ? 0
               : 1;
            if (var1 == RecoveredNiClass.BLIT || var1 == RecoveredNiClass.ADD_BLIT) {
               var22 = 0;
            }

            var20.bindTexture(
               var1.samplers()[var21], var3[var21], RenderSystem.getSamplerCache().getClampToEdge(var22 != 0 ? FilterMode.NEAREST : FilterMode.LINEAR)
            );
         }

         var20.setVertexBuffer(0, RecoveredMrClass.buffer().slice());
         var20.draw(RecoveredMrClass.vertexCount(), 1, 0, 0);
      } catch (Throwable var171) {
         if (var20 != null) {
            try {
               var20.close();
            } catch (Throwable var15) {
               var171.addSuppressed(var15);
            }
         }

         throw var171;
      }

      if (var20 != null) {
         var20.close();
      }
   }

   private void renderFlames(RenderTarget var1, float[][] var2) {
      int var3;
      if (this.module.isFlameMode4()) {
         var3 = Math.min(7, Math.max(4, 3 + Math.round(f(this.module.flameBlur) * 0.33F)));
      } else if (this.module.isFlameMode1()) {
         var3 = Math.min(5, Math.max(3, (int)f(this.module.glowRadius) + 1));
      } else {
         var3 = Math.max(5, (int)f(this.module.glowRadius) + 1);
      }

      TextureTarget var4 = this.runBloom(this.mask, var3);
      if (this.module.isFlameMode4()) {
         this.clearFlameState();
         this.flameOuter(var1, var4, var2);
         if (f(this.module.flameRays) > 0.01F) {
            float[] var5 = mix(var2, 0.65F);
            this.pass(
               RecoveredNiClass.FLAME_4,
               var1,
               views(var4, this.mask, this.after),
               var5[0],
               var5[1],
               var5[2],
               this.width,
               this.height,
               f(this.module.flameRays),
               Math.max(1.0F, f(this.module.flameBlur)) / 12.0F,
               this.time(),
               this.module.glowColorModeIndex()
            );
         }
      } else if (this.module.isFlameMode3()) {
         this.flameMode3(var1, var4, var2);
      } else {
         this.flameOuter(var1, var4, var2);
         if (this.module.isFlameMode1()) {
            this.flameMode1(var1, var4, var2);
         }
      }
   }

   private static void destroy(TextureTarget var0) {
      if (var0 != null) {
         var0.destroyBuffers();
      }
   }

   private void flameMode1(RenderTarget var1, TextureTarget var2, float[][] var3) {
      this.ensureFlame(1, 2);
      long var4 = System.currentTimeMillis();
      float var6 = this.lastFlameTime > 0L ? (float)(var4 - this.lastFlameTime) / 1000.0F : 0.016666668F;
      this.lastFlameTime = var4;
      if (var6 <= 0.0F || var6 > 0.05F) {
         var6 = this.smoothDt;
      }

      var6 = Math.max(0.0069444445F, Math.min(0.016666668F, var6));
      this.smoothDt = this.smoothDt + (var6 - this.smoothDt) * 0.08F;
      var6 = this.smoothDt;
      float var7 = (float)(var4 % 100000L) / 1000.0F;
      float var8 = f(this.module.flameRise) * var6 * 0.22F;
      float var9 = (float)(Math.sin(var7 * 4.8F) - Math.sin((var7 - var6) * 4.8F)) * f(this.module.flameSway) * 0.42F;
      float var10 = 1.0F - (float)Math.exp(-var6 * 9.0F);
      this.smoothFlameRise = this.smoothFlameRise + (var8 - this.smoothFlameRise) * var10;
      this.smoothFlameSway = this.smoothFlameSway + (var9 - this.smoothFlameSway) * var10;
      Minecraft var11 = Minecraft.getInstance();
      int var12 = var11.player != null && var11.player.swinging ? 1 : 0;
      if (this.module.flameBurst.get() && var12 != 0 && !this.wasSwinging) {
         this.lastSwingMs = var4;
      }

      this.wasSwinging = var12 != 0;
      float var13 = Math.max(0.0F, 1.0F - (float)(var4 - this.lastSwingMs) / 1000.0F / 0.45F);
      this.smoothBurst = this.smoothBurst + (var13 - this.smoothBurst) * (1.0F - (float)Math.exp(-var6 * 6.0F));
      float var14 = f(this.module.flameFade) + this.smoothBurst * f(this.module.flameBurstPower) * 0.014F;
      clear(this.flameWrite);
      this.pass(
         RecoveredNiClass.FLAME_FADE,
         this.flameWrite,
         views(this.flameRead, var2),
         this.smoothFlameSway,
         this.smoothFlameRise,
         this.flameRead.width,
         this.flameRead.height,
         var14,
         var7,
         var6,
         f(this.module.flameTurb),
         f(this.module.flameFlicker)
      );
      this.flameOuter(this.flameWrite, var2, var3);
      this.pass(RecoveredNiClass.ADD_BLIT, var1, views(this.flameWrite));
      this.swapFlame();
   }

   private static float rainbowTime() {
      return (float)(System.currentTimeMillis() % 100000L) / 1000.0F;
   }

   public RecoveredNjClass(HandsModule var1) {
      this.lastSwingMs = -10000L;
      this.smoothDt = 0.016666668F;
      this.shaderSessionStart = System.currentTimeMillis();
      this.module = var1;
   }

   private static void clear(TextureTarget var0) {
      if (var0 != null) {
         RenderSystem.getDevice().createCommandEncoder().clearColorTexture(var0.getColorTexture(), new Vector4f());
      }
   }

   private static GpuTextureView[] views(RenderTarget var0, RenderTarget var1, boolean var2) {
      return new GpuTextureView[]{var0.getColorTextureView(), var1.getColorTextureView(), var0.getDepthTextureView(), var1.getDepthTextureView()};
   }

   private static float f(NumberSetting var0) {
      return var0.get().floatValue();
   }

   private boolean ready() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.module.isEnabled()
         && RenderSystem.tryGetDevice() != null
         && var1.player != null
         && var1.level != null
         && var1.gameRenderer != null
         && var1.options.getCameraType().isFirstPerson()) {
         RenderTarget var2 = var1.gameRenderer.mainRenderTarget();
         return var2 != null && var2.width > 0 && var2.height > 0 && var2.getColorTextureView() != null && var2.getDepthTextureView() != null;
      } else {
         return false;
      }
   }

   private void ensureTargets(RenderTarget var1) {
      if (this.before == null || var1.width != this.width || var1.height != this.height) {
         this.release();
         this.width = var1.width;
         this.height = var1.height;
         this.before = this.target("before", true, this.width, this.height);
         this.after = this.target("after", true, this.width, this.height);
         this.mask = this.target("mask", false, this.width, this.height);
      }
   }

   public void resetHistory() {
      this.capturing = false;
      this.clearFlameState();
      this.smoothDt = 0.016666668F;
      this.lastSwingMs = -10000L;
      this.wasSwinging = false;
   }

   private void renderGlow(RenderTarget var1, TextureTarget var2, float[][] var3) {
      float[] var4 = var3[0];
      float[] var5 = var3[1];
      this.pass(
         RecoveredNiClass.GLOW,
         var1,
         views(var2, this.mask, this.after),
         var4[0],
         var4[1],
         var4[2],
         var5[0],
         var5[1],
         var5[2],
         f(this.module.glowExposure),
         f(this.module.saturation),
         this.time(),
         Math.max(1.0F, f(this.module.glowRadius)) / 10.0F,
         f(this.module.glowRays),
         this.width,
         this.height,
         b(this.module.outerGlow.get()),
         this.module.glowColorModeIndex()
      );
   }

   private void flameMode3(RenderTarget var1, TextureTarget var2, float[][] var3) {
      this.ensureFlame(3, 1);
      long var4 = System.nanoTime();
      if (this.flameHistoryActive && var4 - this.lastTrailNanos > 120000000L) {
         this.clearFlameState();
      }

      this.lastTrailNanos = var4;
      this.flameHistoryActive = true;
      float var6 = 0.72F + 0.21999997F * Math.max(0.0F, Math.min(1.0F, f(this.module.flameTrail)));
      float var7 = 0.65F + f(this.module.flameSpeed) * 0.55F;
      float var8 = this.time() * f(this.module.flameSpeed);
      float var9 = Math.max(0.1F, f(this.module.flameAmount));
      clear(this.flameWrite);
      this.pass(
         RecoveredNiClass.FLAME_TRAIL,
         this.flameWrite,
         views(this.flameRead, var2),
         1.0F / this.flameWrite.width,
         1.0F / this.flameWrite.height,
         var6,
         var7,
         var8,
         0.08F * var9,
         var9
      );
      float var10 = Math.min(1.0F, f(this.module.flameIntensity) / 5.0F) * Math.min(2.0F, 0.55F + var9 * 0.45F);
      float[] var11 = mix(var3, 0.55F);
      this.pass(
         RecoveredNiClass.FLAME_3,
         var1,
         views(this.flameWrite, this.mask, this.after),
         var11[0],
         var11[1],
         var11[2],
         var10,
         this.width,
         this.height,
         var8,
         this.module.glowColorModeIndex()
      );
      this.swapFlame();
   }

   public void release() {
      this.resetHistory();
      destroy(this.before);
      destroy(this.after);
      destroy(this.mask);
      destroy(this.glassHalf);
      destroy(this.glassQuarter);
      destroy(this.glassBlur);
      destroy(this.flameRead);
      destroy(this.flameWrite);
      this.before = this.after = this.mask = this.glassHalf = this.glassQuarter = this.glassBlur = this.flameRead = this.flameWrite = null;

      for (int var1 = 0; var1 < this.bloom.length; var1++) {
         destroy(this.bloom[var1]);
         this.bloom[var1] = null;
      }

      for (GpuBuffer var2 : this.uniforms.values()) {
         var2.close();
      }

      this.uniforms.clear();
      this.width = this.height = this.historyMode = 0;
   }

   public void beforeHands() {
      this.capturing = false;
      if (this.ready()) {
         this.module.syncFlameGlow();
         RenderTarget var1 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
         this.ensureTargets(var1);
         this.copy(var1.getColorTexture(), this.before.getColorTexture());
         this.copy(var1.getDepthTexture(), this.before.getDepthTexture());
         this.capturing = true;
      }
   }

   private float[][] glowColors(float[] var1) {
      return this.module.glowColorModeIndex() == 0 ? new float[][]{{0.18F, 0.48F, 0.95F}, {0.55F, 0.92F, 1.0F}} : new float[][]{var1, var1};
   }

   private static float[] mix(float[][] var0, float var1) {
      return new float[]{
         var0[0][0] * (1.0F - var1) + var0[1][0] * var1, var0[0][1] * (1.0F - var1) + var0[1][1] * var1, var0[0][2] * (1.0F - var1) + var0[1][2] * var1
      };
   }

   private void ensureFlame(int var1, int var2) {
      if (this.flameRead == null || this.historyMode != var1) {
         destroy(this.flameRead);
         destroy(this.flameWrite);
         this.flameRead = this.target("history_read", false, Math.max(2, this.width / var2), Math.max(2, this.height / var2));
         this.flameWrite = this.target("history_write", false, Math.max(2, this.width / var2), Math.max(2, this.height / var2));
         this.historyMode = var1;
         this.clearFlameState();
      }
   }

   private void renderOverlay(RenderTarget var1, float[] var2) {
      float var3 = f(this.module.fillAlpha);
      if (this.module.mode.is("Заливка")) {
         if (var3 > 0.001F) {
            this.pass(
               RecoveredNiClass.FILL,
               var1,
               views(this.after, this.mask),
               var2[0],
               var2[1],
               var2[2],
               var3,
               f(this.module.shadingStrength),
               b(this.module.keepShading.get()),
               b(this.module.fillRainbow.get()),
               rainbowTime(),
               f(this.module.rainbowSpeed),
               f(this.module.rainbowScale),
               this.height
            );
         }
      } else if (this.module.mode.is("Стекло")) {
         TextureTarget var4 = this.before;
         if (f(this.module.glassBlur) > 0.001F) {
            var4 = this.blurGlass();
         }

         this.pass(RecoveredNiClass.GLASS, var1, views(var4, this.mask), var2[0], var2[1], var2[2], var3, b(this.module.glassMirror.get()));
      } else if (this.module.mode.is("Плазма")) {
         this.pass(RecoveredNiClass.PLASMA, var1, views(this.mask), var2[0], var2[1], var2[2], var3, this.time() * f(this.module.plasmaSpeed));
      } else if (this.module.mode.is("Шейдер")) {
         this.pass(
            RecoveredNiClass.SHADER,
            var1,
            views(this.after, this.mask),
            this.width,
            this.height,
            this.time(),
            f(this.module.shaderAlpha),
            f(this.module.shaderSpeed),
            var2[0],
            var2[1],
            var2[2],
            var2[0],
            var2[1],
            var2[2]
         );
      }
   }

   private TextureTarget target(String var1, boolean var2, int var3, int var4) {
      return new TextureTarget("skycore-leee-hands-" + var1, var3, var4, var2, RecoveredQmClass.EFFECT_FORMAT);
   }

   private void flameOuter(RenderTarget var1, TextureTarget var2, float[][] var3) {
      float[] var4 = var3[0];
      float[] var5 = var3[1];
      this.pass(
         RecoveredNiClass.FLAME_OUTER,
         var1,
         views(var2, this.mask, this.after),
         var4[0],
         var4[1],
         var4[2],
         var5[0],
         var5[1],
         var5[2],
         this.width,
         this.height,
         f(this.module.flameIntensity),
         f(this.module.saturation),
         this.time(),
         this.module.glowColorModeIndex()
      );
   }

   private TextureTarget blurGlass() {
      if (this.glassHalf == null) {
         this.glassHalf = this.target("glass_half", false, Math.max(1, this.width / 2), Math.max(1, this.height / 2));
         this.glassQuarter = this.target("glass_quarter", false, Math.max(1, this.width / 4), Math.max(1, this.height / 4));
         this.glassBlur = this.target("glass_full", false, this.width, this.height);
      }

      int var1 = Math.min(8, Math.max(1, Math.round(f(this.module.glassBlur) / 16.0F)));
      TextureTarget var2 = this.before;

      for (int var3 = 0; var3 < var1; var3++) {
         this.pass(RecoveredNiClass.BLIT, this.glassHalf, views(var2));
         this.pass(RecoveredNiClass.BLIT, this.glassQuarter, views(this.glassHalf));
         this.pass(RecoveredNiClass.BLIT, this.glassHalf, views(this.glassQuarter));
         this.pass(RecoveredNiClass.BLIT, this.glassBlur, views(this.glassHalf));
         var2 = this.glassBlur;
      }

      return this.glassBlur;
   }

   private static GpuTextureView[] views(RenderTarget... var0) {
      GpuTextureView[] var1 = new GpuTextureView[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = var0[var2].getColorTextureView();
      }

      return var1;
   }

   private void swapFlame() {
      TextureTarget var1 = this.flameRead;
      this.flameRead = this.flameWrite;
      this.flameWrite = var1;
   }

   private static float b(boolean var0) {
      return var0 ? 1.0F : 0.0F;
   }

   private static float[] rgb(int var0) {
      return new float[]{(var0 >>> 16 & 0xFF) / 255.0F, (var0 >>> 8 & 0xFF) / 255.0F, (var0 & 0xFF) / 255.0F};
   }

   private void copy(GpuTexture var1, GpuTexture var2) {
      RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(var1, var2, 0, 0, 0, 0, 0, this.width, this.height);
   }
}
