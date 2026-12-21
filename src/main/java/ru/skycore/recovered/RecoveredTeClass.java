package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class RecoveredTeClass {
   private boolean sourceRotation;
   private float currentPitchReturnSpeed;
   private RecoveredTdClass targetRotation;
   public static final RecoveredTeClass INSTANCE = new RecoveredTeClass();
   private float currentYawSpeed;
   private RecoveredTeClass.RotationTask currentTask = RecoveredTeClass.RotationTask.IDLE;
   private int idleTicks;
   private float currentPitchSpeed;
   private float currentYawReturnSpeed;
   private float lastPitch;
   private int currentPriority;
   public static final RecoveredTeClass instance = INSTANCE;
   private int currentTimeout;
   private boolean clientLook;
   private float lastYaw;

   public boolean isAimingAtPriority(int var1) {
      return this.currentTask == RecoveredTeClass.RotationTask.AIM && this.currentPriority == var1;
   }

   public static void update(RecoveredTdClass var0, float var1, float var2, int var3, int var4) {
      update(var0, var1, var1, var2, var2, var3, var4, false);
   }

   public static void tickIdle() {
      INSTANCE.tickIdleInternal();
   }

   public RecoveredTdClass targetRotation() {
      return this.targetRotation;
   }

   public static boolean canClaim(int var0) {
      return INSTANCE.currentTask != RecoveredTeClass.RotationTask.AIM || INSTANCE.currentPriority <= var0;
   }

   public static void update(RecoveredTdClass var0, float var1, float var2, float var3, int var4, int var5) {
      update(var0, var1, var2, var3, var3, var4, var5, false);
   }

   private boolean updateRotationRelease(RecoveredTdClass var1, float var2, float var3) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 == null) {
         return false;
      }

      float var5 = this.clientLook ? var4.getYRot() : RecoveredSsClass.getServerYaw();
      float var6 = this.clientLook ? var4.getXRot() : RecoveredSsClass.getServerPitch();
      float var7 = Mth.wrapDegrees(var1.getYaw() - var5);
      float var8 = var1.getPitch() - var6;
      float var9 = Math.min(Math.abs(var7), var2);
      float var10 = Math.min(Math.abs(var8), var3);
      float var11 = RecoveredTgClass.getGCDValue();
      float var12 = RecoveredTgClass.getSens(Mth.clamp(var7, -var9, var9));
      float var13 = var5 + var12 - (var11 == 0.0F ? 0.0F : var12 % var11);
      float var14 = RecoveredTgClass.getSens(Mth.clamp(var8, -var10, var10));
      float var15 = Mth.clamp(var6 + var14, -90.0F, 90.0F);
      float var16 = var15 - (var11 == 0.0F ? 0.0F : var15 % var11);
      this.applyToPlayer(var4, var13, var16);
      this.lastYaw = this.clientLook ? var4.getYRot() : RecoveredSsClass.getServerYaw();
      this.lastPitch = this.clientLook ? var4.getXRot() : RecoveredSsClass.getServerPitch();
      this.idleTicks = 0;
      return new RecoveredTdClass(this.lastYaw, this.lastPitch).getDelta(var1) < 1.0F;
   }

   public static void update(RecoveredTdClass var0, float var1, int var2, int var3) {
      update(var0, var1, var1, 360.0F, 360.0F, var2, var3, false);
   }

   public static void updateHolyworld(RecoveredTdClass var0, float var1, float var2, float var3, float var4, int var5, int var6, boolean var7) {
      update(var0, var1, var2, var3, var4, var5, var6, var7);
   }

   private static void preserveHandAngles(LocalPlayer var0) {
      var0.yRotO = RecoveredSsClass.getFreeYaw();
      var0.xRotO = RecoveredSsClass.getFreePitch();
   }

   public static void update(RecoveredTdClass var0, float var1, float var2, float var3, float var4, int var5, int var6, boolean var7) {
      if (RecoveredUfClass.isActive()) {
         RecoveredTeClass var8 = INSTANCE;
         if (canClaim(var6)) {
            if (!var7 && !RecoveredTbClass.isActive()) {
               LocalPlayer var9 = Minecraft.getInstance().player;
               if (var9 != null) {
                  RecoveredTbClass.setFreeYaw(var9.getYRot());
                  RecoveredTbClass.setFreePitch(var9.getXRot());
                  var8.lastYaw = var9.getYRot();
                  var8.lastPitch = var9.getXRot();
               }

               RecoveredTbClass.setActive(true);
            }

            var8.sourceRotation = false;
            var8.clientLook = var7;
            RecoveredSsClass.setClientLook(var7);
            var8.targetRotation = var0;
            var8.currentYawSpeed = var1;
            var8.currentPitchSpeed = var2;
            var8.currentYawReturnSpeed = var3;
            var8.currentPitchReturnSpeed = var4;
            var8.currentTimeout = var5;
            var8.currentPriority = var6;
            var8.currentTask = RecoveredTeClass.RotationTask.AIM;
            var8.idleTicks = 0;
            var8.updateRotationRelease(var8.targetRotation, var8.currentYawSpeed, var8.currentPitchSpeed);
         }
      }
   }

   private void applyReset() {
      RecoveredTdClass var1 = new RecoveredTdClass(RecoveredTbClass.getFreeYaw(), RecoveredTbClass.getFreePitch());
      if (this.updateRotationRelease(var1, this.currentYawReturnSpeed, this.currentPitchReturnSpeed)) {
         this.stopRotation();
      }
   }

   private RecoveredTeClass() {
      this.currentYawSpeed = 180.0F;
      this.currentPitchSpeed = 180.0F;
      this.currentYawReturnSpeed = 180.0F;
      this.currentPitchReturnSpeed = 180.0F;
      this.currentTimeout = 5;
      this.targetRotation = RecoveredTdClass.ZERO;
      RecoveredThClass.init();
   }

   public void stopRotationIfPriority(int var1) {
      if (this.currentTask == RecoveredTeClass.RotationTask.AIM && this.currentPriority == var1) {
         this.stopRotation();
      }
   }

   public boolean isRotating() {
      return this.currentTask != RecoveredTeClass.RotationTask.IDLE;
   }

   public static boolean updateExact(RecoveredTdClass var0, int var1, int var2) {
      if (RecoveredUfClass.isActive() && canClaim(var1)) {
         LocalPlayer var3 = Minecraft.getInstance().player;
         if (var3 == null) {
            return false;
         }

         RecoveredTeClass var4 = INSTANCE;
         if (!RecoveredTbClass.isActive()) {
            RecoveredTbClass.setFreeYaw(var3.getYRot());
            RecoveredTbClass.setFreePitch(var3.getXRot());
            RecoveredTbClass.setActive(true);
         }

         var4.sourceRotation = true;
         var4.clientLook = false;
         RecoveredSsClass.setClientLook(false);
         var4.targetRotation = var0;
         var4.currentPriority = var1;
         var4.currentTimeout = var2;
         var4.currentYawReturnSpeed = var4.currentPitchReturnSpeed = 180.0F;
         var4.currentTask = RecoveredTeClass.RotationTask.AIM;
         var4.idleTicks = 0;
         var4.applyToPlayer(var3, var0.getYaw(), var0.getPitch());
         var4.lastYaw = RecoveredSsClass.getServerYaw();
         var4.lastPitch = RecoveredSsClass.getServerPitch();
         return true;
      } else {
         return false;
      }
   }

   private void tickIdleInternal() {
      if (!RecoveredUfClass.isActive()) {
         this.stopRotation();
      } else {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null) {
            if (this.currentTask == RecoveredTeClass.RotationTask.AIM && this.idleTicks > this.currentTimeout) {
               this.currentTask = RecoveredTeClass.RotationTask.RESET;
            }

            if (RecoveredFaClass.ownsRotationLoop()) {
               this.idleTicks++;
            } else {
               if (this.currentTask == RecoveredTeClass.RotationTask.RESET) {
                  this.applyReset();
               }

               this.idleTicks++;
            }
         }
      }
   }

   private void applyToPlayer(LocalPlayer var1, float var2, float var3) {
      float var4 = Mth.clamp(var3, -90.0F, 90.0F);
      if (this.clientLook) {
         var1.setYRot(var2);
         var1.setXRot(var4);
         RecoveredSsClass.syncServerFromPlayer();
      } else {
         RecoveredSsClass.applyExact(var2, var4);
         preserveHandAngles(var1);
      }
   }

   public static boolean updateSourceSnap(RecoveredTdClass var0, int var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var4 == null) {
         return false;
      }

      double var5 = (Double)var3.options.sensitivity().get();
      float var7 = (float)(Math.pow(var5 * 0.6F + 0.2F, 3.0) * 8.0);
      float var8 = (float)(var7 * 0.15);
      float var9 = Math.round(Mth.wrapDegrees(var0.getYaw() - var4.getYRot()) / var8) * var8;
      float var10 = Math.round((var0.getPitch() - var4.getXRot()) / var8) * var8;
      return updateExact(new RecoveredTdClass(var4.getYRot() + var9, var4.getXRot() + var10), var1, var2);
   }

   public static void init() {
   }

   public boolean isSourceRotation() {
      return this.sourceRotation;
   }

   public void stopRotation() {
      this.sourceRotation = false;
      this.currentTask = RecoveredTeClass.RotationTask.IDLE;
      this.currentPriority = 0;
      this.clientLook = false;
      if (!RecoveredThClass.INSTANCE.isRotating() && !RecoveredFaClass.usesSilentBody()) {
         RecoveredSsClass.releaseToFreeLook();
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 != null) {
            preserveHandAngles(var1);
         }
      }
   }

   public enum RotationTask {
      RESET,
      AIM,
      IDLE;

      RotationTask() {
      }
   }
}
