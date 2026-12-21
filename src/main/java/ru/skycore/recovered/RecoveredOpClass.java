package ru.skycore.recovered;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class RecoveredOpClass {
   private static final Random RNG = new Random();
   private static long lastBiteTime = 0L;
   private final RecoveredPgClass glowRenderer;
   private final RecoveredOlClass appear = new RecoveredOlClass(650L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
   private GpuBuffer uniformBuffer;
   private boolean animationTarget;
   private static final int SKULL_COUNT = 3;
   private final List<RecoveredPgClass.Sprite> glowSprites;
   private long lastFrameNanos;
   private int dissolvedTargetId;
   private final RecoveredPcClass deathDissolve;
   private final RecoveredOlClass inner = new RecoveredOlClass(850L, RecoveredOlClass.Easing.EASE_IN_OUT_QUAD);
   private static int biteSkullIndex = 0;
   private static final int UNIFORM_SIZE = new Std140SizeCalculator().putVec4().get();
   private float clock;
   private static final BindGroupLayout LAYOUT = BindGroupLayout.builder()
      .withSampler("BloomSampler")
      .withUniform("WorldParticleUniforms", UniformType.UNIFORM_BUFFER)
      .build();
   private static final int SEAL_PARTICLES = 16;
   private final RecoveredPqClass gpu;
   private LivingEntity lastTarget;
   private static final RenderPipeline ALPHA_THROUGH_WALLS = RenderPipeline.builder(new Snippet[0])
      .withLocation(Identifier.parse("skycore:pipeline/world/deadhead_alpha"))
      .withVertexShader(Identifier.parse("skycore:core/world_particle"))
      .withFragmentShader(Identifier.parse("skycore:core/world_particle"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(LAYOUT)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(Optional.empty())
      .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
      .withCull(false)
      .build();

   public RecoveredOpClass() {
      this.glowRenderer = new RecoveredPgClass();
      this.deathDissolve = new RecoveredPcClass();
      this.glowSprites = new ArrayList<>(120);
      this.gpu = new RecoveredPqClass("Skycore 3D Deadhead Vertices");
      this.dissolvedTargetId = Integer.MIN_VALUE;
   }

   public void reset() {
      this.lastTarget = null;
      this.dissolvedTargetId = Integer.MIN_VALUE;
      this.animationTarget = false;
      this.lastFrameNanos = 0L;
      this.clock = 0.0F;
      this.glowSprites.clear();
      this.deathDissolve.clear();
      this.appear.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_OUT_EXPO);
      this.inner.animate(0.0F, 0.0F, 0L, RecoveredOlClass.Easing.EASE_IN_OUT_QUAD);
   }

   private static int darken(int var0, float var1) {
      int var2 = var0 >> 24 & 0xFF;
      int var3 = (int)((var0 >> 16 & 0xFF) * var1);
      int var4 = (int)((var0 >> 8 & 0xFF) * var1);
      int var5 = (int)((var0 & 0xFF) * var1);
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   private static Vec3 rotateOffset(Vec3 var0, float var1, float var2, float var3, float var4) {
      float var5 = Mth.cos(var4);
      float var6 = Mth.sin(var4);
      double var7 = var1 * var5 - var3 * var6;
      double var9 = var1 * var6 + var3 * var5;
      return var0.add(var7, var2, var9);
   }

   private void updateAnimations(boolean var1) {
      if (var1 != this.animationTarget) {
         this.animationTarget = var1;
         float var2 = var1 ? 1.0F : 0.0F;
         this.appear
            .animate(this.appear.getValue(), var2, var1 ? 650L : 450L, var1 ? RecoveredOlClass.Easing.EASE_OUT_EXPO : RecoveredOlClass.Easing.EASE_OUT_QUAD);
         this.inner
            .animate(this.inner.getValue(), var2, var1 ? 850L : 500L, var1 ? RecoveredOlClass.Easing.EASE_IN_OUT_QUAD : RecoveredOlClass.Easing.EASE_OUT_QUAD);
      }
   }

   private static int lighten(int var0, float var1) {
      int var2 = var0 >> 24 & 0xFF;
      int var3 = Math.min(255, (int)((var0 >> 16 & 0xFF) * var1));
      int var4 = Math.min(255, (int)((var0 >> 8 & 0xFF) * var1));
      int var5 = Math.min(255, (int)((var0 & 0xFF) * var1));
      return var2 << 24 | var3 << 16 | var4 << 8 | var5;
   }

   public void release() {
      this.reset();
      this.gpu.close();
      if (this.uniformBuffer != null) {
         this.uniformBuffer.close();
         this.uniformBuffer = null;
      }
   }

   private static boolean dead(LivingEntity var0) {
      return var0 != null && (var0.isDeadOrDying() || var0.deathTime > 0 || var0.getHealth() <= 0.0F);
   }

   private static int packARGB(int var0, int var1, int var2, int var3) {
      return var0 << 24 | var1 << 16 | var2 << 8 | var3;
   }

   private void ensureUniform(float var1) {
      GpuDevice var2 = RenderSystem.getDevice();
      if (this.uniformBuffer == null) {
         this.uniformBuffer = var2.createBuffer(() -> "Skycore 3D Deadhead UBO", 136, UNIFORM_SIZE);
      }

      MemoryStack var3 = MemoryStack.stackPush();

      try {
         ByteBuffer var4 = Std140Builder.onStack(var3, UNIFORM_SIZE).putVec4(var1, 0.0F, 0.0F, 0.0F).get();
         var2.createCommandEncoder().writeToBuffer(this.uniformBuffer.slice(), var4);
      } catch (Throwable var10) {
         if (var3 != null) {
            try {
               var3.close();
            } catch (Throwable var9) {
               var10.addSuppressed(var9);
            }
         }

         throw var10;
      }

      if (var3 != null) {
         var3.close();
      }
   }

   public static void triggerBite() {
      lastBiteTime = RecoveredPeClass.nowMillis();
      biteSkullIndex = RNG.nextInt(3);
   }

   public static RenderPipeline pipeline() {
      return ALPHA_THROUGH_WALLS;
   }

   private void render3DMesh(Minecraft var1, List<RecoveredOpClass.Quad3D> var2, Vec3 var3, Matrix4f var4) {
      if (!RecoveredPeClass.skipDrawing() && !var2.isEmpty() && var1.level != null) {
         RenderTarget var5 = var1.gameRenderer.mainRenderTarget();
         GpuTextureView var6 = RecoveredPeClass.active() ? RecoveredPeClass.colorTarget() : (var5 != null ? var5.getColorTextureView() : null);
         if (var6 != null) {
            AbstractTexture var7 = var1.getTextureManager().getTexture(RecoveredPfClass.BLOOM);
            GpuTextureView var8 = var7 != null ? var7.getTextureView() : null;
            if (var8 != null) {
               try (RecoveredPlClass var9 = RecoveredPlClass.build(
                     var2.size() * 6 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize(),
                     PrimitiveTopology.TRIANGLES,
                     DefaultVertexFormat.POSITION_TEX_COLOR,
                     var3xx -> {
                        for (RecoveredOpClass.Quad3D var5x : var2) {
                           Vector4f var6x = RecoveredPaClass.toViewSpace(var5x.p0, var3, var4);
                           Vector4f var7x = RecoveredPaClass.toViewSpace(var5x.p1, var3, var4);
                           Vector4f var8x = RecoveredPaClass.toViewSpace(var5x.p2, var3, var4);
                           Vector4f var9x = RecoveredPaClass.toViewSpace(var5x.p3, var3, var4);
                           var3xx.addVertex(var6x.x, var6x.y, var6x.z).setUv(0.0F, 0.0F).setColor(var5x.color);
                           var3xx.addVertex(var7x.x, var7x.y, var7x.z).setUv(1.0F, 0.0F).setColor(var5x.color);
                           var3xx.addVertex(var8x.x, var8x.y, var8x.z).setUv(1.0F, 1.0F).setColor(var5x.color);
                           var3xx.addVertex(var6x.x, var6x.y, var6x.z).setUv(0.0F, 0.0F).setColor(var5x.color);
                           var3xx.addVertex(var8x.x, var8x.y, var8x.z).setUv(1.0F, 1.0F).setColor(var5x.color);
                           var3xx.addVertex(var9x.x, var9x.y, var9x.z).setUv(0.0F, 1.0F).setColor(var5x.color);
                        }
                     }
                  )) {
                  if (var9 != null) {
                     MeshData var10 = var9.mesh();
                     int var11 = var10.drawState().vertexCount();
                     int var12 = var10.vertexBuffer().remaining();
                     GpuBuffer var13 = this.gpu.upload(var10);
                     this.ensureUniform(1.0F);
                     GpuSampler var14 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
                     RenderPass var15 = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(() -> "Skycore 3D Deadhead Pass", var6, Optional.empty());

                     try {
                        var15.setPipeline(ALPHA_THROUGH_WALLS);
                        var15.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
                        var15.setUniform("WorldParticleUniforms", this.uniformBuffer);
                        var15.bindTexture("BloomSampler", var8, var14);
                        var15.setVertexBuffer(0, var13.slice(0L, var12));
                        var15.draw(var11, 1, 0, 0);
                        return;
                     } finally {
                        var15.close();
                     }
                  }
               }

               return;
            }
         }
      }
   }

   public void render(LivingEntity var1, float var2, int var3) {
      long var4 = RecoveredPeClass.nowNanos();
      long var6 = RecoveredPeClass.nowMillis();
      float var8 = this.lastFrameNanos == 0L ? 0.016F : Math.min(0.1F, (float)(var4 - this.lastFrameNanos) / 1.0E9F);
      this.lastFrameNanos = var4;
      byte var9 = (byte)(valid(var1) ? 1 : 0);
      if (var9 != 0) {
         this.lastTarget = var1;
         if (var1.getId() == this.dissolvedTargetId) {
            this.dissolvedTargetId = Integer.MIN_VALUE;
         }
      }

      if (dead(this.lastTarget) && this.lastTarget.getId() != this.dissolvedTargetId) {
         this.deathDissolve.burst(this.glowSprites, this.lastTarget, var3, var6);
         this.dissolvedTargetId = this.lastTarget.getId();
         var9 = 0;
      }

      this.updateAnimations(var9 != 0);
      float var10 = this.appear.getValue();
      float var11 = this.inner.getValue();
      if (this.lastTarget != null && !(var10 <= 0.01F) && !(var11 <= 0.001F)) {
         this.clock += var8 * 1000.0F;
         float var12 = this.clock / 1000.0F;
         Vec3 var13 = RecoveredPaClass.interpolatedPosition(this.lastTarget, var2);
         float var14 = Math.min(0.95F, var11 * 1.6F) * var10;
         int var15 = RecoveredOwClass.blend(var3, this.lastTarget, 1.0F);
         int var16 = RecoveredPmClass.lerp(var15, -16711800, 0.4F);
         this.glowSprites.clear();
         float var17 = (0.85F + 0.12F * Mth.sin(var12 * 3.0F)) * var11;

         for (int var18 = 0; var18 < 16; var18++) {
            float var19 = var12 * 1.8F + (float)(var18 * Math.PI * 2.0 / 16.0);
            this.glowSprites
               .add(
                  new RecoveredPgClass.Sprite(
                     new Vec3(var13.x + var17 * Mth.sin(var19), var13.y + 0.05 + 0.03 * Mth.sin(var12 * 4.0F + var18), var13.z + var17 * Mth.cos(var19)),
                     0.08F * var11,
                     RecoveredPmClass.multiplyAlpha(var16, var14 * 0.45F)
                  )
               );
         }

         long var42 = var6 - lastBiteTime;
         float var20 = var42 >= 0L && var42 <= 380L ? (float)var42 / 380.0F : -1.0F;
         Vec3 var21 = var13.add(0.0, this.lastTarget.getBbHeight() * 0.55, 0.0);
         Minecraft var22 = Minecraft.getInstance();
         Camera var23 = var22.gameRenderer.mainCamera();
         Vec3 var24 = RecoveredPeClass.cameraPosition(var23.position());
         Matrix4f var25 = RecoveredPaClass.cameraViewPose(var23);
         ArrayList var26 = new ArrayList(180);
         float var27 = 1.85F * (0.8F + 0.2F * var11);

         for (int var28 = 0; var28 < 3; var28++) {
            float var29 = (float)(var28 * Math.PI * 2.0 / 3.0);
            float var30 = var12 * 2.2F + var29;
            double var31 = 0.4 * Mth.sin(var12 * 3.6F + var29 * 1.4F);
            Vec3 var33 = new Vec3(var13.x + var27 * Mth.sin(var30), var13.y + this.lastTarget.getBbHeight() * 0.52 + var31, var13.z + var27 * Mth.cos(var30));
            float var34 = 1.56F * var11;
            float var35 = 0.0F;
            float var36 = -var30 + (float) (Math.PI / 2);
            if (var20 >= 0.0F && var28 == biteSkullIndex) {
               float var37 = (float)Math.sin(var20 * Math.PI);
               var33 = var33.lerp(var21, var37 * 0.88);
               var34 *= 1.0F + var37 * 0.6F;
               var35 = 0.18F * var37;
               if (var20 >= 0.35F && var20 <= 0.65F) {
                  for (int var38 = 0; var38 < 4; var38++) {
                     this.glowSprites
                        .add(
                           new RecoveredPgClass.Sprite(
                              var21.add((RNG.nextFloat() - 0.5) * 0.4, (RNG.nextFloat() - 0.5) * 0.4, (RNG.nextFloat() - 0.5) * 0.4),
                              0.12F * var11,
                              RecoveredPmClass.multiplyAlpha(-16711800, var14)
                           )
                        );
                  }
               }
            }

            for (int var43 = 1; var43 <= 8; var43++) {
               float var45 = var30 - var43 * 0.08F;
               double var39 = 0.4 * Mth.sin(var12 * 3.6F + var29 * 1.4F - var43 * 0.1F);
               float var41 = var14 * (1.0F - var43 / 8.0F) * 0.35F;
               if (var41 > 0.005F) {
                  this.glowSprites
                     .add(
                        new RecoveredPgClass.Sprite(
                           new Vec3(var13.x + var27 * Mth.sin(var45), var13.y + this.lastTarget.getBbHeight() * 0.52 + var39, var13.z + var27 * Mth.cos(var45)),
                           var34 * (1.0F - var43 * 0.04F),
                           RecoveredPmClass.multiplyAlpha(var16, var41)
                        )
                     );
               }
            }

            int var44 = packARGB((int)(var14 * 230.0F), 215, 255, 225);
            int var46 = packARGB((int)(var14 * 240.0F), 10, 20, 15);
            int var47 = packARGB((int)(var14 * 240.0F), 245, 255, 250);
            add3DBox(var26, var33, var34 * 0.32F, var34 * 0.28F, var34 * 0.32F, 0.0F, var34 * 0.1F, 0.0F, var36, var44);
            add3DBox(var26, var33, var34 * 0.24F, var34 * 0.14F, var34 * 0.18F, 0.0F, -var34 * 0.08F, var34 * 0.12F, var36, var44);
            add3DBox(var26, var33, var34 * 0.08F, var34 * 0.08F, var34 * 0.05F, -var34 * 0.08F, var34 * 0.1F, var34 * 0.14F, var36, var46);
            add3DBox(var26, var33, var34 * 0.08F, var34 * 0.08F, var34 * 0.05F, var34 * 0.08F, var34 * 0.1F, var34 * 0.14F, var36, var46);
            add3DBox(var26, var33, var34 * 0.05F, var34 * 0.06F, var34 * 0.04F, 0.0F, var34 * 0.01F, var34 * 0.15F, var36, var46);
            add3DBox(var26, var33, var34 * 0.22F, var34 * 0.1F, var34 * 0.24F, 0.0F, -var34 * (0.2F + var35), var34 * 0.06F, var36, var44);
            add3DBox(var26, var33, var34 * 0.18F, var34 * 0.04F, var34 * 0.02F, 0.0F, -var34 * 0.14F, var34 * 0.2F, var36, var47);
            add3DBox(var26, var33, var34 * 0.16F, var34 * 0.04F, var34 * 0.02F, 0.0F, -var34 * (0.16F + var35), var34 * 0.17F, var36, var47);
            Vec3 var40 = rotateOffset(var33, -var34 * 0.08F, var34 * 0.1F, var34 * 0.16F, var36);
            Vec3 var48 = rotateOffset(var33, var34 * 0.08F, var34 * 0.1F, var34 * 0.16F, var36);
            this.glowSprites.add(new RecoveredPgClass.Sprite(var40, var34 * 0.18F, RecoveredPmClass.multiplyAlpha(-16711732, var14 * 0.9F)));
            this.glowSprites.add(new RecoveredPgClass.Sprite(var48, var34 * 0.18F, RecoveredPmClass.multiplyAlpha(-16711732, var14 * 0.9F)));
         }

         this.render3DMesh(var22, var26, var24, var25);
         this.glowRenderer.render(this.glowSprites, 1.0F, true, true);
         this.deathDissolve.render(var8, var6);
      } else {
         if (var9 == 0 && var10 <= 0.01F) {
            this.lastTarget = null;
            this.glowSprites.clear();
         }

         this.deathDissolve.render(var8, var6);
      }
   }

   private static void add3DBox(
      List<RecoveredOpClass.Quad3D> var0, Vec3 var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9
   ) {
      float var10 = var2 * 0.5F;
      float var11 = var3 * 0.5F;
      float var12 = var4 * 0.5F;
      Vec3[] var13 = new Vec3[]{
         rotateOffset(var1, var5 - var10, var6 - var11, var7 - var12, var8),
         rotateOffset(var1, var5 + var10, var6 - var11, var7 - var12, var8),
         rotateOffset(var1, var5 + var10, var6 + var11, var7 - var12, var8),
         rotateOffset(var1, var5 - var10, var6 + var11, var7 - var12, var8),
         rotateOffset(var1, var5 - var10, var6 - var11, var7 + var12, var8),
         rotateOffset(var1, var5 + var10, var6 - var11, var7 + var12, var8),
         rotateOffset(var1, var5 + var10, var6 + var11, var7 + var12, var8),
         rotateOffset(var1, var5 - var10, var6 + var11, var7 + var12, var8)
      };
      var0.add(new RecoveredOpClass.Quad3D(var13[4], var13[5], var13[6], var13[7], var9));
      var0.add(new RecoveredOpClass.Quad3D(var13[1], var13[0], var13[3], var13[2], darken(var9, 0.8F)));
      var0.add(new RecoveredOpClass.Quad3D(var13[3], var13[2], var13[6], var13[7], lighten(var9, 1.15F)));
      var0.add(new RecoveredOpClass.Quad3D(var13[4], var13[5], var13[1], var13[0], darken(var9, 0.65F)));
      var0.add(new RecoveredOpClass.Quad3D(var13[5], var13[1], var13[2], var13[6], darken(var9, 0.88F)));
      var0.add(new RecoveredOpClass.Quad3D(var13[0], var13[4], var13[7], var13[3], darken(var9, 0.88F)));
   }

   private static boolean valid(LivingEntity var0) {
      return var0 != null && var0.isAlive() && !var0.isRemoved();
   }

   public record Quad3D(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, int color) {
      public Quad3D {
      }
   }
}
