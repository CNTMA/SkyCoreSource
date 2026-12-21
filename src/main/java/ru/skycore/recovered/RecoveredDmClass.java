package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredDmClass implements RecoveredRaClass {
   public static Vec3 getFacePoint(BlockPos var0, Direction var1) {
      return new Vec3(var0.getX() + 0.5 + var1.getStepX() * 0.5, var0.getY() + 0.5 + var1.getStepY() * 0.5, var0.getZ() + 0.5 + var1.getStepZ() * 0.5);
   }

   private RecoveredDmClass() {
   }

   public static BlockHitResult visibleHitOnFace(BlockPos var0, Direction var1) {
      if (mc.player != null && mc.level != null && var0 != null && var1 != null) {
         Vec3 var2 = mc.player.getEyePosition();
         Vec3 var3 = getFacePoint(var0, var1);
         Vec3 var4 = var3.add(-var1.getStepX() * 0.02, -var1.getStepY() * 0.02, -var1.getStepZ() * 0.02);
         BlockHitResult var5 = mc.level.clip(new ClipContext(var2, var4, Block.OUTLINE, Fluid.NONE, mc.player));
         return var5.getType() == Type.BLOCK && var5.getBlockPos().equals(var0)
            ? new BlockHitResult(var5.getLocation(), var5.getDirection(), var0, false)
            : null;
      } else {
         return null;
      }
   }

   public static Direction getBestVisibleFace(BlockPos var0, Player var1) {
      BlockHitResult var2 = visibleHit(var0);
      return var2 == null ? null : var2.getDirection();
   }

   public static BlockHitResult interactHit(BlockPos var0, Direction var1) {
      BlockHitResult var2 = visibleHit(var0);
      if (var2 != null) {
         return var2;
      }

      Direction var3 = var1 != null ? var1 : Direction.UP;
      return new BlockHitResult(getFacePoint(var0, var3), var3, var0, false);
   }

   public static BlockHitResult interactPlace(BlockPos var0, Direction var1) {
      BlockHitResult var2 = placeAgainstHit(var0, var1);
      if (var2 != null) {
         return var2;
      }

      Direction[] var3 = var1 == null
         ? Direction.values()
         : new Direction[]{var1, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN};

      for (Direction var7 : var3) {
         BlockPos var8 = var0.relative(var7.getOpposite());
         if (isSolid(var8)) {
            return new BlockHitResult(getFacePoint(var8, var7), var7, var8, false);
         }
      }

      return null;
   }

   private static boolean isSolid(BlockPos var0) {
      if (mc.level != null && var0 != null) {
         BlockState var1 = mc.level.getBlockState(var0);
         return !var1.isAir() && !var1.canBeReplaced() && var1.getFluidState().isEmpty();
      } else {
         return false;
      }
   }

   public static Vec3 crystalClick(BlockPos var0) {
      return new Vec3(var0.getX() + 0.5, var0.getY() + 1.0, var0.getZ() + 0.5);
   }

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

   public static boolean hasVisibleFace(BlockPos var0) {
      return visibleHit(var0) != null;
   }

   public static BlockHitResult placeAgainstHit(BlockPos var0, Direction var1) {
      if (var0 == null) {
         return null;
      }

      if (var1 != null) {
         BlockHitResult var2 = visibleHitOnFace(var0.relative(var1.getOpposite()), var1);
         if (var2 != null) {
            return var2;
         }
      }

      BlockHitResult var17 = null;
      double var3 = Double.MAX_VALUE;
      Vec3 var5 = mc.player == null ? Vec3.ZERO : mc.player.getEyePosition();

      for (Direction var9 : Direction.values()) {
         BlockPos var10 = var0.relative(var9.getOpposite());
         if (isSolid(var10)) {
            BlockHitResult var11 = visibleHitOnFace(var10, var9);
            if (var11 != null) {
               double var12 = var5.distanceToSqr(var11.getLocation());
               if (var12 < var3) {
                  var3 = var12;
                  var17 = var11;
               }
            }
         }
      }

      return var17;
   }

   public static BlockHitResult visibleHit(BlockPos var0) {
      if (mc.player != null && mc.level != null && var0 != null) {
         BlockHitResult var1 = null;
         double var2 = Double.MAX_VALUE;
         Vec3 var4 = mc.player.getEyePosition();

         for (Direction var8 : Direction.values()) {
            BlockHitResult var9 = visibleHitOnFace(var0, var8);
            if (var9 != null) {
               double var10 = var4.distanceToSqr(var9.getLocation());
               if (var10 < var2) {
                  var2 = var10;
                  var1 = var9;
               }
            }
         }

         return var1;
      } else {
         return null;
      }
   }

   public static Direction getBestVisibleFaceToObsidian(BlockPos var0, Player var1) {
      Direction var2 = null;
      double var3 = 0.0;

      for (Direction var8 : Direction.values()) {
         BlockPos var9 = var0.relative(var8);
         if (mc.level.getBlockState(var9).isAir()) {
            Vec3 var10 = getFacePoint(var0, var8);
            RecoveredTdClass var11 = RecoveredTfClass.calculateAngle(var10);
            if (RecoveredDjClass.raycastBlock(var11, var0, 4.5) != null) {
               double var12 = RecoveredDdClass.getDamageOfGhostBlock(Vec3.atCenterOf(var9.above()), var1, var9);
               if (var12 > var3) {
                  var3 = var12;
                  var2 = var8;
               }
            }
         }
      }

      return var2;
   }

   public static BlockHitResult obstructionTo(Vec3 var0) {
      if (mc.player != null && mc.level != null && var0 != null) {
         Vec3 var1 = mc.player.getEyePosition();
         BlockHitResult var2 = mc.level.clip(new ClipContext(var1, var0, Block.OUTLINE, Fluid.NONE, mc.player));
         return var2.getType() != Type.BLOCK ? null : var2;
      } else {
         return null;
      }
   }

   public static Direction getBestFaceToObsidian(BlockPos var0, Player var1) {
      Direction var2 = null;
      double var3 = 0.0;

      for (Direction var8 : Direction.values()) {
         BlockPos var9 = var0.relative(var8);
         if (mc.level.getBlockState(var9).isAir()) {
            double var10 = RecoveredDdClass.getDamageOfGhostBlock(Vec3.atCenterOf(var9.above()), var1, var9);
            if (var10 > var3) {
               var3 = var10;
               var2 = var8;
            }
         }
      }

      return var2;
   }
}
