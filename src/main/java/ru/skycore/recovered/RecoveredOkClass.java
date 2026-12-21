package ru.skycore.recovered;

public final class RecoveredOkClass {
   public static final float SIZE_SCALE = 8.0F;
   public static final float MAX_DUAL_RADIUS = 255.9375F;
   public static final float RADIUS_SCALE = 16.0F;
   private static final int MODE_FLAG = 4096;

   public static int packSignedSize(float var0) {
      return RecoveredPnClass.clamp(Math.round(var0 * 8.0F), -32768, 32767);
   }

   public static float packDual12(float var0, float var1) {
      int var2 = RecoveredPnClass.clamp(Math.round(var0 * 16.0F), 0, 4095);
      int var3 = RecoveredPnClass.clamp(Math.round(var1 * 16.0F), 0, 4095);
      return var2 * 4096.0F + var3;
   }

   public static int packU8Pair(int var0, int var1) {
      return RecoveredPnClass.clampByte(var0) | RecoveredPnClass.clampByte(var1) << 8;
   }

   private RecoveredOkClass() {
   }

   public static int packSize(float var0) {
      return RecoveredPnClass.clamp(Math.round(var0 * 8.0F), 0, 32767);
   }

   public static float packZ(float var0, int var1, boolean var2) {
      int var3 = RecoveredPnClass.clamp(Math.round(var0 * 16.0F), 0, 4095);
      if (var2) {
         var3 |= 4096;
      }

      return var3 * 256.0F + RecoveredPnClass.clampByte(var1);
   }

   public static float snormChannel(int var0) {
      return var0 / 127.5F - 1.0F;
   }

   public static float packDual12Raw(int var0, int var1) {
      return RecoveredPnClass.clamp(var0, 0, 4095) * 4096.0F + RecoveredPnClass.clamp(var1, 0, 4095);
   }

   public static int packRadius(float var0) {
      return RecoveredPnClass.clamp(Math.round(var0 * 16.0F), 0, 32767);
   }
}
