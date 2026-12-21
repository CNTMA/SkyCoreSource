package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class RecoveredDnClass implements RecoveredRaClass {
   public static Direction getFaceDirection(Player var0, BlockPos var1) {
      return getFaceDirection(var0.getYRot(), var0.getXRot(), var0, var1);
   }

   private static Vec3 rotationVector(float var0, float var1) {
      double var2 = Math.toRadians(var1);
      double var4 = Math.toRadians(var0);
      double var6 = Math.cos(-var2);
      double var8 = Math.sin(-var4 - Math.PI) * var6;
      double var10 = Math.sin(-var2);
      double var12 = Math.cos(-var4 - Math.PI) * var6;
      return new Vec3(var8, var10, var12);
   }

   private static Direction getFaceDirection(float var0, float var1, Player var2, BlockPos var3) {
      Vec3 var4 = var2.getEyePosition();
      Vec3 var5 = rotationVector(var0, var1);
      double var6 = var3.getX() + 0.5;
      double var8 = var3.getY() + 0.5;
      double var10 = var3.getZ() + 0.5;
      double var12 = var3.getX();
      double var14 = var3.getY();
      double var16 = var3.getZ();
      double var18 = var3.getX() + 1.0;
      double var20 = var3.getY() + 1.0;
      double var22 = var3.getZ() + 1.0;
      Direction var24 = null;
      double var25 = Double.MAX_VALUE;
      double var27 = tryHitPlaneY(var4, var5, var20, var12, var18, var16, var22);
      if (var27 > 0.0 && var27 < var25) {
         var25 = var27;
         var24 = Direction.UP;
      }

      var27 = tryHitPlaneY(var4, var5, var14, var12, var18, var16, var22);
      if (var27 > 0.0 && var27 < var25) {
         var25 = var27;
         var24 = Direction.DOWN;
      }

      var27 = tryHitPlaneZ(var4, var5, var16, var12, var18, var14, var20);
      if (var27 > 0.0 && var27 < var25) {
         var25 = var27;
         var24 = Direction.NORTH;
      }

      var27 = tryHitPlaneZ(var4, var5, var22, var12, var18, var14, var20);
      if (var27 > 0.0 && var27 < var25) {
         var25 = var27;
         var24 = Direction.SOUTH;
      }

      var27 = tryHitPlaneX(var4, var5, var12, var14, var20, var16, var22);
      if (var27 > 0.0 && var27 < var25) {
         var25 = var27;
         var24 = Direction.WEST;
      }

      var27 = tryHitPlaneX(var4, var5, var18, var14, var20, var16, var22);
      if (var27 > 0.0 && var27 < var25) {
         var24 = Direction.EAST;
      }

      return var24 != null ? var24 : getFallbackDirection(var4, var6, var8, var10);
   }

   private RecoveredDnClass() {
   }

   private static Direction getFallbackDirection(Vec3 var0, double var1, double var3, double var5) {
      double var7 = var0.x - var1;
      double var9 = var0.y - var3;
      double var11 = var0.z - var5;
      double var13 = Math.abs(var7);
      double var15 = Math.abs(var9);
      double var17 = Math.abs(var11);
      if (var15 >= var13 && var15 >= var17) {
         return var9 > 0.0 ? Direction.UP : Direction.DOWN;
      } else if (var13 >= var17) {
         return var7 > 0.0 ? Direction.EAST : Direction.WEST;
      } else {
         return var11 > 0.0 ? Direction.SOUTH : Direction.NORTH;
      }
   }

   private static double tryHitPlaneX(Vec3 var0, Vec3 var1, double var2, double var4, double var6, double var8, double var10) {
      if (var1.x == 0.0) {
         return -1.0;
      }

      double var12 = (var2 - var0.x) / var1.x;
      if (var12 <= 0.0) {
         return -1.0;
      }

      double var14 = var0.y + var12 * var1.y;
      double var16 = var0.z + var12 * var1.z;
      return var14 >= var4 && var14 <= var6 && var16 >= var8 && var16 <= var10 ? var12 : -1.0;
   }

   public static Direction getFaceDirection(RecoveredTdClass var0, Player var1, BlockPos var2) {
      return getFaceDirection(var0.getYRot(), var0.getXRot(), var1, var2);
   }

   private static double tryHitPlaneY(Vec3 var0, Vec3 var1, double var2, double var4, double var6, double var8, double var10) {
      if (var1.y == 0.0) {
         return -1.0;
      }

      double var12 = (var2 - var0.y) / var1.y;
      if (var12 <= 0.0) {
         return -1.0;
      }

      double var14 = var0.x + var12 * var1.x;
      double var16 = var0.z + var12 * var1.z;
      return var14 >= var4 && var14 <= var6 && var16 >= var8 && var16 <= var10 ? var12 : -1.0;
   }

   private static double tryHitPlaneZ(Vec3 var0, Vec3 var1, double var2, double var4, double var6, double var8, double var10) {
      if (var1.z == 0.0) {
         return -1.0;
      }

      double var12 = (var2 - var0.z) / var1.z;
      if (var12 <= 0.0) {
         return -1.0;
      }

      double var14 = var0.x + var12 * var1.x;
      double var16 = var0.y + var12 * var1.y;
      return var14 >= var4 && var14 <= var6 && var16 >= var8 && var16 <= var10 ? var12 : -1.0;
   }
}
