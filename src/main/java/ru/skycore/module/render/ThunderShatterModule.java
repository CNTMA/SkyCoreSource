package ru.skycore.module.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredPaClass;
import ru.skycore.recovered.RecoveredQkClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class ThunderShatterModule extends Module {
   private final NumberSetting duration;
   private static final int MAX_BURSTS = 4;
   private final List<ThunderShatterModule.Burst> bursts;
   private final RecoveredQkClass thunder;
   public static final ThunderShatterModule INSTANCE = new ThunderShatterModule();
   private final ModeSetting palette = this.add(new ModeSetting("Palette", "Gold", "Gold", "Custom"));
   private final BooleanSetting shockwaves;
   private final BooleanSetting trails;
   private final NumberSetting amount;
   private final NumberSetting force;
   private final BooleanSetting flash;
   private final BooleanSetting sparks;
   private static final double GRAVITY = 9.3;
   private final ColorSetting customColor = this.add(new ColorSetting("Glass Color", -11413, false));
   private static final double BODY_LIGHTNING_SECONDS = 1.0;

   private void drawBodyLightning(ThunderShatterModule.Burst var1, double var2, float var4, int var5, Minecraft var6) {
      if (!(var2 < 0.0)
         && !(var2 >= 1.0)
         && !var1.owner.isRemoved()
         && var1.owner.isAlive()
         && var1.owner.level() == var6.level
         && (var1.owner != var6.player || !var6.options.getCameraType().isFirstPerson())) {
         double var7 = smooth(var2 / 0.085);
         double var9 = 1.0 - smooth((var2 - 0.72) / 0.28);
         float var11 = (float)(var7 * var9);
         if (!(var11 < 0.005F)) {
            Player var12 = var1.owner;
            Vec3 var13 = RecoveredPaClass.interpolatedPosition(var12, var4);
            double var14 = Math.toRadians(var12.getYRot(var4));
            double var16 = Math.max(0.52, var12.getBbHeight());
            double var18 = Math.max(0.25, var12.getBbWidth() * 0.57 + 0.065);
            double var20 = var2 * Math.PI * 3.75 + var14;

            for (int var23 = 0; var23 < 3; var23++) {
               double var24 = var23 * Math.PI * 2.0 / 3.0;
               Vec3 var26 = null;

               for (int var27 = 0; var27 <= 23; var27++) {
                  double var28 = var27 / 23.0;
                  double var30 = var20 + var24 + var28 * Math.PI * 3.25 + 0.095 * Math.sin(var2 * 26.0 + var28 * 13.0 + var23);
                  double var32 = var18 + 0.028 * Math.sin(var28 * 24.0 - var2 * 19.0 + var23 * 2.0);
                  double var34 = 0.16 + (var16 - 0.3) * var28 + 0.027 * Math.sin(var30 * 2.0 + var2 * 13.0);
                  Vec3 var36 = var13.add(Math.cos(var30) * var32, var34, Math.sin(var30) * var32);
                  if (var26 != null) {
                     float var37 = (float)(smooth(var28 / 0.13) * (1.0 - smooth((var28 - 0.86) / 0.14)));
                     float var38 = var11 * var37 * (var23 == 0 ? 0.95F : 0.73F);
                     this.thunder
                        .bolt(
                           var26,
                           var36,
                           var23 == 0 ? 0.082 : 0.069,
                           var1.seed + var23 * 43.7 + var27 * 1.79,
                           var38,
                           var23 == 1 && var27 % 4 == 0 ? -1307 : var5
                        );
                     if (var27 > 3 && var27 < 20 && (var27 + var23 * 3) % 7 == 0) {
                        Vec3 var39 = var36.add(Math.cos(var30) * 0.115, 0.09 + 0.035 * Math.sin(var2 * 20.0 + var27), Math.sin(var30) * 0.115);
                        this.thunder.bolt(var36, var39, 0.045, var1.seed + 207.0 + var27 * 12.0 + var23, var38 * 0.52F, -1307);
                     }
                  }

                  var26 = var36;
               }
            }
         }
      }
   }

   public void onEntityEvent(ClientboundEntityEventPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && var2.level != null
         && var2.player != null
         && var1.getEventId() == 35
         && var1.getEntity(var2.level) instanceof Player var4
         && !(var4.distanceToSqr(var2.player) > 4096.0)) {
         long var5 = System.nanoTime();
         Random var7 = new Random(var5 ^ var4.getUUID().getLeastSignificantBits());
         Vec3 var8 = var4.position().add(0.0, var4.getBbHeight() * 0.53, 0.0);
         int var9 = this.amount.get().intValue();
         ArrayList var10 = new ArrayList(var9);

         for (int var11 = 0; var11 < var9; var11++) {
            double var12 = (var11 + var7.nextDouble() * 0.38) * Math.PI * 2.0 / var9;
            Vec3 var14 = new Vec3(Math.cos(var12), 0.0, Math.sin(var12));
            Vec3 var15 = var14.scale((0.7 + var7.nextDouble() * 0.65) * this.force.get()).add(0.0, (0.35 + var7.nextDouble() * 0.78) * this.force.get(), 0.0);
            var10.add(
               new ThunderShatterModule.Shard(
                  var8.add(var14.scale(0.1 + var7.nextDouble() * 0.11)), var15, var12, 0.043 + var7.nextDouble() * 0.035, 3.0 + var7.nextDouble() * 5.0
               )
            );
         }

         if (this.bursts.size() >= 4) {
            this.bursts.remove(0);
         }

         this.bursts.add(new ThunderShatterModule.Burst(var4, var8, var5, var10, new ArrayList<>(), var7));
      }
   }

   @Override
   public void onDisable() {
      this.bursts.clear();
      this.thunder.release();
   }

   private static int alpha(int var0, double var1) {
      return (int)Math.round(clamp(var1) * 255.0) << 24 | var0 & 16777215;
   }

   public void renderWorld() {
      if (this.isEnabled() && !this.bursts.isEmpty()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null && var1.player != null) {
            long var2 = System.nanoTime();
            double var4 = this.duration.get() * 1000000.0;
            int var6 = this.palette.is("Custom") ? this.customColor.get() : -11413;
            RecoveredQlClass.beginFrame();
            this.thunder.beginFrame();
            float var7 = Mth.clamp(var1.getDeltaTracker().getGameTimeDeltaPartialTick(true), 0.0F, 1.0F);

            for (int var8 = this.bursts.size() - 1; var8 >= 0; var8--) {
               ThunderShatterModule.Burst var9 = this.bursts.get(var8);
               double var10 = (var2 - var9.started) / var4;
               if (var10 >= 1.0) {
                  this.bursts.remove(var8);
               } else if (!(var9.center.distanceToSqr(var1.player.position()) > 4900.0)) {
                  double var12 = Math.max(0.0, Math.min(0.05, (var2 - var9.lastFrame) / 1.0E9));
                  var9.lastFrame = var2;
                  this.advance(var9, var12, var2, var1);
                  this.drawBurst(var9, var10, var2, var6);
                  if (this.shockwaves.get()) {
                     this.drawBodyLightning(var9, (var2 - var9.started) / 1.0E9, var7, var6, var1);
                  }
               }
            }

            RecoveredQlClass.endFrame();
            this.thunder.render(var2);
         } else {
            this.bursts.clear();
         }
      }
   }

   private static double easeOut(double var0) {
      var0 = clamp(var0);
      return 1.0 - Math.pow(1.0 - var0, 3.0);
   }

   private static double smooth(double var0) {
      var0 = clamp(var0);
      return var0 * var0 * (3.0 - 2.0 * var0);
   }

   private void drawBurst(ThunderShatterModule.Burst var1, double var2, long var4, int var6) {
      double var7 = this.force.get();
      float var9 = (float)Math.max(0.0, 1.0 - smooth(var2 / 0.46));
      short var10 = -1307;
      if (this.flash.get() && var2 < 0.18) {
         float var11 = (float)(Math.sin(Math.PI * var2 / 0.18) * 0.88);
         double var12 = (0.18 + easeOut(var2 / 0.18) * 0.83) * var7;

         for (int var14 = 0; var14 < 8; var14++) {
            double var15 = var14 / 8.0 * Math.PI * 2.0 + 0.13;
            Vec3 var17 = var1.center.add(Math.cos(var15) * var12, Math.sin(var15 * 2.0) * var12 * 0.3, Math.sin(var15) * var12);
            this.thunder.bolt(var1.center, var17, 0.11, var1.seed + var14 * 11.7, var11, var14 % 3 == 0 ? var10 : var6);
         }

         double var35 = Math.sin(Math.PI * var2 / 0.18);

         for (int var16 = 0; var16 < 5; var16++) {
            double var38 = var16 * Math.PI * 2.0 / 5.0;
            Vec3 var19 = new Vec3(Math.cos(var38) * var12 * 0.42, 0.0, Math.sin(var38) * var12 * 0.42);
            RecoveredQlClass.addFacet(
               var1.center.add(0.0, var12 * 0.45, 0.0),
               var1.center.add(var19),
               var1.center.add(var19.scale(0.5)).add(0.0, -var12 * 0.25, 0.0),
               alpha(var10, 0.1 * var35)
            );
         }
      }

      if (var2 < 0.43) {
         for (int var27 = 0; var27 < var1.shards.size(); var27++) {
            ThunderShatterModule.Shard var30 = var1.shards.get(var27);
            if (var30.landedAt == 0L) {
               if ((var27 & 1) == 0) {
                  this.thunder.bolt(var1.center, var30.position, 0.072, var30.seed * 31.0 + var1.seed, var9 * 0.66F, var6);
               }

               if (var27 % 3 == 0 && var27 + 1 < var1.shards.size()) {
                  ThunderShatterModule.Shard var13 = var1.shards.get(var27 + 1);
                  if (var13.landedAt == 0L) {
                     this.thunder.bolt(var30.position, var13.position, 0.052, var30.seed * 17.0, var9 * 0.43F, var10);
                  }
               }
            }
         }
      }

      for (ThunderShatterModule.Shard var31 : var1.shards) {
         double var33 = var31.landedAt == 0L ? 0.0 : (var4 - var31.landedAt) / 1.0E9;
         double var36 = var31.landedAt == 0L ? smooth(var2 / 0.08) * (1.0 - smooth((var2 - 0.62) / 0.38)) : 1.0 - smooth(var33 / 0.24);
         if (!(var36 <= 0.001)) {
            Vec3 var39 = var31.landedAt == 0L && var31.velocity.lengthSqr() > 0.01
               ? var31.velocity.normalize()
               : new Vec3(Math.cos(var31.angle), 0.15, Math.sin(var31.angle)).normalize();
            Vec3 var18 = new Vec3(-Math.sin(var31.angle), 0.0, Math.cos(var31.angle));
            Vec3 var41 = var31.position.add(var39.scale(var31.size * 1.9));
            Vec3 var20 = var31.position.add(var18.scale(var31.size * 0.16));
            Vec3 var21 = var31.position.subtract(var18.scale(var31.size * 0.16));
            this.thunder.glass(var41, var20, var21, var6, (float)var36);
            if (this.trails.get() && var31.landedAt == 0L) {
               this.thunder.bolt(var31.position, var31.position.subtract(var39.scale(var31.size * 1.5)), 0.024, var31.seed * 23.3, (float)(var36 * 0.52), var6);
            }

            if (this.sparks.get() && var31.landedAt != 0L && var33 < 0.18) {
               float var22 = (float)((1.0 - smooth(var33 / 0.18)) * 0.78);

               for (int var23 = 0; var23 < 3; var23++) {
                  double var24 = var31.angle + var23 * Math.PI * 2.0 / 3.0;
                  Vec3 var26 = var31.position.add(Math.cos(var24) * 0.16, 0.025 + var23 * 0.016, Math.sin(var24) * 0.16);
                  this.thunder.bolt(var31.position.add(0.0, 0.018, 0.0), var26, 0.044, var31.seed * 40.0 + var23 * 9.0, var22, var23 == 0 ? var10 : var6);
               }
            }
         }
      }

      if (this.sparks.get()) {
         for (ThunderShatterModule.Dust var32 : var1.dust) {
            double var34 = (var4 - var32.started) / (var32.life * 1.0E9);
            double var37 = 1.0 - smooth(var34);
            double var40 = 0.009 + 0.017 * (1.0 - var34);
            RecoveredQlClass.addBeam(var32.position.add(0.0, var40, 0.0), var32.position.add(0.0, -var40, 0.0), 0.0013, alpha(var6, 0.62 * var37));
         }
      }
   }

   private static double clamp(double var0) {
      return Math.max(0.0, Math.min(1.0, var0));
   }

   private ThunderShatterModule() {
      super("Thunder Shatter", "Electric lightning and prismatic glass burst from a totem pop", Category.RENDER);
      this.amount = this.add(new NumberSetting("Shards", "", 14.0, 6.0, 26.0, 1.0, ""));
      this.duration = this.add(new NumberSetting("Duration", "", 1550.0, 1000.0, 2700.0, 50.0, " ms"));
      this.force = this.add(new NumberSetting("Burst Power", "", 1.0, 0.5, 1.7, 0.1, "x"));
      this.flash = this.add(new BooleanSetting("Flash", true));
      this.shockwaves = this.add(new BooleanSetting("Shockwaves", true));
      this.trails = this.add(new BooleanSetting("Glass Trails", true));
      this.sparks = this.add(new BooleanSetting("Ground Scatter", true));
      this.bursts = new ArrayList<>();
      this.thunder = new RecoveredQkClass();
      this.customColor.visibleWhen(() -> this.palette.is("Custom"));
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.bursts.clear());
   }

   private void advance(ThunderShatterModule.Burst var1, double var2, long var4, Minecraft var6) {
      for (ThunderShatterModule.Shard var8 : var1.shards) {
         if (var8.landedAt == 0L) {
            Vec3 var9 = var8.velocity.add(0.0, -9.3 * var2, 0.0);
            Vec3 var10 = var8.position.add(var9.scale(var2));
            if (var9.y < 0.0) {
               BlockHitResult var11 = var6.level.clip(new ClipContext(var8.position, var10.add(0.0, -0.025, 0.0), Block.COLLIDER, Fluid.NONE, var6.player));
               if (var11.getType() == Type.BLOCK && var11.getDirection() == Direction.UP) {
                  var8.position = var11.getLocation().add(0.0, 0.014, 0.0);
                  var8.velocity = Vec3.ZERO;
                  var8.landedAt = var4;
                  if (this.sparks.get() && var1.dust.size() < 100) {
                     for (int var12 = 0; var12 < 3; var12++) {
                        double var13 = var8.angle + (var12 - 1) * 1.5 + var1.random.nextDouble() * 0.5;
                        Vec3 var15 = new Vec3(Math.cos(var13) * 0.35, 0.22 + var1.random.nextDouble() * 0.4, Math.sin(var13) * 0.35);
                        var1.dust.add(new ThunderShatterModule.Dust(var8.position, var15, var4, 0.34 + var1.random.nextDouble() * 0.24));
                     }
                  }
                  continue;
               }
            }

            var8.position = var10;
            var8.velocity = var9.scale(0.997);
            var8.angle = var8.angle + var8.spin * var2;
         }
      }

      for (ThunderShatterModule.Dust var18 : var1.dust) {
         if (!(var4 - var18.started > var18.life * 1.0E9)) {
            Vec3 var19 = var18.velocity.add(0.0, -6.696000000000001 * var2, 0.0);
            Vec3 var20 = var18.position.add(var19.scale(var2));
            if (var19.y < 0.0) {
               BlockHitResult var21 = var6.level.clip(new ClipContext(var18.position, var20.add(0.0, -0.015, 0.0), Block.COLLIDER, Fluid.NONE, var6.player));
               if (var21.getType() == Type.BLOCK && var21.getDirection() == Direction.UP) {
                  var20 = var21.getLocation().add(0.0, 0.009, 0.0);
                  var19 = new Vec3(var19.x * 0.58, -var19.y * 0.13, var19.z * 0.58);
               }
            }

            var18.position = var20;
            var18.velocity = var19;
         }
      }

      var1.dust.removeIf(var2x -> var4 - var2x.started > var2x.life * 1.0E9);
   }

   public static final class Burst {
      public final Random random;
      public final long started;
      public final Vec3 center;
      public final double seed;
      public final List<ThunderShatterModule.Shard> shards;
      public final Player owner;
      public final List<ThunderShatterModule.Dust> dust;
      public long lastFrame;

      public Burst(Player var1, Vec3 var2, long var3, List<ThunderShatterModule.Shard> var5, List<ThunderShatterModule.Dust> var6, Random var7) {
         this.owner = var1;
         this.center = var2;
         this.started = var3;
         this.lastFrame = var3;
         this.shards = var5;
         this.dust = var6;
         this.random = var7;
         this.seed = var7.nextDouble() * 1000.0;
      }
   }

   public static final class Dust {
      public final double life;
      public final long started;
      public Vec3 velocity;
      public Vec3 position;

      public Dust(Vec3 var1, Vec3 var2, long var3, double var5) {
         this.position = var1;
         this.velocity = var2;
         this.started = var3;
         this.life = var5;
      }
   }

   public static final class Shard {
      public final double spin;
      public Vec3 velocity;
      public final float seed;
      public final double size;
      public long landedAt;
      public double angle;
      public Vec3 position;

      public Shard(Vec3 var1, Vec3 var2, double var3, double var5, double var7) {
         this.position = var1;
         this.velocity = var2;
         this.angle = var3;
         this.size = var5;
         this.spin = var7;
         this.seed = (float)(var3 * 1.319 + var5 * 23.47);
      }
   }
}
