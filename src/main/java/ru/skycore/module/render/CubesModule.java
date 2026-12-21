package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredPwClass;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class CubesModule extends Module {
   private static final String GRAVITY = "Gravity Cubes";
   private final NumberSetting amount;
   private int sceneTicks;
   private final ColorSetting customColor;
   private static final String GLASS = "Holographic Glass";
   private final List<CubesModule.Particle> particles;
   public static final CubesModule INSTANCE = new CubesModule();
   private static final int MAX_PARTICLES = 100;
   private Vec3 anchor;
   private RecoveredPwClass.Style activeStyle;
   private Object lastLevel;
   private final ModeSetting style = this.add(new ModeSetting("Style", "Holographic Glass", "Holographic Glass", "Gravity Cubes"));
   private int nextParticleId;
   private final NumberSetting size;
   private static final long FADE_MS = 450L;
   private final ModeSetting colorMode;
   private final RecoveredPwClass renderer;

   private RecoveredPwClass.Style selectedStyle() {
      return this.style.is("Gravity Cubes") ? RecoveredPwClass.Style.GRAVITY : RecoveredPwClass.Style.GLASS;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         RecoveredPwClass.Style var2 = this.selectedStyle();
         if (var1.level != this.lastLevel || var2 != this.activeStyle) {
            this.particles.clear();
            this.activeStyle = var2;
            this.lastLevel = var1.level;
            this.sceneTicks = 0;
            this.nextParticleId = 0;
            this.anchor = this.sceneAnchor(var1, var2);
         }

         this.sceneTicks++;
         this.anchor = this.anchor.lerp(this.sceneAnchor(var1, var2), 0.22);
         long var3 = System.nanoTime();
         this.particles.removeIf(var2x -> var2x.expired(var3));
         int var5 = Math.min(100, this.amount.get().intValue());

         while (this.particles.size() > var5) {
            this.particles.remove(0);
         }

         for (CubesModule.Particle var7 : this.particles) {
            var7.tick(var1, var2, this.anchor, this.sceneTicks);
         }

         ThreadLocalRandom var12 = ThreadLocalRandom.current();
         int var13 = Math.min(3, var5 - this.particles.size());

         for (int var8 = 0; var8 < var13; var8++) {
            this.particles.add(this.spawn(var1, var2, var12, var3));
         }
      } else {
         this.reset();
      }
   }

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null && var1.level == this.lastLevel && this.activeStyle != null) {
            float var2 = Mth.clamp(var1.getDeltaTracker().getGameTimeDeltaPartialTick(true), 0.0F, 1.0F);
            long var3 = System.nanoTime();
            ArrayList var5 = new ArrayList(this.particles.size());

            for (CubesModule.Particle var7 : this.particles) {
               float var8 = var7.alpha(var3);
               if (!(var8 <= 0.0F)) {
                  var5.add(
                     new RecoveredPwClass.Cube(
                        var7.previous.lerp(var7.position, var2),
                        var7.previous,
                        var7.previousRotation.lerp(var7.rotation, var2),
                        var7.size * this.size.get().floatValue(),
                        var8,
                        var7.impact,
                        var7.id
                     )
                  );
               }
            }

            int var12 = this.colorMode.is("Custom") ? this.customColor.get() : SkycoreClient.themes().accent();
            this.renderer.render(var5, var12, this.activeStyle);
         }
      }
   }

   private CubesModule() {
      super("Cubes", "Holographic glass and gravity cubes", Category.RENDER);
      this.amount = this.add(new NumberSetting("Amount", 48.0, 1.0, 100.0, 1.0));
      this.size = this.add(new NumberSetting("Size", "Cube size multiplier", 1.0, 0.25, 3.0, 0.05, "x"));
      this.colorMode = this.add(new ModeSetting("Color", "Sync", "Sync", "Custom"));
      this.customColor = this.add(new ColorSetting("Custom Color", -1, false));
      this.particles = new ArrayList<>(100);
      this.renderer = new RecoveredPwClass();
      this.anchor = Vec3.ZERO;
      this.customColor.visibleWhen(() -> this.colorMode.is("Custom"));
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private Vec3 sceneAnchor(Minecraft var1, RecoveredPwClass.Style var2) {
      return var1.player.position().add(0.0, 1.4, 0.0);
   }

   private CubesModule.Particle spawn(Minecraft var1, RecoveredPwClass.Style var2, ThreadLocalRandom var3, long var4) {
      int var6 = this.nextParticleId++;
      Vec3 var7;
      Vec3 var8;
      long var9;
      float var11;
      if (var2 == RecoveredPwClass.Style.GRAVITY) {
         var7 = var1.player.position().add(var3.nextDouble(-10.0, 10.0), var3.nextDouble(2.0, 7.0), var3.nextDouble(-10.0, 10.0));
         var8 = new Vec3(var3.nextDouble(-0.06, 0.06), var3.nextDouble(-0.04, 0.06), var3.nextDouble(-0.06, 0.06));
         var9 = var3.nextLong(3000L, 6500L);
         var11 = (float)var3.nextDouble(0.17, 0.42);
      } else {
         var7 = var1.player.position().add(var3.nextDouble(-15.0, 15.0), var3.nextDouble(0.5, 5.5), var3.nextDouble(-15.0, 15.0));
         var8 = new Vec3(var3.nextDouble(-0.035, 0.035), var3.nextDouble(-0.008, 0.028), var3.nextDouble(-0.035, 0.035));
         var9 = var3.nextLong(3000L, 6000L);
         var11 = (float)var3.nextDouble(0.14, 0.38);
      }

      Vec3 var12 = new Vec3(var3.nextDouble(-0.04, 0.04), var3.nextDouble(-0.05, 0.05), var3.nextDouble(-0.04, 0.04));
      return new CubesModule.Particle(var6, var7, var8, var12, var11, var9, var4, var3.nextDouble(0.0, Math.PI * 2));
   }

   private void reset() {
      this.particles.clear();
      this.activeStyle = null;
      this.lastLevel = null;
      this.sceneTicks = 0;
      this.nextParticleId = 0;
   }

   public static final class Particle {
      private Vec3 previous;
      private final int id;
      private final float size;
      private Vec3 position;
      private final long birthNanos;
      private final double phase;
      private Vec3 velocity;
      private Vec3 rotation;
      private float impact;
      private Vec3 spin;
      private final long lifetimeMs;
      private Vec3 previousRotation = Vec3.ZERO;

      private static boolean nearbyLoaded(Minecraft var0, Vec3 var1, Vec3 var2) {
         BlockPos var3 = BlockPos.containing(var1);
         BlockPos var4 = BlockPos.containing(var2);
         return var0.level.hasChunk(var3.getX() >> 4, var3.getZ() >> 4) && var0.level.hasChunk(var4.getX() >> 4, var4.getZ() >> 4);
      }

      private void moveWithCollision(Minecraft var1, Vec3 var2, double var3) {
         Vec3 var5 = this.position.add(var2);
         if (nearbyLoaded(var1, this.position, var5)) {
            BlockHitResult var6 = var1.level.clip(new ClipContext(this.position, var5, Block.COLLIDER, Fluid.NONE, var1.player));
            if (var6.getType() == Type.BLOCK) {
               Vec3 var7 = var6.getDirection().getUnitVec3();
               this.velocity = this.velocity.subtract(var7.scale(2.0 * this.velocity.dot(var7))).scale(var3);
               this.position = var6.getLocation().add(var7.scale(Math.max(0.035, this.size * 0.5)));
               this.spin = this.spin.add(var7.scale(0.025));
               this.impact = Math.min(1.0F, (float)var2.length() * 7.0F + 0.26F);
               return;
            }
         }

         this.position = var5;
      }

      private Particle(int var1, Vec3 var2, Vec3 var3, Vec3 var4, float var5, long var6, long var8, double var10) {
         this.rotation = Vec3.ZERO;
         this.id = var1;
         this.position = this.previous = var2;
         this.velocity = var3;
         this.spin = var4;
         this.size = var5;
         this.lifetimeMs = var6;
         this.birthNanos = var8;
         this.phase = var10;
      }

      private void tick(Minecraft var1, RecoveredPwClass.Style var2, Vec3 var3, int var4) {
         this.previous = this.position;
         this.previousRotation = this.rotation;
         this.impact *= 0.67F;
         switch (var2) {
            case GLASS:
               this.floatTick(var1, var4);
               break;
            case GRAVITY:
               this.gravityTick(var1);
         }

         this.rotation = this.rotation.add(this.spin);
      }

      private void gravityTick(Minecraft var1) {
         this.velocity = this.velocity.add(0.0, -0.012, 0.0).scale(0.992);
         this.moveWithCollision(var1, this.velocity, 0.57);
         if (Math.abs(this.velocity.y) < 0.006) {
            this.velocity = new Vec3(this.velocity.x * 0.89, this.velocity.y, this.velocity.z * 0.89);
         }

         this.spin = this.spin.scale(0.995);
      }

      private void floatTick(Minecraft var1, int var2) {
         double var3 = var2 * 0.045 + this.phase;
         Vec3 var5 = new Vec3(Math.sin(var3 * 0.91) * 0.0028, Math.sin(var3 * 1.4) * 0.0012 + 5.0E-4, Math.cos(var3 * 0.73) * 0.0028);
         this.velocity = this.velocity.scale(0.985).add(var5);
         this.moveWithCollision(var1, this.velocity, 0.34);
         this.spin = this.spin.scale(0.996);
      }

      private float alpha(long var1) {
         long var3 = this.elapsed(var1);
         return var3 >= this.lifetimeMs ? 0.0F : Math.min(1.0F, Math.min((float)var3 / 450.0F, (float)(this.lifetimeMs - var3) / 450.0F));
      }

      private long elapsed(long var1) {
         return Math.max(0L, (var1 - this.birthNanos) / 1000000L);
      }

      private boolean expired(long var1) {
         return this.elapsed(var1) >= this.lifetimeMs;
      }
   }
}
