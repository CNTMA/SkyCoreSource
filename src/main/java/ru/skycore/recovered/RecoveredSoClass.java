package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredSoClass {
   public static boolean isMoving() {
      return RecoveredSpClass.hasPlayerMovement();
   }

   private RecoveredSoClass() {
   }

   private static double direction(float var0, double var1, double var3) {
      if (var1 < 0.0) {
         var0 += 180.0F;
      }

      float var5 = 1.0F;
      if (var1 < 0.0) {
         var5 = -0.5F;
      } else if (var1 > 0.0) {
         var5 = 0.5F;
      }

      if (var3 > 0.0) {
         var0 -= 90.0F * var5;
      }

      if (var3 < 0.0) {
         var0 += 90.0F * var5;
      }

      return Math.toRadians(var0);
   }

   public static void fixMovement(MovementInputEvent var0, float var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && var0 != null) {
         Vec2 var3 = var0.moveVector();
         float var4 = var3.y;
         float var5 = var3.x;
         if (var4 != 0.0F || var5 != 0.0F) {
            float var6 = var2.getYRot();
            float var7 = var2.isFallFlying() ? var6 : var1;
            double var8 = Mth.wrapDegrees((float)Math.toDegrees(direction(var7, var4, var5)));
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = Float.MAX_VALUE;

            for (float var13 = -1.0F; var13 <= 1.0F; var13++) {
               for (float var14 = -1.0F; var14 <= 1.0F; var14++) {
                  if (var14 != 0.0F || var13 != 0.0F) {
                     double var15 = Mth.wrapDegrees((float)Math.toDegrees(direction(var6, var13, var14)));
                     float var17 = Math.abs(Mth.wrapDegrees((float)(var8 - var15)));
                     if (var17 < var12) {
                        var12 = var17;
                        var10 = var13;
                        var11 = var14;
                     }
                  }
               }
            }

            var0.setMoveVector(new Vec2(var11, var10));
            Input var21 = var0.keyPresses();
            var0.setKeyPresses(new Input(var10 > 0.0F, var10 < 0.0F, var11 > 0.0F, var11 < 0.0F, var21.jump(), var21.shift(), var21.sprint()));
         }
      }
   }

   public static void setMotion(double var0) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && var2.input != null) {
         Input var3 = var2.input.keyPresses;
         float var4 = var3.forward() == var3.backward() ? 0.0F : (var3.forward() ? 1.0F : -1.0F);
         float var5 = var3.left() == var3.right() ? 0.0F : (var3.left() ? 1.0F : -1.0F);
         if (var4 != 0.0F || var5 != 0.0F) {
            double var6 = direction(var2.getYRot(), var4, var5);
            Vec3 var8 = var2.getDeltaMovement();
            var2.setDeltaMovement(-Math.sin(var6) * var0, var8.y, Math.cos(var6) * var0);
         }
      }
   }
}
