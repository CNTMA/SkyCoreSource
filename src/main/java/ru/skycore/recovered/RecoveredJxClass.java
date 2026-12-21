package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RecoveredJxClass {
   private final RecoveredQoClass renderer = new RecoveredQoClass();
   private static volatile boolean autumnEnabled;
   public static final RecoveredJxClass INSTANCE = new RecoveredJxClass();
   private int ticks;
   private Vec3 wake;
   private final ArrayList<RecoveredQoClass.WorldQuad> leafQuads;
   private final ArrayList<RecoveredJxClass.Leaf> leaves;
   private static volatile int snowLayers = 1;
   private final ArrayList<RecoveredJxClass.Flake> flakes = new ArrayList<>();
   private final ArrayList<RecoveredQoClass.Sprite> sprites;
   private static final Identifier SNOW = Identifier.parse("skycore:icons/world_render/glow.png");
   private Vec3 targetWind;
   private static volatile boolean snowEnabled;
   private static final Identifier LEAF = Identifier.parse("minecraft:textures/particle/leaf_3.png");
   private Vec3 lastStep;
   private Vec3 previousPlayer;
   private Vec3 wind;
   private int windTicks;
   private Object world;

   private void reload(Minecraft var1) {
      if (var1.level != null) {
         var1.levelExtractor.allChanged();
      }
   }

   public static double visualSnowLift(Entity var0, double var1, double var3, double var5) {
      if (snowEnabled && var0 != null && (var0 instanceof LivingEntity || var0 instanceof ItemEntity)) {
         Level var7 = var0.level();
         BlockPos var8 = BlockPos.containing(var1, var3 - 0.376, var5);
         BlockState var9 = var7.getBlockState(var8);
         if (var9.isAir() || var9.canBeReplaced() || var9.is(Blocks.SNOW) || var9.is(Blocks.SNOW_BLOCK) || !var9.getFluidState().isEmpty()) {
            return 0.0;
         } else if (!(var9.getBlock() instanceof LeavesBlock) && !var9.isFaceSturdy(var7, var8, Direction.UP)) {
            return 0.0;
         } else {
            BlockState var10 = var7.getBlockState(var8.above());
            if (var10.isAir() || var10.canBeReplaced() && var10.getFluidState().isEmpty()) {
               double var11 = var3 - (var8.getY() + 1.0);
               double var13 = snowLayersFor(var8.above()) * 0.125;
               return !(var11 < -0.02) && !(var11 > var13) ? Math.max(0.0, var13 - var11) : 0.0;
            } else {
               return 0.0;
            }
         }
      } else {
         return 0.0;
      }
   }

   private RecoveredJxClass() {
      this.leaves = new ArrayList<>();
      this.leafQuads = new ArrayList<>();
      this.sprites = new ArrayList<>();
      this.wind = Vec3.ZERO;
      this.targetWind = Vec3.ZERO;
      this.wake = Vec3.ZERO;
   }

   private void tickLeaves(Minecraft var1) {
      if (var1.player != null) {
         Vec3 var2 = var1.player.position();
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         if (--this.windTicks <= 0) {
            this.windTicks = var3.nextInt(50, 130);
            double var4 = var3.nextDouble(Math.PI * 2);
            this.targetWind = new Vec3(Math.cos(var4) * 0.075, 0.0, Math.sin(var4) * 0.075);
         }

         this.wind = this.wind.lerp(this.targetWind, 0.035);
         Iterator<RecoveredJxClass.Leaf> var17 = this.leaves.iterator();

         while (var17.hasNext()) {
            RecoveredJxClass.Leaf var5 = var17.next();
            var5.prev = var5.pos;
            var5.age++;
            if (!(var5.pos.distanceToSqr(var2) > 1764.0) && var5.age <= 500 && (var5.land < 0 || var5.age - var5.land < 40)) {
               if (var5.land < 0) {
                  double var6 = Math.sin(var5.age * 0.11 + var5.phase);
                  var5.vel = var5.vel
                     .lerp(
                        new Vec3(
                           this.wind.x + var6 * 0.025,
                           -0.065 + Math.sin(var5.age * 0.17 + var5.phase) * 0.018,
                           this.wind.z + Math.cos(var5.age * 0.09 + var5.phase) * 0.02
                        ),
                        0.09
                     );
                  Vec3 var8 = var5.pos.add(var5.vel);
                  BlockPos var9 = BlockPos.containing(var8);
                  if (!var1.level.hasChunkAt(var9)) {
                     var17.remove();
                  } else {
                     VoxelShape var10 = var1.level.getBlockState(var9).getCollisionShape(var1.level, var9);
                     if (!var10.isEmpty() && var5.vel.y < 0.0) {
                        double var11 = var9.getY() + var10.max(Axis.Y);
                        if (var5.pos.y >= var11 - 0.04 && var8.y <= var11) {
                           var5.pos = new Vec3(var8.x, var11 + 0.024, var8.z);
                           var5.land = var5.age;
                           continue;
                        }
                     }

                     var5.pos = var8;
                  }
               }
            } else {
               var17.remove();
            }
         }

         for (int var18 = 0; var18 < 1 && this.leaves.size() < 80; var18++) {
            double var19 = var3.nextDouble(Math.PI * 2);
            double var7 = Math.sqrt(var3.nextDouble()) * 20.0;
            double var20 = var2.x + Math.cos(var19) * var7 - this.wind.x * 25.0;
            double var21 = var2.z + Math.sin(var19) * var7 - this.wind.z * 25.0;
            BlockPos var13 = BlockPos.containing(var20, var2.y, var21);
            if (var1.level.hasChunkAt(var13)) {
               double var14 = Math.max(var2.y + 9.0, var1.level.getHeight(Types.MOTION_BLOCKING, var13.getX(), var13.getZ()) + 2) + var3.nextDouble(0.0, 7.0);
               if (!(var14 > var2.y + 26.0)) {
                  int var16 = switch (var3.nextInt(5)) {
                     case 0 -> 11355174;
                     case 1 -> 13728297;
                     case 2 -> 15116869;
                     case 3 -> 8860962;
                     default -> 12671784;
                  };
                  this.leaves
                     .add(
                        new RecoveredJxClass.Leaf(
                           new Vec3(var20, var14, var21),
                           new Vec3(this.wind.x, -0.045, this.wind.z),
                           var3.nextFloat() * 6.283F,
                           (float)var3.nextDouble(0.055, 0.105),
                           var3.nextFloat() * 6.283F,
                           (float)var3.nextDouble(-0.09, 0.09),
                           var16
                        )
                     );
               }
            }
         }
      }
   }

   private static Vec3 leafPoint(Vec3 var0, Quaternionf var1, float var2, float var3, float var4) {
      Vector3f var5 = var1.transform(new Vector3f(var2, var3, var4));
      return var0.add(var5.x, var5.y, var5.z);
   }

   public static int snowLayersFor(BlockPos var0) {
      double var1 = 0.52
         + 0.23 * Math.sin(var0.getX() * 0.29 + var0.getZ() * 0.13)
         + 0.18 * Math.cos(var0.getZ() * 0.32 - var0.getX() * 0.11)
         + 0.07 * Math.sin((var0.getX() - var0.getZ()) * 0.57);
      return var1 > 0.86 ? 3 : (var1 > 0.67 ? 2 : 1);
   }

   private void renderLeaves(Minecraft var1) {
      float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
      this.leafQuads.clear();
      Vec3 var3 = var1.gameRenderer.mainCamera().position();

      for (RecoveredJxClass.Leaf var5 : this.leaves) {
         Vec3 var6 = var5.prev.lerp(var5.pos, var2);
         if (!(var3.distanceToSqr(var6) < 0.1)) {
            float var7 = var5.age + var2;
            float var8 = var5.land < 0 ? 0.0F : Math.clamp((var7 - var5.land) / 8.0F, 0.0F, 1.0F);
            float var9 = Math.min(1.0F, var7 / 12.0F)
               * (var5.land < 0 ? Math.clamp((500.0F - var7) / 25.0F, 0.0F, 1.0F) : 1.0F - Math.clamp((var7 - var5.land - 8.0F) / 32.0F, 0.0F, 1.0F));
            if (!(var9 <= 0.0F)) {
               float var10 = var5.yaw + var5.spin * (var5.land < 0 ? var7 : var5.land);
               float var11 = (float)Math.sin(var7 * 0.12 + var5.phase) * 0.95F;
               float var12 = var7 * var5.spin * 0.7F;
               Quaternionf var13 = new Quaternionf().rotateY(var10).rotateX(var11 * (1.0F - var8)).rotateZ(var12 * (1.0F - var8));
               float var14 = var5.size * (0.8F + 0.2F * var9);
               int var15 = (int)(255.0F * var9) << 24 | var5.color;
               Vec3 var16 = leafPoint(var6, var13, -var14, 0.0F, -var14 * 0.65F);
               Vec3 var17 = leafPoint(var6, var13, var14, 0.0F, -var14 * 0.65F);
               Vec3 var18 = leafPoint(var6, var13, var14, 0.0F, var14 * 0.65F);
               Vec3 var19 = leafPoint(var6, var13, -var14, 0.0F, var14 * 0.65F);
               this.leafQuads.add(new RecoveredQoClass.WorldQuad(LEAF, var16, var17, var18, var19, 0.0F, 1.0F, var15, 15728880));
            }
         }
      }

      this.renderer.renderQuads(this.leafQuads);
   }

   public void onSupportBroken(BlockPos var1, BlockState var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (snowEnabled
         && var3.level == this.world
         && var3.player != null
         && !(var3.player.position().distanceToSqr(Vec3.atCenterOf(var1)) > 1024.0)
         && !var2.is(Blocks.SNOW)
         && !var2.is(Blocks.SNOW_BLOCK)
         && var2.getFluidState().isEmpty()
         && var2.isFaceSturdy(var3.level, var1, Direction.UP)) {
         BlockPos var4 = var1.above();
         BlockState var5 = var3.level.getBlockState(var4);
         if (var5.isAir() || var5.canBeReplaced() && var5.getFluidState().isEmpty() && var5.getCollisionShape(var3.level, var4).isEmpty()) {
            ThreadLocalRandom var6 = ThreadLocalRandom.current();
            BlockParticleOption var7 = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState());

            for (int var8 = 0; var8 < 16; var8++) {
               double var9 = var1.getX() + var6.nextDouble(0.08, 0.92);
               double var11 = var1.getZ() + var6.nextDouble(0.08, 0.92);
               var3.level
                  .addParticle(
                     var7,
                     var9,
                     var1.getY() + 1.08 + var6.nextDouble(0.025),
                     var11,
                     this.wind.x * 0.3 + var6.nextDouble(-0.025, 0.025),
                     var6.nextDouble(-0.07, -0.015),
                     this.wind.z * 0.3 + var6.nextDouble(-0.025, 0.025)
                  );
            }

            for (int var16 = 0; var16 < 6 && this.flakes.size() < 1860; var16++) {
               this.flakes
                  .add(
                     new RecoveredJxClass.Flake(
                        new Vec3(var1.getX() + var6.nextDouble(0.1, 0.9), var1.getY() + 1.1, var1.getZ() + var6.nextDouble(0.1, 0.9)),
                        new Vec3(this.wind.x * 0.4 + var6.nextDouble(-0.02, 0.02), -0.025, this.wind.z * 0.4 + var6.nextDouble(-0.02, 0.02)),
                        0.019F,
                        var6.nextFloat() * 360.0F,
                        true
                     )
                  );
            }
         }
      }
   }

   public void renderWorld() {
      if (autumnEnabled) {
         Minecraft var11 = Minecraft.getInstance();
         if (var11.level == this.world && var11.player != null) {
            this.renderLeaves(var11);
         }
      } else if (snowEnabled) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level == this.world && var1.player != null) {
            float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            Vec3 var3 = var1.gameRenderer.mainCamera().position();
            this.sprites.clear();

            for (RecoveredJxClass.Flake var5 : this.flakes) {
               Vec3 var6 = var5.prev.lerp(var5.pos, var2);
               if (!(var3.distanceToSqr(var6) < 0.12)) {
                  int var7 = (int)(
                     165.0
                        * Math.min(1.0, (var5.age + var2) / 14.0)
                        * Math.min(1.0, var3.distanceToSqr(var6) / 2.0)
                        * Math.min(1.0, (var5.powder ? 35 - var5.age : 340 - var5.age) / 18.0)
                  );
                  this.sprites.add(new RecoveredQoClass.Sprite(SNOW, var6, var5.size, var5.angle + var5.age * 1.1F, var7 << 24 | 16777215));
               }
            }

            this.renderer.render(this.sprites, true);
         }
      }
   }

   public static boolean snowEnabled() {
      return snowEnabled;
   }

   public void stop() {
      int var1 = !snowEnabled && !autumnEnabled ? 0 : 1;
      autumnEnabled = false;
      snowEnabled = false;
      this.world = null;
      this.flakes.clear();
      this.leaves.clear();
      this.leafQuads.clear();
      this.sprites.clear();
      this.lastStep = null;
      if (var1 != 0) {
         this.reload(Minecraft.getInstance());
      }
   }

   public static boolean autumnEnabled() {
      return autumnEnabled;
   }

   public void tick(boolean var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (!var1 && !var2) {
         this.stop();
      } else {
         int var4 = var3.level != null && var3.level.dimension().identifier().getPath().equals("overworld") ? 1 : 0;
         if (this.world != var3.level || snowEnabled != (var4 != 0 && var1) || autumnEnabled != (var4 != 0 && var2)) {
            this.syncWorld(var3, var1, var2);
         }

         if (autumnEnabled) {
            this.tickLeaves(var3);
         } else if (snowEnabled && var3.player != null) {
            Vec3 var5 = var3.player.position();
            ThreadLocalRandom var6 = ThreadLocalRandom.current();
            if (--this.windTicks <= 0) {
               this.windTicks = var6.nextInt(35, 90);
               double var7 = var6.nextDouble(Math.PI * 2);
               double var9 = var6.nextDouble(0.23, 0.48);
               this.targetWind = new Vec3(Math.cos(var7) * var9, 0.0, Math.sin(var7) * var9);
            }

            this.wind = this.wind.lerp(this.targetWind, 0.075);
            Vec3 var38 = this.previousPlayer == null ? Vec3.ZERO : var5.subtract(this.previousPlayer);
            this.previousPlayer = var5;
            if (var38.lengthSqr() > 4.0) {
               var38 = Vec3.ZERO;
            }

            this.wake = this.wake.lerp(new Vec3(var38.x, 0.0, var38.z), 0.22);
            Iterator<RecoveredJxClass.Flake> var8 = this.flakes.iterator();

            while (var8.hasNext()) {
               RecoveredJxClass.Flake var41 = var8.next();
               var41.prev = var41.pos;
               var41.age++;
               if (var41.powder) {
                  var41.vel = var41.vel.add(this.wind.x * 0.12, -0.013, this.wind.z * 0.12).scale(0.94);
               } else {
                  double var10 = 1.0 + 0.35 * Math.sin(var41.age * 0.065 + var41.angle);
                  double var12 = Math.max(0.0, 1.0 - var41.pos.distanceToSqr(var5) / 16.0);
                  Vec3 var14 = this.wind.scale(var10).add(this.wake.scale(var12 * 0.35));
                  var41.vel = new Vec3(
                     var41.vel.x + (var14.x - var41.vel.x) * 0.12, Math.max(-0.23, var41.vel.y - 0.004), var41.vel.z + (var14.z - var41.vel.z) * 0.12
                  );
               }

               Vec3 var44 = var41.pos
                  .add(var41.vel)
                  .add(0.004 * Math.sin(var41.age * 0.13 + var41.angle), 0.0, 0.004 * Math.cos(var41.age * 0.11 + var41.angle));
               BlockPos var11 = BlockPos.containing(var44);
               if (var41.age > (var41.powder ? 35 : 340)
                  || var44.distanceToSqr(var5) > 2304.0
                  || !var3.level.hasChunkAt(var11)
                  || !var11.equals(BlockPos.containing(var41.pos)) && !var3.level.getBlockState(var11).getCollisionShape(var3.level, var11).isEmpty()) {
                  var8.remove();
               } else {
                  var41.pos = var44;
               }
            }

            for (int var39 = 0; var39 < 40 && this.flakes.size() < 1800; var39++) {
               double var42 = var6.nextDouble(Math.PI * 2);
               double var46 = Math.sqrt(var6.nextDouble()) * 22.0;
               double var13 = var5.x + Math.cos(var42) * var46 - this.wind.x * 24.0;
               double var15 = var5.z + Math.sin(var42) * var46 - this.wind.z * 24.0;
               int var17 = (int)Math.floor(var13);
               int var18 = (int)Math.floor(var15);
               if (var3.level.hasChunkAt(new BlockPos(var17, (int)var5.y, var18))) {
                  double var19 = Math.max(var5.y + 9.0, var3.level.getHeight(Types.MOTION_BLOCKING, var17, var18) + 2) + var6.nextDouble(0.0, 7.0);
                  if (!(var19 > var5.y + 20.0)) {
                     this.flakes
                        .add(
                           new RecoveredJxClass.Flake(
                              new Vec3(var13, var19, var15),
                              new Vec3(this.wind.x + var6.nextDouble(-0.025, 0.025), var6.nextDouble(-0.2, -0.11), this.wind.z + var6.nextDouble(-0.025, 0.025)),
                              (float)var6.nextDouble(0.022, 0.048),
                              var6.nextFloat() * 360.0F,
                              false
                           )
                        );
                  }
               }
            }

            if (!var3.player.onGround()) {
               this.lastStep = null;
            } else if (this.lastStep == null || var5.distanceToSqr(this.lastStep) > 9.0) {
               this.lastStep = var5;
            } else if (!(var5.distanceToSqr(this.lastStep) < 0.16)) {
               BlockPos var40 = BlockPos.containing(var5.x, var5.y - 0.01, var5.z);
               BlockState var43 = var3.level.getBlockState(var40);
               BlockState var45 = var3.level.getBlockState(var40.above());
               if (!var43.isAir()
                  && !var43.canBeReplaced()
                  && var43.getFluidState().isEmpty()
                  && var43.isFaceSturdy(var3.level, var40, Direction.UP)
                  && (var45.isAir() || var45.canBeReplaced() && var45.getFluidState().isEmpty())) {
                  double var47 = var5.x - this.lastStep.x;
                  double var49 = var5.z - this.lastStep.z;
                  double var51 = Math.hypot(var47, var49);
                  if (var51 < 0.001) {
                     this.lastStep = var5;
                  } else {
                     var47 /= var51;
                     var49 /= var51;
                     double var52 = Math.min(0.35, Math.hypot(this.wake.x, this.wake.z));
                     double var53 = snowLayersFor(var40.above()) * 0.125;
                     BlockParticleOption var21 = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState());
                     int var22 = 4 + (int)(var52 * 12.0) + snowLayersFor(var40.above());

                     for (int var23 = 0; var23 < var22; var23++) {
                        double var24 = (var23 % 2 == 0 ? 1 : -1) * var6.nextDouble(0.035, 0.105) * (1.0 + var52 * 2.0);
                        double var26 = var6.nextDouble(0.025, 0.075) + var52 * 0.35;
                        double var28 = var5.x - var47 * 0.09 - var49 * var24;
                        double var30 = var5.z - var49 * 0.09 + var47 * var24;
                        double var32 = -var47 * var26 - var49 * var24 + this.wind.x * 0.18;
                        double var34 = -var49 * var26 + var47 * var24 + this.wind.z * 0.18;
                        double var36 = var6.nextDouble(0.045, 0.12) + var52 * 0.13;
                        var3.level.addParticle(var21, var28, var5.y + var53 + 0.012, var30, var32, var36, var34);
                        if (var23 % 2 == 0 && this.flakes.size() < 1840) {
                           this.flakes
                              .add(
                                 new RecoveredJxClass.Flake(
                                    new Vec3(var28, var5.y + var53 + 0.02, var30), new Vec3(var32, var36, var34), 0.012F, var6.nextFloat() * 360.0F, true
                                 )
                              );
                        }
                     }

                     this.lastStep = var5;
                  }
               } else {
                  this.lastStep = var5;
               }
            }
         }
      }
   }

   private void syncWorld(Minecraft var1, boolean var2, boolean var3) {
      this.world = var1.level;
      this.flakes.clear();
      this.leaves.clear();
      this.leafQuads.clear();
      this.lastStep = null;
      this.ticks = 0;
      snowLayers = 1;
      this.wind = this.targetWind = this.wake = Vec3.ZERO;
      this.previousPlayer = null;
      this.windTicks = 0;
      int var4 = var1.level != null && var1.level.dimension().identifier().getPath().equals("overworld") ? 1 : 0;
      snowEnabled = var4 != 0 && var2;
      autumnEnabled = var4 != 0 && var3;
      if (var1.level != null) {
         this.reload(var1);
      }
   }

   public static class Flake {
      public final boolean powder;
      public Vec3 pos;
      public int age;
      public final float angle;
      public Vec3 vel;
      public Vec3 prev;
      public final float size;

      public Flake(Vec3 var1, Vec3 var2, float var3, float var4, boolean var5) {
         this.pos = this.prev = var1;
         this.vel = var2;
         this.size = var3;
         this.angle = var4;
         this.powder = var5;
      }
   }

   public static final class Leaf {
      public float phase;
      public int age;
      public int color;
      public float yaw;
      public float spin;
      public float size;
      public Vec3 prev;
      public int land = -1;
      public Vec3 pos;
      public Vec3 vel;

      public Leaf(Vec3 var1, Vec3 var2, float var3, float var4, float var5, float var6, int var7) {
         this.pos = this.prev = var1;
         this.vel = var2;
         this.phase = var3;
         this.size = var4;
         this.yaw = var5;
         this.spin = var6;
         this.color = var7;
      }
   }
}
