package ru.skycore.recovered;

import net.minecraft.client.Minecraft;

public final class RecoveredFdClass {
   public static float applyGcd(float var0) {
      return quantize(var0) * step();
   }

   public static float gcdStep() {
      return applyGcd(1.0F);
   }

   private RecoveredFdClass() {
   }

   public static float step() {
      double var0 = (Double)Minecraft.getInstance().options.sensitivity().get();
      float var2 = (float)(Math.pow(var0 * 0.6 + 0.2, 3.0) * 8.0);
      return (float)(var2 * 0.15);
   }

   public static float quantize(float var0) {
      return Math.round(var0 / step());
   }

   public static float truncateGcd(float var0) {
      float var1 = step();
      return var1 == 0.0F ? var0 : var0 - var0 % var1;
   }
}
