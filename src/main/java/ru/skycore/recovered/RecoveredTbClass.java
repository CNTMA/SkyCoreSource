package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;

public final class RecoveredTbClass {
   private static boolean tickHooked;
   private static float prevVisualBodyYaw;
   private static float visualBodyYaw;

   private static void ensureTick() {
      if (!tickHooked) {
         tickHooked = true;
         SkycoreClient.events().subscribe(ClientTickEvent.class, var0 -> tick());
      }
   }

   private static void tick() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null) {
         if (!isActive()) {
            prevVisualBodyYaw = visualBodyYaw = var0.yBodyRot;
         } else {
            tickVisualBody();
         }
      }
   }

   public static void setFreeYaw(float var0) {
      ensureTick();
      RecoveredSsClass.setFreeYaw(var0);
   }

   public static void setActive(boolean var0) {
      ensureTick();
      if (var0) {
         LocalPlayer var5 = Minecraft.getInstance().player;
         if (var5 != null && !RecoveredSsClass.isActive()) {
            RecoveredSsClass.syncFreeLook(var5.getYRot(), var5.getXRot());
            RecoveredSsClass.activateFreeLook();
            prevVisualBodyYaw = visualBodyYaw = var5.yBodyRot;
         }
      } else {
         RecoveredSsClass.releaseToFreeLook();
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 != null) {
            prevVisualBodyYaw = visualBodyYaw = var1.yBodyRot;
         }
      }
   }

   public static float getFreePitch() {
      return RecoveredSsClass.getFreePitch();
   }

   public static boolean isActive() {
      return RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook();
   }

   private RecoveredTbClass() {
   }

   public static void tickVisualBody() {
      prevVisualBodyYaw = visualBodyYaw;
      float var0 = getFreeYaw();
      float var1 = Mth.wrapDegrees(var0 - visualBodyYaw);
      visualBodyYaw += var1 * 0.3F;
      float var2 = Mth.wrapDegrees(var0 - visualBodyYaw);
      if (Math.abs(var2) > 50.0F) {
         visualBodyYaw = visualBodyYaw + (var2 - Math.signum(var2) * 50.0F);
      }

      visualBodyYaw = Mth.wrapDegrees(visualBodyYaw);
   }

   public static void setFreePitch(float var0) {
      ensureTick();
      RecoveredSsClass.setFreePitch(Mth.clamp(var0, -90.0F, 90.0F));
   }

   public static float getVisualBodyYaw(float var0) {
      return Mth.rotLerp(var0, prevVisualBodyYaw, visualBodyYaw);
   }

   public static float getFreeYaw() {
      return RecoveredSsClass.getFreeYaw();
   }

   public static float getVisualBodyYaw() {
      return visualBodyYaw;
   }
}
