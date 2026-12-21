package ru.skycore.recovered;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredCxClass {
   public static boolean canAffectTarget(BlockPos var0, Vec3 var1, Vec3 var2) {
      return var0.distToCenterSqr(var1) <= 16.0 && var0.distToCenterSqr(var2) <= 25.0;
   }

   public static Vec3 prediction(Vec3 var0, double var1) {
      Vec3 var3 = var0.scale(var1);
      return var3.lengthSqr() > 2.25 ? var3.normalize().scale(1.5) : var3;
   }

   public static boolean occupied(BlockPos var0, AABB var1, Vec3 var2) {
      AABB var3 = new AABB(var0).inflate(0.08);
      return var1.expandTowards(var2).intersects(var3);
   }

   public static BlockHitResult placementHit(BlockGetter var0, BlockPos var1, Vec3 var2, double var3) {
      BlockHitResult var5 = null;
      double var6 = var3 * var3;

      for (Direction var11 : Direction.values()) {
         BlockPos var12 = var1.relative(var11);
         BlockState var13 = var0.getBlockState(var12);
         if (!var13.is(Blocks.RESPAWN_ANCHOR)
            && var13.isRedstoneConductor(var0, var12)
            && !(var0 instanceof Level var14 && var13.getMenuProvider(var14, var12) != null)) {
            Direction var23 = var11.getOpposite();
            Vec3 var15 = Vec3.atCenterOf(var12).add(var23.getStepX() * 0.5, var23.getStepY() * 0.5, var23.getStepZ() * 0.5);
            Vec3 var16 = var15.subtract(var2);
            BlockHitResult var17 = var13.getShape(var0, var12).clip(var2, var15.add(var16.normalize().scale(0.001)), var12);
            if (var17 != null && var17.getType() == Type.BLOCK && var17.getDirection() == var23) {
               double var18 = var2.distanceToSqr(var17.getLocation());
               if (var18 <= var6) {
                  var6 = var18;
                  var5 = var17;
               }
            }
         }
      }

      return var5;
   }

   private static void addAround(Set<BlockPos> var0, BlockPos var1) {
      for (int var2 = -3; var2 <= 1; var2++) {
         for (int var3 = -2; var3 <= 2; var3++) {
            for (int var4 = -2; var4 <= 2; var4++) {
               var0.add(var1.offset(var3, var2, var4));
            }
         }
      }
   }

   private RecoveredCxClass() {
   }

   public static int confirmationTicks(int var0) {
      return Math.max(4, Math.min(40, (Math.max(0, var0) + 49) / 50 + 4));
   }

   public static Set<BlockPos> candidates(Vec3 var0, Vec3 var1) {
      LinkedHashSet var2 = new LinkedHashSet();
      addAround(var2, BlockPos.containing(var0));
      addAround(var2, BlockPos.containing(var0.add(var1)));
      return var2;
   }

   public static BlockHitResult interactionHit(BlockPos var0, Vec3 var1) {
      Vec3 var2 = Vec3.atCenterOf(var0);
      Direction var3 = Direction.getApproximateNearest(var1.x - var2.x, var1.y - var2.y, var1.z - var2.z);
      double var4 = Math.clamp(var1.x, var0.getX() + 0.001, var0.getX() + 0.999);
      double var6 = Math.clamp(var1.y, var0.getY() + 0.001, var0.getY() + 0.999);
      double var8 = Math.clamp(var1.z, var0.getZ() + 0.001, var0.getZ() + 0.999);
      if (var3.getAxis() == Axis.X) {
         var4 = var2.x + var3.getStepX() * 0.5;
      }

      if (var3.getAxis() == Axis.Y) {
         var6 = var2.y + var3.getStepY() * 0.5;
      }

      if (var3.getAxis() == Axis.Z) {
         var8 = var2.z + var3.getStepZ() * 0.5;
      }

      return new BlockHitResult(new Vec3(var4, var6, var8), var3, var0, false);
   }
}
