package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class RecoveredFaClass {
   private static RecoveredFaClass.Phase phase = RecoveredFaClass.Phase.IDLE;
   private static final float SAFE_RETURN_PITCH_SPEED = 35.0F;
   private static float pendingPitchTol;
   private static float yawSpeedLimit = 180.0F;
   private static float pitchSpeedLimit = 180.0F;
   private static RecoveredFcClass returnTarget;
   private static float yawTolerance = 1.0E-4F;
   private static float pendingPitchSpeed;
   private static boolean bodyOwnedBySkycore;
   private static int pendingTickCounter;
   private static float pitchTolerance = 1.0E-4F;
   private static float pendingYawSpeed;
   private static boolean pendingSilent;
   private static int pendingTicks;
   private static int yawBudgetTick = Integer.MIN_VALUE;
   private static boolean silentAim;
   private static float pendingYawTol;
   private static int pendingPriority;
   private static int activePriority;
   private static long aimStartedMs;
   private static final float SAFE_RETURN_YAW_SPEED = 55.0F;
   private static float yawBudgetSpent;
   private static int aimIdleTicks;
   private static float lastSentYaw = Float.NaN;
   private static final int CRYSTAL_AURA_PRIORITY = 50;
   private static RecoveredFcClass pendingTarget;
   private static float lastSentPitch = Float.NaN;

   private static boolean stepToward(RecoveredFcClass var0, float var1, float var2, float var3, float var4) {
      LocalPlayer var5 = Minecraft.getInstance().player;
      if (var5 == null) {
         return false;
      }

      float var6 = var5.getYRot();
      float var7 = var5.getXRot();
      if (RecoveredTbClass.isActive()) {
         var6 = RecoveredSsClass.getServerYaw();
         var7 = RecoveredSsClass.getServerPitch();
      }

      float var8 = Mth.wrapDegrees(var0.yaw() - var6);
      float var9 = var0.pitch() - var7;
      float var10 = Math.abs(var8) + Math.abs(var9);
      float var11 = var10 == 0.0F ? 0.0F : Math.abs(var8 / var10) * Math.max(0.0F, var1);
      float var12 = var10 == 0.0F ? 0.0F : Math.abs(var9 / var10) * Math.max(0.0F, var2);
      float var13 = Math.min(Math.abs(var8), var11);
      float var14 = Math.min(Math.abs(var9), var12);
      float var15 = Mth.clamp(var7 + RecoveredFdClass.applyGcd(Mth.clamp(var9, -var14, var14)), -90.0F, 90.0F);
      float var16 = var6 + RecoveredFdClass.applyGcd(Mth.clamp(var8, -var13, var13));
      if (!applyBody(var16, var15)) {
         return false;
      }

      float var17 = RecoveredSsClass.getServerYaw();
      float var18 = RecoveredSsClass.getServerPitch();
      float var19 = Math.abs(Mth.wrapDegrees(var0.yaw() - var17));
      float var20 = Math.abs(var0.pitch() - var18);
      return var19 <= var3 && var20 <= var4;
   }

   private RecoveredFaClass() {
   }

   private static void queuePending(RecoveredFcClass var0, float var1, float var2, float var3, float var4, int var5, boolean var6) {
      int var7 = pendingTarget != null && pendingTickCounter <= 1 && var5 < pendingPriority ? 0 : 1;
      if (var7 != 0) {
         pendingTarget = var0;
         pendingYawSpeed = var1;
         pendingPitchSpeed = var2;
         pendingYawTol = var3;
         pendingPitchTol = var4;
         pendingPriority = var5;
         pendingSilent = var6;
         pendingTickCounter = 0;
      }
   }

   public static boolean blockedByPriority(int var0) {
      return activePriority > var0;
   }

   public static boolean ownsRotationLoop() {
      return phase != RecoveredFaClass.Phase.IDLE || pendingTarget != null;
   }

   private static void clearPending() {
      pendingTarget = null;
      pendingPriority = 0;
      pendingTickCounter = 0;
   }

   public static float lastSentPitch() {
      return lastSentPitch;
   }

   public static void onClientTick() {
      RecoveredEwClass.tickIdleFollow();
      if (pendingTarget != null) {
         pendingTickCounter++;
      }

      if (phase == RecoveredFaClass.Phase.AIM && ++aimIdleTicks > 3) {
         phase = RecoveredFaClass.Phase.RESET;
         returnTarget = RecoveredFcClass.fromFreeLook();
      }

      if (phase == RecoveredFaClass.Phase.RESET) {
         if (pendingTarget != null && pendingPriority > 0 && pendingTickCounter <= 1) {
            RecoveredFcClass var0 = pendingTarget;
            float var1 = pendingYawSpeed;
            float var2 = pendingPitchSpeed;
            float var3 = pendingYawTol;
            float var4 = pendingPitchTol;
            int var5 = pendingPriority;
            boolean var6 = pendingSilent;
            clearPending();
            startAim(var0, var1, var2, var3, var4, var5, var6, true);
         } else {
            returnTarget = RecoveredFcClass.fromFreeLook();
            if (stepToward(returnTarget, 55.0F, 35.0F, 1.0F, 1.0F)) {
               completeReset();
            }
         }
      }
   }

   private static boolean applyBody(float var0, float var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return false;
      }

      float var3 = Float.isFinite(var1) ? Mth.clamp(var1, -90.0F, 90.0F) : (Float.isFinite(lastSentPitch) ? lastSentPitch : var2.getXRot());
      ensureSilentFreeLook();
      RecoveredTeClass.update(new RecoveredTdClass(var0, var3), 2500.0F, 2500.0F, 2500.0F, 2500.0F, 2, 50, false);
      return RecoveredTeClass.INSTANCE.isAimingAtPriority(50);
   }

   private static void ensureSilentFreeLook() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         if (!RecoveredTbClass.isActive()) {
            int var1 = !(Math.abs(Mth.wrapDegrees(var0.getYRot() - RecoveredSsClass.getFreeYaw())) > 1.0F)
                  && !(Math.abs(var0.getXRot() - RecoveredSsClass.getFreePitch()) > 1.0F)
               ? 0
               : 1;
            if (var1 != 0 && (RecoveredSsClass.getFreeYaw() != 0.0F || RecoveredSsClass.getFreePitch() != 0.0F || RecoveredEwClass.hasCaptured())) {
               if (RecoveredEwClass.hasCaptured()) {
                  RecoveredTbClass.setFreeYaw(RecoveredEwClass.getYaw());
                  RecoveredTbClass.setFreePitch(RecoveredEwClass.getPitch());
               }

               RecoveredSsClass.activatePreservingFreeLook();
            } else {
               RecoveredTbClass.setFreeYaw(var0.getYRot());
               RecoveredTbClass.setFreePitch(var0.getXRot());
               RecoveredTbClass.setActive(true);
            }
         }

         RecoveredSsClass.setClientLook(false);
         bodyOwnedBySkycore = true;
         RecoveredEwClass.setRotationLock(true);
      }
   }

   public static void recordSentRotation() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         lastSentYaw = Float.NaN;
         lastSentPitch = Float.NaN;
      } else {
         lastSentYaw = var0.getYRot();
         lastSentPitch = var0.getXRot();
      }
   }

   public static void hardReset() {
      yawBudgetTick = Integer.MIN_VALUE;
      phase = RecoveredFaClass.Phase.IDLE;
      activePriority = 0;
      silentAim = false;
      bodyOwnedBySkycore = false;
      aimIdleTicks = 0;
      returnTarget = null;
      lastSentYaw = Float.NaN;
      lastSentPitch = Float.NaN;
      clearPending();
      RecoveredEwClass.setRotationLock(false);
      RecoveredTeClass.INSTANCE.stopRotationIfPriority(50);
      if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
         RecoveredSsClass.releaseToFreeLook();
      }

      RecoveredEwClass.reset();
   }

   public static void finish() {
      pendingTarget = null;
      if (bodyOwnedBySkycore && RecoveredTbClass.isActive()) {
         phase = RecoveredFaClass.Phase.RESET;
         returnTarget = RecoveredFcClass.fromFreeLook();
         aimIdleTicks = 0;
      } else {
         completeReset();
      }
   }

   private static float spendYawBudget(float var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return 0.0F;
      }

      int var2 = var1.tickCount;
      if (var2 != yawBudgetTick) {
         yawBudgetTick = var2;
         yawBudgetSpent = 0.0F;
      }

      float var3 = 180.0F - yawBudgetSpent;
      if (var3 <= 0.0F) {
         return 0.0F;
      }

      float var4 = Mth.clamp(var0, -var3, var3);
      yawBudgetSpent = yawBudgetSpent + Math.abs(var4);
      return var4;
   }

   public static void abandon() {
      finish();
   }

   public static boolean isAiming() {
      return phase == RecoveredFaClass.Phase.AIM;
   }

   public static float lastSentYaw() {
      return lastSentYaw;
   }

   public static boolean apply(RecoveredFcClass var0, float var1, float var2, float var3, float var4, int var5, boolean var6) {
      if (activePriority > var5) {
         queuePending(var0, var1, var2, var3, var4, var5, var6);
         return false;
      } else {
         return startAim(var0, var1, var2, var3, var4, var5, var6, false);
      }
   }

   private static void completeReset() {
      phase = RecoveredFaClass.Phase.IDLE;
      activePriority = 0;
      silentAim = false;
      bodyOwnedBySkycore = false;
      returnTarget = null;
      aimIdleTicks = 0;
      RecoveredEwClass.captureFromFreeLook();
      RecoveredEwClass.setRotationLock(false);
      RecoveredTeClass.INSTANCE.stopRotationIfPriority(50);
      if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
         RecoveredSsClass.releaseToFreeLook();
      }
   }

   public static boolean usesSilentBody() {
      return RecoveredTbClass.isActive() && (activePriority >= 50 || ownsRotationLoop());
   }

   public static void convergeAim(float var0, float var1) {
      ensureSilentFreeLook();
      if (activePriority < 50) {
         activePriority = 50;
         phase = RecoveredFaClass.Phase.AIM;
      }

      aimStartedMs = System.currentTimeMillis();
      aimIdleTicks = 0;
      phase = RecoveredFaClass.Phase.AIM;
      RecoveredFcClass var2 = new RecoveredFcClass(var0, var1);
      int var3 = 0;

      while (var3 < 256 && !stepToward(var2, 180.0F, 180.0F, 0.05F, 0.05F)) {
         var3++;
      }
   }

   public static boolean apply(RecoveredFcClass var0, float var1, int var2, boolean var3) {
      return apply(var0, var1, var1, var1, var1, var2, var3);
   }

   private static boolean startAim(RecoveredFcClass var0, float var1, float var2, float var3, float var4, int var5, boolean var6, boolean var7) {
      silentAim = var6;
      if (var5 >= 50 && !var6) {
         ensureSilentFreeLook();
      }

      yawSpeedLimit = var1;
      pitchSpeedLimit = var2;
      yawTolerance = var3;
      pitchTolerance = var4;
      activePriority = var5;
      aimStartedMs = System.currentTimeMillis();
      aimIdleTicks = 0;
      phase = RecoveredFaClass.Phase.AIM;
      return stepToward(var0, var1, var2, var3, var4);
   }

   public enum Phase {
      RESET,
      AIM,
      IDLE;

      Phase() {
      }
   }
}
