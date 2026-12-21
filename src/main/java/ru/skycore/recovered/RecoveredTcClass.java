package ru.skycore.recovered;

import net.minecraft.client.Minecraft;

public final class RecoveredTcClass {
   public static float getDeltaMouse(float var0) {
      return Math.round(var0 / getGCDValue());
   }

   public static float getGCDValue() {
      return getGCD() * 0.15F;
   }

   public static float getFixRotate(float var0) {
      return getDeltaMouse(var0) * getGCDValue();
   }

   public static float getGCD() {
      double var0 = (Double)Minecraft.getInstance().options.sensitivity().get() / 0.15 / 8.0;
      double var2 = Math.cbrt(var0);
      float var4 = (float)((var2 - 0.2F) / 0.6F * 0.6F + 0.2F);
      return var4 * var4 * var4 * 8.0F;
   }

   private RecoveredTcClass() {
   }
}
