package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredStClass {
   private float simulatedFallDistance;
   private boolean onGround;
   private AABB boundingBox;
   private boolean swimming;
   private boolean horizontalCollision;
   private float movementForward;
   private final Player player;
   private boolean fallFlying;
   private float pitch;
   private Vec3 velocity;
   private int simulatedTicks;
   private double lavaHeight;
   public Vec3 pos;
   private boolean sprinting;
   private double waterHeight;
   private float yaw;
   private float movementSideways;
   private int jumpingCooldown;
   private boolean jumping;
   private boolean eyeInWater;
   private boolean inWater;
   private boolean guessedSprint;
   private final Input input;

   private void tickLocal() {
      if (this.player != null) {
         if (this.onGround) {
            this.fallFlying = false;
         }

         if (this.input.jump() && this.onGround) {
            double var1 = 0.42 + this.player.getJumpBoostPower();
            this.velocity = new Vec3(this.velocity.x, var1, this.velocity.z);
            if (this.player.isSprinting()) {
               float var3 = (float)Math.toRadians(this.player.getYRot());
               this.velocity = this.velocity.add(-Math.sin(var3) * 0.2, 0.0, Math.cos(var3) * 0.2);
            }
         }

         if (this.fallFlying) {
            this.updateFallFlyingVelocity();
         }

         Vec3 var15 = this.velocity;
         double var2 = var15.y;
         if (!this.player.level().noCollision(this.player, this.boundingBox.move(0.0, var2, 0.0))) {
            this.onGround = var2 < 0.0;
            var2 = 0.0;
         } else {
            this.onGround = false;
         }

         double var4 = var15.x;
         if (!this.player.level().noCollision(this.player, this.boundingBox.move(var4, var2, 0.0))) {
            var4 = 0.0;
         }

         double var6 = var15.z;
         if (!this.player.level().noCollision(this.player, this.boundingBox.move(var4, var2, var6))) {
            var6 = 0.0;
         }

         this.pos = this.pos.add(var4, var2, var6);
         this.boundingBox = this.boundingBox.move(var4, var2, var6);
         if (!this.fallFlying) {
            double var8 = this.player.hasEffect(MobEffects.SLOW_FALLING) && var15.y <= 0.0 ? 0.01 : 0.08;
            double var10 = var2 == 0.0 && this.onGround ? 0.0 : (var15.y - var8) * 0.98;
            this.velocity = new Vec3(var4 * 0.91, var10, var6 * 0.91);
         }
      }
   }

   private static RecoveredStClass empty() {
      return new RecoveredStClass(
         null, Input.EMPTY, Vec3.ZERO, Vec3.ZERO, new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0), false, false, 0.0F, 0.0F, false, false, 0, 0.0F, 0.0F
      );
   }

   private static RecoveredStClass.GuessedInput guessInput(Player var0, Vec3 var1) {
      double var2 = var1.horizontalDistanceSqr();
      int var4 = !var0.onGround() ? 1 : 0;
      boolean var5 = var0.isShiftKeyDown();
      int var6 = var2 >= 0.014641 ? 1 : 0;
      float var7 = 0.0F;
      float var8 = 0.0F;
      if (var2 > 0.0025000000000000005) {
         double var9 = getDegreesRelativeToView(var1, var0.getYRot());
         double var11 = Mth.wrapDegrees(var9);
         boolean[] var13 = directionalInputForDegrees(var11, 20.0F);
         if (var13[0] != var13[1]) {
            var7 = var13[0] ? 1.0F : -1.0F;
         }

         if (var13[2] != var13[3]) {
            var8 = var13[2] ? 1.0F : -1.0F;
         }

         if (var5) {
            var7 *= 0.3F;
            var8 *= 0.3F;
         }
      }

      return new RecoveredStClass.GuessedInput(var7, var8, var4 != 0, var6 != 0);
   }

   private static boolean[] directionalInputForDegrees(double var0, float var2) {
      byte var3 = 0;
      byte var4 = 0;
      byte var5 = 0;
      byte var6 = 0;
      if (var0 >= -90.0F + var2 && var0 <= 90.0F - var2) {
         var3 = 1;
      } else if (var0 < -90.0F - var2 || var0 > 90.0F + var2) {
         var4 = 1;
      }

      if (var0 >= 0.0F + var2 && var0 <= 180.0F - var2) {
         var6 = 1;
      } else if (var0 >= -180.0F + var2 && var0 <= 0.0F - var2) {
         var5 = 1;
      }

      return new boolean[]{var3 != 0, var4 != 0, var5 != 0, var6 != 0};
   }

   private void updateFallFlyingVelocity() {
      if (this.player != null) {
         float var10000 = (float)(this.yaw * Math.PI / 180.0);
         float var2 = (float)(this.pitch * Math.PI / 180.0);
         float var3 = (float)(-this.yaw * Math.PI / 180.0);
         float var4 = Mth.cos(var3);
         float var5 = Mth.sin(var3);
         float var6 = Mth.cos(var2);
         float var7 = Mth.sin(var2);
         Vec3 var8 = new Vec3(var5 * var6, -var7, var4 * var6);
         double var9 = Math.sqrt(var8.x * var8.x + var8.z * var8.z);
         double var11 = this.velocity.horizontalDistance();
         double var13 = var8.length();
         float var15 = (float)(Math.cos(var2) * Math.cos(var2) * Math.min(1.0, var13 / 0.4));
         Vec3 var16 = this.velocity.add(0.0, 0.08 * (-1.0 + var15 * 0.75), 0.0);
         if (var16.y < 0.0 && var9 > 0.0) {
            double var17 = var16.y * -0.1 * var15;
            var16 = var16.add(var8.x * var17 / var9, var17, var8.z * var17 / var9);
         }

         if (var2 < 0.0F && var9 > 0.0) {
            double var22 = var11 * -Math.sin(var2) * 0.04;
            var16 = var16.add(-var8.x * var22 / var9, var22 * 3.2, -var8.z * var22 / var9);
         }

         if (var9 > 0.0) {
            var16 = var16.add((var8.x / var9 * var11 - var16.x) * 0.1, 0.0, (var8.z / var9 * var11 - var16.z) * 0.1);
         }

         this.velocity = var16.multiply(0.99, 0.98, 0.99);
      }
   }

   public float fallDistance() {
      return this.simulatedFallDistance;
   }

   private RecoveredStClass(
      Player var1,
      Input var2,
      Vec3 var3,
      Vec3 var4,
      AABB var5,
      boolean var6,
      boolean var7,
      float var8,
      float var9,
      boolean var10,
      boolean var11,
      int var12,
      float var13,
      float var14
   ) {
      this.player = var1;
      this.input = var2;
      this.pos = var3;
      this.velocity = var4;
      this.boundingBox = var5;
      this.onGround = var6;
      this.fallFlying = var7;
      this.yaw = var8;
      this.pitch = var9;
      this.sprinting = var10;
      this.jumping = var11;
      this.jumpingCooldown = var12;
      this.movementForward = var13;
      this.movementSideways = var14;
   }

   private Vec3 collideLikeSkycoreClient(Vec3 var1, AABB var2) {
      if (var1.lengthSqr() == 0.0) {
         return var1;
      }

      Vec3 var3 = Entity.collideBoundingBox(this.player, var1, var2, this.player.level(), List.of());
      int var4 = var1.x == var3.x && var1.z == var3.z ? 0 : 1;
      int var5 = this.onGround || var1.y != var3.y && var1.y < 0.0 ? 1 : 0;
      double var6 = this.player.maxUpStep();
      if (!(var6 <= 0.0) && var5 != 0 && var4 != 0) {
         Vec3 var8 = Entity.collideBoundingBox(this.player, new Vec3(var1.x, var6, var1.z), var2, this.player.level(), List.of());
         Vec3 var9 = Entity.collideBoundingBox(this.player, new Vec3(0.0, var6, 0.0), var2.expandTowards(var1.x, 0.0, var1.z), this.player.level(), List.of());
         Vec3 var10 = Entity.collideBoundingBox(this.player, new Vec3(var1.x, 0.0, var1.z), var2.move(var9), this.player.level(), List.of()).add(var9);
         if (var9.y < var6 && var10.horizontalDistanceSqr() > var8.horizontalDistanceSqr()) {
            var8 = var10;
         }

         return var8.horizontalDistanceSqr() > var3.horizontalDistanceSqr()
            ? var8.add(Entity.collideBoundingBox(this.player, new Vec3(0.0, -var8.y + var1.y, 0.0), var2.move(var8), this.player.level(), List.of()))
            : var3;
      } else {
         return var3;
      }
   }

   private void travel(Vec3 var1) {
      double var2 = this.velocity.y;
      if (this.inWater && this.player.isAffectedByFluids()) {
         this.travelWater(var1);
      } else if (this.lavaHeight > 0.0 && this.player.isAffectedByFluids()) {
         this.travelLava(var1);
      } else if (this.fallFlying) {
         this.updateFallFlyingVelocity();
         this.move(this.velocity);
      } else {
         float var4 = this.player == null
            ? 0.6F
            : this.player.level().getBlockState(BlockPos.containing(this.pos.x, this.boundingBox.minY - 0.5000001, this.pos.z)).getBlock().getFriction();
         float var5 = this.onGround ? var4 * 0.91F : 0.91F;
         float var6 = this.onGround ? 0.1F * (0.21600002F / (var4 * var4 * var4)) : (this.guessedSprint ? 0.026F : 0.02F);
         this.velocity = this.velocity.add(inputToVelocity(var1, var6, this.yaw));
         this.velocity = this.capClimbable(this.velocity);
         this.move(this.velocity);
         double var7 = this.velocity.y;
         if ((this.horizontalCollision || this.jumping) && this.isClimbable()) {
            var7 = 0.2;
         }

         if (this.effectStillActive(MobEffects.LEVITATION)) {
            MobEffectInstance var9 = this.player.getEffect(MobEffects.LEVITATION);
            if (var9 != null) {
               var7 += (0.05 * (var9.getAmplifier() + 1) - this.velocity.y) * 0.2;
            }
         } else if (this.player.level().isClientSide()
            && !this.player.level().isLoaded(BlockPos.containing(this.pos.x, this.boundingBox.minY - 0.5000001, this.pos.z))) {
            var7 = this.pos.y > this.player.level().getMaxY() ? -0.1 : 0.0;
         } else if (!this.player.isNoGravity()) {
            double var11 = this.effectStillActive(MobEffects.SLOW_FALLING) && this.velocity.y <= 0.0 ? 0.01 : 0.08;
            var7 -= var11;
         }

         this.velocity = this.player.shouldDiscardFriction()
            ? new Vec3(this.velocity.x, var7, this.velocity.z)
            : new Vec3(this.velocity.x * var5, var7 * 0.98F, this.velocity.z * var5);
         if (this.player.getAbilities().flying && !this.player.isPassenger()) {
            this.velocity = new Vec3(this.velocity.x, var2 * 0.6, this.velocity.z);
            this.simulatedFallDistance = 0.0F;
         }
      }
   }

   private void move(Vec3 var1) {
      if (this.player != null && this.player.level() != null) {
         AABB var10 = new AABB(-0.3, 0.0, -0.3, 0.3, 1.8, 0.3).move(this.pos);
         Vec3 var3 = this.collideLikeSkycoreClient(this.clipSneakingEdge(var1), var10);
         int var4 = !Mth.equal(var1.x, var3.x) ? 1 : 0;
         int var5 = var1.y != var3.y ? 1 : 0;
         int var6 = !Mth.equal(var1.z, var3.z) ? 1 : 0;
         if (var3.lengthSqr() > 1.0E-7) {
            this.pos = this.pos.add(var3);
            this.boundingBox = this.boundingBox.move(var3);
         }

         this.onGround = var5 != 0 && var1.y < 0.0;
         this.horizontalCollision = var4 != 0 || var6 != 0;
         if (this.onGround) {
            this.simulatedFallDistance = 0.0F;
         } else if (var1.y < 0.0) {
            this.simulatedFallDistance = this.simulatedFallDistance - (float)var1.y;
         }

         if (var4 != 0 || var5 != 0 || var6 != 0) {
            this.velocity = new Vec3(var4 != 0 ? 0.0 : this.velocity.x, this.onGround ? 0.0 : this.velocity.y, var6 != 0 ? 0.0 : this.velocity.z);
         }
      } else {
         Vec3 var2 = this.onGround && var1.y < 0.0 ? new Vec3(var1.x, 0.0, var1.z) : var1;
         this.pos = this.pos.add(var2);
         this.boundingBox = this.boundingBox.move(var2);
      }
   }

   private double fluidGravity() {
      return this.velocity.y <= 0.0 && this.effectStillActive(MobEffects.SLOW_FALLING) ? 0.01 : 0.08;
   }

   private void refreshWaterState() {
      if (this.player != null && this.player.level() != null) {
         Level var1 = this.player.level();
         if (this.player.getVehicle() instanceof Boat var2 && !var2.isUnderWater()) {
            this.inWater = false;
            this.waterHeight = 0.0;
         } else {
            AABB var22 = this.boundingBox.deflate(0.001);
            int var4 = Mth.floor(var22.minX);
            int var5 = Mth.ceil(var22.maxX);
            int var6 = Mth.floor(var22.minY);
            int var7 = Mth.ceil(var22.maxY);
            int var8 = Mth.floor(var22.minZ);
            int var9 = Mth.ceil(var22.maxZ);
            this.inWater = false;
            this.waterHeight = 0.0;
            if (var1.hasChunksAt(var4, var8, var5, var9)) {
               Vec3 var10 = Vec3.ZERO;
               int var11 = 0;
               MutableBlockPos var12 = new MutableBlockPos();

               for (int var13 = var4; var13 < var5; var13++) {
                  for (int var14 = var6; var14 < var7; var14++) {
                     for (int var15 = var8; var15 < var9; var15++) {
                        var12.set(var13, var14, var15);
                        FluidState var16 = var1.getFluidState(var12);
                        if (var16.is(FluidTags.WATER)) {
                           double var17 = var14 + var16.getHeight(var1, var12);
                           if (!(var17 < var22.minY)) {
                              this.inWater = true;
                              this.waterHeight = Math.max(var17 - var22.minY, this.waterHeight);
                              Vec3 var19 = var16.getFlow(var1, var12);
                              if (this.waterHeight < 0.4) {
                                 var19 = var19.scale(this.waterHeight);
                              }

                              var10 = var10.add(var19);
                              var11++;
                           }
                        }
                     }
                  }
               }

               if (var11 > 0 && var10.lengthSqr() > 0.0) {
                  var10 = var10.scale(1.0 / var11).scale(0.014);
                  if (Math.abs(this.velocity.x) < 0.003 && Math.abs(this.velocity.z) < 0.003 && var10.length() < 0.0045) {
                     var10 = var10.normalize().scale(0.0045);
                  }

                  this.velocity = this.velocity.add(var10);
               }
            }

            if (this.inWater) {
               this.simulatedFallDistance = 0.0F;
            }
         }

         double var21 = this.pos.y + this.player.getEyeHeight() - 0.11111111F;
         BlockPos var23 = BlockPos.containing(this.pos.x, var21, this.pos.z);
         FluidState var24 = var1.getFluidState(var23);
         this.eyeInWater = var24.is(FluidTags.WATER) && var23.getY() + var24.getHeight(var1, var23) > var21;
      }
   }

   public AABB boundingBox() {
      return this.boundingBox;
   }

   private Vec3 clipSneakingEdge(Vec3 var1) {
      if (this.player != null
         && this.player.isShiftKeyDown()
         && !(var1.y > 0.0)
         && (
            this.onGround
               || this.simulatedFallDistance < 0.5F
                  && !this.player.level().noCollision(this.player, this.boundingBox.move(0.0, this.simulatedFallDistance - 0.5, 0.0))
         )) {
         double var2 = var1.x;
         double var4 = var1.z;

         Level var8;
         for (var8 = this.player.level();
            var2 != 0.0 && var8.noCollision(this.player, this.boundingBox.move(var2, -0.5, 0.0));
            var2 += var2 > 0.0 ? -0.05 : 0.05
         ) {
            if (var2 < 0.05 && var2 >= -0.05) {
               var2 = 0.0;
               break;
            }
         }

         while (var4 != 0.0 && var8.noCollision(this.player, this.boundingBox.move(0.0, -0.5, var4))) {
            if (var4 < 0.05 && var4 >= -0.05) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -0.05 : 0.05;
         }

         while (var2 != 0.0 && var4 != 0.0 && var8.noCollision(this.player, this.boundingBox.move(var2, -0.5, var4))) {
            var2 = var2 < 0.05 && var2 >= -0.05 ? 0.0 : (var2 > 0.0 ? var2 - 0.05 : var2 + 0.05);
            if (var4 < 0.05 && var4 >= -0.05) {
               var4 = 0.0;
               break;
            }

            var4 += var4 > 0.0 ? -0.05 : 0.05;
         }

         return var2 == var1.x && var4 == var1.z ? var1 : new Vec3(var2, var1.y, var4);
      } else {
         return var1;
      }
   }

   public boolean onGround() {
      return this.onGround;
   }

   public static RecoveredStClass simulateLocalPlayer(int var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return empty();
      }

      Input var2 = var1.input == null ? Input.EMPTY : var1.input.keyPresses;
      float var3 = 0.0F;
      float var4 = 0.0F;
      if (var1.input != null) {
         var3 = var1.input.getMoveVector().y;
         var4 = var1.input.getMoveVector().x;
      }

      RecoveredStClass var5 = new RecoveredStClass(
         var1,
         var2,
         var1.position(),
         var1.getDeltaMovement(),
         var1.getBoundingBox(),
         var1.onGround(),
         var1.isFallFlying(),
         var1.getYRot(),
         var1.getXRot(),
         var1.isSprinting(),
         var2.jump(),
         0,
         var3,
         var4
      );

      for (int var6 = 0; var6 < var0; var6++) {
         var5.tickLocal();
      }

      return var5;
   }

   private static Vec3 inputToVelocity(Vec3 var0, float var1, float var2) {
      double var3 = var0.lengthSqr();
      if (var3 < 1.0E-7) {
         return Vec3.ZERO;
      }

      Vec3 var5 = (var3 > 1.0 ? var0.normalize() : var0).scale(var1);
      double var6 = var2 * (float) (Math.PI / 180.0);
      float var8 = Mth.sin(var6);
      float var9 = Mth.cos(var6);
      return new Vec3(var5.x * var9 - var5.z * var8, var5.y, var5.z * var9 + var5.x * var8);
   }

   public static RecoveredStClass simulateOtherPlayer(Player var0, int var1) {
      if (var0 == null) {
         return empty();
      }

      Vec3 var2 = var0.position().subtract(var0.xo, var0.yo, var0.zo);
      RecoveredStClass.GuessedInput var3 = guessInput(var0, var2);
      RecoveredStClass var4 = new RecoveredStClass(
         var0,
         Input.EMPTY,
         var0.position(),
         var2,
         var0.getBoundingBox(),
         var0.onGround(),
         var0.isFallFlying(),
         var0.getYRot(),
         var0.getXRot(),
         var0.isSprinting(),
         var3.jump,
         0,
         var3.forward,
         var3.sideways
      );
      var4.guessedSprint = var3.sprint;
      var4.horizontalCollision = var0.horizontalCollision;
      var4.simulatedFallDistance = (float)var0.fallDistance;
      var4.inWater = var0.isInWater();
      var4.swimming = var0.isSwimming();
      var4.lavaHeight = var0.getFluidHeight(FluidTags.LAVA);

      for (int var5 = 0; var5 < var1; var5++) {
         var4.tickOther();
      }

      return var4;
   }

   private static double getDegreesRelativeToView(Vec3 var0, float var1) {
      float var2 = (float)Math.atan2(-var0.x, var0.z);
      double var3 = Math.toRadians(Mth.wrapDegrees(var1));
      return Math.toDegrees(Mth.wrapDegrees(var2 - var3));
   }

   private void travelWater(Vec3 var1) {
      double var2 = this.pos.y;
      double var4 = this.fluidGravity();
      int var6 = this.velocity.y <= 0.0 ? 1 : 0;
      float var7 = this.sprinting ? 0.9F : 0.8F;
      float var8 = 0.02F;
      float var9 = (float)this.player.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
      if (!this.onGround) {
         var9 *= 0.5F;
      }

      if (var9 > 0.0F) {
         var7 += (0.54600006F - var7) * var9 / 3.0F;
         var8 += (0.1F - var8) * var9 / 3.0F;
      }

      if (this.effectStillActive(MobEffects.DOLPHINS_GRACE)) {
         var7 = 0.96F;
      }

      this.velocity = this.velocity.add(inputToVelocity(var1, var8, this.yaw));
      this.velocity = this.capClimbable(this.velocity);
      this.move(this.velocity);
      Vec3 var10 = this.velocity;
      if (this.horizontalCollision && this.isClimbable()) {
         var10 = new Vec3(var10.x, 0.2, var10.z);
      }

      this.velocity = var10.multiply(var7, 0.8, var7);
      this.velocity = this.player.getFluidFallingAdjustedMovement(var4, var6 != 0, this.velocity);
      Vec3 var11 = this.velocity;
      if (this.horizontalCollision && this.player.level().noCollision(this.player, this.boundingBox.move(var11.x, var11.y + 0.6 - this.pos.y + var2, var11.z))) {
         this.velocity = new Vec3(var11.x, 0.3, var11.z);
      }
   }

   private boolean isClimbable() {
      if (this.player == null) {
         return false;
      } else {
         Level var1 = this.player.level();
         BlockPos var2 = BlockPos.containing(this.pos);
         BlockState var3 = var1.getBlockState(var2);
         if (var3.is(BlockTags.CLIMBABLE)) {
            return true;
         } else if (var3.getBlock() instanceof TrapDoorBlock && (Boolean)var3.getValue(TrapDoorBlock.OPEN)) {
            BlockState var4 = var1.getBlockState(var2.below());
            return var4.is(Blocks.LADDER) && ((Direction)var4.getValue(LadderBlock.FACING)).equals(var3.getValue(TrapDoorBlock.FACING));
         } else {
            return false;
         }
      }
   }

   private Vec3 capClimbable(Vec3 var1) {
      if (!this.isClimbable()) {
         return var1;
      }

      this.simulatedFallDistance = 0.0F;
      double var2 = Math.max(var1.y, -0.15F);
      BlockState var4 = this.player.level().getBlockState(BlockPos.containing(this.pos));
      if (var2 < 0.0 && !var4.is(Blocks.SCAFFOLDING) && this.player.isSuppressingSlidingDownLadder()) {
         var2 = 0.0;
      }

      return new Vec3(Mth.clamp(var1.x, -0.15F, 0.15F), var2, Mth.clamp(var1.z, -0.15F, 0.15F));
   }

   private void tickOther() {
      this.simulatedTicks++;
      if (!(this.pos.y <= -70.0)) {
         this.refreshWaterState();
         boolean var1 = this.swimming;
         int var2 = this.player.isShiftKeyDown()
               || this.player.isUsingItem()
               || this.player.isPassenger()
               || this.horizontalCollision
               || this.inWater && !this.eyeInWater
            ? 1
            : 0;
         if (!this.sprinting || !(this.movementForward <= 0.0F) && var2 == 0) {
            if (!this.sprinting && this.guessedSprint && this.movementForward > 0.8F && var2 == 0) {
               this.sprinting = true;
            }
         } else {
            this.sprinting = false;
         }

         this.swimming = this.sprinting
            && this.inWater
            && !this.player.isPassenger()
            && (var1 || this.eyeInWater && this.player.level().getFluidState(BlockPos.containing(this.pos)).is(FluidTags.WATER));
         if (this.jumpingCooldown > 0) {
            this.jumpingCooldown--;
         }

         if (Math.abs(this.velocity.x) < 0.003) {
            this.velocity = new Vec3(0.0, this.velocity.y, this.velocity.z);
         }

         if (Math.abs(this.velocity.y) < 0.003) {
            this.velocity = new Vec3(this.velocity.x, 0.0, this.velocity.z);
         }

         if (Math.abs(this.velocity.z) < 0.003) {
            this.velocity = new Vec3(this.velocity.x, this.velocity.y, 0.0);
         }

         if (this.onGround) {
            this.fallFlying = false;
         }

         if (this.jumping && this.inWater && this.waterHeight > (this.player.getEyeHeight() < 0.4F ? 0.0 : 0.4)) {
            this.velocity = this.velocity.add(0.0, 0.04F, 0.0);
         } else if (this.jumping && this.lavaHeight > (this.player.getEyeHeight() < 0.4F ? 0.0 : 0.4)) {
            this.velocity = this.velocity.add(0.0, 0.04F, 0.0);
         } else if (this.jumping && this.onGround && this.jumpingCooldown == 0) {
            float var3 = 1.0F;
            if (this.player != null) {
               Level var4 = this.player.level();
               float var5 = var4.getBlockState(BlockPos.containing(this.pos)).getBlock().getJumpFactor();
               float var6 = var4.getBlockState(BlockPos.containing(this.pos.x, this.boundingBox.minY - 0.5000001, this.pos.z)).getBlock().getJumpFactor();
               var3 = var5 == 1.0F ? var6 : var5;
            }

            double var8 = 0.42F * var3;
            if (this.effectStillActive(MobEffects.JUMP_BOOST)) {
               MobEffectInstance var10 = this.player.getEffect(MobEffects.JUMP_BOOST);
               var8 += 0.1F * (var10.getAmplifier() + 1);
            }

            this.velocity = new Vec3(this.velocity.x, var8, this.velocity.z);
            if (this.sprinting) {
               float var11 = (float)Math.toRadians(this.yaw);
               this.velocity = this.velocity.add(-Mth.sin(var11) * 0.2, 0.0, Mth.cos(var11) * 0.2);
            }

            this.jumpingCooldown = 10;
            this.onGround = false;
         }

         float var7 = this.movementSideways * 0.98F;
         float var9 = this.movementForward * 0.98F;
         this.travel(new Vec3(var7, 0.0, var9));
      }
   }

   public static List<AABB> predictOtherPlayerBoxes(Player var0, int var1) {
      RecoveredStClass var2 = simulateOtherPlayer(var0, 0);
      ArrayList var3 = new ArrayList(var1 + 1);
      var3.add(var2.boundingBox());

      for (int var4 = 0; var4 < var1; var4++) {
         var2.tickOther();
         var3.add(var2.boundingBox());
      }

      return List.copyOf(var3);
   }

   private void travelLava(Vec3 var1) {
      double var2 = this.pos.y;
      double var4 = this.fluidGravity();
      int var6 = this.velocity.y <= 0.0 ? 1 : 0;
      this.velocity = this.capClimbable(this.velocity.add(inputToVelocity(var1, 0.02F, this.yaw)));
      this.move(this.velocity);
      if (this.lavaHeight <= (this.player.getEyeHeight() < 0.4F ? 0.0 : 0.4)) {
         this.velocity = this.velocity.multiply(0.5, 0.8, 0.5);
         this.velocity = this.player.getFluidFallingAdjustedMovement(var4, var6 != 0, this.velocity);
      } else {
         this.velocity = this.velocity.scale(0.5);
      }

      if (!this.player.isNoGravity()) {
         this.velocity = this.velocity.add(0.0, -var4 / 4.0, 0.0);
      }

      Vec3 var7 = this.velocity;
      if (this.horizontalCollision && this.player.level().noCollision(this.player, this.boundingBox.move(var7.x, var7.y + 0.6 - this.pos.y + var2, var7.z))) {
         this.velocity = new Vec3(var7.x, 0.3, var7.z);
      }
   }

   private boolean effectStillActive(Holder<MobEffect> var1) {
      MobEffectInstance var2 = this.player == null ? null : this.player.getEffect(var1);
      return var2 != null && var2.getDuration() >= this.simulatedTicks;
   }

   public record GuessedInput(float forward, float sideways, boolean jump, boolean sprint) {
      public GuessedInput {
      }
   }
}
