package ru.skycore.module.render;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQoClass;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class FireFlyModule extends Module {
   private final NumberSetting count = this.add(new NumberSetting("Count", 20.0, 5.0, 120.0, 1.0));
   private final NumberSetting size;
   public static final FireFlyModule INSTANCE = new FireFlyModule();
   private final List<FireFlyModule.Particle> particles;
   private long lastFrame;
   private static final long FADE_NANOS = 500000000L;
   private final List<RecoveredQoClass.Sprite> sprites;
   private static final double HISTORY_INTERVAL = 0.045;
   private final NumberSetting trailLength;
   private Object level;
   private final RecoveredQoClass renderer;
   private final ModeSetting color;
   private static final Identifier GLOW = Identifier.parse("skycore:icons/world_render/glow.png");
   private final NumberSetting speed = this.add(new NumberSetting("Speed", 0.15, 0.05, 0.5, 0.05));
   private final NumberSetting radius;
   private final NumberSetting headGlowSize;
   private static final int HISTORY_CAPACITY = 200;
   private final ColorSetting custom;
   private static final Identifier BLOOM = Identifier.parse("skycore:icons/world_render/bloom.png");
   private final NumberSetting headGlowOpacity;

   public void renderWorld() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.level != null && this.level == var1.level) {
            long var2 = System.nanoTime();
            double var4 = this.lastFrame == 0L ? 0.0 : Math.max(0.0, Math.min(0.065, (var2 - this.lastFrame) / 1.0E9));
            this.lastFrame = var2;
            this.sprites.clear();
            Vec3 var6 = var1.gameRenderer.mainCamera().position();
            int var7 = (this.color.is("Custom") ? this.custom.get() : SkycoreClient.themes().accent()) & 16777215;
            float var8 = this.size.get().floatValue();
            float var9 = this.headGlowSize.get().floatValue();
            float var10 = this.headGlowOpacity.get().floatValue() / 100.0F;
            int var11 = Math.max(5, Math.min(200, this.trailLength.get().intValue() * 2));

            for (FireFlyModule.Particle var13 : this.particles) {
               double var14 = (var2 - var13.born) / 1.0E9;
               double var16 = Math.sin(var14 * var13.turnRate + var13.phase) * 1.12 + Math.sin(var14 * 0.67 + var13.phase * 1.5) * 0.34;
               var13.heading += var16 * var4;
               var13.pitch = Math.max(-0.32, Math.min(0.32, var13.pitch + Math.sin(var14 * 1.1 + var13.phase) * 0.17 * var4));
               double var18 = this.speed.get() * 20.0 * var13.speedFactor;
               Vec3 var20 = new Vec3(
                     Math.cos(var13.heading) * Math.cos(var13.pitch), Math.sin(var13.pitch) * 0.5, Math.sin(var13.heading) * Math.cos(var13.pitch)
                  )
                  .scale(var18 * var4);
               Vec3 var21 = var13.pos;
               double var22 = Math.sin(var14 * var13.swimFrequency + var13.phase) * var13.swimAmplitude;
               double var24 = var22 - var13.lastSwimOffset;
               var13.lastSwimOffset = var22;
               Vec3 var26 = new Vec3(-Math.sin(var13.heading), 0.0, Math.cos(var13.heading));
               var13.pos = var13.pos.add(var20).add(var26.scale(var24));
               var13.sinceSample += var4;
               if (var13.sinceSample >= 0.045) {
                  int var27 = Math.min(4, (int)(var13.sinceSample / 0.045));

                  for (int var28 = 1; var28 <= var27; var28++) {
                     var13.history.addLast(var21.lerp(var13.pos, (double)var28 / var27));
                  }

                  var13.sinceSample -= var27 * 0.045;
               }

               while (var13.history.size() > 200) {
                  var13.history.removeFirst();
               }

               if (!(var13.pos.distanceToSqr(var6) > 4900.0)) {
                  long var36 = var2 - var13.born;
                  float var29 = Math.max(0.0F, Math.min(1.0F, Math.min((float)var36 / 5.0E8F, (float)(var13.lifetime - var36) / 5.0E8F)));
                  if (!(var29 <= 0.0F)) {
                     int var30 = Math.max(0, var13.history.size() - var11);
                     int var31 = var13.history.size() - var30;
                     int var32 = 0;
                     Vec3 var33 = null;

                     for (Vec3 var35 : var13.history) {
                        if (var30 > 0) {
                           var30--;
                        } else {
                           if (var33 != null) {
                              this.emitTrailSegment(var33, var35, (var32 - 1.0) / Math.max(1, var31), (double)var32 / Math.max(1, var31), var8, var7, var29);
                           }

                           var33 = var35;
                           var32++;
                        }
                     }

                     if (var33 != null) {
                        this.emitTrailSegment(var33, var13.pos, (var32 - 1.0) / Math.max(1, var31), 1.0, var8, var7, var29);
                     }

                     double var37 = (0.94 + 0.06 * Math.sin(var14 * 1.7 + var13.phase)) * var29;
                     this.sprites.add(new RecoveredQoClass.Sprite(BLOOM, var13.pos, 0.34F * var8 * var9, 0.0F, rgba(var7, (int)(38.0F * var10 * var37))));
                     this.sprites.add(new RecoveredQoClass.Sprite(BLOOM, var13.pos, 0.19F * var8 * var9, 0.0F, rgba(var7, (int)(102.0F * var10 * var37))));
                     this.sprites.add(new RecoveredQoClass.Sprite(BLOOM, var13.pos, 0.085F * var8, 0.0F, rgba(var7, (int)(217.0 * var37))));
                     this.sprites.add(new RecoveredQoClass.Sprite(BLOOM, var13.pos, 0.032F * var8, 0.0F, rgba(16777215, (int)(255.0 * var37))));
                  }
               }
            }

            this.renderer.render(this.sprites, true);
         }
      }
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private static int rgba(int var0, int var1) {
      return Math.max(0, Math.min(255, var1)) << 24 | var0;
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   private void emitTrailSegment(Vec3 var1, Vec3 var2, double var3, double var5, float var7, int var8, float var9) {
      double var10 = var1.distanceTo(var2);
      if (!(var10 < 1.0E-5) && !(var10 > 2.0)) {
         int var12 = Math.max(1, Math.min(10, (int)Math.ceil(var10 / 0.045)));

         for (int var13 = 1; var13 <= var12; var13++) {
            double var14 = (double)var13 / var12;
            double var16 = var3 + (var5 - var3) * var14;
            double var18 = var16 * var16;
            float var20 = var7 * (float)(0.045 + 0.085 * var16);
            this.sprites.add(new RecoveredQoClass.Sprite(BLOOM, var1.lerp(var2, var14), var20, 0.0F, rgba(var8, (int)(90.0 * var18 * var9))));
         }
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         if (this.level != var1.level) {
            this.reset();
            this.level = var1.level;
         }

         long var2 = System.nanoTime();
         this.particles.removeIf(var2xx -> var2 - var2xx.born >= var2xx.lifetime);
         int var4 = this.count.get().intValue();

         while (this.particles.size() > var4) {
            this.particles.remove(0);
         }

         if (this.particles.size() < var4) {
            ThreadLocalRandom var5 = ThreadLocalRandom.current();
            double var6 = this.radius.get();
            double var8 = var5.nextDouble(Math.PI * 2);
            Vec3 var10 = var1.player.position().add(var5.nextDouble(-var6, var6), var5.nextDouble(0.0, 5.0), var5.nextDouble(-var6, var6));
            this.particles
               .add(
                  new FireFlyModule.Particle(
                     var10,
                     var8,
                     var5.nextDouble(-0.24, 0.24),
                     var5.nextDouble(Math.PI * 2),
                     var5.nextDouble(0.8, 1.7),
                     var5.nextDouble(0.65, 1.2),
                     var2,
                     var5.nextLong(1500000000L, 4501000000L)
                  )
               );
         }
      } else {
         this.reset();
      }
   }

   private FireFlyModule() {
      super("FireFly", "Freely drifting fireflies with smooth glowing trails", Category.RENDER);
      this.size = this.add(new NumberSetting("Size", 1.0, 0.25, 3.0, 0.05));
      this.headGlowSize = this.add(new NumberSetting("Head Glow Size", 1.0, 0.1, 4.0, 0.05));
      this.headGlowOpacity = this.add(new NumberSetting("Head Glow Opacity", 55.0, 0.0, 100.0, 5.0));
      this.radius = this.add(new NumberSetting("Spawn Radius", 25.0, 10.0, 50.0, 5.0));
      this.trailLength = this.add(new NumberSetting("Trail Length", 35.0, 5.0, 80.0, 5.0));
      this.color = this.add(new ModeSetting("Color", "Sync", "Sync", "Custom"));
      this.custom = this.add(new ColorSetting("Custom Color", -13728, false));
      this.particles = new ArrayList<>();
      this.sprites = new ArrayList<>();
      this.renderer = new RecoveredQoClass();
      this.custom.visibleWhen(() -> this.color.is("Custom"));
   }

   private void reset() {
      this.particles.clear();
      this.sprites.clear();
      this.level = null;
      this.lastFrame = 0L;
   }

   public static final class Particle {
      public final double swimAmplitude;
      public double pitch;
      public final ArrayDeque<Vec3> history = new ArrayDeque<>();
      public double heading;
      public Vec3 pos;
      public double lastSwimOffset;
      public final double phase;
      public final double speedFactor;
      public final double swimFrequency;
      public final long lifetime;
      public final long born;
      public final double turnRate;
      public double sinceSample;

      public Particle(Vec3 var1, double var2, double var4, double var6, double var8, double var10, long var12, long var14) {
         this.lifetime = var14;
         this.pos = var1;
         this.heading = var2;
         this.pitch = var4;
         this.phase = var6;
         this.turnRate = var8;
         this.speedFactor = var10;
         this.swimFrequency = 5.0 + var8 * 1.4;
         this.swimAmplitude = 0.1 + 0.05 * var10;
         this.lastSwimOffset = Math.sin(var6) * this.swimAmplitude;
         this.born = var12;
         this.history.add(var1);
      }
   }
}
