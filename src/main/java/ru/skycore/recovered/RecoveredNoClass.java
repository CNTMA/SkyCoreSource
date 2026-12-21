package ru.skycore.recovered;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.combat.AttackAuraModule;

public final class RecoveredNoClass {
   private float movementAmount;
   private boolean pursuingTarget;
   private static final double OWNER_REANCHOR = 0.85;
   private Vec3 velocity = Vec3.ZERO;
   private double verticalVelocity;
   private float yaw;
   private static final double GROUND_EPSILON = 0.08;
   private RecoveredNnClass type;
   private static final double SAFE_DROP = 1.65;
   private Vec3 anchorOwnerPosition;
   private static final double TERMINAL_VELOCITY = -0.72;
   private static final double GROUND_CATCHUP_SPEED = 0.255;
   private Vec3 anchor;
   private Vec3 anchorTargetPosition;
   private Vec3 previousPosition;
   private int jumpCooldown;
   private float landingAmount;
   private static final double FOLLOW_START = 2.85;
   private static final double TARGET_STOP = 1.12;
   private float previousYaw;
   private Vec3 position;
   private static final double TARGET_START = 1.75;
   private static final double IDLE_HOP_VELOCITY = 0.245;
   private static final double TELEPORT_DISTANCE = 12.0;
   private int idleHopTicks;
   private static final double TARGET_REANCHOR = 0.75;
   private static final double GRAVITY = 0.055;
   private static final double JUMP_VELOCITY = 0.36;
   private int targetId = Integer.MIN_VALUE;
   private static final double GROUND_MAX_SPEED = 0.185;
   private int landingPauseTicks;
   private boolean onGround;
   private boolean followingOwner;
   private static final double FLY_MAX_SPEED = 0.225;
   private static final double FOLLOW_STOP = 1.55;

   public void tick(RecoveredNnClass var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      ClientLevel var4 = var2.level;
      if (var3 != null && var4 != null) {
         if (var1 != this.type) {
            this.type = var1;
            this.reset();
         }

         Vec3 var5 = var3.position();
         if (this.position == null) {
            Vec3 var11 = ownerAnchor(var3, var1, true);
            this.position = var1.flying() ? var11 : withGroundY(var4, var11, var5.y);
            this.previousPosition = this.position;
            this.anchor = this.position;
            this.anchorOwnerPosition = var5;
            this.yaw = var3.getYRot();
            this.previousYaw = this.yaw;
            this.onGround = !var1.flying();
            this.idleHopTicks = nextIdleHopDelay();
         } else {
            this.previousPosition = this.position;
            this.previousYaw = this.yaw;
            this.landingAmount = this.landingAmount + (0.0F - this.landingAmount) * 0.22F;
            if (this.jumpCooldown > 0) {
               this.jumpCooldown--;
            }

            if (this.landingPauseTicks > 0) {
               this.landingPauseTicks--;
            }

            if (this.position.distanceTo(var5) > 12.0) {
               Vec3 var10 = ownerAnchor(var3, var1, true);
               this.position = var1.flying() ? var10 : withGroundY(var4, var10, var5.y);
               this.previousPosition = this.position;
               this.velocity = Vec3.ZERO;
               this.verticalVelocity = 0.0;
               this.onGround = !var1.flying();
               this.anchor = this.position;
               this.anchorOwnerPosition = var5;
               this.anchorTargetPosition = null;
               this.targetId = Integer.MIN_VALUE;
               this.followingOwner = false;
               this.pursuingTarget = false;
               this.idleHopTicks = nextIdleHopDelay();
            } else {
               LivingEntity var6 = currentAuraTarget();
               if (validTarget(var6, var3)) {
                  this.updateTargetIntent(var6, var1, var4);
               } else {
                  this.updateOwnerIntent(var3, var1, var4);
               }

               this.integrate(var4, var5, var1);
               this.updateFacing(var3, var6);
            }
         }
      } else {
         this.reset();
      }
   }

   private static boolean validTarget(LivingEntity var0, LocalPlayer var1) {
      return var0 != null && var0 != var1 && var0.isAlive() && !var0.isRemoved();
   }

   private void integrate(Level var1, Vec3 var2, RecoveredNnClass var3) {
      if (this.anchor != null) {
         if (var3.flying()) {
            this.integrateFlying(var1);
         } else {
            this.integrateGround(var1, var2);
         }
      }
   }

   private void updateFacing(LocalPlayer var1, LivingEntity var2) {
      Vec3 var3 = new Vec3(this.velocity.x, 0.0, this.velocity.z);
      float var4;
      if (var3.lengthSqr() > 3.5E-4) {
         var4 = (float)Math.toDegrees(Math.atan2(-var3.x, var3.z));
      } else {
         Vec3 var5 = validTarget(var2, var1) ? var2.position().subtract(this.position) : var1.position().subtract(this.position);
         var4 = var5.x * var5.x + var5.z * var5.z < 0.01 ? this.yaw : (float)Math.toDegrees(Math.atan2(-var5.x, var5.z));
      }

      float var9 = var3.lengthSqr() > 3.5E-4 ? 18.0F : 4.2F;
      this.yaw = approachDegrees(this.yaw, var4, var9);
   }

   private static Vec3 ownerAnchor(LocalPlayer var0, RecoveredNnClass var1, boolean var2) {
      double var3 = Math.toRadians(var0.getYRot());
      double var5 = var2 ? 1.15 : 1.3;
      double var7 = var2 ? 0.7 : 0.92;
      double var9 = Math.cos(var3) * var5;
      double var11 = Math.sin(var3) * var5;
      double var13 = Math.sin(var3) * var7;
      double var15 = -Math.cos(var3) * var7;
      double var17 = var0.getY() + (var1.flying() ? 1.55 : 0.0);
      return new Vec3(var0.getX() + var9 + var13, var17, var0.getZ() + var11 + var15);
   }

   private static int nextIdleHopDelay() {
      return ThreadLocalRandom.current().nextInt(105, 205);
   }

   private static boolean bodyFree(Level var0, Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1.x, var1.y + 0.08, var1.z);
      BlockPos var3 = BlockPos.containing(var1.x, var1.y + 0.5, var1.z);
      BlockPos var4 = BlockPos.containing(var1.x, var1.y + 0.92, var1.z);
      return var0.getBlockState(var2).getCollisionShape(var0, var2).isEmpty()
         && var0.getBlockState(var3).getCollisionShape(var0, var3).isEmpty()
         && var0.getBlockState(var4).getCollisionShape(var0, var4).isEmpty();
   }

   private static Vec3 withGroundY(Level var0, Vec3 var1, double var2) {
      return new Vec3(var1.x, groundY(var0, var1.x, var1.z, var1.y, var2), var1.z);
   }

   public boolean moving() {
      return this.velocity.x * this.velocity.x + this.velocity.z * this.velocity.z > 3.5E-4;
   }

   private static double horizontalDistance(Vec3 var0, Vec3 var1) {
      double var2 = var0.x - var1.x;
      double var4 = var0.z - var1.z;
      return Math.sqrt(var2 * var2 + var4 * var4);
   }

   private static boolean headRoom(Level var0, Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1.x, var1.y + 1.05, var1.z);
      BlockPos var3 = BlockPos.containing(var1.x, var1.y + 1.55, var1.z);
      return var0.getBlockState(var2).getCollisionShape(var0, var2).isEmpty() && var0.getBlockState(var3).getCollisionShape(var0, var3).isEmpty();
   }

   private void integrateFlying(Level var1) {
      Vec3 var2 = this.anchor.subtract(this.position);
      double var3 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
      if (var2.lengthSqr() < 0.0012) {
         this.velocity = this.velocity.scale(0.2);
         if (this.velocity.lengthSqr() < 2.0E-5) {
            this.velocity = Vec3.ZERO;
         }

         this.movementAmount = this.movementAmount + (0.0F - this.movementAmount) * 0.38F;
      } else {
         Vec3 var5 = var2.normalize().scale(0.225);
         this.velocity = approach(this.velocity, var5, 0.055).scale(0.9);
         Vec3 var6 = this.position.add(this.velocity);
         if (spaceFree(var1, var6)) {
            this.position = var6;
         } else {
            this.velocity = this.velocity.scale(0.25);
         }

         float var7 = (float)Mth.clamp(var3 / 0.8, 0.0, 1.0);
         this.movementAmount = this.movementAmount + (var7 - this.movementAmount) * 0.32F;
      }
   }

   private static boolean spaceFree(Level var0, Vec3 var1) {
      BlockPos var2 = BlockPos.containing(var1.x, var1.y + 0.3, var1.z);
      BlockPos var3 = BlockPos.containing(var1.x, var1.y + 1.05, var1.z);
      return var0.getBlockState(var2).getCollisionShape(var0, var2).isEmpty() && var0.getBlockState(var3).getCollisionShape(var0, var3).isEmpty();
   }

   private static Vec3 approach(Vec3 var0, Vec3 var1, double var2) {
      Vec3 var4 = var1.subtract(var0);
      double var5 = var4.length();
      return !(var5 <= var2) && !(var5 < 1.0E-8) ? var0.add(var4.scale(var2 / var5)) : var1;
   }

   private static Vec3 targetAnchor(LivingEntity var0, RecoveredNnClass var1) {
      Vec3 var2 = var0.getDeltaMovement();
      Vec3 var3 = new Vec3(-var2.x, 0.0, -var2.z);
      if (var3.lengthSqr() < 0.0025) {
         float var4 = (float)Math.toRadians(var0.getYRot());
         var3 = new Vec3(Math.sin(var4), 0.0, -Math.cos(var4));
      }

      var3 = var3.normalize().scale(var1.flying() ? 1.35 : 0.95);
      return var0.position().add(var3.x, var1.flying() ? 1.35 : 0.0, var3.z);
   }

   private void updateTargetIntent(LivingEntity var1, RecoveredNnClass var2, Level var3) {
      Vec3 var4 = var1.position();
      double var5 = horizontalDistance(this.position, var4);
      if (var1.getId() != this.targetId) {
         this.targetId = var1.getId();
         this.anchorTargetPosition = null;
         this.pursuingTarget = true;
      } else if (!this.pursuingTarget && var5 > 1.75) {
         this.pursuingTarget = true;
      } else if (this.pursuingTarget && var5 < 1.12) {
         this.pursuingTarget = false;
      }

      if (this.anchorTargetPosition == null || horizontalDistance(this.anchorTargetPosition, var4) > 0.75) {
         this.anchorTargetPosition = var4;
         this.anchor = targetAnchor(var1, var2);
         if (!var2.flying()) {
            this.anchor = withGroundY(var3, this.anchor, var4.y);
         }
      }

      this.followingOwner = false;
      if (!this.pursuingTarget) {
         this.anchor = this.position;
         this.velocity = this.velocity.multiply(0.3, var2.flying() ? 0.3 : 1.0, 0.3);
      }
   }

   public void reset() {
      this.position = null;
      this.previousPosition = null;
      this.velocity = Vec3.ZERO;
      this.anchor = null;
      this.anchorOwnerPosition = null;
      this.anchorTargetPosition = null;
      this.targetId = Integer.MIN_VALUE;
      this.followingOwner = false;
      this.pursuingTarget = false;
      this.onGround = false;
      this.verticalVelocity = 0.0;
      this.jumpCooldown = 0;
      this.idleHopTicks = nextIdleHopDelay();
      this.landingPauseTicks = 0;
      this.landingAmount = 0.0F;
      this.movementAmount = 0.0F;
   }

   public float movementAmount() {
      return this.movementAmount;
   }

   public float interpolatedYaw(float var1) {
      float var2 = Mth.wrapDegrees(this.yaw - this.previousYaw);
      return this.previousYaw + var2 * Mth.clamp(var1, 0.0F, 1.0F);
   }

   private static LivingEntity currentAuraTarget() {
      AttackAuraModule var0 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
      return var0 != null && var0.isEnabled() ? var0.currentTarget() : null;
   }

   public boolean onGround() {
      return this.onGround;
   }

   public RecoveredNoClass() {
      this.type = RecoveredNnClass.DOG;
   }

   public float landingAmount() {
      return this.landingAmount;
   }

   public Vec3 interpolatedPosition(float var1) {
      if (this.position == null) {
         return null;
      }

      Vec3 var2 = this.previousPosition == null ? this.position : this.previousPosition;
      double var3 = Mth.clamp(var1, 0.0F, 1.0F);
      return new Vec3(var2.x + (this.position.x - var2.x) * var3, var2.y + (this.position.y - var2.y) * var3, var2.z + (this.position.z - var2.z) * var3);
   }

   private void integrateGround(Level var1, Vec3 var2) {
      Vec3 var3 = this.anchor.subtract(this.position);
      Vec3 var4 = new Vec3(var3.x, 0.0, var3.z);
      double var5 = var4.length();
      double var7 = horizontalDistance(this.position, var2);
      int var9 = var5 >= 0.035 && (this.followingOwner || this.pursuingTarget) ? 1 : 0;
      if (var9 == 0) {
         this.velocity = new Vec3(this.velocity.x * 0.2, 0.0, this.velocity.z * 0.2);
         if (this.velocity.x * this.velocity.x + this.velocity.z * this.velocity.z < 2.0E-5) {
            this.velocity = Vec3.ZERO;
         }

         this.movementAmount = this.movementAmount + (0.0F - this.movementAmount) * 0.38F;
         this.tickIdleHop(var1);
      } else {
         this.idleHopTicks = Math.max(this.idleHopTicks, 45);
         double var10 = Mth.clamp((var7 - 4.0) / 4.0, 0.0, 1.0);
         double var12 = 0.185 + 0.07 * var10;
         Vec3 var14 = var4.lengthSqr() < 1.0E-6 ? Vec3.ZERO : var4.normalize().scale(var12);
         Vec3 var15 = new Vec3(this.velocity.x, 0.0, this.velocity.z);
         var15 = approach(var15, var14, 0.048 + var10 * 0.018).scale(0.88);
         if (this.landingPauseTicks > 0) {
            var15 = var15.scale(0.52);
         }

         this.velocity = new Vec3(var15.x, 0.0, var15.z);
      }

      double var22 = groundBelow(var1, this.position.x, this.position.z, this.position.y + 0.2, 2.25);
      this.onGround = !Double.isNaN(var22) && Math.abs(this.position.y - var22) <= 0.08 && this.verticalVelocity <= 0.0;
      if (this.onGround) {
         this.position = new Vec3(this.position.x, var22, this.position.z);
         this.verticalVelocity = 0.0;
      }

      if (!this.onGround) {
         this.verticalVelocity = Math.max(-0.72, this.verticalVelocity - 0.055);
      }

      Vec3 var23 = new Vec3(this.velocity.x, 0.0, this.velocity.z);
      Vec3 var13 = this.position.add(var23);
      int var26 = var23.lengthSqr() > 5.0E-5 && !bodyFree(var1, new Vec3(var13.x, this.position.y, var13.z)) ? 1 : 0;
      if (var26 != 0 && this.onGround && this.jumpCooldown == 0 && bodyFree(var1, new Vec3(var13.x, this.position.y + 1.05, var13.z))) {
         this.jump(0.36);
      }

      if (this.onGround && var23.lengthSqr() > 5.0E-5 && var26 == 0) {
         double var28 = groundBelow(var1, var13.x, var13.z, this.position.y + 0.35, 2.4);
         if (Double.isNaN(var28) || this.position.y - var28 > 1.65) {
            this.velocity = new Vec3(0.0, 0.0, 0.0);
            var23 = Vec3.ZERO;
            var13 = this.position;
         }
      }

      double var29 = this.position.y + this.verticalVelocity;
      if (var26 != 0) {
         var13 = new Vec3(this.position.x, var29, this.position.z);
      } else {
         var13 = new Vec3(var13.x, var29, var13.z);
      }

      if (!bodyFree(var1, var13)) {
         if (this.verticalVelocity > 0.0) {
            this.verticalVelocity = 0.0;
            var13 = new Vec3(var13.x, this.position.y, var13.z);
         } else {
            var13 = new Vec3(this.position.x, var29, this.position.z);
         }
      }

      double var17 = groundBelow(var1, var13.x, var13.z, Math.max(var13.y, this.position.y) + 0.15, 3.0);
      if (this.verticalVelocity <= 0.0 && !Double.isNaN(var17) && var13.y <= var17 + 0.08) {
         double var19 = -this.verticalVelocity;
         int var21 = !this.onGround && var19 > 0.08 ? 1 : 0;
         this.position = new Vec3(var13.x, var17, var13.z);
         this.verticalVelocity = 0.0;
         this.onGround = true;
         if (var21 != 0) {
            this.landingAmount = (float)Mth.clamp(var19 * 1.85, 0.18, 1.0);
            this.landingPauseTicks = var19 > 0.38 ? 3 : 1;
            this.velocity = this.velocity.scale(var19 > 0.38 ? 0.48 : 0.72);
         }
      } else {
         this.position = var13;
         this.onGround = false;
      }

      if (var9 != 0) {
         float var30 = (float)Mth.clamp(var5 / 0.8, 0.0, 1.0);
         this.movementAmount = this.movementAmount + (var30 - this.movementAmount) * 0.32F;
      }
   }

   private void updateOwnerIntent(LocalPlayer var1, RecoveredNnClass var2, Level var3) {
      Vec3 var4 = var1.position();
      double var5 = horizontalDistance(this.position, var4);
      this.targetId = Integer.MIN_VALUE;
      this.anchorTargetPosition = null;
      this.pursuingTarget = false;
      if (!this.followingOwner && var5 > 2.85) {
         this.followingOwner = true;
         this.anchorOwnerPosition = null;
      } else if (this.followingOwner && var5 < 1.55) {
         this.followingOwner = false;
         this.anchor = this.position;
         this.velocity = this.velocity.multiply(0.24, var2.flying() ? 0.24 : 1.0, 0.24);
      }

      int var7 = this.anchorOwnerPosition != null && !(horizontalDistance(this.anchorOwnerPosition, var4) > 0.85) ? 0 : 1;
      if (this.followingOwner && (var7 != 0 || this.anchor == null)) {
         this.anchorOwnerPosition = var4;
         this.anchor = ownerAnchor(var1, var2, false);
         if (!var2.flying()) {
            this.anchor = withGroundY(var3, this.anchor, var4.y);
         }
      }

      if (!this.followingOwner) {
         this.anchorOwnerPosition = var4;
         this.anchor = this.position;
      }
   }

   private static double groundBelow(Level var0, double var1, double var3, double var5, double var7) {
      int var9 = Mth.floor(var5);
      int var10 = Mth.floor(var5 - var7) - 1;

      for (int var11 = var9; var11 >= var10; var11--) {
         BlockPos var12 = BlockPos.containing(var1, var11, var3);
         if (!var0.getBlockState(var12).getCollisionShape(var0, var12).isEmpty()) {
            return var12.getY() + 1.0;
         }
      }

      return Double.NaN;
   }

   private void tickIdleHop(Level var1) {
      if (this.onGround && !this.pursuingTarget && !this.followingOwner && this.landingPauseTicks <= 0) {
         if (this.idleHopTicks > 0) {
            this.idleHopTicks--;
         } else {
            if (headRoom(var1, this.position)) {
               this.jump(0.245);
            }

            this.idleHopTicks = nextIdleHopDelay();
         }
      }
   }

   private void jump(double var1) {
      if (this.onGround && this.jumpCooldown <= 0) {
         this.verticalVelocity = var1;
         this.onGround = false;
         this.jumpCooldown = 8;
      }
   }

   private static double groundY(Level var0, double var1, double var3, double var5, double var7) {
      double var9 = groundBelow(var0, var1, var3, Math.max(var5, var7) + 2.0, 8.0);
      return Double.isNaN(var9) ? var7 : var9;
   }

   private static float approachDegrees(float var0, float var1, float var2) {
      float var3 = Mth.wrapDegrees(var1 - var0);
      var3 = Mth.clamp(var3, -var2, var2);
      return var0 + var3;
   }
}
