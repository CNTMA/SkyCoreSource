package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class RecoveredSsClass {
   private static float serverYaw;
   private static float lastBodyYaw;
   private static boolean hasLastAngle;
   private static float lastYaw;
   private static float freePitchO;
   private static float previousServerPitch;
   private static float previousServerYaw;
   private static boolean active;
   private static float previousVisualBodyYaw;
   private static boolean visualBodyInitialized;
   private static float lastPitch;
   private static float freePitch;
   private static float serverPitch;
   private static float visualBodyYaw;
   private static float lastHeadYaw;
   private static float freeYawO;
   private static float freeYaw;
   private static boolean clientLook;

   public static void applyRenderInterpolation() {
      if (active && hasLastAngle && clientLook) {
         LocalPlayer var0 = Minecraft.getInstance().player;
         if (var0 == null) {
            hasLastAngle = false;
         } else {
            var0.yRotO = lastYaw;
            var0.xRotO = lastPitch;
            var0.yHeadRotO = lastHeadYaw;
            var0.yBodyRotO = lastBodyYaw;
         }
      }
   }

   private static void rememberRenderAngles(LocalPlayer var0) {
      lastYaw = var0.getYRot();
      lastPitch = var0.getXRot();
      lastHeadYaw = var0.yHeadRot;
      lastBodyYaw = var0.yBodyRot;
      hasLastAngle = true;
   }

   public static void resyncAfterTeleport() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         hasLastAngle = false;
      } else {
         hasLastAngle = false;
         if (active && !clientLook) {
            freeYawO = freeYaw;
            freePitchO = freePitch;
            var0.yRotO = freeYaw;
            var0.xRotO = freePitch;
         } else {
            float var1 = var0.getYRot();
            float var2 = var0.getXRot();
            freeYawO = var1;
            freeYaw = var1;
            freePitchO = var2;
            freePitch = var2;
            var0.yRotO = var1;
            var0.xRotO = var2;
         }

         var0.yBobO = var0.yBob;
         var0.xBobO = var0.xBob;
      }
   }

   public static float getFreeYaw() {
      return freeYaw;
   }

   public static boolean isClientLook() {
      return clientLook;
   }

   public static float getRenderServerYaw(float var0) {
      return previousServerYaw + Mth.wrapDegrees(serverYaw - previousServerYaw) * Mth.clamp(var0, 0.0F, 1.0F);
   }

   public static float getVisualBodyYaw(float var0) {
      float var1 = Mth.wrapDegrees(visualBodyYaw - previousVisualBodyYaw);
      return previousVisualBodyYaw + var1 * Mth.clamp(var0, 0.0F, 1.0F);
   }

   public static float getServerPitch() {
      return serverPitch;
   }

   public static float getRenderServerPitch(float var0) {
      return Mth.lerp(Mth.clamp(var0, 0.0F, 1.0F), previousServerPitch, serverPitch);
   }

   public static float getServerYaw() {
      return serverYaw;
   }

   private static void tickVisualBody() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         visualBodyInitialized = false;
      } else {
         float var1 = active && !clientLook ? serverYaw : var0.getYRot();
         if (!visualBodyInitialized) {
            visualBodyYaw = var0.yBodyRot;
            previousVisualBodyYaw = visualBodyYaw;
            visualBodyInitialized = true;
         } else {
            previousVisualBodyYaw = visualBodyYaw;
         }

         float var2 = Mth.wrapDegrees(var1 - visualBodyYaw);
         visualBodyYaw += var2 * 0.3F;
         float var3 = Mth.wrapDegrees(var1 - visualBodyYaw);
         if (Math.abs(var3) > 50.0F) {
            visualBodyYaw = visualBodyYaw + (var3 - Math.copySign(50.0F, var3));
         }

         visualBodyYaw = Mth.wrapDegrees(visualBodyYaw);
      }
   }

   public static void rotateTo(LocalPlayer var0, Entity var1) {
      if (var0 != null && var1 != null) {
         rotateToPosition(var0, var1.getEyePosition());
      }
   }

   public static void setFreeYaw(float var0) {
      freeYaw = var0;
   }

   public static void clear() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      active = false;
      hasLastAngle = false;
      clientLook = false;
      if (var0 != null) {
         if (freeYaw != 0.0F || freePitch != 0.0F) {
            var0.setYRot(freeYaw);
            var0.setXRot(freePitch);
         }

         serverYaw = var0.getYRot();
         serverPitch = var0.getXRot();
         freeYaw = var0.getYRot();
         freePitch = var0.getXRot();
         freeYawO = freeYaw;
         freePitchO = freePitch;
         visualBodyYaw = previousVisualBodyYaw = var0.yBodyRot;
         visualBodyInitialized = true;
      }
   }

   public static void apply(float var0, float var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null) {
         if (!active) {
            freeYaw = var2.getYRot();
            freePitch = var2.getXRot();
            freeYawO = freeYaw;
            freePitchO = freePitch;
            serverYaw = var2.getYRot();
            serverPitch = var2.getXRot();
            active = true;
         }

         rememberRenderAngles(var2);
         serverYaw += var0;
         serverPitch = Mth.clamp(serverPitch + var1, -90.0F, 90.0F);
         var2.setYRot(serverYaw);
         var2.setXRot(serverPitch);
      }
   }

   public static float renderYaw(Entity var0, float var1) {
      if (active && var0 == Minecraft.getInstance().player) {
         return getFreeYaw(var1);
      } else {
         return var0 == null ? 0.0F : var0.getViewYRot(var1);
      }
   }

   public static void setRotation(float var0, float var1) {
      applyExact(var0, var1);
   }

   public static void releaseToFreeLook() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null && active) {
         float var1 = freeYaw;
         float var2 = freePitch;
         var0.setYRot(var1);
         var0.setXRot(var2);
         var0.yHeadRot = var1;
         var0.yBodyRot = var1;
         serverYaw = var1;
         serverPitch = var2;
      }

      active = false;
      clientLook = false;
      hasLastAngle = false;
   }

   public static float getFovToEntity(LocalPlayer var0, Entity var1) {
      if (var0 != null && var1 != null) {
         double var2 = var1.getX() - var0.getX();
         double var4 = var1.getZ() - var0.getZ();
         float var6 = (float)(Math.toDegrees(Math.atan2(var4, var2)) - 90.0);
         float var7 = Mth.wrapDegrees(var6 - (active ? serverYaw : var0.getYRot()));
         return Math.abs(var7);
      } else {
         return 180.0F;
      }
   }

   public static void applyExact(float var0, float var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null) {
         if (!active) {
            freeYaw = var2.getYRot();
            freePitch = var2.getXRot();
            freeYawO = freeYaw;
            freePitchO = freePitch;
            previousServerYaw = var2.getYRot();
            previousServerPitch = var2.getXRot();
            active = true;
         }

         rememberRenderAngles(var2);
         serverYaw = var0;
         serverPitch = Mth.clamp(var1, -90.0F, 90.0F);
         var2.setYRot(serverYaw);
         var2.setXRot(serverPitch);
      }
   }

   private RecoveredSsClass() {
   }

   public static void beginTick() {
      freeYawO = freeYaw;
      freePitchO = freePitch;
      previousServerYaw = serverYaw;
      previousServerPitch = serverPitch;
      tickVisualBody();
   }

   public static boolean onMouseTurn(double var0, double var2) {
      if (active && !clientLook) {
         freeYaw += (float)(var0 * 0.15);
         freePitch = Mth.clamp(freePitch + (float)(var2 * 0.15), -90.0F, 90.0F);
         return true;
      } else {
         return false;
      }
   }

   public static void deactivateKeepingAim() {
      active = false;
      clientLook = false;
      hasLastAngle = false;
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         serverYaw = var0.getYRot();
         serverPitch = var0.getXRot();
      }
   }

   public static void setClientLook(boolean var0) {
      clientLook = var0;
   }

   public static void syncServerFromPlayer() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         serverYaw = var0.getYRot();
         serverPitch = var0.getXRot();
      }
   }

   public static float getFreePitch(float var0) {
      return var0 == 1.0F ? freePitch : Mth.lerp(var0, freePitchO, freePitch);
   }

   public static void rotateToPosition(LocalPlayer var0, Vec3 var1) {
      if (var0 != null && var1 != null) {
         Vec3 var2 = var1.subtract(var0.getEyePosition());
         double var3 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
         float var5 = (float)Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0F;
         float var6 = (float)(-Math.toDegrees(Math.atan2(var2.y, var3)));
         setRotation(var5, var6);
      }
   }

   public static void activateFreeLook() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null && !active) {
         freeYaw = var0.getYRot();
         freePitch = var0.getXRot();
         freeYawO = freeYaw;
         freePitchO = freePitch;
         serverYaw = var0.getYRot();
         serverPitch = var0.getXRot();
         previousServerYaw = serverYaw;
         previousServerPitch = serverPitch;
         active = true;
      }
   }

   public static void syncEntityRenderRotations(LocalPlayer var0) {
      if (var0 != null && active && !clientLook) {
         var0.yRotO = freeYaw;
         var0.xRotO = freePitch;
         hasLastAngle = false;
      }
   }

   public static void syncFreeLook(float var0, float var1) {
      if (!active) {
         freeYawO = freeYaw;
         freePitchO = freePitch;
         freeYaw = var0;
         freePitch = var1;
      }
   }

   public static void activatePreservingFreeLook() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null && !active) {
         freeYawO = freeYaw;
         freePitchO = freePitch;
         serverYaw = var0.getYRot();
         serverPitch = var0.getXRot();
         previousServerYaw = serverYaw;
         previousServerPitch = serverPitch;
         active = true;
         clientLook = false;
      }
   }

   public static float getFreePitch() {
      return freePitch;
   }

   public static float renderPitch(Entity var0, float var1) {
      if (active && var0 == Minecraft.getInstance().player) {
         return getFreePitch(var1);
      } else {
         return var0 == null ? 0.0F : var0.getViewXRot(var1);
      }
   }

   public static void disengage() {
      if (active) {
         LocalPlayer var0 = Minecraft.getInstance().player;
         if (var0 == null) {
            clear();
         } else {
            float var1 = Mth.wrapDegrees(freeYaw - serverYaw);
            float var2 = freePitch - serverPitch;
            if (Math.abs(var1) < 2.0F && Math.abs(var2) < 2.0F) {
               var0.setYRot(freeYaw);
               var0.setXRot(freePitch);
               clear();
            } else {
               rememberRenderAngles(var0);
               serverYaw += var1 * 0.4F;
               serverPitch = Mth.clamp(serverPitch + var2 * 0.4F, -90.0F, 90.0F);
               var0.setYRot(serverYaw);
               var0.setXRot(serverPitch);
            }
         }
      }
   }

   public static boolean isActive() {
      return active;
   }

   public static float getFreeYaw(float var0) {
      return var0 == 1.0F ? freeYaw : freeYawO + Mth.wrapDegrees(freeYaw - freeYawO) * var0;
   }

   public static void setFreePitch(float var0) {
      freePitch = Mth.clamp(var0, -90.0F, 90.0F);
   }
}
