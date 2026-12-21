package ru.skycore.recovered;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import ru.skycore.module.render.TargetESPModule;

public final class RecoveredPeClass implements AutoCloseable {
   private boolean closed;
   private static RecoveredPeClass current;
   private long sampleNanos;
   private final LivingEntity player;
   private float controlledPartial;
   private final Set<RecoveredPgClass> particles;
   private final String frozenEffect;
   private final boolean freeze;
   private boolean clockWarmed;
   private final Matrix4f projection;
   private EntityRenderState entityState;
   private boolean warming;
   private boolean controlledClock;
   private float scale;
   private final TargetESPModule effects = new TargetESPModule();
   private long clockBaseMillis;
   private final Matrix4f view;
   private long clockBaseNanos;
   private final TargetESPModule settings;
   private long sampleMillis;

   public static long nowNanos() {
      return active() && (current.controlledClock || current.freeze && current.frozenEffect != null) ? current.sampleNanos : System.nanoTime();
   }

   public static EntityRenderState entityState(EntityRenderState var0) {
      return active() ? current.entityState : var0;
   }

   public void render(GuiEntityRenderState var1, int var2) {
      this.renderInternal(var1, var2, -1.0F);
   }

   public static Matrix4f view(Matrix4f var0) {
      return active() ? new Matrix4f(current.view) : var0;
   }

   public static Vec3 cameraPosition(Vec3 var0) {
      return active() ? Vec3.ZERO : var0;
   }

   public static GpuTextureView colorTarget() {
      if (active()) {
         return RenderSystem.outputColorTextureOverride;
      }

      RenderTarget var0 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      return var0 != null ? var0.getColorTextureView() : null;
   }

   public static float size(float var0) {
      return active() ? var0 * current.scale : var0;
   }

   public static boolean active() {
      return current != null;
   }

   public static float tickDelta(float var0) {
      return active() && current.controlledClock ? current.controlledPartial : var0;
   }

   private void renderInternal(GuiEntityRenderState var1, int var2, float var3) {
      if (!this.closed && var1.renderState() == this.entityState) {
         int var4 = (var1.x1() - var1.x0()) * var2;
         int var5 = (var1.y1() - var1.y0()) * var2;
         this.scale = var1.scale() * var2;
         this.view
            .identity()
            .translate(var4 / 2.0F, var5 / 2.0F, 0.0F)
            .scale(this.scale, this.scale, -this.scale)
            .translate(var1.translation())
            .rotate(var1.rotation());
         Projection var6 = new Projection();
         var6.setupOrtho(-1000.0F, 1000.0F, var4, var5, true);
         var6.getMatrix(this.projection);
         current = this;
         int var7 = this.player.tickCount;
         this.controlledClock = var3 >= 0.0F;

         try {
            if (this.controlledClock) {
               if (!this.clockWarmed) {
                  this.clockBaseMillis = System.currentTimeMillis();
                  this.clockBaseNanos = System.nanoTime();
                  this.sampleClock(0.0F);
                  this.effects.resetPreview();
                  this.warming = true;

                  for (int var8 = 0; var8 < 40; var8++) {
                     this.sampleClock(var8 * 0.05F);
                     this.effects.renderPreview(this.settings, this.player, this.frozenEffect);
                  }

                  this.clockWarmed = true;
                  this.warming = false;
               }

               this.sampleClock(2.0F + var3);
               this.effects.renderPreview(this.settings, this.player, this.frozenEffect);
            } else if (this.freeze && this.frozenEffect != null) {
               long var17 = System.currentTimeMillis();
               long var10 = System.nanoTime();
               this.sampleMillis = var17;
               this.sampleNanos = var10;
               this.effects.resetPreview();

               for (int var12 = 0; var12 < 40; var12++) {
                  this.sampleMillis = var17 + var12 * 50L;
                  this.sampleNanos = var10 + var12 * 50000000L;
                  this.warming = var12 < 39;
                  this.effects.renderPreview(this.settings, this.player, this.frozenEffect);
               }
            } else {
               this.effects.renderPreview(this.settings, this.player, this.frozenEffect);
            }
         } finally {
            this.player.tickCount = var7;
            this.warming = false;
            this.controlledClock = false;
            current = null;
         }
      }
   }

   private void sampleClock(float var1) {
      this.sampleMillis = this.clockBaseMillis + (long)(var1 * 1000.0);
      this.sampleNanos = this.clockBaseNanos + (long)(var1 * 1.0E9);
      float var2 = var1 * 20.0F;
      this.player.tickCount = (int)var2;
      this.controlledPartial = var2 - this.player.tickCount;
   }

   public void renderAt(GuiEntityRenderState var1, int var2, float var3) {
      this.renderInternal(var1, var2, Math.max(0.0F, var3));
   }

   public RecoveredPeClass(TargetESPModule var1, LivingEntity var2, String var3, boolean var4) {
      this.particles = new HashSet<>();
      this.view = new Matrix4f();
      this.projection = new Matrix4f();
      this.settings = var1;
      this.player = var2;
      this.frozenEffect = var3;
      this.freeze = var4;
   }

   public void bind(EntityRenderState var1) {
      this.entityState = var1;
   }

   public static void track(RecoveredPgClass var0) {
      if (active()) {
         current.particles.add(var0);
      }
   }

   public static boolean skipDrawing() {
      return active() && current.warming;
   }

   public static long nowMillis() {
      return active() && (current.controlledClock || current.freeze && current.frozenEffect != null) ? current.sampleMillis : System.currentTimeMillis();
   }

   public static GpuTextureView depthTarget() {
      if (active()) {
         return RenderSystem.outputDepthTextureOverride;
      }

      RenderTarget var0 = Minecraft.getInstance().gameRenderer.mainRenderTarget();
      return var0 != null ? var0.getDepthTextureView() : null;
   }

   public RecoveredPeClass(TargetESPModule var1, LivingEntity var2) {
      this(var1, var2, null);
   }

   public static Matrix4f billboard(Vec3 var0, double var1, float var3) {
      Vector3f var4 = current.view.transformPosition((float)var0.x, (float)(var0.y + var1), (float)var0.z, new Vector3f());
      return new Matrix4f().translation(var4).scale(current.scale).rotateZ((float)Math.toRadians(var3));
   }

   public static Matrix4f projection(Matrix4f var0) {
      return active() ? new Matrix4f(current.projection) : var0;
   }

   @Override
   public void close() {
      this.closed = true;
      this.entityState = null;
      this.effects.releasePreview();
      this.particles.forEach(RecoveredPgClass::release);
      this.particles.clear();
   }

   public RecoveredPeClass(TargetESPModule var1, LivingEntity var2, String var3) {
      this(var1, var2, var3, var3 != null);
   }
}
