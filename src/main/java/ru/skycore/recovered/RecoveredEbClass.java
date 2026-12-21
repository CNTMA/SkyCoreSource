package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.joml.Vector2f;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredEbClass {
   private static final float ACTION_ROTATION_SPEED = 14400.0F;
   private static final Object[] owners = new Object[2];
   private static final float SENT_ROTATION_EPSILON = 1.0F;
   private static Object pairedOwner;
   private static final int[] requested = new int[]{-100, -100};
   private static final int CRYSTAL_AURA_PRIORITY = 50;
   private static final int[] granted = new int[]{-100, -100};
   private static final float[] grantedYaw = new float[]{Float.NaN, Float.NaN};
   private static int claimTick = -1;
   private static int lastTick = -1;
   private static int moveFixTick = -1;

   private static boolean withinOneTick(int var0, int var1) {
      int var2 = requested[1 - var0];
      int var3 = var1 - var2;
      return var3 >= 0 && var3 <= 1;
   }

   public static void beforeMovementPacket() {
      RecoveredFbClass.beforeMovementPacket();
   }

   public static void onClientTick() {
      RecoveredFaClass.onClientTick();
   }

   public static float previousYaw() {
      return RecoveredFaClass.lastSentYaw();
   }

   private static int allocate(Object var0) {
      for (int var1 = 0; var1 < 2; var1++) {
         if (owners[var1] == null) {
            owners[var1] = var0;
            return var1;
         }
      }

      return -1;
   }

   public static void captureRotation() {
      RecoveredFaClass.recordSentRotation();
   }

   public static boolean rotationMatches(float var0, float var1, Vector2f var2, float var3) {
      return var2 != null
         && Float.isFinite(var0)
         && Float.isFinite(var1)
         && Math.abs(Mth.wrapDegrees(var2.x - var0)) <= var3
         && Math.abs(var2.y - var1) <= var3;
   }

   public static void release(Object var0) {
      int var1 = slotFor(var0);
      if (var1 >= 0) {
         owners[var1] = null;
         requested[var1] = -100;
         granted[var1] = -100;
         grantedYaw[var1] = Float.NaN;
      }

      if (pairedOwner == var0) {
         pairedOwner = null;
      }
   }

   public static boolean claimMining(Object var0, Vector2f var1) {
      return claim(var0, var1, 14400.0F, 14400.0F);
   }

   private RecoveredEbClass() {
   }

   public static void reset() {
      RecoveredFaClass.hardReset();
      RecoveredFbClass.reset();
      owners[0] = owners[1] = null;
      pairedOwner = null;
      requested[0] = requested[1] = -100;
      granted[0] = granted[1] = -100;
      grantedYaw[0] = grantedYaw[1] = Float.NaN;
      moveFixTick = -1;
      lastTick = -1;
      claimTick = -1;
   }

   public static void reopenClaimForTick() {
      claimTick = -1;
   }

   public static float previousPitch() {
      return RecoveredFaClass.lastSentPitch();
   }

   public static boolean claim(Object var0, Vector2f var1) {
      return claim(var0, var1, 14400.0F, 14400.0F);
   }

   public static boolean claimedRecently(Object var0, int var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      int var3 = slotFor(var0);
      if (var2 != null && var3 >= 0) {
         int var4 = var2.tickCount - granted[var3];
         return var4 >= 0 && var4 <= Math.max(0, var1);
      } else {
         return false;
      }
   }

   private static boolean claim(Object var0, Vector2f var1, float var2, float var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player == null) {
         return false;
      }

      var2 = Math.min(var2, 14400.0F);
      var3 = Math.min(var3, 14400.0F);
      int var5 = var4.player.tickCount;
      if (var5 < lastTick) {
         reset();
      }

      lastTick = var5;
      int var6 = slotFor(var0);
      if (var6 == -1) {
         var6 = allocate(var0);
      }

      if (var6 != -1) {
         requested[var6] = var5;
      }

      if (claimTick == var5) {
         return false;
      }

      if (RecoveredFaClass.blockedByPriority(50)) {
         return false;
      }

      Object var7 = var6 == -1 ? null : owners[1 - var6];
      if (var7 != null && withinOneTick(var6, var5) && pairedOwner != null && pairedOwner != var0) {
         return false;
      }

      RecoveredFaClass.apply(new RecoveredFcClass(var1.x, var1.y), var2, var3, 2.0F, 2.0F, 50, false);
      if (var6 != -1) {
         granted[var6] = var5;
         grantedYaw[var6] = var1.x;
      }

      claimTick = var5;
      pairedOwner = var7;
      moveFixTick = var5;
      return true;
   }

   public static boolean hasSentRotation(Vector2f var0) {
      float var1 = RecoveredFaClass.lastSentYaw();
      float var2 = RecoveredFaClass.lastSentPitch();
      return rotationMatches(var1, var2, var0, 1.0F);
   }

   public static float claimedYaw(Object var0, int var1) {
      int var2 = slotFor(var0);
      return var2 >= 0 && claimedRecently(var0, var1) ? grantedYaw[var2] : Float.NaN;
   }

   public static void markAction() {
      RecoveredFbClass.markAction();
   }

   public static void onClaimTickMoveFix(MovementInputEvent var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         int var2 = var1.tickCount == moveFixTick ? 1 : 0;
         int var3 = RecoveredFaClass.ownsRotationLoop() && RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? 1 : 0;
         if (var2 != 0 || var3 != 0) {
            RecoveredExClass.apply(var0, var1.getYRot());
            if (RecoveredXsClass.isTarget117x()) {
               RecoveredExClass.applyLegacySprintGuard(var0);
               if (!var0.keyPresses().sprint() && var1.isSprinting()) {
                  var1.setSprinting(false);
               }
            }
         }
      }
   }

   private static int slotFor(Object var0) {
      for (int var1 = 0; var1 < 2; var1++) {
         if (owners[var1] == var0) {
            return var1;
         }
      }

      return -1;
   }
}
