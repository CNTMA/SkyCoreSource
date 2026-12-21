package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class RecoveredKuClass {
   public RecoveredKuClass() {
   }

   public static double health(AbstractClientPlayer var0) {
      return var0.getHealth();
   }

   public static boolean spinAttack(AbstractClientPlayer var0) {
      return var0.isAutoSpinAttack();
   }

   public static ItemStack mainhand(AbstractClientPlayer var0) {
      return var0.getMainHandItem();
   }

   public static double yaw(AbstractClientPlayer var0) {
      return usesFreeLook(var0) ? RecoveredSsClass.getFreeYaw() : var0.getYHeadRot();
   }

   public static int ticks(AbstractClientPlayer var0) {
      return var0.tickCount;
   }

   public static double speed(AbstractClientPlayer var0) {
      return var0.getDeltaMovement().length();
   }

   public static InteractionHand usedHand(AbstractClientPlayer var0) {
      return var0.getUsedItemHand();
   }

   public static boolean climbing(AbstractClientPlayer var0) {
      return var0.onClimbable();
   }

   public static double y(AbstractClientPlayer var0) {
      return var0.getY();
   }

   public static boolean onGround(AbstractClientPlayer var0) {
      return var0.onGround();
   }

   public static double x(AbstractClientPlayer var0) {
      return var0.getX();
   }

   public static boolean crawling(AbstractClientPlayer var0) {
      return var0.isVisuallyCrawling();
   }

   public static boolean using(AbstractClientPlayer var0) {
      return var0.isUsingItem();
   }

   public static boolean swimming(AbstractClientPlayer var0) {
      return var0.isSwimming();
   }

   public static double verticalSpeed(AbstractClientPlayer var0) {
      return var0.getDeltaMovement().y;
   }

   private static boolean usesFreeLook(AbstractClientPlayer var0) {
      return var0 == Minecraft.getInstance().player && RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook();
   }

   public static double pitch(AbstractClientPlayer var0) {
      return usesFreeLook(var0) ? RecoveredSsClass.getFreePitch() : var0.getXRot();
   }

   public static double z(AbstractClientPlayer var0) {
      return var0.getZ();
   }

   public static boolean cooldown(ItemStack var0, AbstractClientPlayer var1) {
      return var1.getCooldowns().isOnCooldown(var0);
   }

   public static boolean water(AbstractClientPlayer var0) {
      return var0.isInWater();
   }

   public static int swingCount(AbstractClientPlayer var0) {
      return RecoveredJeClass.swingCount();
   }

   public static boolean sneaking(AbstractClientPlayer var0) {
      return var0.isShiftKeyDown();
   }

   public static ItemStack offhand(AbstractClientPlayer var0) {
      return var0.getOffhandItem();
   }
}
