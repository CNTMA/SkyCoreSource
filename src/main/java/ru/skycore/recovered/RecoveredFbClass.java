package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class RecoveredFbClass {
   private static float lastYaw = Float.NaN;
   private static float lastDelta;
   private static boolean pendingDelta;
   private static boolean actionFlag;
   private static float lastPitch = Float.NaN;
   private static float actionDelta;
   private static int nudge;

   public static void markAction() {
      actionFlag = true;
   }

   public static void reset() {
      lastYaw = Float.NaN;
      lastPitch = Float.NaN;
      actionDelta = 0.0F;
      lastDelta = 0.0F;
      actionFlag = false;
      pendingDelta = false;
   }

   public static void beforeMovementPacket() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         reset();
      } else {
         if (actionFlag && pendingDelta) {
            actionDelta = lastDelta;
            pendingDelta = false;
         }

         actionFlag = false;
         float var1 = var0.getYRot();
         float var2 = var0.getXRot();
         if (Float.isNaN(Float.NaN)) {
            lastYaw = var1;
            lastPitch = var2;
         } else if (var1 != Float.NaN || var2 != Float.NaN) {
            float var3 = Math.abs(var1 - Float.NaN);
            lastDelta = var3;
            pendingDelta = true;
            lastYaw = var0.getYRot();
            lastPitch = var2;
         }
      }
   }

   private RecoveredFbClass() {
   }
}
