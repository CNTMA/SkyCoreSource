package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class RecoveredDvClass implements RecoveredRaClass {
   public static Direction getClosestFace(BlockPos var0, Player var1) {
      Vec3 var2 = var1.getEyePosition();
      Direction var3 = Direction.UP;
      double var4 = Double.MAX_VALUE;

      for (Direction var9 : Direction.values()) {
         Vec3 var10 = getFacePoint(var0, var9);
         double var11 = var2.distanceToSqr(var10);
         if (var11 < var4) {
            var4 = var11;
            var3 = var9;
         }
      }

      return var3;
   }

   public static Vec3 getFacePoint(BlockPos var0, Direction var1) {
      return new Vec3(var0.getX() + 0.5 + var1.getStepX() * 0.5001, var0.getY() + 0.5 + var1.getStepY() * 0.5001, var0.getZ() + 0.5 + var1.getStepZ() * 0.5001);
   }

   public static Direction getBestVisibleFaceToObsidian(BlockPos var0, Player var1) {
      Direction var2 = null;
      double var3 = 0.0;

      for (Direction var8 : Direction.values()) {
         BlockPos var9 = var0.relative(var8);
         if (mc.level.getBlockState(var9).isAir()) {
            Vec3 var10 = getFacePoint(var0, var8);
            RecoveredTdClass var11 = RecoveredTfClass.calculateAngle(var10);
            if (RecoveredDuClass.raycastBlock(var11, var0, 4.5) != null) {
               double var12 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var9.above()), var1, var9);
               if (var12 > var3) {
                  var3 = var12;
                  var2 = var8;
               }
            }
         }
      }

      return var2;
   }

   public static Direction getBestVisibleFace(BlockPos var0, Player var1) {
      Vec3 var2 = var1.getEyePosition();
      Direction var3 = null;
      double var4 = Double.MAX_VALUE;

      for (Direction var9 : Direction.values()) {
         Vec3 var10 = getFacePoint(var0, var9);
         RecoveredTdClass var11 = RecoveredTfClass.calculateAngle(var10);
         if (RecoveredDuClass.raycastBlock(var11, var0, 4.5) != null) {
            double var12 = var2.distanceToSqr(var10);
            if (var12 < var4) {
               var4 = var12;
               var3 = var9;
            }
         }
      }

      return var3;
   }

   private RecoveredDvClass() {
   }

   public static Direction getBestFaceToObsidian(BlockPos var0, Player var1) {
      Direction var2 = null;
      double var3 = 0.0;

      for (Direction var8 : Direction.values()) {
         BlockPos var9 = var0.relative(var8);
         if (mc.level.getBlockState(var9).isAir()) {
            double var10 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var9.above()), var1, var9);
            if (var10 > var3) {
               var3 = var10;
               var2 = var8;
            }
         }
      }

      return var2;
   }
}
