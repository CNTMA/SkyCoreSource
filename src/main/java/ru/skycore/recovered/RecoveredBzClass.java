package ru.skycore.recovered;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.ElytraTargetModule;

public final class RecoveredBzClass {
   private float funtimeJitterCurPitch;
   private LivingEntity lonyLastTarget;
   private float lonyLastYaw;
   private float funtimeJitterYaw;
   private static final SecureRandom RANDOM = new SecureRandom();
   private int funtimeTicksSinceHit;
   private static float holyWorldHeldPitchSmooth;
   private boolean funtimeOffsetValid;
   private static final SecureRandom HOLY_WORLD_RNG = new SecureRandom();
   private static int holyWorldRecentYawCount;
   private static float holyWorldHeldLateral;
   private float funtimeJitterPitch;
   private boolean lonyReverseSmooth;
   private static boolean holyWorldCamValid;
   private static float holyWorldHeldYawSmooth;
   private static int holyWorldAimIndex;
   private float lerpPitch;
   private float lonyLastPitch;
   private static boolean holyWorldHoldingSnap;
   private float holySpeedAcceleration;
   private float lastYaw;
   private static float holyWorldCamPitch;
   private static final float[] HOLY_WORLD_LATERALS = new float[512];
   private float lerpYaw;
   private static float holyWorldCamYaw;
   private static final float[] HOLY_WORLD_RECENT_YAW = new float[8];
   private boolean holyBack;
   private float funtimeOffsetYaw;
   private static final float[] HOLY_WORLD_RECENT_PITCH = new float[8];
   private LivingEntity lastTarget;
   private float lastPitch;
   private float funtimeJitterCurYaw;
   private boolean lerpReady;
   private float lonySmooth;
   private int funtimeJitterTick;
   private static int holyWorldRecentPitchCount;
   private float funtimeOffsetPitch;
   private static float holyWorldLastLateral = Float.NaN;

   public RecoveredBzClass() {
   }

   private void updateReallyWorldRotation(LocalPlayer var1, LivingEntity var2, boolean var3, double var4, AttackAuraModule var6) {
      double var7 = RecoveredSlClass.getStrictDistance(var2) / Math.max(var4, 0.1);
      Vec3 var9 = var1.getEyePosition(1.0F);
      Vec3 var10 = var2.position().add(0.0, Mth.clamp(var9.y - var2.getY(), 0.0, var7), 0.0).subtract(var9).normalize();
      float var11 = (float)Math.toDegrees(Math.atan2(-var10.x, var10.z));
      float var12 = (float)Mth.clamp(-Math.toDegrees(Math.atan2(var10.y, Math.hypot(var10.x, var10.z))), -90.0, 90.0);
      float var13 = (float)Math.cos(System.currentTimeMillis() / 70.0);
      float var14 = (float)Math.sin(System.currentTimeMillis() / 115.0);
      float var15 = (float)Math.ceil(this.randomLerp(1.0F, 3.0F) * var13);
      float var16 = (float)Math.ceil(this.randomLerp(1.0F, 2.0F) * var14);
      if (!this.lerpReady) {
         this.lerpYaw = this.serverYaw(var1);
         this.lerpPitch = this.serverPitch(var1);
         this.lerpReady = true;
      }

      this.lerpYaw = this.wrapLerp(1.0F, this.lerpYaw, var11 + var15);
      this.lerpPitch = this.wrapLerp(1.0F, this.lerpPitch, Mth.clamp(var12 + var16, -90.0F, 90.0F));
      if (var3 && !RecoveredSlClass.canSeeEntity(var2)) {
         Vec3 var17 = RecoveredSlClass.getClosestVec(var2);
         float var18 = yawTo(var17);
         float var19 = pitchTo(var17);
         this.lerpYaw = var18;
         this.lerpPitch = var19;
         this.reallyWorldFastRotation(var1);
      } else {
         this.reallyWorldFastRotation(var1);
      }
   }

   private static void rebuildHolyWorldAimOrder() {
      float[] var0 = new float[512];

      for (int var1 = 0; var1 < var0.length; var1++) {
         float var2 = HOLY_WORLD_RNG.nextFloat();
         if (var2 < 0.3F) {
            var0[var1] = 0.03F + HOLY_WORLD_RNG.nextFloat() * 0.13F;
         } else if (var2 < 0.45F) {
            var0[var1] = 0.2F + HOLY_WORLD_RNG.nextFloat() * 0.12F;
         } else if (var2 < 0.55F) {
            var0[var1] = 0.44F + HOLY_WORLD_RNG.nextFloat() * 0.12F;
         } else if (var2 < 0.7F) {
            var0[var1] = 0.68F + HOLY_WORLD_RNG.nextFloat() * 0.12F;
         } else {
            var0[var1] = 0.84F + HOLY_WORLD_RNG.nextFloat() * 0.13F;
         }
      }

      for (int var7 = var0.length - 1; var7 > 0; var7--) {
         int var8 = HOLY_WORLD_RNG.nextInt(var7 + 1);
         float var3 = var0[var7];
         var0[var7] = var0[var8];
         var0[var8] = var3;
      }

      System.arraycopy(var0, 0, HOLY_WORLD_LATERALS, 0, var0.length);
      holyWorldAimIndex = 0;
   }

   private void resetFuntimeState() {
      this.funtimeOffsetValid = false;
      this.funtimeTicksSinceHit = 0;
      this.resetFuntimeJitter();
   }

   private void resetLony(float var1, float var2) {
      this.lonyReverseSmooth = false;
      this.lonySmooth = 0.0F;
      this.lonyLastYaw = var1;
      this.lonyLastPitch = var2;
   }

   private void resetFuntimeJitter() {
      this.funtimeJitterTick = 0;
      this.funtimeJitterYaw = 0.0F;
      this.funtimeJitterPitch = 0.0F;
      this.funtimeJitterCurYaw = 0.0F;
      this.funtimeJitterCurPitch = 0.0F;
   }

   private static float yawTo(Vec3 var0) {
      return (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var0.z, var0.x)) - 90.0);
   }

   public void onAttack() {
      holyWorldHoldingSnap = false;
      this.funtimeTicksSinceHit = 0;
   }

   private void updateFuntimeRotation(AttackAuraModule var1, LocalPlayer var2, LivingEntity var3, boolean var4, boolean var5, boolean var6) {
      this.lockHolyWorldCamera(var2);
      this.funtimeTicksSinceHit++;
      this.applyFuntimeRotation(var2, var3, !var4 && var5, var6);
   }

   private void reallyWorldFastRotation(LocalPlayer var1) {
      float var2 = RecoveredSsClass.isClientLook() ? var1.getYRot() : this.serverYaw(var1);
      float var3 = RecoveredSsClass.isClientLook() ? var1.getXRot() : this.serverPitch(var1);
      float var4 = Mth.wrapDegrees(this.lerpYaw - var2);
      float var5 = Mth.wrapDegrees(this.lerpPitch - var3);
      RecoveredTeClass.update(new RecoveredTdClass(var2 + var4, var3 + var5), 2500.0F, 2500.0F, 2500.0F, 2500.0F, 2, 5, RecoveredSsClass.isClientLook());
   }

   private void updateHolyWorldRotation(LocalPlayer var1, LivingEntity var2, boolean var3) {
      long var4 = System.currentTimeMillis();
      double var6 = Math.random();
      double var8 = Math.sin(var4 / 1000.0) * Math.cos(var4 / 450.0);
      Vec3 var10 = var1.getDeltaMovement();
      int var11 = var1.input != null && (var1.input.getMoveVector().x != 0.0F || var1.input.getMoveVector().y != 0.0F) ? 1 : 0;
      Vec3 var12 = var2.getBoundingBox().getCenter();
      if (var11 != 0) {
         double var13 = 0.045 + var6 * 0.055;
         var12 = var12.add(var10.x * (0.3 + var8 * 0.2) + (var6 - 0.5) * var13, (var6 - 0.7) * 0.04, var10.z * (0.35 + var8 * 0.2) + (var6 - 0.6) * var13);
      }

      if (var2.isFallFlying()) {
         var12 = var12.add(var2.getDeltaMovement().scale(0.5 + var8 * 0.05));
      }

      Vec3 var28 = var12.subtract(var1.getEyePosition(1.0F));
      float var14 = yawTo(var28);
      float var15 = pitchTo(var28);
      int var16 = var1.getAttackStrengthScale(1.0F) > 0.93F ? 1 : 0;
      float var17 = Math.abs(Mth.wrapDegrees(var14 - this.lastYaw));
      if (!this.holyBack) {
         float var18 = 0.0065F + (float)var6 * 0.0075F;
         if (var17 > 30.0F) {
            var18 += 0.015F;
         }

         if (var17 > 10.0F && var16 != 0) {
            var18 += 0.022F;
         }

         if (var11 != 0) {
            var18 *= 0.95F + (float)var6 * 0.18F;
         }

         if (var16 != 0) {
            var18 += 0.025F * (float)var6;
         }

         this.holySpeedAcceleration += var18 * (0.96F + (float)var8 * 0.14F);
         float var19 = var11 != 0 ? 0.26F + (float)var6 * 0.05F : 0.29F + (float)var6 * 0.04F;
         if (this.holySpeedAcceleration >= var19) {
            this.holyBack = true;
         }
      } else {
         this.holySpeedAcceleration -= (var16 != 0 ? 0.028F : 0.014F) * (1.0F + (float)var6 * 0.5F);
         if (this.holySpeedAcceleration <= -0.042F) {
            this.holyBack = false;
         }
      }

      float var29 = var1.isFallFlying() ? 0.62F : (var11 != 0 ? 0.45F : 0.35F);
      float var30 = Mth.clamp(this.holySpeedAcceleration, 0.032F, var29);
      if (var16 != 0 && var6 > 0.75) {
         var30 = Math.min(var30 + (float)(var6 * 0.08), var29 + 0.06F);
      }

      float var20 = (var1.isFallFlying() ? 85.0F : (var16 != 0 ? 48.0F : 32.0F)) + (float)var6 * 12.0F;
      float var21 = (var1.isFallFlying() ? 45.0F : (var16 != 0 ? 28.0F : 20.0F)) + (float)var6 * 10.0F;
      if (var11 != 0 && var16 == 0) {
         var20 *= 0.85F;
         var21 *= 0.85F;
      }

      float var22 = Mth.clamp(Mth.wrapDegrees(var14 - this.lastYaw), -var20, var20);
      float var23 = Mth.clamp(var15 - this.lastPitch, -var21, var21);
      float var24 = this.lastYaw + var22 * var30;
      float var25 = Mth.clamp(
         this.lastPitch + var23 * var30 * (var16 != 0 ? 0.92F : 0.82F) * (float)(0.88 + var6 * 0.28) * (0.7F + (float)var6 * 0.15F), -89.2F, 89.2F
      );
      float var26 = RecoveredTgClass.getGCDValue();
      if (var26 > 0.0F) {
         var24 = this.lastYaw + Math.round((var24 - this.lastYaw) / var26) * var26;
         var25 = this.lastPitch + Math.round((var25 - this.lastPitch) / var26) * var26;
      }

      float var27 = var2.isFallFlying() ? 360.0F : (var11 != 0 ? 64.0F + (float)var6 * 28.0F : 75.0F + (float)var6 * 35.0F);
      RecoveredTeClass.update(new RecoveredTdClass(var24, var25), var27, var27, var27, var27, 0, 1, var3);
      this.lastYaw = var24;
      this.lastPitch = var25;
      this.lerpYaw = var24;
      this.lerpPitch = var25;
   }

   private float serverPitch(LocalPlayer var1) {
      return RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var1.getXRot();
   }

   private void updateHolyWorldLegitRotation(LocalPlayer var1, LivingEntity var2, boolean var3) {
      if (var3 && RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
         var1.setYRot(RecoveredTbClass.getFreeYaw());
         var1.setXRot(RecoveredTbClass.getFreePitch());
         RecoveredSsClass.deactivateKeepingAim();
      }

      Vec3 var4 = RecoveredSlClass.getClosestVec(var2);
      float var5 = yawTo(var4);
      float var6 = pitchTo(var4);
      float var7 = var3 ? var1.getYRot() : this.serverYaw(var1);
      float var8 = var3 ? var1.getXRot() : this.serverPitch(var1);
      float var9 = Math.abs(Mth.wrapDegrees(var5 - var7));
      float var10 = Math.abs(var6 - var8);
      float var11 = (float)Math.hypot(var9, var10);
      AABB var12 = var2.getBoundingBox();
      Vec3 var13 = var1.getEyePosition(1.0F);
      Vec3 var14 = var13.add(Vec3.directionFromRotation(var8, var7).scale(Math.max(RecoveredSlClass.getStrictDistance(var2) + 1.0, 6.0)));
      boolean var15 = var12.inflate(0.08).clip(var13, var14).isPresent();
      float var16;
      float var17;
      if (var15 || var11 < 2.5F) {
         var16 = 2.2F + RANDOM.nextFloat() * 2.4F;
         var17 = 1.6F + RANDOM.nextFloat() * 1.8F;
      } else if (var11 < 18.0F) {
         var16 = 7.5F + RANDOM.nextFloat() * 5.5F;
         var17 = 5.0F + RANDOM.nextFloat() * 4.0F;
      } else {
         var16 = 14.0F + RANDOM.nextFloat() * 9.0F;
         var17 = 9.0F + RANDOM.nextFloat() * 7.0F;
      }

      float var18 = (RANDOM.nextFloat() - 0.5F) * 0.4F;
      float var19 = (RANDOM.nextFloat() - 0.5F) * 0.28F;
      float var20 = var5 + var18;
      float var21 = Mth.clamp(var6 + var19, -90.0F, 90.0F);
      float var22 = RecoveredTgClass.getGCDValue();
      if (var22 > 0.0F) {
         var20 = var7 + Math.round((var20 - var7) / var22) * var22;
         var21 = var8 + Math.round((var21 - var8) / var22) * var22;
         var21 = Mth.clamp(var21, -90.0F, 90.0F);
      }

      this.lerpYaw = var20;
      this.lerpPitch = var21;
      RecoveredTeClass.update(new RecoveredTdClass(var20, var21), var16, var17, var16, var17, 0, 1, var3);
   }

   private void sunwayRotation(LocalPlayer var1, LivingEntity var2) {
      Vec3 var3 = RecoveredSlClass.getClosestVec(var2);
      float var4 = yawTo(var3);
      float var5 = pitchTo(var3);
      float var6 = (float)var1.fallDistance;
      float var7 = (RANDOM.nextFloat() - 0.5F) * (2.0F + var6 * 0.5F);
      float var8 = (RANDOM.nextFloat() - 0.5F) * (1.5F + var6 * 0.3F);
      float var9 = 4.3543536E13F + RANDOM.nextFloat() * 4.1243535E13F + var6 * 1.3453453E9F;
      float var10 = 4.1345345E14F + RANDOM.nextFloat() * 1.1345346E10F + var6 * 1.2345345E9F;
      if (var6 > 0.5F) {
         var7 += (RANDOM.nextFloat() - 0.5F) * 3.0F;
         var8 += (RANDOM.nextFloat() - 0.5F) * 2.0F;
      }

      if (var6 > 1.0F) {
         var9 += RANDOM.nextFloat() * 5.0F;
         var10 += RANDOM.nextFloat() * 3.0F;
      }

      float var11 = this.serverYaw(var1);
      float var12 = this.serverPitch(var1);
      float var13 = Mth.wrapDegrees(var4 + var7 - var11);
      float var14 = Mth.wrapDegrees(var5 + var8 - var12);
      float var15 = RecoveredTgClass.getGCDValue();
      float var16 = var11 + var13;
      float var17 = Mth.clamp(var12 + var14, -90.0F, 90.0F);
      if (var15 != 0.0F) {
         var16 -= (var16 - var11) % var15;
         var17 -= (var17 - var12) % var15;
      }

      this.lerpYaw = var16;
      this.lerpPitch = var17;
      RecoveredTeClass.update(new RecoveredTdClass(var16, var17), var9, var10, var9, var10, 5, 5, false);
   }

   private void applySkycoreRotation(LocalPlayer var1, Vec3 var2, boolean var3) {
      Vec3 var4 = var2.subtract(var1.getEyePosition()).normalize();
      float var5 = (float)Math.toDegrees(Math.atan2(-var4.x, var4.z));
      float var6 = -((float)Math.toDegrees(Math.asin(var4.y)));
      float var7 = this.serverYaw(var1);
      float var8 = this.serverPitch(var1);
      float var9 = var7 + (float)Math.max(Math.min(Mth.wrapDegrees(var5 - var7), 999.0), -999.0);
      float var10 = Mth.clamp(var8 + (float)Math.max(Math.min(var6 - var8, 999.0), -999.0), -90.0F, 90.0F);
      Minecraft var11 = Minecraft.getInstance();
      int var12 = !var11.options.smoothCamera && var11.options.getCameraType().isFirstPerson() && var1.isScoping() ? 1 : 0;
      double var13 = (Double)var11.options.sensitivity().get();
      double var15 = var13 * 0.6F + 0.2F;
      double var17 = var15 * var15 * var15 * (var12 != 0 ? 1.0 : 8.0);
      var9 = RecoveredUaClass.quantize(var9, var17);
      var10 = RecoveredUaClass.quantize(var10, var17);
      RecoveredTeClass.updateExact(new RecoveredTdClass(var9, var10), 10, 2);
      if (var3) {
         var1.setYRot(var9);
         var1.setXRot(var10);
      }
   }

   private void pinHolyWorldCamera(LocalPlayer var1) {
      this.lockHolyWorldCamera(var1);
      RecoveredTbClass.setFreeYaw(holyWorldCamYaw);
      RecoveredTbClass.setFreePitch(holyWorldCamPitch);
      RecoveredTbClass.setActive(true);
   }

   private Vec2 computeFuntimeTargetAngle(LocalPlayer var1, LivingEntity var2) {
      Vec3 var3 = var1.getEyePosition();
      Vec3 var4 = RecoveredSlClass.getClosestPoint(var3, var2.getBoundingBox());
      Vec3 var5 = var4.subtract(var3);
      double var6 = Math.hypot(var5.x, var5.z);
      if (var6 < 1.0E-4) {
         return null;
      }

      float var8 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var5.z, var5.x)) - 90.0);
      float var9 = Mth.clamp((float)(-Math.toDegrees(Math.atan2(var5.y, var6))), -90.0F, 90.0F);
      return new Vec2(var8, var9);
   }

   private void ensureHolyWorldSnapTarget() {
      if (!holyWorldHoldingSnap) {
         holyWorldHeldLateral = nextHolyWorldLateral();
         holyWorldHeldYawSmooth = nextHolyWorldUniqueSpeed(72.0F, 148.0F, true);
         holyWorldHeldPitchSmooth = nextHolyWorldUniqueSpeed(64.0F, 132.0F, false);
         if (Math.abs(holyWorldHeldYawSmooth - holyWorldHeldPitchSmooth) < 7.0F) {
            holyWorldHeldPitchSmooth = nextHolyWorldUniqueSpeed(64.0F, 132.0F, false);
         }

         holyWorldHoldingSnap = true;
      }
   }

   private Vec2 nextFuntimeJitter(float var1, float var2) {
      if (++this.funtimeJitterTick >= 2) {
         this.funtimeJitterTick = 0;
         ThreadLocalRandom var3 = ThreadLocalRandom.current();
         this.funtimeJitterYaw = var3.nextFloat(-20.0F, 20.0F);
         this.funtimeJitterPitch = var3.nextFloat(-10.0F, 10.0F);
      }

      this.funtimeJitterCurYaw = Mth.lerp(0.6F, this.funtimeJitterCurYaw, this.funtimeJitterYaw);
      this.funtimeJitterCurPitch = Mth.lerp(0.6F, this.funtimeJitterCurPitch, this.funtimeJitterPitch);
      float var8 = var1 + this.funtimeJitterCurYaw;
      float var4 = Mth.clamp(var2 + this.funtimeJitterCurPitch, -90.0F, 90.0F);
      return new Vec2(var8, var4);
   }

   private void seed(LocalPlayer var1) {
      float var2 = this.serverYaw(var1);
      float var3 = this.serverPitch(var1);
      this.lerpYaw = var2;
      this.lerpPitch = var3;
      this.lerpReady = true;
      this.resetFuntimeState();
      this.resetLony(var2, var3);
      this.lonyLastTarget = null;
      this.holySpeedAcceleration = 0.0F;
      this.holyBack = false;
      this.lastYaw = var2;
      this.lastPitch = var3;
   }

   public void reset() {
      this.lerpReady = false;
      this.resetFuntimeState();
      this.lonyLastTarget = null;
      this.lastTarget = null;
      this.holySpeedAcceleration = 0.0F;
      this.holyBack = false;
      this.lonyReverseSmooth = false;
      this.lonySmooth = 0.0F;
      holyWorldHoldingSnap = false;
      holyWorldCamValid = false;
   }

   private void storeFuntimeOffset(float var1, float var2) {
      ThreadLocalRandom var3 = ThreadLocalRandom.current();
      float var4 = (var3.nextBoolean() ? 1.0F : -1.0F) * var3.nextFloat(18.0F, 24.0F);
      float var5 = var3.nextFloat(12.0F, 16.0F);
      int var6 = var2 + var5 <= 90.0F ? 1 : 0;
      int var7 = var2 - var5 >= -90.0F ? 1 : 0;
      float var8 = var6 != 0 && var7 != 0 ? (var3.nextBoolean() ? 1.0F : -1.0F) : (var7 != 0 ? -1.0F : 1.0F);
      this.funtimeOffsetYaw = var1 + var4;
      this.funtimeOffsetPitch = Mth.clamp(var2 + var8 * var5, -90.0F, 90.0F);
      this.funtimeOffsetValid = true;
      this.resetFuntimeJitter();
   }

   private float wrapLerp(float var1, float var2, float var3) {
      return var2 + var1 * Mth.wrapDegrees(var3 - var2);
   }

   private float randomLerp(float var1, float var2) {
      return Mth.lerp(RANDOM.nextFloat(), var1, var2);
   }

   private void updateLonyGriefRotation(LocalPlayer var1, LivingEntity var2) {
      if (this.lonyLastTarget != var2) {
         this.resetLony(this.serverYaw(var1), this.serverPitch(var1));
         this.lonyLastTarget = var2;
      }

      AABB var3 = var2.getBoundingBox();
      Vec3 var4 = var1.getEyePosition(1.0F);
      Vec3 var5 = var3.getCenter().subtract(var4);
      float var6 = yawTo(var5);
      float var7 = pitchTo(var5);
      float var8 = this.serverYaw(var1);
      float var9 = this.serverPitch(var1);
      Vec3 var10 = var4.add(Vec3.directionFromRotation(var9, var8).scale(999.0));
      boolean var11 = var3.inflate(-0.5).clip(var4, var10).isPresent();
      if (this.lonyReverseSmooth) {
         if (this.lonySmooth >= -0.01F) {
            this.lonySmooth = this.lonySmooth - (Math.abs(Mth.wrapDegrees(var6 - this.lonyLastYaw)) > 80.0F ? 0.1F : 0.01F);
         }

         if (this.lonySmooth <= -0.01F) {
            this.lonyReverseSmooth = false;
         }
      } else {
         this.lonySmooth += 0.005F;
         if (this.lonySmooth >= 0.22F || var11) {
            this.lonyReverseSmooth = true;
         }
      }

      float var12 = Math.max(this.lonySmooth, 0.0F);
      float var13 = this.lonyLastYaw + Mth.wrapDegrees(var6 - this.lonyLastYaw) * Mth.clamp(var12 * 10.3F, 0.0F, 1.0F);
      float var14 = this.lonyLastPitch + (var7 - this.lonyLastPitch) * Mth.clamp(var12 / 10.7F, 0.0F, 1.0F);
      float var15 = this.lonyMouseGcd();
      if (var15 != 0.0F) {
         var13 -= (var13 - this.lonyLastYaw) % var15;
         var14 -= (var14 - this.lonyLastPitch) % var15;
      }

      var14 = Mth.clamp(var14, -89.0F, 89.0F);
      this.lonyLastYaw = var13;
      this.lonyLastPitch = var14;
      this.lerpYaw = var13;
      this.lerpPitch = var14;
      RecoveredTeClass.update(new RecoveredTdClass(var13, var14), 360.0F, 360.0F, 0.0F, 5.0F, 1, 5, false);
   }

   private Vec3 getHolyWorldAimPoint(LocalPlayer var1, LivingEntity var2, float var3) {
      AABB var4 = var2.getBoundingBox();
      Vec3 var5 = var1.getEyePosition();
      double var6 = (var4.minX + var4.maxX) * 0.5;
      double var8 = (var4.minZ + var4.maxZ) * 0.5;
      double var10 = var6 - var5.x;
      double var12 = var8 - var5.z;
      double var14 = Math.hypot(var10, var12);
      if (var14 < 1.0E-4) {
         return new Vec3(var6, (var4.minY + var4.maxY) * 0.5, var8);
      }

      double var16 = -var12 / var14;
      double var18 = var10 / var14;
      double var20 = var4.getXsize() * 0.5 - 0.012;
      double var22 = var4.getZsize() * 0.5 - 0.012;
      double var24 = Double.POSITIVE_INFINITY;
      if (Math.abs(var16) > 1.0E-6) {
         var24 = Math.min(var24, var20 / Math.abs(var16));
      }

      if (Math.abs(var18) > 1.0E-6) {
         var24 = Math.min(var24, var22 / Math.abs(var18));
      }

      double var26 = (var3 - 0.5) * 2.0 * var24;
      return new Vec3(var6 + var16 * var26, (var4.minY + var4.maxY) * 0.5, var8 + var18 * var26);
   }

   private static boolean isDryCrawling(LocalPlayer var0) {
      return var0.getPose() == Pose.SWIMMING && !var0.isInWater() && !var0.isUnderWater();
   }

   private float lonyMouseGcd() {
      double var1 = (Double)Minecraft.getInstance().options.sensitivity().get();
      double var3 = var1 * 0.6 + 0.2;
      return (float)(Math.pow(var3, 3.0) * 0.8) * 0.15F;
   }

   private static float nextHolyWorldLateral() {
      if (holyWorldAimIndex >= HOLY_WORLD_LATERALS.length) {
         rebuildHolyWorldAimOrder();
      }

      float var0 = HOLY_WORLD_LATERALS[holyWorldAimIndex++];

      for (int var1 = 0;
         !Float.isNaN(holyWorldLastLateral) && Math.abs(var0 - holyWorldLastLateral) < 0.38F && var1++ < 48;
         var0 = HOLY_WORLD_LATERALS[holyWorldAimIndex++]
      ) {
         if (holyWorldAimIndex >= HOLY_WORLD_LATERALS.length) {
            rebuildHolyWorldAimOrder();
         }
      }

      holyWorldLastLateral = var0;
      return var0;
   }

   public void tick(
      AttackAuraModule var1,
      LocalPlayer var2,
      LivingEntity var3,
      String var4,
      String var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9,
      double var10
   ) {
      if (var2 != null && var3 != null && var3.isAlive()) {
         if (this.lastTarget != var3) {
            this.seed(var2);
            this.lastTarget = var3;
         }

         if (ElytraTargetModule.INSTANCE.isEnabled() && var2.isFallFlying()) {
            this.applySkycoreRotation(var2, ElytraTargetModule.INSTANCE.predictDonor(var3), var9);
            this.lastYaw = this.serverYaw(var2);
            this.lastPitch = this.serverPitch(var2);
         } else if (isDryCrawling(var2)) {
            this.updateCrawlingRotation(var2, var3, var9);
            this.lastYaw = this.serverYaw(var2);
            this.lastPitch = this.serverPitch(var2);
         } else {
            boolean var12 = "Snaps".equals(var5);
            if ("Holy World".equals(var4)
               || "Legit".equals(var4)
               || "Funtime".equals(var4)
               || !var12
               || !(var2.getAttackStrengthScale(1.0F) < 0.95F)
               || var7
               || var8) {
               switch (var4) {
                  case "HvH":
                     this.sunwayRotation(var2, var3);
                     break;
                  case "Legit":
                     this.updateHolyWorldLegitRotation(var2, var3, var9);
                     break;
                  case "Funtime":
                     this.updateFuntimeRotation(var1, var2, var3, var12, var7, var9);
                     break;
                  default:
                     this.updateReallyWorldRotation(var2, var3, var6, var10, var1);
               }

               this.lastYaw = this.serverYaw(var2);
               this.lastPitch = this.serverPitch(var2);
            }
         }
      }
   }

   private void lockHolyWorldCamera(LocalPlayer var1) {
      if (RecoveredTbClass.isActive()) {
         holyWorldCamYaw = RecoveredTbClass.getFreeYaw();
         holyWorldCamPitch = RecoveredTbClass.getFreePitch();
      } else {
         holyWorldCamYaw = var1.getYRot();
         holyWorldCamPitch = var1.getXRot();
      }

      holyWorldCamValid = true;
      RecoveredTbClass.setFreeYaw(holyWorldCamYaw);
      RecoveredTbClass.setFreePitch(holyWorldCamPitch);
      RecoveredTbClass.setActive(true);
   }

   private float serverYaw(LocalPlayer var1) {
      return RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var1.getYRot();
   }

   public void pinCameraForFuntime(LocalPlayer var1) {
      this.pinHolyWorldCamera(var1);
   }

   private static float pitchTo(Vec3 var0) {
      return Mth.clamp((float)(-Math.toDegrees(Math.atan2(var0.y, Math.hypot(var0.x, var0.z)))), -90.0F, 90.0F);
   }

   private void applyFuntimeRotation(LocalPlayer var1, LivingEntity var2, boolean var3, boolean var4) {
      if (!var1.isFallFlying()) {
         this.pinHolyWorldCamera(var1);
         float var5 = holyWorldCamYaw;
         float var6 = holyWorldCamPitch;
         Vec2 var7 = this.computeFuntimeTargetAngle(var1, var2);
         if (var7 != null) {
            float var8;
            float var9;
            if (var3) {
               this.storeFuntimeOffset(var7.x, var7.y);
               var8 = var7.x;
               var9 = var7.y;
               this.funtimeTicksSinceHit = 0;
            } else {
               float var10 = this.funtimeOffsetValid && this.funtimeTicksSinceHit < 9 ? this.funtimeOffsetYaw : this.serverYaw(var1);
               float var11 = this.funtimeOffsetValid && this.funtimeTicksSinceHit < 9 ? this.funtimeOffsetPitch : this.serverPitch(var1);
               Vec2 var12 = this.nextFuntimeJitter(var10, var11);
               var8 = var12.x;
               var9 = var12.y;
            }

            RecoveredTeClass.update(new RecoveredTdClass(var8, var9), 360.0F, 360.0F, 360.0F, 360.0F, var3 ? 1 : 2, 6, var4);
            RecoveredTbClass.setFreeYaw(var5);
            RecoveredTbClass.setFreePitch(var6);
            RecoveredTbClass.setActive(true);
            this.lastYaw = var8;
            this.lastPitch = var9;
         }
      }
   }

   private void updateCrawlingRotation(LocalPlayer var1, LivingEntity var2, boolean var3) {
      Vec3 var4 = var1.getEyePosition(1.0F);
      AABB var5 = var2.getBoundingBox();
      Vec3 var6 = new Vec3(
         Mth.clamp(var4.x, var5.minX + 0.05, var5.maxX - 0.05),
         Mth.clamp(var4.y, var5.minY + 0.1, var5.maxY - 0.1),
         Mth.clamp(var4.z, var5.minZ + 0.05, var5.maxZ - 0.05)
      );
      Vec3 var7 = var6.subtract(var4);
      if (!(var7.lengthSqr() < 1.0E-6)) {
         float var8 = this.serverYaw(var1);
         float var9 = this.serverPitch(var1);
         float var10 = yawTo(var7);
         float var11 = pitchTo(var7);
         float var12 = Mth.clamp(Mth.wrapDegrees(var10 - var8), -24.0F, 24.0F);
         float var13 = Mth.clamp(var11 - var9, -14.0F, 14.0F);
         float var14 = var8 + var12;
         float var15 = Mth.clamp(var9 + var13, -89.0F, 89.0F);
         float var16 = RecoveredTgClass.getGCDValue();
         if (var16 > 0.0F) {
            var14 = var8 + Math.round((var14 - var8) / var16) * var16;
            var15 = var9 + Math.round((var15 - var9) / var16) * var16;
         }

         this.lerpYaw = var14;
         this.lerpPitch = var15;
         this.lerpReady = true;
         RecoveredTeClass.update(new RecoveredTdClass(var14, var15), 120.0F, 80.0F, 120.0F, 80.0F, 0, 1, var3);
      }
   }

   public void applyFuntimeSnapBeforeAttack(AttackAuraModule var1, LocalPlayer var2, LivingEntity var3, boolean var4) {
      holyWorldHoldingSnap = false;
      this.applyFuntimeRotation(var2, var3, true, var4);
   }

   private static float nextHolyWorldUniqueSpeed(float var0, float var1, boolean var2) {
      float[] var3 = var2 ? HOLY_WORLD_RECENT_YAW : HOLY_WORLD_RECENT_PITCH;
      int var4 = var2 ? holyWorldRecentYawCount : holyWorldRecentPitchCount;
      float var5 = var0;

      for (int var6 = 0; var6 < 64; var6++) {
         var5 = var0 + HOLY_WORLD_RNG.nextFloat() * (var1 - var0);
         byte var7 = 1;
         int var8 = Math.min(var4, var3.length);

         for (int var9 = 0; var9 < var8; var9++) {
            if (Math.abs(var5 - var3[var9]) < 7.0F) {
               var7 = 0;
               break;
            }
         }

         if (var7 != 0) {
            break;
         }
      }

      if (var2) {
         HOLY_WORLD_RECENT_YAW[holyWorldRecentYawCount % HOLY_WORLD_RECENT_YAW.length] = var5;
         holyWorldRecentYawCount++;
      } else {
         HOLY_WORLD_RECENT_PITCH[holyWorldRecentPitchCount % HOLY_WORLD_RECENT_PITCH.length] = var5;
         holyWorldRecentPitchCount++;
      }

      return var5;
   }

   static {
      rebuildHolyWorldAimOrder();
   }
}
