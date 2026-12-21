package ru.skycore.recovered;

import net.minecraft.client.Minecraft;

public final class RecoveredTgClass {
   public static float getGCDValue() {
      return (float)(getGCD() * 0.15);
   }

   public static float getGCD() {
      float var0 = (float)((Double)Minecraft.getInstance().options.sensitivity().get() * 0.6 + 0.2);
      return var0 * var0 * var0 * 8.0F;
   }

   private RecoveredTgClass() {
   }

   public static float getSens(float var0) {
      return getDeltaMouse(var0) * getGCDValue();
   }

   public static float getDeltaMouse(float var0) {
      float var1 = getGCDValue();
      return var1 == 0.0F ? 0.0F : Math.round(var0 / var1);
   }
}
