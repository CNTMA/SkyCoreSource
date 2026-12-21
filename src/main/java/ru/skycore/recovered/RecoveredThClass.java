package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.skycore.module.combat.CrystalAuraModule;

public final class RecoveredThClass {
   public static final RecoveredThClass INSTANCE = new RecoveredThClass();
   private int priority;
   public static final RecoveredThClass instance = INSTANCE;
   private int idleTicks;
   private RecoveredThClass.RotationTask currentTask = RecoveredThClass.RotationTask.IDLE;
   private int timeout;
   private float yawReturnSpeed;
   private float pitchReturnSpeed;

   public static void update(RecoveredTdClass var0, float var1, float var2, float var3, float var4, int var5, int var6, boolean var7) {
      if (RecoveredUfClass.isActive()) {
         RecoveredThClass var8 = INSTANCE;
         if (var8.priority <= var6) {
            if (var8.currentTask == RecoveredThClass.RotationTask.IDLE && !var7) {
               RecoveredTbClass.setActive(true);
            }

            RecoveredSsClass.setClientLook(var7);
            var8.yawReturnSpeed = var3;
            var8.pitchReturnSpeed = var4;
            var8.timeout = var5;
            var8.priority = var6;
            var8.currentTask = RecoveredThClass.RotationTask.AIM;
            var8.updateRotation(var0, var1, var2);
         }
      }
   }

   public static void init() {
   }

   private float smoothRotation(float var1, float var2, float var3) {
      float var4 = Mth.wrapDegrees(var2 - var1);
      if (var3 == 0.0F) {
         return var2;
      }

      float var5 = Math.abs(var4 / var3) * Math.signum(var4);
      if (Math.abs(var5) > Math.abs(var4)) {
         var5 = var4;
      }

      float var6 = RecoveredTgClass.getSens(var5);
      float var7 = RecoveredTgClass.getGCDValue();
      return var1 + var6 - (var7 == 0.0F ? 0.0F : var6 % var7);
   }

   public static void tickIdle() {
      INSTANCE.tickIdleInternal();
   }

   private void tickIdleInternal() {
      if (!RecoveredUfClass.isActive()) {
         this.stopRotation();
      } else if (!CrystalAuraModule.INSTANCE.isEnabled() && !RecoveredFaClass.ownsRotationLoop()) {
         if (this.currentTask == RecoveredThClass.RotationTask.AIM && this.idleTicks > this.timeout) {
            this.currentTask = RecoveredThClass.RotationTask.RESET;
         }

         if (this.currentTask == RecoveredThClass.RotationTask.RESET) {
            RecoveredTdClass var1 = new RecoveredTdClass(RecoveredTbClass.getFreeYaw(), RecoveredTbClass.getFreePitch());
            if (this.updateRotation(var1, this.yawReturnSpeed, this.pitchReturnSpeed)) {
               this.stopRotation();
            }
         }

         this.idleTicks++;
      }
   }

   public void stopRotation() {
      this.currentTask = RecoveredThClass.RotationTask.IDLE;
      this.priority = 0;
      if (!RecoveredTeClass.INSTANCE.isRotating()) {
         RecoveredSsClass.releaseToFreeLook();
      }
   }

   private boolean updateRotation(RecoveredTdClass var1, float var2, float var3) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 == null) {
         return false;
      }

      float var5 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var4.getYRot();
      float var6 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var4.getXRot();
      float var7 = this.smoothRotation(var5, var1.getYaw(), var2);
      float var8 = Mth.clamp(this.smoothRotation(var6, var1.getPitch(), var3), -90.0F, 90.0F);
      if (RecoveredSsClass.isClientLook()) {
         var4.setYRot(var7);
         var4.setXRot(var8);
         RecoveredSsClass.syncServerFromPlayer();
      } else {
         RecoveredSsClass.applyExact(var7, var8);
      }

      this.idleTicks = 0;
      return new RecoveredTdClass(
               RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var4.getYRot(),
               RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var4.getXRot()
            )
            .getDelta(var1)
         < 1.0F;
   }

   public static void update(RecoveredTdClass var0, float var1, float var2, int var3, int var4) {
      update(var0, var1, var1, var2, var2, var3, var4, false);
   }

   private RecoveredThClass() {
   }

   public boolean isRotating() {
      return this.currentTask != RecoveredThClass.RotationTask.IDLE;
   }

   public enum RotationTask {
      AIM,
      IDLE,
      RESET;

      RotationTask() {
      }
   }
}
