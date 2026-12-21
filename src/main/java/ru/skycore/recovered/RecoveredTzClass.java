package ru.skycore.recovered;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.mixin.EntityMixin_y;
import ru.skycore.mixin.LivingEntityMixin_x;

public final class RecoveredTzClass {
   public static Vec3 predictOffset(LivingEntity var0, float var1) {
      if (var0 != null && Float.isFinite(var1) && var1 != 0.0F) {
         float var2 = pitch(var0);
         Vec3 var3 = var0.calculateViewVector(var2, yaw(var0));
         Vec3 var4 = simulate(
            var0.getDeltaMovement(), var3, var2, ((LivingEntityMixin_x)var0).skycore$getEffectiveGravity(), var0.hasEffect(MobEffects.SLOW_FALLING)
         );
         double var5 = var4.lengthSqr();
         if (Double.isFinite(var5) && !(var5 < 1.0E-4)) {
            double var7 = Math.sqrt(var5);
            float var9 = (float)(var7 / 8.0);
            return var4.scale(1.0 / var7).scale(var1 * var9);
         } else {
            return Vec3.ZERO;
         }
      } else {
         return Vec3.ZERO;
      }
   }

   public static Vec3 limitResponseSpeed(Vec3 var0, Vec3 var1) {
      double var2 = var0.horizontalDistance();
      double var4 = var1.horizontalDistance();
      if (var4 <= var2) {
         return var1;
      }

      double var6 = var2 / var4;
      return new Vec3(var1.x * var6, var1.y, var1.z * var6);
   }

   public static float yaw(LivingEntity var0) {
      return ((EntityMixin_y)var0).skycore$getResolvedYaw();
   }

   public static boolean exceedsPredictThreshold(double var0, double var2) {
      return var0 * 20.0 > var2;
   }

   private RecoveredTzClass() {
   }

   public static Vec3 flightRaw(LocalPlayer var0, Vec3 var1, double var2, double var4) {
      Vec3 var6 = var0.getLookAngle();
      float var7 = var0.getXRot() * (float) (Math.PI / 180.0);
      double var8 = Math.sqrt(var6.x * var6.x + var6.z * var6.z);
      double var10 = var1.horizontalDistance();
      double var12 = var0.getDeltaMovement().y <= 0.0 && var0.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(var0.getGravity(), 0.01) : var0.getGravity();
      double var14 = Mth.square(Math.cos(var7));
      var1 = var1.add(0.0, var12 * (-1.0 + var14 * 0.75), 0.0);
      if (var1.y < 0.0 && var8 > 0.0) {
         double var16 = var1.y * -0.1 * var14;
         var1 = var1.add(var6.x * var16 / var8, var16, var6.z * var16 / var8);
      }

      if (var7 < 0.0F && var8 > 0.0) {
         double var22 = var10 * -Mth.sin(var7) * var4;
         var1 = var1.add(-var6.x * var22 / var8, var22 * var2, -var6.z * var22 / var8);
      }

      if (var8 > 0.0) {
         var1 = var1.add((var6.x / var8 * var10 - var1.x) * 0.1, 0.0, (var6.z / var8 * var10 - var1.z) * 0.1);
      }

      return var1;
   }

   public static float pitch(LivingEntity var0) {
      return ((EntityMixin_y)var0).skycore$getResolvedPitch();
   }

   public static Vec3 closest(Vec3 var0, AABB var1) {
      return new Vec3(Mth.clamp(var0.x(), var1.minX, var1.maxX), Mth.clamp(var0.y(), var1.minY, var1.maxY), Mth.clamp(var0.z(), var1.minZ, var1.maxZ));
   }

   public static Vec3 simulate(Vec3 var0, Vec3 var1, float var2, double var3, boolean var5) {
      float var6 = var2 * (float) (Math.PI / 180.0);
      double var7 = Math.sqrt(var1.x * var1.x + var1.z * var1.z);
      int var9 = var7 > 0.0 ? 1 : 0;
      double var10 = var9 != 0 ? var1.x / var7 : 0.0;
      double var12 = var9 != 0 ? var1.z / var7 : 0.0;
      double var14 = Mth.square(Math.cos(var6));
      double var16 = -1.0 + var14 * 0.75;
      double var18 = var3 * var16;
      double var20 = Math.min(var3, 0.01) * var16;
      double var22 = -0.1 * var14;
      int var24 = var6 < 0.0F && var9 != 0 ? 1 : 0;
      double var25 = -Mth.sin(var6) * 0.04;
      double var27 = var0.x;
      double var29 = var0.y;
      double var31 = var0.z;
      double var33 = 0.0;
      double var35 = 0.0;
      double var37 = 0.0;

      for (int var39 = 0; var39 < 8; var39++) {
         double var40 = Math.sqrt(var27 * var27 + var31 * var31);
         var29 += var5 && var29 <= 0.0 ? var20 : var18;
         if (var9 != 0 && var29 < 0.0) {
            double var42 = var29 * var22;
            var27 += var10 * var42;
            var29 += var42;
            var31 += var12 * var42;
         }

         if (var24 != 0) {
            double var48 = var40 * var25;
            var27 -= var10 * var48;
            var29 += var48 * 3.2;
            var31 -= var12 * var48;
         }

         if (var9 != 0) {
            var27 += (var10 * var40 - var27) * 0.1;
            var31 += (var12 * var40 - var31) * 0.1;
         }

         var33 += var27 *= 0.99F;
         var35 += var29 = var29 * 0.98F;
         var37 += var31 *= 0.99F;
      }

      return new Vec3(var33, var35, var37);
   }

   public static Vec3 flightStep(LocalPlayer var0, Vec3 var1, double var2) {
      return flightRaw(var0, var1, var2, 0.04).multiply(0.99F, 0.98F, 0.99F);
   }
}
