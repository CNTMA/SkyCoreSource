package ru.skycore.recovered;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class RecoveredDjClass implements RecoveredRaClass {
   private RecoveredDjClass() {
   }

   public static BlockHitResult raycastBlock(BlockPos var0, double var1) {
      return mc.player == null ? null : raycastBlock(mc.player, var0, var1);
   }

   private static Direction getHitSide(Vec3 var0, BlockPos var1) {
      double var2 = var0.x - (var1.getX() + 0.5);
      double var4 = var0.y - (var1.getY() + 0.5);
      double var6 = var0.z - (var1.getZ() + 0.5);
      double var8 = Math.abs(var2);
      double var10 = Math.abs(var4);
      double var12 = Math.abs(var6);
      if (var8 > var10 && var8 > var12) {
         return var2 > 0.0 ? Direction.EAST : Direction.WEST;
      } else if (var10 > var12) {
         return var4 > 0.0 ? Direction.UP : Direction.DOWN;
      } else {
         return var6 > 0.0 ? Direction.SOUTH : Direction.NORTH;
      }
   }

   public static BlockHitResult raycastBlock(RecoveredTdClass var0, BlockPos var1, double var2) {
      return mc.player == null ? null : raycastBlock(var0, mc.player, var1, var2);
   }

   public static boolean canReachBox(AABB var0, double var1) {
      if (mc.player != null && var0 != null) {
         Vec3 var3 = mc.player.getEyePosition();
         Vec3 var4 = getClosestPointOnBox(var3, var0);
         return var3.distanceToSqr(var4) <= var1 * var1;
      } else {
         return false;
      }
   }

   public static boolean isLookingAtEntity(RecoveredTdClass var0, Entity var1, double var2) {
      if (mc.player != null && var1 != null && var0 != null) {
         Vec3 var4 = mc.player.getEyePosition();
         Vec3 var5 = var4.add(var0.toVector().scale(var2));
         AABB var6 = var1.getBoundingBox();
         return var6.clip(var4, var5).isPresent() || var6.contains(var4);
      } else {
         return false;
      }
   }

   public static BlockHitResult raycastBlock(RecoveredTdClass var0, Player var1, BlockPos var2, double var3) {
      Vec3 var5 = var1.getEyePosition();
      Vec3 var6 = var0.toVector();
      Vec3 var7 = var5.add(var6.scale(var3));
      return raycastBlockBox(var5, var7, var2);
   }

   public static boolean rayTrace(RecoveredTdClass var0, double var1, AABB var3) {
      if (mc.player != null && var0 != null && var3 != null) {
         Vec3 var4 = mc.player.getEyePosition();
         return var3.contains(var4) || var3.clip(var4, var4.add(var0.toVector().scale(var1))).isPresent();
      } else {
         return false;
      }
   }

   public static BlockHitResult raycastBlock(Player var0, BlockPos var1, double var2) {
      Vec3 var4 = var0.getEyePosition();
      Vec3 var5 = var0.getViewVector(1.0F);
      Vec3 var6 = var4.add(var5.scale(var2));
      return raycastBlockBox(var4, var6, var1);
   }

   public static boolean isLookingAtEntity(Entity var0, double var1) {
      if (mc.player != null && var0 != null) {
         Vec3 var3 = mc.player.getEyePosition();
         Vec3 var4 = var3.add(mc.player.getViewVector(1.0F).scale(var1));
         AABB var5 = var0.getBoundingBox();
         return var5.clip(var3, var4).isPresent() || var5.contains(var3);
      } else {
         return false;
      }
   }

   private static double clamp(double var0, double var2, double var4) {
      return Math.max(var2, Math.min(var4, var0));
   }

   private static Vec3 getClosestPointOnBox(Vec3 var0, AABB var1) {
      double var2 = clamp(var0.x, var1.minX, var1.maxX);
      double var4 = clamp(var0.y, var1.minY, var1.maxY);
      double var6 = clamp(var0.z, var1.minZ, var1.maxZ);
      return new Vec3(var2, var4, var6);
   }

   public static BlockHitResult findObstruction(BlockPos var0, Direction var1) {
      if (mc.player != null && mc.level != null && var0 != null && var1 != null) {
         Vec3 var2 = mc.player.getEyePosition();
         Vec3 var3 = RecoveredDmClass.getFacePoint(var0, var1);
         BlockHitResult var4 = mc.level.clip(new ClipContext(var2, var3, Block.OUTLINE, Fluid.NONE, mc.player));
         if (var4.getType() != Type.BLOCK) {
            return null;
         } else {
            return var4.getBlockPos().equals(var0) ? null : var4;
         }
      } else {
         return null;
      }
   }

   private static BlockHitResult raycastBlockBox(Vec3 var0, Vec3 var1, BlockPos var2) {
      AABB var3 = new AABB(var2);
      Optional<Vec3> var4 = var3.clip(var0, var1);
      if (var4.isEmpty()) {
         return null;
      }

      Vec3 var5 = var4.get();
      return new BlockHitResult(var5, getHitSide(var5, var2), var2, false);
   }
}
