package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.combat.AntiBotModule;

public final class RecoveredDiClass implements RecoveredRaClass {
   public static final float DIG_ADVANTAGE = 6.0F;
   public static final double ELYTRA_BOOM_DIST = 5.0;
   public static final float ELYTRA_BOOM_DAMAGE = 14.0F;
   public static final float FRIEND_MAX_DAMAGE = 6.0F;
   public static final int MAX_BREAKS = 2;
   public static final float FACEPLACE_ARMOR = 8.0F;
   private static final Direction[] CARDINALS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

   private static void collectExistingBases(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1) {
      Player var2 = var0.self();
      int var3 = (int)Math.ceil(var0.placeRange());
      BlockPos var4 = BlockPos.containing(var2.getEyePosition());

      for (int var5 = -var3; var5 <= var3; var5++) {
         for (int var6 = -var3; var6 <= var3; var6++) {
            for (int var7 = -var3; var7 <= var3; var7++) {
               BlockPos var8 = var4.offset(var5, var6, var7);
               tryAddCrystalBase(var0, var1, var8, 0, null, null, false);
            }
         }
      }
   }

   private static BlockPos shieldInFront(Player var0, Vec3 var1) {
      BlockPos var2 = var0.blockPosition();
      double var3 = var1.x - var0.getX();
      double var5 = var1.z - var0.getZ();
      Direction var7;
      if (Math.abs(var3) < 0.001 && Math.abs(var5) < 0.001) {
         var7 = var0.getDirection();
      } else if (Math.abs(var3) > Math.abs(var5)) {
         var7 = var3 > 0.0 ? Direction.EAST : Direction.WEST;
      } else {
         var7 = var5 > 0.0 ? Direction.SOUTH : Direction.NORTH;
      }

      BlockPos var8 = var2.relative(var7);
      if (canReplace(var8) && !var8.equals(BlockPos.containing(var1))) {
         return var8.immutable();
      }

      BlockPos var9 = var2.above().relative(var7);
      return canReplace(var9) && !var9.equals(BlockPos.containing(var1)) ? var9.immutable() : null;
   }

   private static boolean unbreakable(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      return var1.is(Blocks.BEDROCK) || var1.is(Blocks.BARRIER) || var1.is(Blocks.END_PORTAL_FRAME);
   }

   private static boolean isPocket(BlockPos var0, Player var1) {
      return var0.getY() < var1.blockPosition().getY();
   }

   private static RecoveredDiClass.DamageSnapshot snapshot(RecoveredDiClass.Context var0, Vec3 var1, BlockPos var2, BlockPos var3, AABB var4) {
      AABB var5 = var4 != null ? var4 : predictedBox(var0);
      float var6 = RecoveredDdClass.getExplosionDamage(var1, var0.target(), var5, var2, var3);
      float var7 = RecoveredDdClass.getExplosionDamage(var1, var0.self(), var0.self().getBoundingBox(), var2, var3);
      float var8 = 0.0F;
      float var9 = 0.0F;
      if (mc.level != null) {
         for (Player var11 : nearbyPlayers(var0.self())) {
            if (var11 != var0.self() && var11 != var0.target()) {
               float var12 = RecoveredDdClass.getExplosionDamage(var1, var11, var11.getBoundingBox(), var2, var3);
               if (RecoveredUeClass.INSTANCE.isFriend(var11.getGameProfile().name())) {
                  var9 = Math.max(var9, var12);
               } else if (isValidEnemy(var11)) {
                  var8 += var12;
               }
            }
         }

         for (Player var17 : RecoveredClClass.INSTANCE.getFakePlayers()) {
            if (var17 != var0.target() && isValidEnemy(var17)) {
               var8 += RecoveredDdClass.getExplosionDamage(var1, var17, var17.getBoundingBox(), var2, var3);
            }
         }
      }

      if (var0.safetyFriends() && var9 > 6.0F) {
         var6 = 0.0F;
      }

      return new RecoveredDiClass.DamageSnapshot(var6, var7, var8, var9);
   }

   private static boolean stillValid(RecoveredDiClass.Context var0, RecoveredDhClass var1) {
      if (var1 == null || var0.target() == null || mc.level == null) {
         return false;
      }

      if (!isFailed(var0, var1.base()) && !isFailed(var0, var1.actionPos())) {
         return switch (var1.kind()) {
            case EXPLODE -> {
               if (var1.crystal() != null && var1.crystal().isAlive()) {
                  RecoveredDiClass.DamageSnapshot var2 = snapshot(var0, Vec3.atCenterOf(var1.crystal().blockPosition()), null, null, predictedBox(var0));
                  yield usable(var0, var2, var1.pocket()) && worthExploding(var0, var2, var1.crystal());
               } else {
                  yield false;
               }
            }
            case PLACE_CRYSTAL -> RecoveredDdClass.isCrystalBase(mc.level.getBlockState(var1.base()))
               && crystalAir(var1.base())
               && !crystalBlocked(var0, var1.base().above(), predictedBox(var0))
               && nearTarget(var0, var1);
            case PLACE_OBSIDIAN -> canReplace(var1.actionPos()) && var0.hasObsidian() && nearTarget(var0, var1);
            case DIG -> var1.actionPos() != null
               && !mc.level.getBlockState(var1.actionPos()).isAir()
               && !mc.level.getBlockState(var1.actionPos()).is(Blocks.COBWEB)
               && !unbreakable(var1.actionPos())
               && nearTarget(var0, var1);
            case PROTECT -> canReplace(var1.actionPos()) && var0.hasObsidian();
         };
      } else {
         return false;
      }
   }

   private static boolean isAboveTarget(RecoveredDiClass.Context var0) {
      return var0.self() != null && var0.target() != null && var0.self().getY() > var0.target().getY() + 0.45;
   }

   private static boolean isWebbed(Player var0) {
      if (var0 != null && mc.level != null) {
         BlockPos var1 = var0.blockPosition();
         return mc.level.getBlockState(var1).is(Blocks.COBWEB)
            || mc.level.getBlockState(BlockPos.containing(var0.getX(), var0.getY(), var0.getZ())).is(Blocks.COBWEB);
      } else {
         return false;
      }
   }

   public static boolean isValidEnemy(Player var0) {
      if (var0 == null || mc.player == null || var0 == mc.player || !var0.isAlive() || var0.isRemoved()) {
         return false;
      } else if (var0.isCreative() || var0.isSpectator() || var0.isInvulnerable()) {
         return false;
      } else if (var0.isPassenger()) {
         return false;
      } else {
         return RecoveredUeClass.INSTANCE.isFriend(var0.getGameProfile().name()) ? false : !AntiBotModule.isBot(var0);
      }
   }

   public static RecoveredDhClass bestProtect(RecoveredDiClass.Context var0) {
      RecoveredDhClass var1 = null;

      for (RecoveredDhClass var3 : collectProtect(var0)) {
         if (var1 == null || var3.score() > var1.score()) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static boolean isSupport(BlockPos var0) {
      if (mc.level != null && var0 != null) {
         BlockState var1 = mc.level.getBlockState(var0);
         return !var1.isAir() && !var1.canBeReplaced() && var1.getFluidState().isEmpty();
      } else {
         return false;
      }
   }

   private static void tryAddObsidianOrCrystal(
      RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, int var3, BlockPos var4, AABB var5, boolean var6
   ) {
      if (mc.level != null && var2 != null && withinPlace(var0, var2)) {
         BlockState var7 = mc.level.getBlockState(var2);
         if (RecoveredDdClass.isCrystalBase(var7)) {
            tryAddCrystalBase(var0, var1, var2, var3, var4, var5, var6);
         } else if (var0.hasObsidian()
            && canReplace(var2)
            && airForCrystalOn(var2)
            && !RecoveredDdClass.isFluidAtCrystal(var2.above())
            && !crystalBlocked(var0, var2.above(), var5)
            && !isAboveHead(var2, var0.target(), var5)
            && !isStandFloor(var0, var2)) {
            Direction var8 = placeFace(var2);
            if (var8 != null && !isFailed(var0, var2)) {
               Vec3 var9 = boomOn(var2);
               RecoveredDiClass.DamageSnapshot var10 = snapshot(var0, var9, var4, var2, var5 != null ? var5 : predictedBox(var0));
               int var11 = var2.getY() < var0.target().blockPosition().getY() ? 1 : 0;
               if ((!var6 || allowFaceplace(var0, var10, var11 != 0))
                  && usable(var0, var10, var11 != 0)
                  && (var3 <= 0 || worthBreaking(var0, var10, var3, var11 != 0, var2))) {
                  double var12 = score(var0, var10, var3, false, var11 != 0, var6, var9) - 12.0;
                  if (RecoveredDmClass.placeAgainstHit(var2, var8) == null) {
                     var12 -= 12.0;
                  }

                  var1.add(
                     new RecoveredDhClass(
                        RecoveredDhClass.Kind.PLACE_OBSIDIAN,
                        var2.immutable(),
                        var2.immutable(),
                        var8,
                        null,
                        var10.target,
                        var10.self,
                        var10.splash,
                        var10.friend,
                        var3,
                        var11 != 0,
                        var6,
                        false,
                        var12
                     )
                  );
               }
            }
         }
      }
   }

   private static boolean crystalBlocked(RecoveredDiClass.Context var0, BlockPos var1, AABB var2) {
      AABB var3 = RecoveredDdClass.crystalOccupancy(var1);
      AABB var4 = var3.inflate(0.05);

      for (Entity var6 : mc.level.getEntities(null, var4)) {
         if (var6 != null && var6 != var0.self() && var6.isAlive()) {
            if (var6 instanceof ItemEntity) {
               return true;
            }

            if (var6 instanceof EndCrystal) {
               return true;
            }

            if (var6.getBoundingBox().intersects(var3)) {
               if (var6 == var0.target()) {
                  int var7 = !var0.target().onGround() ? 1 : 0;
                  AABB var8 = var2 != null ? var2 : var0.target().getBoundingBox();
                  if (var7 == 0 || var8.intersects(var3)) {
                     return true;
                  }
               } else if (var6 instanceof Player) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static EndCrystal nearestThreateningCrystal(RecoveredDiClass.Context var0) {
      EndCrystal var1 = null;
      float var2 = 0.0F;
      AABB var3 = var0.self().getBoundingBox().inflate(6.5);

      for (EndCrystal var5 : mc.level.getEntitiesOfClass(EndCrystal.class, var3, Entity::isAlive)) {
         float var6 = RecoveredDdClass.getExplosionDamage(Vec3.atCenterOf(var5.blockPosition()), var0.self());
         if (var6 > var2) {
            var2 = var6;
            var1 = var5;
         }
      }

      return var2 >= 4.0F ? var1 : null;
   }

   private static BlockPos coverBetween(BlockPos var0, BlockPos var1) {
      int var2 = Integer.signum(var1.getX() - var0.getX());
      int var3 = Integer.signum(var1.getZ() - var0.getZ());
      return var2 == 0 && var3 == 0 ? var0.above(2) : var0.offset(var2, 0, var3);
   }

   private static boolean isOneBlockHole(BlockPos var0) {
      if (mc.level == null) {
         return false;
      }

      int var1 = 0;

      for (Direction var5 : CARDINALS) {
         BlockState var6 = mc.level.getBlockState(var0.relative(var5));
         if (!var6.isAir() && !var6.canBeReplaced() && var6.getFluidState().isEmpty()) {
            var1++;
         }
      }

      return var1 >= 3 && (mc.level.getBlockState(var0.above()).isAir() || mc.level.getBlockState(var0.above()).canBeReplaced());
   }

   private static boolean nextToTarget(BlockPos var0, Player var1) {
      if (var0 != null && var1 != null) {
         BlockPos var2 = var1.blockPosition();
         int var3 = Math.abs(var0.getX() - var2.getX());
         int var4 = Math.abs(var0.getZ() - var2.getZ());
         int var5 = var0.getY() - var2.getY();
         return var3 + var4 == 1 && var5 >= -2 && var5 <= 1;
      } else {
         return false;
      }
   }

   private static List<Player> nearbyPlayers(Player var0) {
      ArrayList var1 = new ArrayList();

      for (Player var3 : mc.level.players()) {
         if (var3 != var0 && var3.isAlive() && var3.distanceTo(var0) <= 16.0F) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public static RecoveredDhClass blastShield(RecoveredDiClass.Context var0, RecoveredDhClass var1) {
      if (var0.self() != null && var1 != null && var0.hasObsidian() && mc.level != null) {
         if (var1.kind() != RecoveredDhClass.Kind.EXPLODE && var1.kind() != RecoveredDhClass.Kind.PLACE_CRYSTAL) {
            return null;
         }

         if (isOneBlockHole(var0.self().blockPosition())) {
            return null;
         }

         if (var1.selfDamage() < 6.0F) {
            return null;
         }

         Vec3 var2 = var1.crystal() != null ? var1.crystal().position() : (var1.base() != null ? boomOn(var1.base()) : null);
         if (var2 == null) {
            return null;
         }

         BlockPos var3 = shieldInFront(var0.self(), var2);
         if (var3 != null && canReplace(var3) && !RecoveredDdClass.isFluid(var3)) {
            if (var1.base() == null || !var3.equals(var1.base()) && !var3.equals(var1.base().above())) {
               if (var1.actionPos() != null && var3.equals(var1.actionPos())) {
                  return null;
               }

               Direction var4 = placeFace(var3);
               if (var4 == null) {
                  return null;
               }

               float var5 = RecoveredDdClass.getExplosionDamage(var2, var0.self(), var0.self().getBoundingBox(), null, var3);
               return var5 > var1.selfDamage() - 2.0F ? null : protectGoal(var3, var4, 90.0);
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean worthExploding(RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1, EndCrystal var2) {
      if (var2 != null && var0.target() != null) {
         if (!RecoveredDdClass.wouldKill(var0.target(), var1.target) && !RecoveredDdClass.wouldPopTotem(var0.target(), var1.target)) {
            return var1.self > var1.target + 0.01F ? false : !(var2.distanceTo(var0.self()) + 0.75 < var2.distanceTo(var0.target()));
         } else {
            return var1.self < RecoveredDdClass.remainingHp(var0.self()) - 0.5F;
         }
      } else {
         return false;
      }
   }

   private static void tryAddCrystalBase(
      RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, int var3, BlockPos var4, AABB var5, boolean var6
   ) {
      if (mc.level != null
         && var2 != null
         && withinPlace(var0, var2)
         && !isFailed(var0, var2)
         && RecoveredDdClass.isCrystalBase(mc.level.getBlockState(var2))
         && crystalAir(var2)
         && !RecoveredDdClass.isFluidAtCrystal(var2.above())
         && !crystalBlocked(var0, var2.above(), var5)
         && !isAboveHead(var2, var0.target(), var5)
         && !isStandFloor(var0, var2)) {
         Vec3 var7 = boomOn(var2);
         RecoveredDiClass.DamageSnapshot var8 = snapshot(var0, var7, var4, null, var5 != null ? var5 : predictedBox(var0));
         boolean var9 = isPocket(var2, var0.target());
         if ((!var6 || allowFaceplace(var0, var8, var9)) && usable(var0, var8, var9) && (var3 <= 0 || worthBreaking(var0, var8, var3, var9, var2))) {
            double var10 = score(var0, var8, var3, false, var9, var6, var7);
            if (!RecoveredDmClass.hasVisibleFace(var2)) {
               var10 -= 12.0;
            }

            var1.add(
               new RecoveredDhClass(
                  RecoveredDhClass.Kind.PLACE_CRYSTAL,
                  var2.immutable(),
                  var2.immutable(),
                  Direction.UP,
                  null,
                  var8.target,
                  var8.self,
                  var8.splash,
                  var8.friend,
                  var3,
                  var9,
                  var6 || isFaceplace(var2, var0.target()),
                  false,
                  var10 + 45.0
               )
            );
         }
      }
   }

   private static boolean usable(RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1, boolean var2) {
      if (var1.friend > 6.0F) {
         return false;
      }

      if (!selfLives(var0, var1)) {
         return false;
      }

      if (RecoveredDdClass.wouldKill(var0.target(), var1.target) || RecoveredDdClass.wouldPopTotem(var0.target(), var1.target)) {
         return var1.target > 0.5F;
      }

      if (var1.self > var1.target + 0.01F) {
         return false;
      }

      float var3 = var0.minTargetDamage();
      if (var2 && RecoveredDdClass.hasTotem(var0.target())) {
         var3 = Math.min(var3, 4.0F);
      }

      return var1.target >= var3;
   }

   public static boolean shouldRetreat(RecoveredDiClass.Context var0) {
      if (var0.self() != null && var0.target() != null) {
         Player var1 = var0.self();
         Player var2 = var0.target();
         double var3 = var1.distanceTo(var2);
         if (var3 > 2.8) {
            return false;
         }

         BlockPos var5 = var1.blockPosition();
         BlockPos var6 = var2.blockPosition();
         int var7 = var5.getX() == var6.getX() && var5.getZ() == var6.getZ() ? 1 : 0;
         int var8 = !isOneBlockHole(var5) && !isOneBlockHole(var6) ? 0 : 1;
         return var7 != 0 && Math.abs(var1.getY() - var2.getY()) < 2.2 || var8 != 0 && var3 < 2.4 || var3 < 1.35;
      } else {
         return false;
      }
   }

   public static List<RecoveredDhClass> collectProtect(RecoveredDiClass.Context var0) {
      ArrayList var1 = new ArrayList(6);
      if (mc.level != null && var0.self() != null) {
         Player var2 = var0.self();
         BlockPos var3 = var2.blockPosition();
         boolean var4 = isOneBlockHole(var3);
         int var5 = !mc.level.getBlockState(var3.below()).isAir() && !mc.level.getBlockState(var3).canBeReplaced() ? 0 : 1;
         EndCrystal var6 = nearestThreateningCrystal(var0);
         int var7 = var2.hurtTime > 0 && var6 != null ? 1 : 0;
         if (var5 != 0 && var0.hasObsidian()) {
            BlockPos var8 = var3.below();
            if (canReplace(var8) && !RecoveredDdClass.isFluid(var8)) {
               Direction var9 = placeFace(var8);
               if (var9 != null) {
                  var1.add(protectGoal(var8, var9, 40.0));
               }
            }
         }

         if ((var4 || var7 != 0 || var6 != null) && var0.hasObsidian()) {
            if (var4) {
               for (Direction var11 : CARDINALS) {
                  BlockPos var12 = var3.relative(var11);
                  if (canReplace(var12)) {
                     Direction var13 = placeFace(var12);
                     if (var13 != null) {
                        var1.add(protectGoal(var12, var13, 36.0));
                     }
                  }
               }
            }

            if (var6 != null && var6.getY() > var2.getEyeY() - 0.2) {
               BlockPos var18 = var3.above(2);
               if (canReplace(var18) && mc.level.getBlockState(var3.above()).isAir()) {
                  Direction var21 = placeFace(var18);
                  if (var21 != null) {
                     var1.add(protectGoal(var18, var21, 32.0));
                  }
               }
            }

            if (var6 != null && !var4) {
               BlockPos var19 = coverBetween(var2.blockPosition(), var6.blockPosition());
               if (var19 != null && canReplace(var19)) {
                  Direction var22 = placeFace(var19);
                  if (var22 != null) {
                     var1.add(protectGoal(var19, var22, 34.0));
                  }
               }
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static boolean airForCrystalOn(BlockPos var0) {
      return crystalAir(var0);
   }

   private static AABB predictedBox(RecoveredDiClass.Context var0) {
      Player var1 = var0.target();
      int var2 = var1.isFallFlying() ? 2 : (var1.onGround() ? 1 : 1);
      AABB var3 = RecoveredDdClass.predictBox(var1, var2);
      return !var1.onGround() && !var1.isFallFlying() ? var3 : var3;
   }

   private static boolean hasToolFor(BlockPos var0) {
      return true;
   }

   private static boolean withinPlace(RecoveredDiClass.Context var0, BlockPos var1) {
      return var0.self().getEyePosition().distanceTo(Vec3.atCenterOf(var1)) <= var0.placeRange();
   }

   private static void addUndercut(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, AABB var3) {
      if (var0.canDig() && var2 != null) {
         BlockPos var4 = var2.below();
         if (withinPlace(var0, var4) && !isFailed(var0, var4) && !unbreakable(var4)) {
            BlockState var5 = mc.level.getBlockState(var4);
            if (!isEmptyForCrystal(var5) && !RecoveredDdClass.isCrystalBase(var5)) {
               RecoveredDiClass.DamageSnapshot var18 = null;

               for (Direction var10 : CARDINALS) {
                  BlockPos var11 = var2.relative(var10).below(2);
                  Vec3 var12 = boomOn(var11);
                  BlockPos var13 = var0.hasObsidian() ? var11 : null;
                  RecoveredDiClass.DamageSnapshot var14 = snapshot(var0, var12, var4, var13, var3 != null ? var3 : predictedBox(var0));
                  if (var18 == null || var14.target > var18.target) {
                     var18 = var14;
                  }
               }

               if (var18 != null && usable(var0, var18, true) && worthBreaking(var0, var18, 1, true, var4)) {
                  Direction var20 = RecoveredDmClass.getClosestFace(var4, var0.self());
                  var1.add(
                     new RecoveredDhClass(
                        RecoveredDhClass.Kind.DIG,
                        var4.immutable(),
                        var4.immutable(),
                        var20,
                        null,
                        var18.target,
                        var18.self,
                        var18.splash,
                        var18.friend,
                        1,
                        true,
                        false,
                        false,
                        score(var0, var18, 1, false, true, false, boomOn(var4)) + 55.0
                     )
                  );
               }
            } else {
               for (Direction var9 : CARDINALS) {
                  tryAddObsidianOrCrystal(var0, var1, var2.relative(var9).below(2), 0, var4, var3, false);
                  tryAddSidePocket(var0, var1, var2.relative(var9).below(2), var3);
               }
            }
         }
      }
   }

   public static boolean isProtectThreat(RecoveredDiClass.Context var0) {
      if (var0.self() == null) {
         return false;
      }

      EndCrystal var1 = nearestThreateningCrystal(var0);
      if (var1 == null) {
         return var0.self().hurtTime > 0 && isOneBlockHole(var0.self().blockPosition());
      }

      float var2 = RecoveredDdClass.getExplosionDamage(Vec3.atCenterOf(var1.blockPosition()), var0.self());
      float var3 = RecoveredDdClass.remainingHp(var0.self());
      return var2 >= 8.0F || var2 >= var3 * 0.3F || var0.self().hurtTime > 0;
   }

   private static boolean isEmptyForCrystal(BlockPos var0) {
      return var0 != null && isEmptyForCrystal(mc.level.getBlockState(var0));
   }

   private static List<RecoveredDhClass> collectCombat(RecoveredDiClass.Context var0) {
      ArrayList var1 = new ArrayList();
      if (mc.level != null && var0.self() != null && var0.target() != null) {
         collectExplosions(var0, var1);
         collectExistingBases(var0, var1);
         Player var2 = var0.target();
         addSurgicalAround(var0, var1, var2.blockPosition(), var2.getBoundingBox(), false);
         AABB var3 = RecoveredDdClass.predictBox(var2, var2.isFallFlying() ? 2 : 1);
         BlockPos var4 = BlockPos.containing(var3.getCenter().x, var3.minY + 0.01, var3.getCenter().z);
         if (!var4.equals(var2.blockPosition()) || !var2.onGround()) {
            addSurgicalAround(var0, var1, var4, var3, true);
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static boolean damagesValuableDrops(EndCrystal var0) {
      return !mc.level.getEntitiesOfClass(ItemEntity.class, var0.getBoundingBox().inflate(5.0), var0x -> true).isEmpty()
         && mc.level
            .getEntitiesOfClass(
               ItemEntity.class,
               var0.getBoundingBox().inflate(5.0),
               var0x -> {
                  Item var1 = var0x.getItem().getItem();
                  return var1 == Items.TOTEM_OF_UNDYING
                     || var1 == Items.ENCHANTED_GOLDEN_APPLE
                     || var1 == Items.NETHERITE_HELMET
                     || var1 == Items.NETHERITE_CHESTPLATE
                     || var1 == Items.NETHERITE_LEGGINGS
                     || var1 == Items.NETHERITE_BOOTS
                     || var1 == Items.NETHERITE_SWORD
                     || var1 == Items.DIAMOND_SWORD
                     || var1 == Items.ELYTRA
                     || var1 == Items.TRIDENT;
               }
            )
            .stream()
            .findAny()
            .isPresent();
   }

   private static void tryAddSidePocket(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, AABB var3) {
      if (var0.canDig() && mc.level != null && var2 != null && withinPlace(var0, var2) && !isStandFloor(var0, var2) && !isFailed(var0, var2)) {
         BlockState var4 = mc.level.getBlockState(var2);
         if (RecoveredDdClass.isCrystalBase(var4) && crystalAir(var2)) {
            tryAddCrystalBase(var0, var1, var2, 0, null, var3, isFaceplace(var2, var0.target()));
         } else {
            ArrayList var5 = new ArrayList(3);
            if (!RecoveredDdClass.isCrystalBase(var4) && !canReplace(var2)) {
               if (unbreakable(var2)) {
                  return;
               }

               var5.add(var2.immutable());
            }

            BlockPos var6 = var2.above();
            BlockPos var7 = var2.above(2);
            if (!isEmptyForCrystal(var6)) {
               if (unbreakable(var6) || RecoveredDdClass.isCrystalBase(mc.level.getBlockState(var6))) {
                  return;
               }

               var5.add(var6.immutable());
            }

            if (!isEmptyForCrystal(var7)) {
               if (unbreakable(var7) || RecoveredDdClass.isCrystalBase(mc.level.getBlockState(var7))) {
                  return;
               }

               var5.add(var7.immutable());
            }

            if (!var5.isEmpty() && var5.size() <= 2) {
               BlockPos var8 = (BlockPos)var5.get(0);
               if (!isFailed(var0, var8)) {
                  Vec3 var9 = boomOn(var2);
                  BlockPos var10 = !var0.hasObsidian() && !RecoveredDdClass.isCrystalBase(var4) ? null : var2;
                  RecoveredDiClass.DamageSnapshot var11 = snapshot(var0, var9, var8, var10, var3 != null ? var3 : predictedBox(var0));
                  boolean var12 = isPocket(var2, var0.target());
                  boolean var13 = isFaceplace(var2, var0.target());
                  if ((!var13 || allowFaceplace(var0, var11, var12) || var12)
                     && usable(var0, var11, var12)
                     && worthBreaking(var0, var11, var5.size(), var12, var8)
                     && !crystalBlockedAssumingAir(var0, var2.above(), var3, var8)) {
                     Direction var14 = RecoveredDmClass.getClosestFace(var8, var0.self());
                     double var15 = score(var0, var11, var5.size(), false, var12, var13, var9);
                     if (isSlow(mc.level.getBlockState(var8))) {
                        var15 -= 40.0;
                     }

                     var1.add(
                        new RecoveredDhClass(
                           RecoveredDhClass.Kind.DIG,
                           var2.immutable(),
                           var8.immutable(),
                           var14,
                           null,
                           var11.target,
                           var11.self,
                           var11.splash,
                           var11.friend,
                           var5.size(),
                           var12,
                           var13,
                           false,
                           var15
                        )
                     );
                  }
               }
            }
         }
      }
   }

   private static boolean selfLives(RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1) {
      Player var2 = var0.self();
      if (!var2.isCreative() && !var2.isSpectator()) {
         float var3 = RecoveredDdClass.remainingHp(var2) - var1.self;
         if (var3 < 0.5F) {
            return false;
         } else {
            boolean var4 = RecoveredDdClass.wouldKill(var0.target(), var1.target);
            if (var4 && var3 >= 0.5F) {
               return true;
            } else {
               return var1.self > var0.maxSelfDamage() + 0.01F && !var4 ? false : var3 >= var0.minHealth() || var4;
            }
         }
      } else {
         return true;
      }
   }

   private static boolean crystalBlockedAssumingAir(RecoveredDiClass.Context var0, BlockPos var1, AABB var2, BlockPos var3) {
      return crystalBlocked(var0, var1, var2);
   }

   private static boolean isFaceplace(BlockPos var0, Player var1) {
      return var0.getY() == var1.blockPosition().getY() || Math.abs(var0.getY() - var1.blockPosition().getY()) == 0;
   }

   private static void collectExplosions(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1) {
      Player var2 = var0.self();
      AABB var3 = var2.getBoundingBox().inflate(Math.max(8.0, var0.breakRange() + 2.0));

      for (EndCrystal var5 : mc.level.getEntitiesOfClass(EndCrystal.class, var3, Entity::isAlive)) {
         if (!(var5.distanceTo(var2) > var0.breakRange())
            && !RecoveredDdClass.isFluidAtCrystal(var5.blockPosition())
            && (!var0.safetyResources() || !damagesValuableDrops(var5))) {
            BlockPos var6 = var5.blockPosition().below();
            if (!isFailed(var0, var6)) {
               RecoveredDiClass.DamageSnapshot var7 = snapshot(var0, Vec3.atCenterOf(var5.blockPosition()), null, null, predictedBox(var0));
               if (usable(var0, var7, false) && worthExploding(var0, var7, var5)) {
                  int var8 = var0.target().isFallFlying() && var2.onGround() ? 1 : 0;
                  int var9 = var8 != 0 && var5.distanceTo(var0.target()) > 5.0 && var7.target < 14.0F ? 1 : 0;
                  if (var9 == 0) {
                     double var10 = score(var0, var7, 0, true, isPocket(var6, var0.target()), false, var5.position());
                     if (var8 != 0 && var7.target >= 14.0F) {
                        var10 += 90.0;
                     }

                     var1.add(
                        new RecoveredDhClass(
                           RecoveredDhClass.Kind.EXPLODE,
                           var6.immutable(),
                           var5.blockPosition().immutable(),
                           Direction.UP,
                           var5,
                           var7.target,
                           var7.self,
                           var7.splash,
                           var7.friend,
                           0,
                           isPocket(var6, var0.target()),
                           isFaceplace(var6, var0.target()),
                           false,
                           var10
                        )
                     );
                  }
               }
            }
         }
      }
   }

   private RecoveredDiClass() {
   }

   public static RecoveredDhClass bestCombat(RecoveredDiClass.Context var0) {
      List<RecoveredDhClass> var1 = collectCombat(var0);
      byte var2 = 0;

      for (Object recoveredElement839 : var1) {
         RecoveredDhClass var4 = (RecoveredDhClass)recoveredElement839;
         if (var4.pocket() && var4.kind() != RecoveredDhClass.Kind.EXPLODE) {
            var2 = 1;
            break;
         }
      }

      RecoveredDhClass var9 = null;

      for (Object recoveredElement848 : var1) {
         RecoveredDhClass var5 = (RecoveredDhClass)recoveredElement848;
         if ((var2 == 0 || !var5.faceplace() || var5.pocket()) && (var9 == null || var5.score() > var9.score())) {
            var9 = var5;
         }
      }

      return var9;
   }

   private static Direction placeFace(BlockPos var0) {
      if (mc.player == null) {
         return null;
      }

      Direction[] var1 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN};
      Direction var2 = null;
      double var3 = Double.MAX_VALUE;
      Vec3 var5 = mc.player.getEyePosition();

      for (Direction var9 : var1) {
         BlockPos var10 = var0.relative(var9.getOpposite());
         BlockState var11 = mc.level.getBlockState(var10);
         if (!var11.isAir() && !var11.canBeReplaced() && var11.getFluidState().isEmpty()) {
            Vec3 var12 = RecoveredDmClass.getFacePoint(var10, var9);
            double var13 = var5.distanceToSqr(var12) + (var9 == Direction.DOWN ? 8.0 : 0.0);
            if (var13 < var3) {
               var3 = var13;
               var2 = var9;
            }
         }
      }

      return var2 == null ? null : var2;
   }

   private static boolean worthBreaking(RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1, int var2, boolean var3, BlockPos var4) {
      if (var2 <= 0) {
         return true;
      }

      int var5 = !RecoveredDdClass.wouldKill(var0.target(), var1.target) && !RecoveredDdClass.wouldPopTotem(var0.target(), var1.target) ? 0 : 1;
      if (var5 != 0) {
         return true;
      }

      if (var1.target < var0.minTargetDamage() + 3.0F) {
         return false;
      }

      int var6 = var4 != null && isSlow(mc.level.getBlockState(var4)) ? 1 : 0;
      return var6 != 0 && var1.target < var0.minTargetDamage() + 6.0F ? false : var1.target >= var0.minTargetDamage();
   }

   private static void addUnderAndCardinals(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, AABB var3, boolean var4) {
      for (Direction var8 : CARDINALS) {
         for (int var9 = 1; var9 <= 2; var9++) {
            BlockPos var10 = var2.relative(var8).below(var9);
            tryAddObsidianOrCrystal(var0, var1, var10, 0, null, var3, false);
            tryAddSidePocket(var0, var1, var10, var3);
         }

         BlockPos var14 = var2.relative(var8);
         tryAddObsidianOrCrystal(var0, var1, var14, 0, null, var3, true);
         tryAddSidePocket(var0, var1, var14, var3);
      }

      addUndercut(var0, var1, var2, var3);
      addHoleLedge(var0, var1, var2, var3);
   }

   private static boolean allowFaceplace(RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1, boolean var2) {
      if (!var2 && !isWebbed(var0.target())) {
         if (RecoveredDdClass.wouldKill(var0.target(), var1.target)) {
            return true;
         } else {
            return RecoveredDdClass.hasTotem(var0.target()) && var0.canDig() ? false : allowFaceplace(var0, predictedBox(var0));
         }
      } else {
         return true;
      }
   }

   private static void addSurgicalAround(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, AABB var3, boolean var4) {
      addUnderAndCardinals(var0, var1, var2, var3, var4);
      if (allowFaceplace(var0, var3)) {
         for (Direction var8 : CARDINALS) {
            BlockPos var9 = var2.relative(var8);
            tryAddObsidianOrCrystal(var0, var1, var9, 0, null, var3, true);
         }
      }
   }

   private static void addHoleLedge(RecoveredDiClass.Context var0, List<RecoveredDhClass> var1, BlockPos var2, AABB var3) {
      int var4 = Math.min(8, (int)Math.ceil(var0.placeRange()));

      for (int var5 = 0; var5 <= var4; var5++) {
         for (Direction var9 : CARDINALS) {
            BlockPos var10 = var2.relative(var9).above(var5);
            if (withinPlace(var0, var10) && isSupport(var10)) {
               BlockPos var11 = var10.above();
               tryAddObsidianOrCrystal(var0, var1, var11, 0, null, var3, false);
            }
         }
      }
   }

   private static boolean isEmptyForCrystal(BlockState var0) {
      return var0 != null && var0.isAir();
   }

   private static Vec3 boomOn(BlockPos var0) {
      return new Vec3(var0.getX() + 0.5, var0.getY() + 1.0, var0.getZ() + 0.5);
   }

   private static boolean isFailed(RecoveredDiClass.Context var0, BlockPos var1) {
      return var1 != null && var0.failedBases().contains(var1.asLong());
   }

   public static RecoveredDhClass stickOrSwitch(RecoveredDiClass.Context var0, RecoveredDhClass var1, RecoveredDhClass var2) {
      if (var2 == null) {
         return stillValid(var0, var1) ? var1 : null;
      }

      if (var1 != null && stillValid(var0, var1) && nearTarget(var0, var1)) {
         if (var1.kind() == RecoveredDhClass.Kind.DIG && var2.kind() != RecoveredDhClass.Kind.EXPLODE && var2.kind() != RecoveredDhClass.Kind.PLACE_CRYSTAL) {
            return var1;
         }

         if (var2.pocket() && !var1.pocket()) {
            return var2;
         }

         if (!var1.faceplace() || var1.pocket() || !var2.pocket() && var2.faceplace()) {
            if (var2.sameAnchor(var1) && var2.kind() == var1.kind()) {
               return var2;
            } else {
               boolean var3 = RecoveredDdClass.wouldKill(var0.target(), var2.targetDamage());
               boolean var4 = RecoveredDdClass.wouldKill(var0.target(), var1.targetDamage());
               if (var3 && !var4) {
                  return var2;
               } else {
                  return var2.score() > var1.score() + 8.0 ? var2 : var1;
               }
            }
         } else {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static boolean isSlow(BlockState var0) {
      return var0.is(Blocks.OBSIDIAN)
         || var0.is(Blocks.SPAWNER)
         || var0.is(Blocks.CRYING_OBSIDIAN)
         || var0.is(Blocks.ENDER_CHEST)
         || var0.is(Blocks.ANCIENT_DEBRIS);
   }

   private static boolean isAboveHead(BlockPos var0, Player var1, AABB var2) {
      if (var0 != null && var1 != null) {
         BlockPos var3 = var1.blockPosition();
         if (var0.getX() == var3.getX() && var0.getZ() == var3.getZ()) {
            double var4 = var2 != null ? var2.minY : var1.getY();
            return var0.getY() + 1.0 > var4 + 1.55;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean nearTarget(RecoveredDiClass.Context var0, RecoveredDhClass var1) {
      if (var1 != null && var0.target() != null) {
         BlockPos var2 = var1.actionPos() != null ? var1.actionPos() : var1.base();
         if (var2 == null) {
            return true;
         }

         BlockPos var3 = var0.target().blockPosition();
         int var4 = Math.abs(var2.getX() - var3.getX()) + Math.abs(var2.getZ() - var3.getZ()) + Math.abs(var2.getY() - var3.getY());
         return var4 <= 6;
      } else {
         return false;
      }
   }

   private static boolean canReplace(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      return var1.isAir() || var1.canBeReplaced() && !var1.is(Blocks.COBWEB);
   }

   private static boolean allowFaceplace(RecoveredDiClass.Context var0, AABB var1) {
      Player var2 = var0.target();
      if (isWebbed(var2)) {
         return true;
      } else {
         return RecoveredDdClass.hasTotem(var2) && var0.canDig()
            ? false
            : var2.getArmorValue() < 8.0F || var2.getItemBySlot(EquipmentSlot.CHEST).isEmpty() || RecoveredDdClass.remainingHp(var2) <= 6.0F;
      }
   }

   private static double score(
      RecoveredDiClass.Context var0, RecoveredDiClass.DamageSnapshot var1, int var2, boolean var3, boolean var4, boolean var5, Vec3 var6
   ) {
      double var7 = var1.target * 5.0 + var1.splash * 1.6 - var1.self * 4.0 - var1.friend * 8.0;
      if (RecoveredDdClass.wouldKill(var0.target(), var1.target)) {
         var7 += 250.0;
      }

      if (RecoveredDdClass.wouldPopTotem(var0.target(), var1.target) && var4) {
         var7 += 130.0;
      }

      if (var4) {
         var7 += 32.0;
      }

      if (var5) {
         var7 += isWebbed(var0.target()) ? 22.0 : -55.0;
      } else if (isWebbed(var0.target())) {
         var7 += 16.0;
      }

      if (isWebbed(var0.target()) && var6 != null && nextToTarget(BlockPos.containing(var6.x, var6.y - 1.0, var6.z), var0.target())) {
         var7 += 36.0;
      }

      if (var3) {
         var7 += 20.0;
      }

      var7 -= var2 * 28.0;
      if (var1.self > var0.maxSelfDamage() * 0.5F) {
         var7 -= 25.0;
      }

      if (var1.self > var1.target) {
         var7 -= 80.0;
      }

      if (var6 != null) {
         var7 -= var0.target().position().distanceToSqr(var6) * 1.1;
         var7 += Math.min(36.0, var0.self().position().distanceToSqr(var6)) * 0.35;
         if (isAboveTarget(var0)) {
            var7 += (var0.self().getY() - var6.y) * 10.0;
         }
      }

      return var7;
   }

   public static BlockPos placeAnchor(BlockPos var0, Direction var1) {
      return var0.relative(var1.getOpposite());
   }

   private static RecoveredDhClass protectGoal(BlockPos var0, Direction var1, double var2) {
      return new RecoveredDhClass(
         RecoveredDhClass.Kind.PROTECT, var0.immutable(), var0.immutable(), var1, null, 0.0F, 0.0F, 0.0F, 0.0F, 0, false, false, false, var2
      );
   }

   private static boolean isStandFloor(RecoveredDiClass.Context var0, BlockPos var1) {
      return var1 != null && var0.target() != null ? var1.equals(var0.target().blockPosition().below()) : false;
   }

   private static boolean crystalAir(BlockPos var0) {
      return isEmptyForCrystal(mc.level.getBlockState(var0.above())) && isEmptyForCrystal(mc.level.getBlockState(var0.above(2)));
   }

   public record Context(
      Player self,
      Player target,
      float placeRange,
      float breakRange,
      float minTargetDamage,
      float maxSelfDamage,
      float minHealth,
      boolean canDig,
      boolean hasObsidian,
      boolean safetyFriends,
      boolean safetyResources,
      Set<Long> failedBases,
      Set<Long> ownObsidian,
      BlockPos stickyBase
   ) {
      public Context {
      }
   }

   public record DamageSnapshot(float target, float self, float splash, float friend) {
      public DamageSnapshot {
      }
   }
}
