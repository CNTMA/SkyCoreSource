package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class RecoveredEwClass {
   private static float freeYaw;
   private static float freePitch;
   private static boolean captured;
   private static boolean rotationLock;

   public static void captureFromFreeLook() {
      freeYaw = RecoveredSsClass.getFreeYaw();
      freePitch = RecoveredSsClass.getFreePitch();
      captured = true;
   }

   public static void captureFromPlayer() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
            captureFromFreeLook();
         } else {
            freeYaw = var0.getYRot();
            freePitch = var0.getXRot();
            captured = true;
         }
      }
   }

   public static boolean hasCaptured() {
      return captured;
   }

   public static void reset() {
      rotationLock = false;
      captured = false;
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         freeYaw = var0.getYRot();
         freePitch = var0.getXRot();
         captured = true;
      }
   }

   public static void tickIdleFollow() {
      if (!rotationLock && !RecoveredFaClass.ownsRotationLoop()) {
         if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
            freeYaw = RecoveredSsClass.getFreeYaw();
            freePitch = RecoveredSsClass.getFreePitch();
            captured = true;
         } else {
            LocalPlayer var0 = Minecraft.getInstance().player;
            if (var0 != null) {
               freeYaw = var0.getYRot();
               freePitch = var0.getXRot();
               captured = true;
            }
         }
      }
   }

   public static void setRotationLock(boolean var0) {
      if (rotationLock != var0) {
         rotationLock = var0;
         if (var0) {
            snapBodyToFreeLook();
         }
      }
   }

   public static float getPitch() {
      return RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreePitch() : freePitch;
   }

   private static void snapBodyToFreeLook() {
   }

   public static float getYaw() {
      return RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreeYaw() : freeYaw;
   }

   public static RecoveredFcClass snapshot() {
      return new RecoveredFcClass(getYaw(), getPitch());
   }

   private RecoveredEwClass() {
   }
}
