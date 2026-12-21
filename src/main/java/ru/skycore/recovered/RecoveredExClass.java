package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredExClass {
   private static double direction(float var0, float var1, float var2) {
      if (var1 < 0.0F) {
         var0 += 180.0F;
      }

      float var3 = var1 < 0.0F ? -0.5F : (var1 > 0.0F ? 0.5F : 1.0F);
      if (var2 > 0.0F) {
         var0 -= 90.0F * var3;
      }

      if (var2 < 0.0F) {
         var0 += 90.0F * var3;
      }

      return Math.toRadians(var0);
   }

   private RecoveredExClass() {
   }

   public static void apply(MovementInputEvent var0, float var1, float var2) {
      float var3 = var0.moveVector().y;
      float var4 = var0.moveVector().x;
      if (var3 != 0.0F || var4 != 0.0F) {
         float var5 = Math.min(1.0F, var0.moveVector().length());
         double var6 = Mth.wrapDegrees(Math.toDegrees(direction(var2, var3, var4)));
         float var8 = Float.MAX_VALUE;
         float var9 = 0.0F;
         float var10 = 0.0F;

         for (float var11 = -1.0F; var11 <= 1.0F; var11++) {
            for (float var12 = -1.0F; var12 <= 1.0F; var12++) {
               if (var11 != 0.0F || var12 != 0.0F) {
                  double var13 = Mth.wrapDegrees(Math.toDegrees(direction(var1, var11, var12)));
                  float var15 = Math.abs(Mth.wrapDegrees((float)(var6 - var13)));
                  if (var15 < var8) {
                     var8 = var15;
                     var9 = var11;
                     var10 = var12;
                  }
               }
            }
         }

         var0.setMoveVector(new Vec2(var10, var9).normalized().scale(var5));
         Input var19 = var0.keyPresses();
         var0.setKeyPresses(new Input(var9 > 0.0F, var9 < 0.0F, var10 > 0.0F, var10 < 0.0F, var19.jump(), var19.shift(), var19.sprint()));
      }
   }

   public static void applyLegacySprintGuard(MovementInputEvent var0) {
      if (var0 != null && !(var0.moveVector().y > 0.0F)) {
         var0.setSprint(false);
      }
   }

   public static void apply(MovementInputEvent var0, float var1) {
      apply(var0, var1, RecoveredEwClass.getYaw());
   }
}
