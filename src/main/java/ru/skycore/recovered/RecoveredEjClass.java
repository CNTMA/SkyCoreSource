package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector2f;
import ru.skycore.module.combat.AntiBotModule;

public final class RecoveredEjClass {
   private static final Minecraft MC = Minecraft.getInstance();

   public static boolean strictCrystalAttackRay(float var0, float var1, double var2, Entity var4) {
      if (MC.player != null
         && MC.level != null
         && var4 != null
         && var4.isAlive()
         && !var4.isRemoved()
         && Float.isFinite(var0)
         && Float.isFinite(var1)
         && Double.isFinite(var2)
         && !(var2 <= 0.0)) {
         Vec3 var5 = MC.player.getEyePosition();
         Vec3 var6 = var5.add(RecoveredEvClass.lookVector(var1, var0).scale(var2));
         AABB var7 = var4.getBoundingBox();
         Vec3 var8 = var7.contains(var5) ? var5 : (Vec3)var7.clip(var5, var6).orElse(null);
         if (var8 == null) {
            return false;
         }

         BlockHitResult var9 = MC.level.clip(new ClipContext(var5, var6, Block.OUTLINE, Fluid.NONE, MC.player));
         double var10 = var5.distanceToSqr(var8);
         if (var9.getType() == Type.BLOCK && var5.distanceToSqr(var9.getLocation()) + 1.0E-8 < var10) {
            return false;
         }

         for (Entity var13 : MC.level
            .getEntities(MC.player, new AABB(var5, var8).inflate(1.0), var1x -> var1x != var4 && var1x.isAlive() && !var1x.isRemoved() && var1x.isPickable())) {
            AABB var14 = var13.getBoundingBox();
            Vec3 var15 = var14.contains(var5) ? var5 : (Vec3)var14.clip(var5, var8).orElse(null);
            if (var15 != null && var5.distanceToSqr(var15) + 1.0E-8 < var10) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static BlockHitResult strictBlockPick(double var0) {
      if (MC.player != null && MC.level != null && Double.isFinite(var0) && !(var0 <= 0.0)) {
         float var2 = RecoveredEbClass.previousYaw();
         float var3 = RecoveredEbClass.previousPitch();
         if (Float.isFinite(var2) && Float.isFinite(var3)) {
            Vec3 var4 = MC.player.getEyePosition();
            Vec3 var5 = var4.add(RecoveredEvClass.lookVector(var3, var2).scale(var0));
            BlockHitResult var6 = MC.level.clip(new ClipContext(var4, var5, Block.OUTLINE, Fluid.NONE, MC.player));
            return var6.getType() == Type.BLOCK ? var6 : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static RecoveredEjClass.SupportFace nearestSupportFace(BlockPos var0, Vec3 var1) {
      Vec3 var2 = Vec3.atCenterOf(var0);
      RecoveredEjClass.SupportFace var3 = new RecoveredEjClass.SupportFace(var2.add(0.0, 0.5, 0.0), Direction.UP, Double.POSITIVE_INFINITY);

      for (Direction var7 : Direction.values()) {
         double var8 = Mth.clamp(var1.x, var0.getX() + 0.001, var0.getX() + 0.999);
         double var10 = Mth.clamp(var1.y, var0.getY() + 0.001, var0.getY() + 0.999);
         double var12 = Mth.clamp(var1.z, var0.getZ() + 0.001, var0.getZ() + 0.999);
         Vec3 var14 = new Vec3(
            var7.getStepX() == 0 ? var8 : var2.x + var7.getStepX() * 0.5,
            var7.getStepY() == 0 ? var10 : var2.y + var7.getStepY() * 0.5,
            var7.getStepZ() == 0 ? var12 : var2.z + var7.getStepZ() * 0.5
         );
         double var15 = var1.distanceToSqr(var14);
         if (var15 < var3.distance()) {
            var3 = new RecoveredEjClass.SupportFace(var14, var7, var15);
         }
      }

      return var3;
   }

   public static BlockHitResult pickBody(double var0) {
      if (MC.player != null && MC.level != null) {
         Vec3 var2 = MC.player.getEyePosition();
         float var3 = MC.player.getYRot();
         float var4 = MC.player.getXRot();
         Vec3 var5 = var2.add(RecoveredEvClass.lookVector(var4, var3).scale(var0));
         return MC.level.clip(new ClipContext(var2, var5, Block.OUTLINE, Fluid.NONE, MC.player)) instanceof BlockHitResult var7 ? var7 : null;
      } else {
         return null;
      }
   }

   public static BlockHitResult pick(double var0) {
      return pickBody(var0);
   }

   public static BlockHitResult crystalPlacementHit(BlockPos var0, Vec3 var1) {
      RecoveredEjClass.SupportFace var2 = nearestSupportFace(var0, var1);
      return new BlockHitResult(var2.point(), var2.direction(), var0, false);
   }

   public static boolean placementOk(InteractionResult var0) {
      return var0 != null && (var0 == InteractionResult.SUCCESS || var0.consumesAction());
   }

   public static Vec3 visibleCrystalPlacementAim(BlockPos var0, float var1) {
      if (MC.player != null && MC.level != null && var0 != null) {
         Vec3 var2 = MC.player.getEyePosition();
         Vec3 var3 = Vec3.atCenterOf(var0);
         Vec3 var4 = nearestSupportFace(var0, var2).point().lerp(var3, 0.004);
         if (visibleSupportPoint(var0, var2, var4, var1)) {
            return var4;
         }

         if (visibleSupportPoint(var0, var2, var3, var1)) {
            return var3;
         }

         for (Direction var8 : Direction.values()) {
            Vec3 var9 = var3.add(var8.getStepX() * 0.49, var8.getStepY() * 0.49, var8.getStepZ() * 0.49);
            if (visibleSupportPoint(var0, var2, var9, var1)) {
               return var9;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static boolean visibleSupportPoint(BlockPos var0, Vec3 var1, Vec3 var2, float var3) {
      Vector2f var4 = aim(var1, var2);
      Vec3 var5 = var1.add(RecoveredEvClass.lookVector(var4.y, var4.x).scale(var3));
      BlockHitResult var6 = MC.level.clip(new ClipContext(var1, var5, Block.OUTLINE, Fluid.NONE, MC.player));
      return var6.getType() == Type.BLOCK && var6.getBlockPos().equals(var0);
   }

   public static List<Player> targets(float var0) {
      return players(var0, false);
   }

   public static BlockHitResult strictSupportPick(BlockPos var0, float var1) {
      BlockHitResult var2 = strictBlockPick(var1);
      return var2 != null && var0 != null && var2.getBlockPos().relative(var2.getDirection()).equals(var0) ? var2 : null;
   }

   public static BlockHitResult crystalPlacementHit(BlockPos var0) {
      return crystalPlacementHit(var0, MC.player != null ? MC.player.getEyePosition() : Vec3.atCenterOf(var0));
   }

   public static float eyeDistance(Entity var0) {
      if (MC.player != null && var0 != null) {
         LocalPlayer var1 = MC.player;
         float var2 = var0.getBbWidth() / 2.0F;
         float var3 = (float)Mth.clamp(var1.getX() - var0.getX(), -var2, var2);
         float var4 = (float)Mth.clamp(var1.getEyePosition().y - var0.getY(), 0.0, var0.getBbHeight());
         float var5 = (float)Mth.clamp(var1.getZ() - var0.getZ(), -var2, var2);
         return (float)var1.getEyePosition().distanceTo(var0.position().add(var3, var4, var5));
      } else {
         return Float.MAX_VALUE;
      }
   }

   public static BlockHitResult tryCrystalPick(BlockPos var0, float var1) {
      if (MC.player != null && var0 != null && withinPlaceRange(var0, var1)) {
         Vec3 var2 = Vec3.atCenterOf(var0);
         double var3 = placementReach(var2, var1);
         BlockHitResult var5 = pickBody(var3);
         if (var5 != null && var5.getBlockPos().equals(var0)) {
            return crystalPlacementHit(var0);
         }

         float var6 = MC.player.getYRot();
         float var7 = MC.player.getXRot();
         if (!blockRay(var0, var6, var7, var1)) {
            return null;
         }

         Vec3 var8 = MC.player.getEyePosition();
         Vec3 var9 = var2.add(0.0, 0.49, 0.0);
         return MC.level.clip(new ClipContext(var8, var9, Block.OUTLINE, Fluid.NONE, MC.player)) instanceof BlockHitResult var11
               && var11.getBlockPos().equals(var0)
            ? crystalPlacementHit(var0)
            : null;
      } else {
         return null;
      }
   }

   public static Vector2f aim(Vec3 var0, Vec3 var1) {
      return RecoveredEzClass.aim(var0, var1);
   }

   public static boolean attackRay(float var0, float var1, double var2, Entity var4) {
      return MC.player != null && RecoveredEvClass.hitsEntity(var0, var1, var2, var4);
   }

   public static int findItem(Item var0, boolean var1) {
      if (MC.player == null) {
         return -1;
      }

      for (int var2 = 0; var2 < (var1 ? 9 : 36); var2++) {
         if (MC.player.getInventory().getItem(var2).is(var0)) {
            return var2;
         }
      }

      return -1;
   }

   public static BlockHitResult strictCrystalPick(BlockPos var0, float var1) {
      BlockHitResult var2 = strictBlockPick(var1);
      return var2 != null && var0 != null && var2.getBlockPos().equals(var0) ? var2 : null;
   }

   private static boolean withinPlaceRange(BlockPos var0, float var1) {
      return RecoveredEdClass.distanceSquared(MC.player.getEyePosition(), var0) <= (double)var1 * var1;
   }

   public static List<Player> friends(float var0) {
      return players(var0, true);
   }

   public static boolean blockRay(BlockPos var0, float var1, float var2, double var3) {
      return MC.player != null && RecoveredEvClass.hitsBlock(MC.player.getEyePosition(), var1, var2, var3, var0);
   }

   private RecoveredEjClass() {
   }

   private static List<Player> players(float var0, boolean var1) {
      ArrayList var2 = new ArrayList();
      if (MC.level != null && MC.player != null) {
         for (Entity var4 : MC.level.entitiesForRendering()) {
            if (var4 instanceof Player var5
               && eligible(var5)
               && RecoveredUeClass.INSTANCE.isFriend(var5.getGameProfile().name()) == var1
               && (var1 || !AntiBotModule.isBot(var5))
               && eyeDistance(var5) <= var0) {
               var2.add(var5);
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private static boolean eligible(Player var0) {
      return var0 != MC.player && !(var0 instanceof LocalPlayer) && var0.isAlive() && !var0.isDeadOrDying() && !var0.isSpectator();
   }

   private static double placementReach(Vec3 var0, float var1) {
      double var2 = MC.player.getEyePosition().distanceTo(var0) + 1.5;
      return Math.max(var1 + 2.0, var2);
   }

   public static BlockHitResult trySupportPick(BlockPos var0, BlockPos var1, Vec3 var2, float var3) {
      if (MC.player != null && var0 != null && var1 != null && var2 != null) {
         BlockHitResult var4 = pickBody(var3);
         if (var4 == null) {
            return null;
         } else {
            return var4.getBlockPos().equals(var1) && var4.getBlockPos().relative(var4.getDirection()).equals(var0) ? var4 : null;
         }
      } else {
         return null;
      }
   }

   public static boolean previousBlockRay(BlockPos var0, double var1) {
      return Float.isNaN(RecoveredEbClass.previousYaw()) || blockRay(var0, RecoveredEbClass.previousYaw(), RecoveredEbClass.previousPitch(), var1);
   }

   private static RecoveredEjClass.SupportFace nearestSupportFace(BlockPos var0) {
      return nearestSupportFace(var0, MC.player != null ? MC.player.getEyePosition() : Vec3.atCenterOf(var0));
   }

   public static boolean containsBlock(AABB var0, net.minecraft.world.level.block.Block var1) {
      for (BlockPos var3 : BlockPos.betweenClosed(
         Mth.floor(var0.minX), Mth.floor(var0.minY), Mth.floor(var0.minZ), Mth.floor(var0.maxX), Mth.floor(var0.maxY), Mth.floor(var0.maxZ)
      )) {
         if (MC.level.getBlockState(var3).is(var1)) {
            return true;
         }
      }

      return false;
   }

   public static Vec3 crystalPlacementAim(BlockPos var0) {
      return nearestSupportFace(var0).point();
   }

   public static Vec3 visibleCrystalBreakAim(Entity var0, Vec3 var1, float var2) {
      if (var0 != null && var0.isAlive() && !var0.isRemoved()) {
         AABB var3 = var0.getBoundingBox().deflate(0.005);
         Vec3 var4 = new Vec3(Mth.clamp(var1.x, var3.minX, var3.maxX), Mth.clamp(var1.y, var3.minY, var3.maxY), Mth.clamp(var1.z, var3.minZ, var3.maxZ));
         Vector2f var5 = aim(var1, var4);
         if (strictCrystalAttackRay(var5.x, var5.y, var2, var0)) {
            return var4;
         }

         Vec3 var6 = var3.getCenter();
         var5 = aim(var1, var6);
         if (strictCrystalAttackRay(var5.x, var5.y, var2, var0)) {
            return var6;
         }

         for (double var10 : new double[]{0.85, 0.5, 0.15}) {
            for (double var15 : new double[]{0.15, 0.5, 0.85}) {
               for (double var20 : new double[]{0.15, 0.5, 0.85}) {
                  Vec3 var22 = new Vec3(Mth.lerp(var15, var3.minX, var3.maxX), Mth.lerp(var10, var3.minY, var3.maxY), Mth.lerp(var20, var3.minZ, var3.maxZ));
                  var5 = aim(var1, var22);
                  if (strictCrystalAttackRay(var5.x, var5.y, var2, var0)) {
                     return var22;
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public record SupportFace(Vec3 point, Direction direction, double distance) {
      public SupportFace {
      }
   }
}
