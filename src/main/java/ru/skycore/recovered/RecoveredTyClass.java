package ru.skycore.recovered;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.skycore.mixin.LivingEntityMixin_x;

public final class RecoveredTyClass {
   private float serverPitch;
   private static final double HARD_ENTITY_XZ = 0.05;
   private static final double MODERN_HORIZONTAL_ZERO_SQR = 9.0E-6;
   private float serverYaw;
   private static final double LOOP_EPS_SQR = 1.0E-24;
   private int startFlyingTick = Integer.MIN_VALUE;
   private Vec3 fireworkStartVelocity;
   private static final double DIRECTION_HORIZONTAL_SQR = 0.01;
   private int rockets;
   private static final double HAZARD_DEFLATE = 1.0E-5;
   private static final double BOUNDS_EPS = 1.0E-4;
   private static final double PUSHABLE_EXTRA = 0.03;
   private static final double COMPONENT_ZERO = 0.003;
   private boolean wasFlying;
   private static final double SCORE_EPS = 1.0E-8;
   private static final double DIRECTION_EPS = 1.0E-10;
   private static final double START_EXTRA_XZ = 0.1;
   private ClientLevel level;
   private static final double RESIDUAL_CAP = 0.02;
   private static final double COLLISION_SEARCH_EXTRA = 3.0;
   private int processedTick;
   private static final double MODERN_MOVEMENT_THRESHOLD = 2.0E-4;
   private boolean hasServerRotation;
   private static final double START_EXTRA_Y = 0.2;
   private static final double BASELINE_EPS_SQR = 1.0E-8;
   private static final double LEGACY_MOVEMENT_THRESHOLD = 0.03;
   private int pushableTick;
   private int lastFireworkTick;
   private static final double LOOK_EPS_SQR = 1.0E-12;
   private static final double BINARY_ERROR_EPS = 1.0E-14;
   private static final int NONE = Integer.MIN_VALUE;
   private int hardEntityTick = Integer.MIN_VALUE;
   private static final double START_FADE_TICKS = 5.0;

   private static boolean recent(int var0, int var1, int var2) {
      return var0 != Integer.MIN_VALUE && var1 >= var0 && (long)var1 - var0 <= var2;
   }

   private static double residual(double var0, double var2, int var4, double var5) {
      return Math.min(var5, Math.max(0.003, 0.5 * Math.abs(var0 - var2) * 0.85 * Math.min(var4, 4)));
   }

   private static RecoveredTyClass.Result solve(RecoveredTyClass.Context var0, UnaryOperator<Vec3> var1) {
      if (var0 != null
         && finite(var0.start)
         && finite(var0.look)
         && finite(var0.lastLook)
         && !(var0.look.lengthSqr() < 1.0E-12)
         && var0.rockets > 0
         && Double.isFinite(var0.gravity)
         && Double.isFinite(var0.residualCap)) {
         Vec3 var2 = var0.look.normalize();
         Vec3 var3 = new Vec3(
            Math.max(0.0, residual(var0.look.x, var0.lastLook.x, var0.rockets, var0.residualCap) + var0.horizontalExtra - 1.0E-4),
            Math.max(0.0, residual(var0.look.y, var0.lastLook.y, var0.rockets, var0.residualCap) + var0.verticalExtra - 1.0E-4),
            Math.max(0.0, residual(var0.look.z, var0.lastLook.z, var0.rockets, var0.residualCap) + var0.horizontalExtra - 1.0E-4)
         );
         RecoveredTyClass.Result var4 = null;
         int var5 = var0.start.lengthSqr() < var0.movementThreshold * var0.movementThreshold ? 1 : 0;
         int var6 = var5 != 0 ? 3 : 1;

         for (int var7 = 0; var7 < var6; var7++) {
            Vec3 var8 = switch (var7) {
               case 0 -> cleanStart(var0.start, var0.modernClamp);
               case 1 -> Vec3.ZERO;
               default -> new Vec3(0.0, var0.start.y, 0.0);
            };
            Vec3 var9 = var3;
            if (var7 != 0) {
               double var10 = 0.99 * var0.movementThreshold * 2.0 + var0.movementThreshold;
               double var12 = var0.movementThreshold * 2.0;
               var9 = var3.add(var10, var12, var10);
            }

            for (int var23 = 0; var23 < 2; var23++) {
               Vec3 var11 = var8;
               Vec3 var24 = var23 == 0 ? var0.look : var0.lastLook;

               for (int var13 = 0; var13 <= var0.rockets; var13++) {
                  if (var13 > 0) {
                     var11 = rocketStep(var11, var24);
                  }

                  Vec3 var14 = vanillaElytra(
                     var11, var0.look, var0.pitch, var0.start.y, var0.gravity, var0.slowFalling, var0.legacyTrig, var0.legacySlowGravity
                  );
                  Vec3 var15 = var14.subtract(var9);
                  Vec3 var16 = var14.add(var9);
                  if (var0.hardEntity) {
                     var15 = new Vec3(Math.min(var15.x, 0.0) - 0.05, Math.min(var15.y, 0.0), Math.min(var15.z, 0.0) - 0.05);
                     var16 = new Vec3(Math.max(var16.x, 0.0) + 0.05, Math.max(var16.y, 0.0), Math.max(var16.z, 0.0) + 0.05);
                  }

                  Vec3 var17 = var2.horizontalDistanceSqr() > 0.01 ? horizontalCandidate(var2, var15, var16) : scaleToBounds(var2, var15, var16, null);
                  if (var17 == null) {
                     var17 = candidateInBounds(var2, var15, var16, null);
                  }

                  if (var17 != null) {
                     Vec3 var18 = var1.apply(var17);
                     if (finite(var18)) {
                        Vec3 var19 = flattenForReference(var18, var2);
                        Vec3 var20 = flattenForReference(var2, var2);
                        int var21 = var19.lengthSqr() > 1.0E-12 && var19.dot(var20) > 0.0 && var19.cross(var20).lengthSqr() <= 1.0E-12 ? 1 : 0;
                        RecoveredTyClass.Result var22 = new RecoveredTyClass.Result(var17, var18, var14, var15, var16, var21 != 0);
                        if (better(var22, var4, var2)) {
                           var4 = var22;
                        }
                     }
                  }

                  if (var13 > 0 && var11.distanceToSqr(rocketStep(var11, var24)) < 1.0E-24) {
                     break;
                  }
               }

               if (var0.look.distanceToSqr(var0.lastLook) < 1.0E-24) {
                  break;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   private static Vec3 candidateInBounds(Vec3 var0, Vec3 var1, Vec3 var2, Double var3) {
      if (var3 != null) {
         return clamp(var0.scale(var3), var1, var2);
      }

      if (!(var0.horizontalDistanceSqr() > 0.01)) {
         double var26 = 0.0;
         double var6 = Math.sqrt(
               Math.max(var1.x * var1.x, var2.x * var2.x) + Math.max(var1.y * var1.y, var2.y * var2.y) + Math.max(var1.z * var1.z, var2.z * var2.z)
            )
            + 1.0;

         for (int var8 = 0; var8 < 48; var8++) {
            double var27 = (var26 + var6) * 0.5;
            double var28 = var0.x * var27;
            double var13 = var0.y * var27;
            double var15 = var0.z * var27;
            double var17 = (var28 - Mth.clamp(var28, var1.x, var2.x)) * var0.x
               + (var13 - Mth.clamp(var13, var1.y, var2.y)) * var0.y
               + (var15 - Mth.clamp(var15, var1.z, var2.z)) * var0.z;
            if (var17 <= 1.0E-14) {
               var26 = var27;
            } else {
               var6 = var27;
            }
         }

         return clamp(var0.scale(var26), var1, var2);
      } else {
         Vec3 var4 = null;
         double var5 = -2.0;
         double var7 = Double.NEGATIVE_INFINITY;
         double var9 = var0.horizontalDistance();

         for (int var11 = 0; var11 < 4; var11++) {
            double var12 = (var11 & 1) == 0 ? var1.x : var2.x;
            double var14 = (var11 & 2) == 0 ? var1.z : var2.z;
            double var16 = Math.hypot(var12, var14);
            double var18 = (var12 * var0.x + var14 * var0.z) / var9;
            double var20 = var16 > 1.0E-10 ? var18 / var16 : -2.0;
            if (var20 > var5 + 1.0E-12 || Math.abs(var20 - var5) <= 1.0E-12 && var18 > var7) {
               var5 = var20;
               var7 = var18;
               double var22 = Mth.clamp(var18 * var0.y / var9, var1.y, var2.y);
               var4 = new Vec3(var12, var22, var14);
            }
         }

         return var4;
      }
   }

   public void onOutgoing(Packet<?> var1) {
      if (var1 instanceof ServerboundMovePlayerPacket var2 && var2.hasRotation()) {
         this.serverYaw = var2.getYRot(this.serverYaw);
         this.serverPitch = var2.getXRot(this.serverPitch);
         this.hasServerRotation = true;
      }
   }

   public Vec3 onGlidingVelocity(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      ClientLevel var4 = var2.level;
      if (var3 != null
         && var4 != null
         && var1 != null
         && var3.isFallFlying()
         && this.fireworkStartVelocity != null
         && this.lastFireworkTick != Integer.MIN_VALUE
         && var3.tickCount - this.lastFireworkTick == 1
         && this.rockets > 0
         && var3.tickCount != this.processedTick
         && !var3.isInWater()
         && !var3.isInLava()
         && !var3.onGround()
         && !var3.onClimbable()
         && !var3.isPassenger()
         && !var3.isSpectator()
         && !var3.getAbilities().flying
         && !this.intersectsHazard(var3, var4)) {
         this.processedTick = var3.tickCount;
         Vec3 var5 = var3.getLookAngle();
         Vec3 var6 = this.hasServerRotation ? var3.calculateViewVector(this.serverPitch, this.serverYaw) : var5;
         double var7 = ((LivingEntityMixin_x)var3).skycore$getEffectiveGravity();
         boolean var9 = var3.hasEffect(MobEffects.SLOW_FALLING);
         Vec3 var10 = var3.getDeltaMovement();
         Vec3 var11 = vanillaElytra(var10, var5, var3.getXRot(), var10.y, var7, var9, false, false);
         if (finite(var11) && !(var11.distanceToSqr(var1) > 1.0E-8)) {
            AABB var12 = var3.getBoundingBox();
            Predicate var13 = EntitySelector.pushableBy(var3);

            for (Entity var15 : var4.getEntities(var3, var12.inflate(1.0))) {
               if (var15 instanceof AbstractBoat || var15 instanceof Shulker || var15 instanceof HappyGhast) {
                  this.hardEntityTick = var3.tickCount;
               }

               if (var13.test(var15) && var15.getBoundingBox().intersects(var12.inflate(0.5))) {
                  this.pushableTick = var3.tickCount;
               }
            }

            double var29 = recent(this.hardEntityTick, var3.tickCount, 3) ? 0.05 : 0.0;
            double var16 = 0.0;
            if (recent(this.pushableTick, var3.tickCount, 2)) {
               var29 += 0.03;
               var16 += 0.03;
            }

            if (recent(this.startFlyingTick, var3.tickCount, 4)) {
               double var18 = 1.0 - (var3.tickCount - this.startFlyingTick) / 5.0;
               var29 += 0.1 * var18;
               var16 += 0.2 * var18;
            }

            double var30 = Math.max(var10.length(), this.fireworkStartVelocity.length()) + 3.0;
            AABB var20 = var12.inflate(var30);
            List<VoxelShape> var21 = var4.getEntityCollisions(var3, var20);
            UnaryOperator<Vec3> var22 = var4.noCollision(var3, var20)
               ? UnaryOperator.identity()
               : var4xx -> Entity.collideBoundingBox(var3, var4xx, var12, var4, var21);
            Integer var23 = RecoveredXsClass.getTargetProtocolId();
            int var24 = var23 != null ? var23 : SharedConstants.getProtocolVersion();
            double var25 = var24 < 758 ? 0.03 : 2.0E-4;
            RecoveredTyClass.Context var27 = new RecoveredTyClass.Context(
               this.fireworkStartVelocity,
               var5,
               var6,
               var3.getXRot(),
               var7,
               var9,
               this.rockets,
               0.02,
               var29,
               var16,
               var25,
               var24 < 758,
               var24 < 766,
               var24 >= 770,
               recent(this.hardEntityTick, var3.tickCount, 3)
            );
            RecoveredTyClass.Result var28 = solve(var27, var22);
            return var28 != null && finite(var28.velocity) ? var28.velocity : var1;
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   private static Vec3 rocketStep(Vec3 var0, Vec3 var1) {
      return var0.scale(0.5).add(var1.scale(0.85));
   }

   public void tick(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      ClientLevel var3 = var2.level;
      if (var1 == null || var3 == null) {
         this.reset();
      } else if (this.level != var3) {
         this.reset();
         this.level = var3;
         this.wasFlying = var1.isFallFlying();
      } else {
         boolean var4 = var1.isFallFlying();
         if (!this.wasFlying && var4) {
            this.startFlyingTick = var1.tickCount;
         }

         if (!var4) {
            this.lastFireworkTick = Integer.MIN_VALUE;
            this.rockets = 0;
            this.fireworkStartVelocity = null;
            this.processedTick = Integer.MIN_VALUE;
         }

         this.wasFlying = var4;
      }
   }

   private static double component(Vec3 var0, int var1) {
      return switch (var1) {
         case 0 -> var0.x;
         case 1 -> var0.y;
         default -> var0.z;
      };
   }

   private static Vec3 flattenForReference(Vec3 var0, Vec3 var1) {
      return var1.horizontalDistanceSqr() > 0.01 ? new Vec3(var0.x, 0.0, var0.z) : var0;
   }

   private static Vec3 cleanStart(Vec3 var0, boolean var1) {
      int var2 = var0.horizontalDistanceSqr() < 9.0E-6 ? 1 : 0;
      double var3 = var1 ? (var2 != 0 ? 0.0 : var0.x) : (Math.abs(var0.x) < 0.003 ? 0.0 : var0.x);
      double var5 = Math.abs(var0.y) < 0.003 ? 0.0 : var0.y;
      double var7 = var1 ? (var2 != 0 ? 0.0 : var0.z) : (Math.abs(var0.z) < 0.003 ? 0.0 : var0.z);
      return new Vec3(var3, var5, var7);
   }

   public void onFirework(LivingEntity var1, Vec3 var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var4 != null && var1 == var4 && var2 != null) {
         int var5 = var4.tickCount;
         if (var5 != this.lastFireworkTick) {
            this.fireworkStartVelocity = var2;
            this.lastFireworkTick = var5;
            this.rockets = 1;
         } else {
            this.rockets++;
         }
      }
   }

   public RecoveredTyClass() {
      this.pushableTick = Integer.MIN_VALUE;
      this.lastFireworkTick = Integer.MIN_VALUE;
      this.processedTick = Integer.MIN_VALUE;
   }

   private static Vec3 scaleToBounds(Vec3 var0, Vec3 var1, Vec3 var2, Double var3) {
      double var4 = 0.0;
      double var6 = Double.POSITIVE_INFINITY;

      for (int var8 = 0; var8 < 3; var8++) {
         double var9 = component(var0, var8);
         double var11 = component(var1, var8);
         double var13 = component(var2, var8);
         if (Math.abs(var9) < 1.0E-10) {
            if (var11 > 0.0 || var13 < 0.0) {
               return null;
            }
         } else {
            var4 = Math.max(var4, Math.min(var11 / var9, var13 / var9));
            var6 = Math.min(var6, Math.max(var11 / var9, var13 / var9));
         }
      }

      if (Double.isFinite(var6) && !(var6 <= 0.0) && !(var6 < var4)) {
         double var18 = var3 == null ? var6 : Mth.clamp(var3, var4, var6);
         return var0.scale(var18);
      } else {
         return null;
      }
   }

   public void reset() {
      this.level = null;
      this.wasFlying = false;
      this.startFlyingTick = Integer.MIN_VALUE;
      this.hardEntityTick = Integer.MIN_VALUE;
      this.pushableTick = Integer.MIN_VALUE;
      this.lastFireworkTick = Integer.MIN_VALUE;
      this.processedTick = Integer.MIN_VALUE;
      this.rockets = 0;
      this.fireworkStartVelocity = null;
      this.serverYaw = 0.0F;
      this.serverPitch = 0.0F;
      this.hasServerRotation = false;
   }

   public void onIncoming(Packet<?> var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null
         && var1 != null
         && (var1 instanceof ClientboundPlayerPositionPacket || var1 instanceof ClientboundSetEntityMotionPacket var3 && var3.id() == var2.getId())) {
         this.reset();
      }
   }

   private static Vec3 vanillaElytra(Vec3 var0, Vec3 var1, float var2, double var3, double var5, boolean var7, boolean var8, boolean var9) {
      float var10 = var2 * (float) (Math.PI / 180.0);
      double var11 = var1.horizontalDistance();
      double var13 = var0.horizontalDistance();
      double var15 = var8 ? Mth.cos(var10) : Math.cos(var10);
      double var17 = var15 * var15 * Math.min(1.0, var1.length() / 0.4);
      if (var8) {
         var17 = (float)var17;
      }

      if (var3 <= 0.0 && var7) {
         var5 = var9 ? 0.01 : Math.min(var5, 0.01);
      }

      Vec3 var19 = var0.add(0.0, var5 * (-1.0 + var17 * 0.75), 0.0);
      if (var19.y < 0.0 && var11 > 0.0) {
         double var20 = var19.y * -0.1 * var17;
         var19 = var19.add(var1.x * var20 / var11, var20, var1.z * var20 / var11);
      }

      if (var10 < 0.0F && var11 > 0.0) {
         double var25 = var13 * -Mth.sin(var10) * 0.04;
         var19 = var19.add(-var1.x * var25 / var11, var25 * 3.2, -var1.z * var25 / var11);
      }

      if (var11 > 0.0) {
         var19 = var19.add((var1.x / var11 * var13 - var19.x) * 0.1, 0.0, (var1.z / var11 * var13 - var19.z) * 0.1);
      }

      return var19.multiply(0.99F, 0.98F, 0.99F);
   }

   private static Vec3 horizontalCandidate(Vec3 var0, Vec3 var1, Vec3 var2) {
      double var3 = var0.horizontalDistance();
      if (var3 <= 1.0E-10) {
         return null;
      }

      Vec3 var5 = new Vec3(var0.x / var3, 0.0, var0.z / var3);
      Vec3 var6 = new Vec3(var1.x, Double.NEGATIVE_INFINITY, var1.z);
      Vec3 var7 = new Vec3(var2.x, Double.POSITIVE_INFINITY, var2.z);
      Vec3 var8 = scaleToBounds(var5, var6, var7, null);
      if (var8 == null) {
         return null;
      }

      double var9 = var8.horizontalDistance() * var0.y / var3;
      return new Vec3(var8.x, Mth.clamp(var9, var1.y, var2.y), var8.z);
   }

   private static boolean better(RecoveredTyClass.Result var0, RecoveredTyClass.Result var1, Vec3 var2) {
      if (var1 == null) {
         return true;
      }

      if (var0.aligned != var1.aligned) {
         return var0.aligned;
      }

      Vec3 var3 = flattenForReference(var0.movement, var2);
      Vec3 var4 = flattenForReference(var1.movement, var2);
      Vec3 var5 = flattenForReference(var2, var2).normalize();
      double var6 = var3.length();
      double var8 = var4.length();
      double var10 = var6 > 1.0E-10 ? var3.dot(var5) / var6 : -2.0;
      double var12 = var8 > 1.0E-10 ? var4.dot(var5) / var8 : -2.0;
      return Math.abs(var10 - var12) > 1.0E-8 ? var10 > var12 : var3.dot(var5) > var4.dot(var5);
   }

   private boolean intersectsHazard(LocalPlayer var1, ClientLevel var2) {
      AABB var3 = var1.getBoundingBox().deflate(1.0E-5);
      int var4 = Mth.floor(var3.minX);
      int var5 = Mth.floor(var3.minY);
      int var6 = Mth.floor(var3.minZ);
      int var7 = Mth.floor(var3.maxX);
      int var8 = Mth.floor(var3.maxY);
      int var9 = Mth.floor(var3.maxZ);

      for (BlockPos var11 : BlockPos.betweenClosed(var4, var5, var6, var7, var8, var9)) {
         BlockState var12 = var2.getBlockState(var11);
         if (var12.is(Blocks.COBWEB) || var12.is(Blocks.SWEET_BERRY_BUSH) || var12.is(Blocks.POWDER_SNOW)) {
            return true;
         }
      }

      return false;
   }

   private static boolean finite(Vec3 var0) {
      return var0 != null && Double.isFinite(var0.x) && Double.isFinite(var0.y) && Double.isFinite(var0.z);
   }

   private static Vec3 clamp(Vec3 var0, Vec3 var1, Vec3 var2) {
      return new Vec3(Mth.clamp(var0.x, var1.x, var2.x), Mth.clamp(var0.y, var1.y, var2.y), Mth.clamp(var0.z, var1.z, var2.z));
   }

   public record Context(
      Vec3 start,
      Vec3 look,
      Vec3 lastLook,
      float pitch,
      double gravity,
      boolean slowFalling,
      int rockets,
      double residualCap,
      double horizontalExtra,
      double verticalExtra,
      double movementThreshold,
      boolean legacyTrig,
      boolean legacySlowGravity,
      boolean modernClamp,
      boolean hardEntity
   ) {
      public Context {
      }
   }

   public record Result(Vec3 velocity, Vec3 movement, Vec3 centre, Vec3 min, Vec3 max, boolean aligned) {
      public Result {
      }
   }
}
