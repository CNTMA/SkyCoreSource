package ru.skycore.recovered;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class RecoveredCzClass {
   private static final Direction[] SUPPORT_ORDER = new Direction[]{
      Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP
   };

   public static List<BlockPos> shell(BlockPos var0) {
      return List.of(var0.below(), var0.north(), var0.south(), var0.west(), var0.east());
   }

   private RecoveredCzClass() {
   }

   public static boolean protectedBlock(BlockState var0) {
      return var0.is(Blocks.OBSIDIAN) || var0.is(Blocks.BEDROCK);
   }

   public static boolean hasWork(List<BlockPos> var0, BlockGetter var1, Vec3 var2, double var3) {
      for (BlockPos var6 : var0) {
         BlockState var7 = var1.getBlockState(var6);
         if (!protectedBlock(var7)) {
            if (!var7.canBeReplaced()) {
               if (mineable(var7, var1, var6) && var2.distanceToSqr(Vec3.atCenterOf(var6)) <= var3 * var3) {
                  return true;
               }
            } else if (placementHit(var1, var6, var2, var3) != null) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean mineable(BlockState var0, BlockGetter var1, BlockPos var2) {
      return !protectedBlock(var0) && !var0.isAir() && var0.getFluidState().isEmpty() && var0.getDestroySpeed(var1, var2) >= 0.0F;
   }

   public static BlockHitResult placementHit(BlockGetter var0, BlockPos var1, Vec3 var2, double var3) {
      for (Direction var8 : SUPPORT_ORDER) {
         BlockPos var9 = var1.relative(var8);
         BlockState var10 = var0.getBlockState(var9);
         if (!var10.isAir() && var10.isRedstoneConductor(var0, var9)) {
            Direction var11 = var8.getOpposite();
            Vec3 var12 = Vec3.atCenterOf(var9).add(var11.getStepX() * 0.5, var11.getStepY() * 0.5, var11.getStepZ() * 0.5);
            return var2.distanceToSqr(var12) <= var3 * var3 ? new BlockHitResult(var12, var11, var9, false) : null;
         }
      }

      return null;
   }

   public static BlockHitResult miningHit(BlockState var0, BlockGetter var1, BlockPos var2, Vec3 var3, double var4) {
      Vec3 var6 = Vec3.atCenterOf(var2).subtract(var3);
      return !(var4 <= 0.0) && !(var6.lengthSqr() <= 1.0E-8) ? var0.getShape(var1, var2).clip(var3, var3.add(var6.normalize().scale(var4)), var2) : null;
   }
}
