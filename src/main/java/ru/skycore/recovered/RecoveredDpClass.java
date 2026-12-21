package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.StreamSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.skycore.module.combat.AntiBotModule;

public final class RecoveredDpClass {
   private static final Minecraft MC = Minecraft.getInstance();
   private static final int[][] OFFSETS = createOffsets();
   private static final Random AIM_RANDOM = new Random();
   private static final Map<BlockState, Float> DIG_TICK_CACHE = new HashMap<>();
   private static int digCacheTick = Integer.MIN_VALUE;

   public static double distanceToBoxSqr(Vec3 var0, AABB var1) {
      return var0.distanceToSqr(clamp(var0.x, var1.minX, var1.maxX), clamp(var0.y, var1.minY, var1.maxY), clamp(var0.z, var1.minZ, var1.maxZ));
   }

   public static BlockPos stickyBaseAfterCommit(BlockPos var0, RecoveredDpClass.Goal var1, boolean var2) {
      if (var2 && var1 != null) {
         return switch (var1.action()) {
            case CRYSTAL -> var0;
            case DIG -> null;
            case OBSIDIAN, BREAK -> var1.base();
         };
      } else {
         return var0;
      }
   }

   private static double clamp(double var0, double var2, double var4) {
      return Math.max(var2, Math.min(var4, var0));
   }

   private static float candidateDamage(Vec3 var0, Player var1, AABB var2, List<BlockPos> var3, BlockPos var4) {
      float var5 = RecoveredDoClass.damage(var0, var1, var2, var3, var4);
      return var2 != var1.getBoundingBox() && (!var3.isEmpty() || var4 != null)
         ? Math.min(var5, RecoveredDoClass.damage(var0, var1, var1.getBoundingBox(), var3, var4))
         : var5;
   }

   public static boolean sameClientTick(int var0, int var1) {
      return var1 == var0 || var1 == var0 + 1;
   }

   private static boolean breakable(BlockPos var0, BlockState var1) {
      return var1.getBlock().defaultDestroyTime() >= 0.0F;
   }

   public static RecoveredTdClass combatRotation(Vec3 var0, Vec3 var1) {
      RecoveredTdClass var2 = aimRotation(var0, var1);
      return new RecoveredTdClass(
         var2.getYaw() + (float)ThreadLocalRandom.current().nextDouble(), var2.getPitch() + (float)ThreadLocalRandom.current().nextDouble()
      );
   }

   public static Vec3 faceAim(BlockState var0, BlockPos var1, Direction var2) {
      VoxelShape var3 = var0.getCollisionShape(MC.level, var1);
      AABB var4 = var3.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : var3.bounds();
      double var5 = var1.getX() + (var4.minX + var4.maxX) * 0.5;
      double var7 = var1.getY() + (var4.minY + var4.maxY) * 0.5;
      double var9 = var1.getZ() + (var4.minZ + var4.maxZ) * 0.5;
      switch (var2) {
         case UP:
            var7 = var1.getY() + var4.maxY;
            break;
         case DOWN:
            var7 = var1.getY() + var4.minY;
            break;
         case NORTH:
            var9 = var1.getZ() + var4.minZ;
            break;
         case SOUTH:
            var9 = var1.getZ() + var4.maxZ;
            break;
         case WEST:
            var5 = var1.getX() + var4.minX;
            break;
         case EAST:
            var5 = var1.getX() + var4.maxX;
      }
      return switch (var2.getAxis()) {
         case X -> new Vec3(var5, var7 + jitter(-0.03F, 0.03F), var9 + jitter(-0.03F, 0.03F));
         case Y -> new Vec3(var5 + jitter(-0.03F, 0.03F), var7, var9 + jitter(-0.03F, 0.03F));
         case Z -> new Vec3(var5 + jitter(-0.03F, 0.03F), var7 + jitter(-0.03F, 0.03F), var9);
         default -> throw new MatchException(null, null);
      };
   }

   public static int[][] createOffsets() {
      long[] var0 = new long[294];
      int var1 = 0;

      for (int var2 = -3; var2 <= 3; var2++) {
         for (int var3 = -3; var3 <= 3; var3++) {
            for (int var4 = 1; var4 >= -4; var4--) {
               int var5 = (var2 * var2 + var3 * var3) * 64 + Math.abs(var4 + 1) * 8 + (1 - var4);
               int var6 = var2 + 8 << 16 | var4 + 8 << 8 | var3 + 8;
               var0[var1++] = (long)var5 << 32 | var6;
            }
         }
      }

      Arrays.sort(var0);
      int[][] var10 = new int[var0.length][3];

      for (int var11 = 0; var11 < var0.length; var11++) {
         int var12 = (int)(var0[var11] & 4294967295L);
         var10[var11] = new int[]{(var12 >>> 16 & 0xFF) - 8, (var12 >>> 8 & 0xFF) - 8, (var12 & 0xFF) - 8};
      }

      return var10;
   }

   private static float estimatedDigTicks(BlockPos var0) {
      int var1 = MC.player.tickCount;
      if (var1 != digCacheTick) {
         DIG_TICK_CACHE.clear();
         digCacheTick = var1;
      }

      BlockState var2 = MC.level.getBlockState(var0);
      Float var3 = DIG_TICK_CACHE.get(var2);
      if (var3 != null) {
         return var3;
      }

      float var4 = var2.getDestroyProgress(MC.player, MC.level, var0);
      if (!(var4 > 0.0F)) {
         return Float.MAX_VALUE;
      }

      ItemStack var5 = MC.player.getMainHandItem();
      float var6 = RecoveredDrClass.rate(var5, var2);
      int var7 = RecoveredDrClass.bestHotbarSlot(var2);
      ItemStack var8 = var7 < 0 ? var5 : MC.player.getInventory().getItem(var7);
      float var9 = RecoveredDrClass.rate(var8, var2);
      if (var6 > 0.0F && var9 > 0.0F) {
         var4 *= var9 / var6;
      }

      float var10 = 1.0F / var4;
      DIG_TICK_CACHE.put(var2, var10);
      return var10;
   }

   public static RecoveredDpClass.Goal bestPlacement(RecoveredDpClass.Options var0) {
      return best(var0, false);
   }

   public static float sourceEyeDistance(Player var0, Entity var1) {
      Vec3 var2 = var0.getEyePosition();
      float var3 = var1.getBbWidth() / 2.0F;
      float var4 = (float)Mth.clamp(var0.getX() - var1.getX(), -var3, var3);
      float var5 = (float)Mth.clamp(var2.y - var1.getY(), 0.0, var1.getBbHeight());
      float var6 = (float)Mth.clamp(var0.getZ() - var1.getZ(), -var3, var3);
      return (float)var2.distanceTo(var1.position().add(var4, var5, var6));
   }

   public static boolean rayIntersectsBox(Vec3 var0, Vec3 var1, double var2, AABB var4) {
      return var4.contains(var0) || var4.clip(var0, var0.add(var1.scale(var2))).isPresent();
   }

   public static RecoveredDpClass.PlacementFace placementFace(BlockPos var0, Vec3 var1, double var2, List<BlockPos> var4) {
      RecoveredDpClass.PlacementFace var5 = null;
      double var6 = var2 * var2;

      for (Direction var11 : Direction.values()) {
         BlockPos var12 = var0.relative(var11.getOpposite());
         if (!var4.contains(var12)) {
            BlockState var13 = MC.level.getBlockState(var12);
            if (!var13.canBeReplaced() && var13.isFaceSturdy(MC.level, var12, var11)) {
               Vec3 var14 = faceAim(var13, var12, var11);
               if (!(var1.subtract(var14).dot(new Vec3(var11.getStepX(), var11.getStepY(), var11.getStepZ())) <= 0.0)) {
                  double var15 = var1.distanceToSqr(var14);
                  if (var15 < var6) {
                     var6 = var15;
                     var5 = new RecoveredDpClass.PlacementFace(var12, var11, var14);
                  }
               }
            }
         }
      }

      return var5;
   }

   private static int findObsidian() {
      if (MC.player == null) {
         return -1;
      }

      for (int var0 = 0; var0 < 9; var0++) {
         if (MC.player.getInventory().getItem(var0).is(Blocks.OBSIDIAN.asItem())) {
            return var0;
         }
      }

      return -1;
   }

   private static boolean mayExcavate(BlockPos var0, BlockState var1, Vec3 var2, double var3, Set<BlockPos> var5) {
      return !var1.isAir()
         && !var1.is(Blocks.COBWEB)
         && !var1.is(Blocks.SWEET_BERRY_BUSH)
         && !(var1.getBlock() instanceof LiquidBlock)
         && !protectedPlayerColumn(MC.player.blockPosition(), var0)
         && !var5.contains(var0)
         && distanceToBoxSqr(var2, new AABB(var0)) <= var3 * var3
         && breakable(var0, var1);
   }

   public static Vec3 crystalAim(BlockPos var0) {
      return Vec3.atCenterOf(var0).add(jitter(-0.03F, 0.03F), jitter(-0.03F, 0.03F), jitter(-0.03F, 0.03F));
   }

   private static float maxFriendDamage(Vec3 var0, List<Player> var1, List<BlockPos> var2, BlockPos var3) {
      float var4 = 0.0F;

      for (Player var6 : var1) {
         var4 = Math.max(var4, RecoveredDoClass.damage(var0, var6, var6.getBoundingBox(), var2, var3));
      }

      return var4;
   }

   private static boolean hasCobweb(AABB var0) {
      for (int var1 = Mth.floor(var0.minX); var1 <= Mth.floor(var0.maxX); var1++) {
         for (int var2 = Mth.floor(var0.minY); var2 <= Mth.floor(var0.maxY); var2++) {
            for (int var3 = Mth.floor(var0.minZ); var3 <= Mth.floor(var0.maxZ); var3++) {
               if (MC.level.getBlockState(new BlockPos(var1, var2, var3)).is(Blocks.COBWEB)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean cooldownElapsed(long var0, long var2, int var4) {
      return var0 - var2 > var4 * 50L;
   }

   public static List<Player> eligibleTargets(RecoveredDpClass.Options var0) {
      return MC.player != null && MC.level != null ? targets(var0, MC.player, MC.player.getEyePosition()) : List.of();
   }

   public static AABB blastReachBox(Vec3 var0) {
      return new AABB(var0.x - 1.0, var0.y, var0.z - 1.0, var0.x + 1.0, var0.y + 2.0, var0.z + 1.0);
   }

   private static List<Player> friends(Player var0, Vec3 var1, double var2) {
      return StreamSupport.<Entity>stream(MC.level.entitiesForRendering().spliterator(), false)
         .filter(var0x -> var0x instanceof Player)
         .map(var0x -> (Player)var0x)
         .filter(
            var1x -> var1x != var0
               && var1x.isAlive()
               && !var1x.isDeadOrDying()
               && !var1x.isSpectator()
               && RecoveredUeClass.INSTANCE.isFriend(var1x.getGameProfile().name())
         )
         .filter(var3 -> sourceEyeDistance(var0, var3) <= var2)
         .map(var0x -> (Player)var0x)
         .toList();
   }

   public static AABB crystalSpace(BlockPos var0) {
      return new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1, var0.getY() + 2, var0.getZ() + 1);
   }

   public static RecoveredDpClass.Goal bestBreak(RecoveredDpClass.Options var0) {
      if (MC.player != null && MC.level != null) {
         LocalPlayer var1 = MC.player;
         Vec3 var2 = var1.getEyePosition();
         List<Player> var3 = targets(var0, var1, var2);
         if (var3.isEmpty()) {
            return null;
         }

         List<Player> var4 = friends(var1, var2, var0.targetRange() + 8.0);
         float var5 = var0.antiSuicide ? Math.max(0.0F, var1.getHealth() + var1.getAbsorptionAmount() - 1.0F) : Float.MAX_VALUE;
         return selectBreak(var3, var4, var2, var5, var0);
      } else {
         return null;
      }
   }

   public static BlockPos stickyCandidate(BlockPos var0, BlockPos var1, int var2, int var3) {
      return var0 != null ? var0 : (var1 != null && var2 >= var3 && var2 - var3 <= 20 ? var1 : null);
   }

   public static boolean retainCurrentDig(float var0, int var1, boolean var2) {
      return var2 && (var0 >= 0.2F || var1 < 6);
   }

   public static boolean protectedPlayerColumn(BlockPos var0, BlockPos var1) {
      return var0.getX() == var1.getX() && var0.getZ() == var1.getZ() && Math.abs(var1.getY() - var0.getY()) <= 1;
   }

   private static boolean clearBlockLine(Vec3 var0, Vec3 var1) {
      return MC.level.clip(new ClipContext(var0, var1, Block.COLLIDER, Fluid.NONE, MC.player)).getType() == Type.MISS;
   }

   private static double jitter(float var0, float var1) {
      return var0 + AIM_RANDOM.nextFloat() * (var1 - var0);
   }

   private static boolean occupied(AABB var0) {
      return !MC.level.getEntitiesOfClass(Entity.class, var0, var0x -> var0x.isAlive() && !var0x.isSpectator()).isEmpty();
   }

   public static Vec3 breakAim(EndCrystal var0, Vec3 var1, double var2) {
      Vec3 var4 = var0.position().add(jitter(-0.03F, 0.03F), 0.5 + jitter(-0.03F, 0.03F), jitter(-0.03F, 0.03F));
      if (clearBlockLine(var1, var4)) {
         return var4;
      }

      AABB var5 = var0.getBoundingBox();
      Vec3 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (double var12 : new double[]{0.5, 0.05, 0.95}) {
         double var14 = Mth.lerp(var12 + jitter(-0.04F, 0.04F), var5.minX, var5.maxX);

         for (double var19 : new double[]{0.5, 0.05, 0.95}) {
            double var21 = Mth.lerp(var19 + jitter(-0.04F, 0.04F), var5.minY, var5.maxY);

            for (double var26 : new double[]{0.5, 0.05, 0.95}) {
               Vec3 var28 = new Vec3(var14, var21, Mth.lerp(var26 + jitter(-0.04F, 0.04F), var5.minZ, var5.maxZ));
               double var29 = var28.distanceToSqr(var4);
               if (var1.distanceToSqr(var28) <= var2 * var2 && var29 < var7 && clearBlockLine(var1, var28)) {
                  var7 = var29;
                  var6 = var28;
               }
            }
         }
      }

      return var6 == null ? var4 : var6;
   }

   public static boolean hasTargets(RecoveredDpClass.Options var0) {
      return MC.player != null && MC.level != null && !targets(var0, MC.player, MC.player.getEyePosition()).isEmpty();
   }

   private static void findDigChain(
      Vec3 var0, AABB var1, Vec3 var2, double var3, List<BlockPos> var5, BlockPos var6, BlockPos var7, Set<BlockPos> var8, int var9
   ) {
      for (int var10 = 0; var10 < 9 && var5.size() < var9; var10++) {
         Vec3 var11 = var10 == 8
            ? var1.getCenter()
            : new Vec3(
               (var10 & 1) == 0 ? var1.minX + var1.getXsize() * 0.15 : var1.maxX - var1.getXsize() * 0.15,
               (var10 & 2) == 0 ? var1.minY + var1.getYsize() * 0.05 : var1.maxY - var1.getYsize() * 0.05,
               (var10 & 4) == 0 ? var1.minZ + var1.getZsize() * 0.15 : var1.maxZ - var1.getZsize() * 0.15
            );
         if (var6 == null || !new AABB(var6).deflate(1.0E-4).clip(var0, var11).isPresent()) {
            Vec3 var12 = var11;

            for (int var13 = 0; var13 < 3 && var5.size() < var9; var13++) {
               BlockPos var14 = RecoveredDqClass.rayBlock(var12, var0);
               if (var14 == null) {
                  break;
               }

               if (!var5.contains(var14) && !var14.equals(var7)) {
                  if (!mayExcavate(var14, RecoveredDqClass.blockState(var14), var2, Math.sqrt(var3), var8)) {
                     break;
                  }

                  var5.add(var14.immutable());
               }

               Vec3 var15 = RecoveredDoClass.afterVoxel(var12, var0, var14);
               if (var15 == null) {
                  break;
               }

               var12 = var15;
            }
         }
      }
   }

   private static RecoveredDpClass.Goal best(RecoveredDpClass.Options var0, boolean var1) {
      if (MC.player != null && MC.level != null) {
         LocalPlayer var2 = MC.player;
         Vec3 var3 = var2.getEyePosition();
         List<Player> var4 = targets(var0, var2, var3);
         if (var4.isEmpty()) {
            return null;
         }

         List<Player> var5 = var4.stream().sorted(Comparator.comparingDouble(var1x -> sourceEyeDistance(var2, var1x))).limit(6L).toList();
         List<Player> var6 = friends(var2, var3, var0.targetRange() + 8.0);
         float var7 = var0.antiSuicide ? Math.max(0.0F, var2.getHealth() + var2.getAbsorptionAmount() - 1.0F) : Float.MAX_VALUE;
         if (var1) {
            RecoveredDpClass.Goal var8 = selectBreak(var4, var6, var3, var7, var0);
            if (var8 != null) {
               return var8;
            }
         }

         byte var58 = 0;

         for (int var9 = 0; var9 < 9; var9++) {
            if (MC.player.getInventory().getItem(var9).is(Items.END_CRYSTAL)) {
               var58 = 1;
               break;
            }
         }

         if (var58 == 0) {
            return null;
         }

         RecoveredDoClass.beginPlanningPass();

         try {
            RecoveredDpClass.Goal var59 = null;
            RecoveredDpClass.Goal var10 = null;
            int var11 = 0;
            int var12 = 0;
            int var13 = findObsidian();
            double var14 = var0.placeRange * var0.placeRange;
            double var16 = var0.breakRange * var0.breakRange;
            HashMap<BlockPos, Boolean> var18 = new HashMap<>();
            HashMap<BlockPos, Float> var19 = new HashMap<>();

            for (Object recoveredElement458 : var5) {
               Player var21 = (Player)recoveredElement458;
               AABB var22 = var0.predictTicks > 0 && !hasCobweb(var21.getBoundingBox())
                  ? RecoveredStClass.simulateOtherPlayer(var21, var0.predictTicks).boundingBox()
                  : var21.getBoundingBox();
               BlockPos var23 = BlockPos.containing((var22.minX + var22.maxX) * 0.5, var22.minY, (var22.minZ + var22.maxZ) * 0.5);

               for (int[] var27 : OFFSETS) {
                  if (var11 >= 150) {
                     return var59 != null ? var59 : var10;
                  }

                  BlockPos var28 = var23.offset(var27[0], var27[1], var27[2]);
                  if (!var0.failedBases().contains(var28)
                     && !RecoveredEsClass.isPredictionPending(var28)
                     && !RecoveredEsClass.isPredictionPending(var28.above())
                     && !(distanceToBoxSqr(var3, new AABB(var28)) > var14)) {
                     BlockState var29 = MC.level.getBlockState(var28);
                     int var30 = !var29.is(Blocks.OBSIDIAN) && !var29.is(Blocks.BEDROCK) ? 0 : 1;
                     int var31 = var30 == 0
                           && !var29.canBeReplaced()
                           && var0.allowDig
                           && var0.allowObsidian
                           && var13 >= 0
                           && mayExcavate(var28, var29, var3, var0.placeRange, var0.failedBases())
                        ? 1
                        : 0;
                     int var32 = var30 == 0 && var0.allowObsidian && var13 >= 0 && (var29.canBeReplaced() || var31 != 0) ? 1 : 0;
                     if (var30 != 0 || var32 != 0) {
                        Vec3 var33 = Vec3.atBottomCenterOf(var28.above());
                        if (!(distanceToBoxSqr(var3, new AABB(var28)) > var14) && !(distanceToBoxSqr(var3, blastReachBox(var33)) > var16)) {
                           BlockPos var34 = var28.above();
                           BlockState var35 = MC.level.getBlockState(var34);
                           BlockPos var36 = !var35.isAir() && var0.allowDig && mayExcavate(var34, var35, var3, var0.placeRange, var0.failedBases())
                              ? var34
                              : null;
                           if ((var35.isAir() || var36 != null)
                              && (var36 == null || !(distanceToBoxSqr(var3, new AABB(var36)) > var14))
                              && !(RecoveredDoClass.maximumDamage(var33, var21, var22) < var0.minDamage())
                              && !var18.computeIfAbsent(var34, var0x -> occupied(crystalSpace(var0x)))
                              && (var32 == 0 || var31 != 0 || !var18.computeIfAbsent(var28, var0x -> occupied(crystalSpace(var0x))))) {
                              BlockPos var37 = var32 != 0 ? var28 : null;
                              ArrayList var38 = new ArrayList(4);
                              if (var36 != null) {
                                 var38.add(var36);
                              }

                              if (var31 != 0) {
                                 var38.add(var28);
                              }

                              int var39 = var38.size();
                              float var40 = candidateDamage(var33, var21, var22, var38, var37);
                              if (var40 < var0.minDamage && var0.allowDig && var59 == null && var12 < 16 && var38.size() < 4) {
                                 var12++;
                                 findDigChain(var33, var22, var3, var14, var38, var37, var28, var0.failedBases(), 4);
                                 var40 = candidateDamage(var33, var21, var22, var38, var37);
                              }

                              if (!(var40 < var0.minDamage)) {
                                 RecoveredDpClass.PlacementFace var41 = var32 != 0 ? placementFace(var28, var3, var0.placeRange, var38) : null;
                                 if (var32 == 0 || var41 != null) {
                                    if (var38.size() > var39) {
                                       ArrayList var42 = new ArrayList(var38.subList(var39, var38.size()));
                                       var42.addAll(var38.subList(0, var39));
                                       var38 = var42;
                                    }

                                    var11++;
                                    float var60 = RecoveredDoClass.damage(var33, var2, var2.getBoundingBox(), var38, var37);
                                    if (!(var60 >= var7) && (!(var60 > var0.maxSelfDamage) || !(var60 >= var40))) {
                                       float var43 = var19.computeIfAbsent(var28, var2x -> maxFriendDamage(var33, var6));
                                       if (!(var43 > var0.maxSelfDamage) || !(var43 >= var40)) {
                                          double var44 = var28.getX() + 0.5 - (var22.minX + var22.maxX) * 0.5;
                                          double var46 = var28.getZ() + 0.5 - (var22.minZ + var22.maxZ) * 0.5;
                                          double var48 = Math.sqrt(var44 * var44 + var46 * var46);
                                          float var50 = var40 - var60 * 2.0F - var43 * 2.0F - (float)(var48 * 3.0);
                                          if (var32 != 0) {
                                             var50 -= 3.0F;
                                          }

                                          if (var28.getY() + 1 > var22.minY + 0.5 && (var21.onGround() || !(var21.getDeltaMovement().y > 0.08))) {
                                             var50 -= 3.0F;
                                          }

                                          if (var27[0] == 0 && var27[2] == 0) {
                                             var50 += 2.0F;
                                          }

                                          if (var28.equals(var0.stickyBase)) {
                                             var50 += 4.0F;
                                          }

                                          if (!var38.isEmpty()) {
                                             float var51 = 0.0F;

                                             for (Object recoveredElement553 : var38) {
                                                BlockPos var53 = (BlockPos)recoveredElement553;
                                                float var54 = estimatedDigTicks(var53);
                                                if (var53.equals(var0.currentDig())) {
                                                   var54 *= 1.0F - Mth.clamp(var0.currentDigProgress(), 0.0F, 1.0F);
                                                }

                                                var51 += var54;
                                             }

                                             var50 -= var51 * 0.1F;
                                             var50 -= 3 * (var38.size() - 1);
                                             if (var0.currentDig() != null && var38.contains(var0.currentDig())) {
                                                var50 += 8.0F;
                                             }
                                          }

                                          BlockPos var62 = var38.isEmpty() ? null : (BlockPos)var38.get(0);
                                          RecoveredDpClass.Goal var63 = new RecoveredDpClass.Goal(
                                             var62 != null
                                                ? RecoveredDpClass.Action.DIG
                                                : (var32 != 0 ? RecoveredDpClass.Action.OBSIDIAN : RecoveredDpClass.Action.CRYSTAL),
                                             var28,
                                             null,
                                             var41 == null ? null : var41.neighbor,
                                             var41 == null ? null : var41.face,
                                             var62,
                                             var41 == null ? null : var41.aim,
                                             var40,
                                             var60,
                                             var43,
                                             var50
                                          );
                                          if (var62 == null) {
                                             if (var59 == null || var63.score > var59.score) {
                                                var59 = var63;
                                             }
                                          } else if (var10 == null || var63.score > var10.score) {
                                             var10 = var63;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            return var59 != null ? var59 : var10;
         } finally {
            RecoveredDoClass.endPlanningPass();
         }
      } else {
         return null;
      }
   }

   private static RecoveredDpClass.Goal selectBreak(List<Player> var0, List<Player> var1, Vec3 var2, float var3, RecoveredDpClass.Options var4) {
      LocalPlayer var5 = MC.player;
      RecoveredDpClass.Goal var6 = null;
      double var7 = var4.breakRange * var4.breakRange;

      for (Entity var10 : MC.level.entitiesForRendering()) {
         if (var10 instanceof EndCrystal var11 && var11.isAlive() && !var11.isRemoved()) {
            AABB var12 = var11.getBoundingBox();
            if (!(distanceToBoxSqr(var2, var12) > var7)) {
               Vec3 var13 = var11.position();
               float var14 = 0.0F;

               for (Player var16 : var0) {
                  var14 = Math.max(var14, RecoveredDoClass.damage(var13, var16));
               }

               if (!(var14 < var4.minDamage)) {
                  float var21 = RecoveredDoClass.damage(var13, var5);
                  if (!(var21 >= var3) && (!(var21 > var4.maxSelfDamage) || !(var21 >= var14))) {
                     float var22 = maxFriendDamage(var13, var1);
                     if (!(var22 > var4.maxSelfDamage) || !(var22 >= var14)) {
                        float var17 = var14 - var21 * 2.0F - var22 * 2.0F;
                        if (var6 == null || var17 > var6.score) {
                           var6 = new RecoveredDpClass.Goal(
                              RecoveredDpClass.Action.BREAK, var11.blockPosition(), var11, null, null, null, null, var14, var21, var22, var17
                           );
                        }
                     }
                  }
               }
            }
         }
      }

      return var6 == null
         ? null
         : new RecoveredDpClass.Goal(
            RecoveredDpClass.Action.BREAK,
            var6.base(),
            var6.crystal(),
            null,
            null,
            null,
            breakAim(var6.crystal(), var2, var4.breakRange),
            var6.enemyDamage(),
            var6.selfDamage(),
            var6.friendDamage(),
            var6.score()
         );
   }

   private static float maxFriendDamage(Vec3 var0, List<Player> var1) {
      return maxFriendDamage(var0, var1, List.of(), null);
   }

   private RecoveredDpClass() {
   }

   public static RecoveredDpClass.Goal best(RecoveredDpClass.Options var0) {
      return best(var0, true);
   }

   private static List<Player> targets(RecoveredDpClass.Options var0, Player var1, Vec3 var2) {
      return StreamSupport.<Entity>stream(MC.level.entitiesForRendering().spliterator(), false)
         .filter(var0x -> var0x instanceof Player)
         .map(var0x -> (Player)var0x)
         .filter(var1xx -> var1xx != var1 && var1xx.isAlive() && !var1xx.isDeadOrDying() && !var1xx.isSpectator())
         .filter(var0x -> !RecoveredUeClass.INSTANCE.isFriend(var0x.getGameProfile().name()))
         .filter(var0x -> !AntiBotModule.isBot(var0x))
         .filter(var2x -> sourceEyeDistance(var1, var2x) <= var0.targetRange)
         .map(var0x -> (Player)var0x)
         .toList();
   }

   public static RecoveredDpClass.PlacementFace placementFace(BlockPos var0, Vec3 var1, double var2) {
      return placementFace(var0, var1, var2, List.of());
   }

   public static boolean actionAllowedBeforeCooldown(RecoveredDpClass.Goal var0, boolean var1) {
      return var0 != null && (var1 || var0.action() == RecoveredDpClass.Action.DIG);
   }

   public static RecoveredTdClass aimRotation(Vec3 var0, Vec3 var1) {
      Vec3 var2 = var1.subtract(var0);
      double var3 = Math.hypot(var2.x, var2.z);
      float var5 = (float)(Mth.atan2(var2.z, var2.x) * 180.0 / Math.PI) - 90.0F;
      float var6 = (float)(-Mth.atan2(var2.y, var3) * 180.0 / Math.PI);
      return new RecoveredTdClass(Mth.wrapDegrees(var5), Mth.clamp(var6, -90.0F, 90.0F));
   }

   public static boolean allowDigForTest(boolean var0, boolean var1) {
      return var0 || var1;
   }

   public enum Action {
      CRYSTAL,
      DIG,
      OBSIDIAN,
      BREAK;

      Action() {
      }
   }

   public record Goal(
      RecoveredDpClass.Action action,
      BlockPos base,
      EndCrystal crystal,
      BlockPos neighbor,
      Direction face,
      BlockPos dig,
      Vec3 aim,
      float enemyDamage,
      float selfDamage,
      float friendDamage,
      float score
   ) {
      public Goal {
      }
   }

   public record Options(
      double targetRange,
      double placeRange,
      double breakRange,
      double minDamage,
      double maxSelfDamage,
      int predictTicks,
      boolean allowObsidian,
      boolean allowDig,
      boolean antiSuicide,
      BlockPos stickyBase,
      Set<BlockPos> failedBases,
      BlockPos currentDig,
      float currentDigProgress
   ) {
      public Options {
      }
   }

   public record PlacementFace(BlockPos neighbor, Direction face, Vec3 aim) {
      public PlacementFace {
      }
   }
}
