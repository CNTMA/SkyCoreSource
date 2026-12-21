package ru.skycore.recovered;

import java.util.List;
import net.minecraft.world.phys.Vec3;

public final class RecoveredCtClass {
   private static final double GRAVITY = 0.05;
   private static final double DRAG = 0.99F;

   public static RecoveredCtClass.Aim solve(Vec3 var0, Vec3 var1, double var2, List<Vec3> var4, int var5) {
      if (!(var2 < 0.3) && var4.size() > var5 + 1) {
         double var6 = var4.size() - 1 - var5;
         double var8 = 0.01;
         double var10 = error(var0, var1, var2, var4, var5, var8);

         for (double var12 = 0.25; var12 <= var6; var12 += 0.25) {
            double var14 = error(var0, var1, var2, var4, var5, var12);
            if (var10 >= 0.0 && var14 <= 0.0) {
               double var16 = var8;
               double var18 = var12;

               for (int var20 = 0; var20 < 30; var20++) {
                  double var21 = (var16 + var18) * 0.5;
                  if (error(var0, var1, var2, var4, var5, var21) > 0.0) {
                     var16 = var21;
                  } else {
                     var18 = var21;
                  }
               }

               double var26 = (var16 + var18) * 0.5;
               Vec3 var22 = launchVelocity(var0, var1, var4, var5, var26);
               return new RecoveredCtClass.Aim(
                  (float)(Math.toDegrees(Math.atan2(var22.z, var22.x)) - 90.0),
                  (float)(-Math.toDegrees(Math.atan2(var22.y, Math.hypot(var22.x, var22.z)))),
                  var26
               );
            }

            var8 = var12;
            var10 = var14;
         }

         return null;
      } else {
         return null;
      }
   }

   private RecoveredCtClass() {
   }

   private static double error(Vec3 var0, Vec3 var1, double var2, List<Vec3> var4, int var5, double var6) {
      return launchVelocity(var0, var1, var4, var5, var6).length() - var2;
   }

   private static Vec3 launchVelocity(Vec3 var0, Vec3 var1, List<Vec3> var2, int var3, double var4) {
      int var6 = (int)var4;
      double var7 = var4 - var6;
      double var9 = Math.pow(0.99F, var6);
      double var11 = (1.0 - var9) / 0.00999999F + var7 * var9;
      double var13 = 5.0000047683761295 * (var4 - var11);
      double var15 = var4 + var3;
      int var17 = Math.min((int)var15, var2.size() - 2);
      Vec3 var18 = var2.get(var17).lerp(var2.get(var17 + 1), var15 - var17);
      return var18.subtract(var0).add(0.0, var13, 0.0).scale(1.0 / var11).subtract(var1);
   }

   public record Aim(float yaw, float pitch, double flightTicks) {
      public Aim {
      }
   }
}
