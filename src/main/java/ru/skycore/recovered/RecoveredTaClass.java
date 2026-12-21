package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class RecoveredTaClass {
   public static float aimModulo360(float var0, float var1) {
      return var0 + Mth.wrapDegrees(var1 - var0);
   }

   public static void applyBodyYaw(float var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         var1.setYRot(var0);
         var1.yHeadRot = var0;
         var1.yBodyRot = var0;
         var1.yRotO = var0;
         var1.yHeadRotO = var0;
         var1.yBodyRotO = var0;
      }
   }

   public static float applyGcdStep(float var0, float var1) {
      float var2 = var1 - var0;
      float var3 = RecoveredTgClass.getGCDValue();
      if (var3 <= 0.0F) {
         return var1;
      }

      var2 = Math.round(var2 / var3) * var3;
      return var0 + var2;
   }

   private RecoveredTaClass() {
   }
}
