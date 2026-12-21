package ru.skycore.module.combat;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.ClientLevelMixin_h;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredClClass;
import ru.skycore.recovered.RecoveredDtClass;
import ru.skycore.recovered.RecoveredDuClass;
import ru.skycore.recovered.RecoveredDvClass;
import ru.skycore.recovered.RecoveredEbClass;
import ru.skycore.recovered.RecoveredEdClass;
import ru.skycore.recovered.RecoveredEjClass;
import ru.skycore.recovered.RecoveredEmClass;
import ru.skycore.recovered.RecoveredExClass;
import ru.skycore.recovered.RecoveredGsClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredQzClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredRxClass;
import ru.skycore.recovered.RecoveredRyClass;
import ru.skycore.recovered.RecoveredSlClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredTfClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredWtClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;

public final class CrystalAuraModule_ci extends Module implements RecoveredRaClass {
   private static final long CRYSTAL_PLACE_WAIT_MS = 300L;
   private static final long PLACE_FAIL_TIMEOUT_MS = 100L;
   private final BooleanSetting rage;
   private static final long OBSIDIAN_PLACE_DELAY_MS = 500L;
   private static final long NEW_OBSIDIAN_PLACE_DELAY_MS = 100L;
   private final BooleanSetting antiExplosion;
   private static final double BOX_RANGE = 3.0;
   private static final int ROTATION_TIMEOUT = 100;
   private long crystalGoalSinceMs;
   private long lastCrystalPlaceMs;
   private static final float REACH = 5.5F;
   private BlockPos correctionBasePos;
   private static final float NEW_REACH = 6.0F;
   private CrystalAuraModule_ci.PlaceData goalData;
   private RecoveredTdClass rotation;
   private BlockPos lastTargetFeet;
   private final DoubleSetting maxSelfDamage;
   private static final int DEFAULT_SCAN_RADIUS = 5;
   private final DoubleSetting placeRange;
   public static final CrystalAuraModule_ci INSTANCE = new CrystalAuraModule_ci();
   private static final long ANTI_EXPLOSION_OBSIDIAN_DELAY_MS = 50L;
   private final BooleanSetting autoKrot;
   private final DoubleSetting minHealth;
   private static final int TARGET_RANGE = 8;
   private final Map<Long, Integer> failedGoals;
   private final ModeSetting mode = new ModeSetting("Mode", "Default", "Default", "New");
   private static final float[] RGB_OBSIDIAN = new float[]{0.24F, 0.78F, 1.0F};
   private BlockPos correctionStandPos;
   private static final int COLOR_OBSIDIAN = -1271019265;
   private BlockPos correctionBreakPos;
   private static final double ANTI_EXPLOSION_MIN_SELF_THREAT = 14.0;
   private static final float MOVING_YAW_SPEED = 55.0F;
   private long lastCrystalInteractMs;
   private static final float IDLE_ROTATION_SPEED = 180.0F;
   private static final int COLOR_BREAK = -1258341316;
   private static final int FAILED_GOAL_TTL = 40;
   private static final int COLOR_CRYSTAL = -1263251969;
   private static final float[] RGB_CRYSTAL = new float[]{0.7F, 0.3F, 1.0F};
   private final ModeSetting correctionType;
   private static final int NEW_SCAN_RADIUS = 8;
   private final ModeSetSetting safety;
   private BlockPos breakingBlock;
   private final ModeSetting rotate = new ModeSetting("Ротация", "Vanilla", "Vanilla", "Без ротации");
   private BlockPos pendingCrystalBase;
   private static final float MOVING_PITCH_SPEED = 35.0F;
   private CrystalAuraModule_ci.PlaceData lastData;
   private final ConcurrentLinkedQueue<CrystalAuraModule_ci.VisualData> visualDatas;
   private static final double ANTI_EXPLOSION_DAMAGE = 0.0;
   private int crystalHotbarSlot;
   private static final int ROTATION_PRIORITY = 999;
   private static final int NEW_MAX_BREAK_CHAIN = 8;
   private BlockPos pendingObsidianPos;
   private static final double NEW_BOX_RANGE = 5.0;
   private static final double ANTI_EXPLOSION_RANGE = 6.5;
   private static final int WEB_IGNORE_TICKS = 20;
   private int savedHotbarSlot;
   private long lastObsidianPlaceMs;
   private Direction breakingDirection;
   private BlockPos crystalPlaceBase;
   private static final long VISUAL_HOLD_MS = 450L;
   private static final String SAFETY_RESOURCES = "Ресурсы";
   private boolean crystalPlaceBlocked;
   private static final double ATTACK_RANGE = 3.0;
   private static final float[] RGB_BREAK = new float[]{1.0F, 0.24F, 0.24F};
   private static final float PLACE_LOOK_ANGLE = 8.0F;
   private static final String SAFETY_FRIENDS = "Друзей";
   private final DoubleSetting crystalsPerSecond;

   public boolean isVanillaRotating() {
      return this.isEnabled() && CrystalAuraModule.INSTANCE.isVanillaModeActive() && this.rotate.is("Vanilla");
   }

   private void promoteObsidianToCrystal(BlockPos var1) {
      this.crystalPlaceBase = var1.immutable();
      this.crystalPlaceBlocked = false;
      this.pendingCrystalBase = null;
      this.crystalGoalSinceMs = System.currentTimeMillis();
      double var2 = this.goalData != null ? this.goalData.damage() : 40.0;
      this.goalData = new CrystalAuraModule_ci.PlaceData(
         var1.immutable(), Direction.UP, Math.max(var2, 80.0), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null
      );
      this.lastData = this.goalData;
   }

   private double getMinObsidianDamage() {
      return this.isNewMode() ? 16.0 : 25.0;
   }

   private CrystalAuraModule_ci.PlaceData resolveObstructionBreak(BlockPos var1, Direction var2, double var3) {
      if (!this.shouldDig()) {
         return null;
      } else {
         BlockHitResult var5 = RecoveredDuClass.findObstruction(var1, var2);
         if (var5 == null) {
            return null;
         } else {
            BlockPos var6 = var5.getBlockPos();
            if (var6.equals(var1)) {
               return null;
            } else {
               return !this.isCobweb(var6) && !this.shouldNotBreak(var6) && this.findBestHotbarToolSlot(var6) != -1
                  ? new CrystalAuraModule_ci.PlaceData(var6, var5.getDirection(), var3, CrystalAuraModule_ci.PlaceResult.BREAK, null)
                  : null;
            }
         }
      }
   }

   private int actionPriority(CrystalAuraModule_ci.PlaceResult var1) {
      return switch (var1) {
         case PLACE_CRYSTAL -> 2;
         case AWAITING -> 1;
         case PLACE_OBSIDIAN -> 0;
         case BREAK -> 3;
         default -> 4;
      };
   }

   private double getMinHealth() {
      return this.minHealth.get().floatValue();
   }

   public boolean ownsWebTrap() {
      return false;
   }

   private float getReach() {
      return CrystalAuraModule.INSTANCE == null
         ? this.placeRange.get().floatValue()
         : Math.max(this.placeRange.get().floatValue(), CrystalAuraModule.INSTANCE.configuredCrystalPlacementRange());
   }

   private CrystalAuraModule_ci.PlaceData createRageGoal(Player var1) {
      if (this.rage.get() && mc.player != null && mc.level != null && var1 != null) {
         Direction[] var2 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
         CrystalAuraModule_ci.PlaceData var3 = null;
         double var4 = -Double.MAX_VALUE;
         BlockPos var6 = var1.blockPosition();

         for (int var7 = 1; var7 <= 2; var7++) {
            for (Direction var11 : var2) {
               BlockPos var12 = var6.relative(var11).below(var7);
               BlockPos var13 = var12.above();
               if (!new AABB(var13).intersects(var1.getBoundingBox())) {
                  double var14 = 120.0
                     - mc.player.distanceToSqr(Vec3.atCenterOf(var12)) * 0.5
                     - (var7 - 1) * 8.0
                     + (var1.getXRot() > 65.0F && var1.swinging && var7 == 2 ? 15.0 : 0.0);
                  EndCrystal var16 = this.findCrystalAt(var13);
                  CrystalAuraModule_ci.PlaceData var17 = null;
                  if (var16 != null && var16.isAlive() && !this.shouldNotExplodeCrystal(var16)) {
                     var17 = new CrystalAuraModule_ci.PlaceData(
                        var12.immutable(), Direction.UP, var14 + 80.0, CrystalAuraModule_ci.PlaceResult.EXPLOSION, var16
                     );
                  } else {
                     BlockState var18 = mc.level.getBlockState(var12);
                     BlockState var19 = mc.level.getBlockState(var13);
                     if (!var19.isAir() && !var19.canBeReplaced() && !var19.is(Blocks.COBWEB)) {
                        if (!this.shouldNotBreak(var13) && this.findBestHotbarToolSlot(var13) != -1) {
                           Direction var23 = RecoveredDvClass.getClosestFace(var13, mc.player);
                           var17 = new CrystalAuraModule_ci.PlaceData(var13.immutable(), var23, var14, CrystalAuraModule_ci.PlaceResult.BREAK, null);
                        }
                     } else if (this.isCrystalBase(var18)) {
                        var17 = new CrystalAuraModule_ci.PlaceData(
                           var12.immutable(), Direction.UP, var14 + 45.0, CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null
                        );
                     } else if (var18.isAir() || var18.canBeReplaced() && !var18.is(Blocks.COBWEB)) {
                        CrystalAuraModule_ci.PlacementHit var22 = this.findSolidNeighborHit(var12);
                        if (var22 != null) {
                           var17 = new CrystalAuraModule_ci.PlaceData(
                              var22.neighbor().immutable(), var22.face(), var14 + 20.0, CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN, null
                           );
                        }
                     } else if (!this.shouldNotBreak(var12) && this.findBestHotbarToolSlot(var12) != -1) {
                        Direction var20 = RecoveredDvClass.getClosestFace(var12, mc.player);
                        var17 = new CrystalAuraModule_ci.PlaceData(var12.immutable(), var20, var14, CrystalAuraModule_ci.PlaceResult.BREAK, null);
                     }
                  }

                  if (var17 != null && this.goalUtility(var17) > var4) {
                     var3 = var17;
                     var4 = this.goalUtility(var17);
                  }
               }
            }
         }

         return var3;
      } else {
         return null;
      }
   }

   private boolean isUnbreakable(BlockPos var1) {
      if (mc.level != null && var1 != null) {
         BlockState var2 = mc.level.getBlockState(var1);
         return var2.is(Blocks.BEDROCK) || var2.is(Blocks.BARRIER) || var2.is(Blocks.END_PORTAL_FRAME);
      } else {
         return true;
      }
   }

   public void onUpdate(PlayerEventBj var1) {
      if (this.isEnabled() && CrystalAuraModule.INSTANCE.isVanillaModeActive() && mc.player != null && mc.level != null && !mc.player.isUsingItem()) {
         AutoWebTrapModule.INSTANCE.runCombatTick();
         LivingEntity var2 = this.findTarget();
         if (!(var2 instanceof Player var3 && var2.isAlive())) {
            this.resetCombatState();
         } else if (AutoWebTrapModule.INSTANCE.shouldDeferCrystalAura(List.of(var3), true, true, true, mc.player.tickCount, false)) {
            this.rotation = null;
            RecoveredTeClass.INSTANCE.stopRotationIfPriority(999);
            this.clearFullCorrection();
            this.restoreSavedHotbarSlot();
            AutoWebTrapModule.INSTANCE.runCombatTick();
         } else {
            BlockPos var4 = var3.blockPosition();
            if (this.lastTargetFeet == null || !this.lastTargetFeet.equals(var4)) {
               this.lastTargetFeet = var4.immutable();
               this.onTargetMoved();
            }

            int var5 = RecoveredQxClass.findHotbarSlot(Items.OBSIDIAN, -1);
            int var6 = RecoveredQxClass.findHotbarSlot(Items.END_CRYSTAL, this.crystalHotbarSlot);
            if (var6 != -1) {
               this.crystalHotbarSlot = var6;
            }

            if (var5 != -1 && var6 != -1) {
               LocalPlayer var7 = mc.player;
               Iterable var8 = mc.level.entitiesForRendering();
               CrystalAuraModule_ci.PlaceData var9 = this.selectGoal(var3, var7, var8);
               if (var9 == null && this.rage.get()) {
                  var9 = this.createRageGoal(var3);
               }

               if (!this.isGoalLocked()) {
                  if (var9 == null) {
                     this.goalData = null;
                     this.clearCrystalPending();
                  } else {
                     if (var9.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
                        && (this.crystalPlaceBase == null || !this.crystalPlaceBase.equals(var9.blockPos()))) {
                        this.crystalPlaceBase = var9.blockPos().immutable();
                        this.crystalGoalSinceMs = System.currentTimeMillis();
                        this.pendingCrystalBase = null;
                     }

                     this.goalData = var9;
                  }
               } else if (var9 != null
                  && (var9.placeResult() == CrystalAuraModule_ci.PlaceResult.EXPLOSION || var9.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL)
                  && (this.goalData == null || this.goalData.placeResult() != var9.placeResult() || !var9.blockPos().equals(this.goalData.blockPos()))
                  && (this.isAntiExplosionGoal(var9) || this.isSafeSelfDamage(var7, var9))) {
                  this.stopBreaking();
                  this.clearFullCorrection();
                  this.pendingObsidianPos = null;
                  this.clearCrystalPending();
                  this.goalData = var9;
               }

               if (this.goalData != null
                  && !this.isAntiExplosionGoal(this.goalData)
                  && !this.isFullCorrectionActive()
                  && !this.isSafeSelfDamage(var7, this.goalData)) {
                  this.markGoalFailed(this.goalData);
                  this.goalData = null;
                  this.clearCrystalPending();
                  this.pendingObsidianPos = null;
                  this.stopBreaking();
               }

               this.tickFailedGoals();
               CrystalAuraModule_ci.PlaceData var10 = this.goalData;
               if (var10 == null || var10.placeResult() == CrystalAuraModule_ci.PlaceResult.AWAITING) {
                  this.lastData = null;
                  this.rotation = null;
                  this.clearFullCorrection();
                  this.stopBreaking();
                  this.restoreSavedHotbarSlot();
               } else if (var10.damage() == 0.0) {
                  this.goalData = null;
                  this.lastData = null;
                  this.rotation = null;
                  this.clearFullCorrection();
                  this.stopBreaking();
                  this.restoreSavedHotbarSlot();
               } else {
                  this.lastData = var10;
                  this.requestWebIgnore();
                  if (this.isFullCorrectionActive()) {
                     if (this.isBreakingThroughBlocks()) {
                        this.correctionStandPos = null;
                     } else if (!this.prepareFullCorrection(var10, var3)) {
                        return;
                     }
                  } else {
                     this.clearFullCorrection();
                  }

                  if (var10.placeResult() == CrystalAuraModule_ci.PlaceResult.EXPLOSION) {
                     this.handleExplosion();
                  } else {
                     CrystalAuraModule_ci.PlaceData var11 = this.resolveExecutableAction(var10);
                     if (var11 == null) {
                        var11 = this.recoverStuckGoal(var10);
                     }

                     if (var11 == null) {
                        int var12 = this.isNewMode()
                              && this.shouldDig()
                              && (
                                 var10.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN
                                    || var10.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
                              )
                              && this.findFirstBreakableOnPath(var10.blockPos(), var10.face()) != null
                           ? 1
                           : 0;
                        if (var12 == 0
                           && (
                              var10.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN
                                 || var10.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
                           )) {
                           if (var10.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL && !this.canPlaceCrystalNow()) {
                              this.updateGoalRotation(var10);
                              this.applyRotation();
                           } else {
                              this.goalData = null;
                              this.lastData = null;
                              this.clearCrystalPending();
                              this.rotation = null;
                              this.clearFullCorrection();
                              this.stopBreaking();
                           }
                        } else {
                           this.updateGoalRotation(var10);
                           this.applyRotation();
                        }
                     } else {
                        this.lastData = var11;
                        BlockPos var18 = var11.blockPos();
                        Direction var13 = var11.face();
                        if (var18 != null && var13 != null) {
                           RecoveredTdClass var14 = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var18, var13));
                           if (var11.placeResult() != CrystalAuraModule_ci.PlaceResult.BREAK) {
                              Vec3 var19;
                              if (var11.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL) {
                                 var19 = new Vec3(var18.getX() + 0.5, var18.getY() + 1.35, var18.getZ() + 0.5);
                                 var13 = Direction.UP;
                              } else if (var11.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
                                 BlockPos var16 = var18.relative(var13);
                                 var19 = this.getHighPlaceHit(var18, var13, var16);
                              } else {
                                 var19 = RecoveredDvClass.getFacePoint(var18, var13);
                              }

                              RecoveredTdClass var20 = RecoveredTdClass.lookingAt(var19, mc.player.getEyePosition());
                              this.rotation = var20;
                              this.applyRotation();
                              BlockHitResult var17 = new BlockHitResult(var19, var13, var18, false);
                              this.handlePlacement(var18, var13, var20, var17);
                           } else {
                              int var15 = this.rotate.is("Без ротации") && RecoveredDuClass.raycastBlock(var18, this.getReach()) == null ? 0 : 1;
                              if (var15 != 0) {
                                 this.rotation = var14;
                                 this.applyRotation();
                                 this.handleBreak(var18, var13);
                              } else {
                                 this.rotation = var14;
                                 this.applyRotation();
                              }
                           }

                           this.applyRotation();
                        } else {
                           this.rotation = null;
                        }
                     }
                  }
               }
            } else {
               this.lastData = null;
               this.rotation = null;
               this.clearFullCorrection();
               this.restoreSavedHotbarSlot();
            }
         }
      }
   }

   private boolean isCorrectionBlockInReach(BlockPos var1) {
      double var2 = this.getReach() + 0.5;
      return mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(var1)) <= var2 * var2;
   }

   private boolean hasCrystalAt(BlockPos var1) {
      return this.findCrystalAt(var1) != null;
   }

   private void collectBreakCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4) {
      HashSet var5 = this.isNewMode() ? new HashSet() : null;
      this.collectBreakAround(var1, var2, var3, var4, var2.blockPosition(), var5);
      if (this.isNewMode()) {
         BlockPos var6 = var1.blockPosition();
         if (!var6.equals(var2.blockPosition())) {
            this.collectBreakAround(var1, var2, var3, var4, var6, var5);
         }
      }
   }

   private CrystalAuraModule_ci.ReturnResult isBlockedByEntitiesForObsidian(Iterable<Entity> var1, BlockPos var2, Player var3) {
      for (Entity var5 : var1) {
         if (var5 != var3) {
            AABB var6 = new AABB(var2.getX(), var2.getY() - 0.2F, var2.getZ(), var2.getX() + 1.0, var2.getY() + 2.2, var2.getZ() + 1.0);
            if (var5 instanceof ItemEntity && !var5.onGround() && var5.getBoundingBox().intersects(var6)) {
               return CrystalAuraModule_ci.ReturnResult.ITEM;
            }

            if ((var5 instanceof Player || var5 instanceof EndCrystal) && RecoveredDtClass.intersectsEntityBox(var2, var5)) {
               return CrystalAuraModule_ci.ReturnResult.PLAYER;
            }
         }
      }

      return CrystalAuraModule_ci.ReturnResult.NONE;
   }

   private boolean withinThroughWallRange(BlockPos var1) {
      return this.canPlaceThroughSoftWalls(var1);
   }

   private CrystalAuraModule_ci.PlacementHit findSolidNeighborHit(BlockPos var1) {
      if (mc.player != null && mc.level != null) {
         Direction[] var2 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN};
         CrystalAuraModule_ci.PlacementHit var3 = null;
         double var4 = Double.MAX_VALUE;
         Vec3 var6 = mc.player.getEyePosition();

         for (Direction var10 : var2) {
            BlockPos var11 = var1.relative(var10.getOpposite());
            BlockState var12 = mc.level.getBlockState(var11);
            if (!var12.isAir() && !var12.canBeReplaced() && var12.getFluidState().isEmpty()) {
               Vec3 var13 = this.getHighPlaceHit(var11, var10, var1);
               double var14 = var6.distanceToSqr(var13);
               double var16 = var10 == Direction.UP ? -2.0 : (var10 == Direction.DOWN ? 8.0 : 0.0);
               double var18 = var14 + var16;
               if (var18 < var4) {
                  var4 = var18;
                  var3 = new CrystalAuraModule_ci.PlacementHit(var11, var10, new BlockHitResult(var13, var10, var11, false), var13);
               }
            }
         }

         return var3;
      } else {
         return null;
      }
   }

   private void handleBreak(BlockPos var1, Direction var2) {
      if (mc.player != null && mc.gameMode != null && mc.level != null) {
         this.requestWebIgnore();
         BlockState var3 = mc.level.getBlockState(var1);
         if (!var3.isAir() && !var3.is(Blocks.COBWEB) && (var3.getFluidState().isEmpty() || !var3.getCollisionShape(mc.level, var1).isEmpty())) {
            if (this.shouldNotBreak(var1)) {
               this.stopBreaking();
            } else {
               int var4 = this.findBestHotbarToolSlot(var1);
               if (var4 == -1) {
                  this.stopBreaking();
               } else if (!this.holdHotbarSlot(var4)) {
                  this.stopBreaking();
               } else {
                  if (this.breakingBlock != null && !this.breakingBlock.equals(var1)) {
                     BlockState var5 = mc.level.getBlockState(this.breakingBlock);
                     if (!var5.isAir()) {
                        mc.gameMode.stopDestroyBlock();
                     }

                     this.breakingBlock = null;
                     this.breakingDirection = null;
                  }

                  if (this.breakingBlock != null && this.breakingBlock.equals(var1)) {
                     mc.gameMode.continueDestroyBlock(var1, var2);
                  } else {
                     mc.gameMode.startDestroyBlock(var1, var2);
                     this.breakingBlock = var1.immutable();
                     this.breakingDirection = var2;
                  }

                  MultiPlayerGameModeMixin_u var10 = (MultiPlayerGameModeMixin_u)mc.gameMode;
                  if (var10.skycore$getDestroyProgress() > 0.0F) {
                     mc.level.addBreakingBlockEffect(var1, var2);
                  }

                  this.upsertVisual(var1, RGB_BREAK[0], RGB_BREAK[1], RGB_BREAK[2]);
                  if (mc.level.getBlockState(var1).isAir()) {
                     boolean var6 = var1.equals(this.correctionBreakPos);
                     this.stopBreaking();
                     this.correctionBreakPos = null;
                     if (!var6) {
                        this.tryPromoteDigToCrystal(var1);
                     }
                  }
               }
            }
         } else {
            if (var1.equals(this.correctionBreakPos)) {
               this.correctionBreakPos = null;
            }

            this.stopBreaking();
         }
      }
   }

   private void collectRecessDigCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4) {
      if (this.isEnabled() && mc.level != null && mc.player != null) {
         BlockPos var5 = var1.blockPosition();

         for (int var6 = -2; var6 <= 2; var6++) {
            for (int var7 = -2; var7 <= 2; var7++) {
               if (var6 != 0 || var7 != 0) {
                  for (int var8 = -2; var8 <= -1; var8++) {
                     BlockPos var9 = var5.offset(var6, var8, var7);
                     BlockState var10 = mc.level.getBlockState(var9);
                     if (!var10.isAir()
                        && !var10.canBeReplaced()
                        && !var10.is(Blocks.COBWEB)
                        && !this.shouldNotBreak(var9)
                        && this.findBestHotbarToolSlot(var9) != -1) {
                        BlockState var11 = mc.level.getBlockState(var9.above());
                        if (var11.isAir()) {
                           byte var12 = 0;

                           for (Direction var16 : Direction.values()) {
                              BlockPos var17 = var9.relative(var16);
                              BlockState var18 = mc.level.getBlockState(var17);
                              if (!var18.isAir() && !var18.canBeReplaced() && !var18.is(Blocks.COBWEB) && var18.getFluidState().isEmpty()) {
                                 var12 = 1;
                                 break;
                              }
                           }

                           if (var12 != 0 && (RecoveredDuClass.canReachBox(new AABB(var9), this.getReach() + 0.5) || this.withinThroughWallRange(var9))) {
                              float var22 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var9.above()), var1, var9);
                              if (!(var22 < 2.0F)) {
                                 Direction var23 = RecoveredDvClass.getClosestFace(var9, var2);
                                 int var24 = Math.abs(var6) + Math.abs(var7);
                                 double var25 = var22 + 45.0 - var9.distSqr(var5) - var24 * 2.0;
                                 var25 -= this.heightPenalty(var9.above(), var1);
                                 if (var24 == 1) {
                                    var25 += 20.0;
                                 }

                                 if (var8 == -2) {
                                    var25 += 10.0;
                                 }

                                 var4.add(new CrystalAuraModule_ci.PlaceData(var9.immutable(), var23, var25, CrystalAuraModule_ci.PlaceResult.BREAK, null));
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

   private float getCrystalBaseReach(BlockPos var1) {
      return mc.level != null && var1 != null && CrystalAuraModule.INSTANCE != null
         ? RecoveredEdClass.crystalSupportRange(mc.level.getBlockState(var1), this.getReach(), CrystalAuraModule.INSTANCE.configuredObsidianPlacementRange())
         : this.getReach();
   }

   private void collectSideObsidianCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4, boolean var5) {
      if (this.isEnabled() && mc.level != null && mc.player != null) {
         BlockPos var6 = var1.blockPosition();
         int var7 = var5 ? -2 : 0;
         int var8 = var5 ? -1 : 0;

         for (int var9 = -2; var9 <= 2; var9++) {
            for (int var10 = -2; var10 <= 2; var10++) {
               if (var9 != 0 || var10 != 0) {
                  for (int var11 = var7; var11 <= var8; var11++) {
                     BlockPos var12 = var6.offset(var9, var11, var10);
                     if (!var12.equals(var6) && !var12.equals(var6.above())) {
                        BlockState var13 = mc.level.getBlockState(var12);
                        if (!var13.is(Blocks.COBWEB) && (var13.isAir() || var13.canBeReplaced())) {
                           BlockState var14 = mc.level.getBlockState(var12.above());
                           if (var14.isAir()) {
                              if (!var5 && this.shouldDig()) {
                                 BlockPos var15 = var12.below();
                                 BlockState var16 = mc.level.getBlockState(var15);
                                 if (!var16.isAir()
                                    && !var16.canBeReplaced()
                                    && !var16.is(Blocks.COBWEB)
                                    && !this.shouldNotBreak(var15)
                                    && this.findBestHotbarToolSlot(var15) != -1) {
                                    continue;
                                 }
                              }

                              CrystalAuraModule_ci.PlacementHit var24 = this.findSolidNeighborHit(var12);
                              if (var24 != null && this.isBlockedByEntitiesForObsidian(var3, var12, var1) != CrystalAuraModule_ci.ReturnResult.PLAYER) {
                                 BlockPos var25 = var12.above();
                                 if (this.isBlockedByEntitiesForObsidian(var3, var25, var1) != CrystalAuraModule_ci.ReturnResult.PLAYER
                                    && (RecoveredDuClass.canReachBox(new AABB(var12), this.getReach() + 0.5) || this.canPlaceThroughSoftWalls(var12))) {
                                    float var17 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var25), var1, var12);
                                    if (!(var17 < 2.0F)
                                       && (RecoveredDuClass.canReachBox(new AABB(var12), this.getReach() + 0.5) || this.hasGoodThroughWallDamage(var17))) {
                                       int var18 = Math.abs(var9) + Math.abs(var10);
                                       double var19 = var12.distSqr(var6);
                                       double var21 = var17 + (var5 ? 60.0 : 20.0) - var19 * 3.0 - var18 * 4.0;
                                       var21 -= this.heightPenalty(var25, var1);
                                       if (var18 == 1) {
                                          var21 += 15.0;
                                       }

                                       if (var11 == -2) {
                                          var21 += 8.0;
                                       } else if (var11 == -1) {
                                          var21 += 12.0;
                                       }

                                       var4.add(
                                          new CrystalAuraModule_ci.PlaceData(
                                             var24.neighbor().immutable(), var24.face(), var21, CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN, null
                                          )
                                       );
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
   }

   private void collectBreakAround(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4, BlockPos var5, Set<Long> var6) {
      int var7 = this.getScanRadius();
      MutableBlockPos var8 = new MutableBlockPos();

      for (int var9 = -var7; var9 <= var7; var9++) {
         for (int var10 = -var7; var10 <= var7; var10++) {
            for (int var11 = -var7; var11 <= var7; var11++) {
               var8.set(var5.getX() + var9, var5.getY() + var10, var5.getZ() + var11);
               if ((var6 == null || var6.add(var8.asLong()))
                  && var8.getY() < (int)var1.getY()
                  && mc.level.getBlockState(var8).isRedstoneConductor(mc.level, var8)
                  && (!this.isUnbreakable(var8) || !mc.level.getBlockState(var8.above()).isAir())) {
                  Direction var12 = this.isNewMode() ? RecoveredDvClass.getBestVisibleFace(var8, var2) : RecoveredDvClass.getClosestFace(var8, var2);
                  BlockPos var13 = var8.above();
                  if (!this.isBlockedByEntitiesForBreak(var3, var13, var1)
                     && RecoveredDuClass.canReachBox(
                        new AABB(var13.getX() - 0.5, var13.getY(), var13.getZ() - 0.5, var13.getX() + 2.0, var13.getY() + 1.5, var13.getZ() + 1.5),
                        this.getBoxRange()
                     )) {
                     if (!mc.level.getBlockState(var13).isAir()) {
                        if (!this.shouldNotBreak(var13)) {
                           int var14 = this.findBestHotbarToolSlot(var13);
                           int var15 = this.findBestHotbarToolSlot(var8);
                           if (var14 != -1 && (!mc.level.getBlockState(var8).is(Blocks.OBSIDIAN) || var15 != -1)) {
                              double var16 = RecoveredDtClass.getDamageIgnoringBlock(Vec3.atCenterOf(var13), var1, var13) + 19.0 - 12.0;
                              if (!(var16 < this.getMinBreakDamage())) {
                                 var4.add(new CrystalAuraModule_ci.PlaceData(var13.immutable(), var12, var16, CrystalAuraModule_ci.PlaceResult.BREAK, null));
                              }
                           }
                        }
                     } else if (this.findBestHotbarToolSlot(var8) != -1 && !this.shouldNotBreak(var8)) {
                        double var21 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var13), var1, false) + 19.0 - 12.0;
                        if (!(var21 < this.getMinBreakDamage())) {
                           var4.add(new CrystalAuraModule_ci.PlaceData(var8.immutable(), var12, var21, CrystalAuraModule_ci.PlaceResult.BREAK, null));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public boolean isAutoDigging() {
      return this.shouldDig();
   }

   public boolean appliesMovementCorrection() {
      return this.isEnabled()
         && CrystalAuraModule.INSTANCE.isVanillaModeActive()
         && mc.player != null
         && (!this.correctionType.is("Нет") || this.rage.get())
         && (this.isFullCorrectionActive() || RecoveredTeClass.INSTANCE.isRotating() || this.rotation != null && this.goalData != null);
   }

   private boolean hasReachedCorrectionPosition(BlockPos var1) {
      if (mc.player != null && var1 != null) {
         double var2 = var1.getX() + 0.5 - mc.player.getX();
         double var4 = var1.getZ() + 0.5 - mc.player.getZ();
         return var2 * var2 + var4 * var4 <= 0.2 && Math.abs(mc.player.getY() - var1.getY()) <= 0.75;
      } else {
         return false;
      }
   }

   private boolean isGoalExecutable(CrystalAuraModule_ci.PlaceData var1, Player var2) {
      if (var1 == null || var1.damage() <= 0.0) {
         return false;
      }

      if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.EXPLOSION) {
         return var1.entity() != null && var1.entity().isAlive();
      }

      if (!this.isPlacementStateValid(var1)) {
         return false;
      }

      if (this.isAntiExplosionGoal(var1) && var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
         BlockPos var3 = var1.blockPos().relative(var1.face());
         if (!mc.level.getBlockState(var3).isAir() && this.isActivelyBrokenByEnemy(var3)) {
            return true;
         }
      }

      return this.resolveExecutableAction(var1) != null;
   }

   private Vec3 steerAroundObstacles(Vec3 var1) {
      Vec3 var2 = mc.player.position();
      BlockHitResult var3 = this.clipWalk(var2.add(0.0, 0.51, 0.0), new Vec3(var1.x, var2.y + 0.51, var1.z));
      if (var3 != null && var3.getType() == Type.BLOCK) {
         BlockPos var4 = var3.getBlockPos();
         BlockPos var5 = BlockPos.containing(var1);
         if (!var4.equals(var5) && !var4.equals(var5.above()) && this.isSolidWalk(var4)) {
            Vec3 var6 = Vec3.atCenterOf(var4).subtract(var2);
            Vec3 var7 = new Vec3(-var6.z, 0.0, var6.x);
            if (var7.lengthSqr() < 1.0E-6) {
               var7 = new Vec3(1.0, 0.0, 0.0);
            }

            var7 = var7.normalize().scale(1.45);
            Vec3 var8 = Vec3.atBottomCenterOf(var4).add(var7);
            Vec3 var9 = Vec3.atBottomCenterOf(var4).subtract(var7);
            boolean var10 = this.correctionSideIsClear(var2, var8);
            boolean var11 = this.correctionSideIsClear(var2, var9);
            if (var10 != var11) {
               return var10 ? var8 : var9;
            } else {
               return var1.distanceToSqr(var8) <= var1.distanceToSqr(var9) ? var8 : var9;
            }
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   private boolean holdHotbarSlot(int var1) {
      if (var1 >= 0 && var1 <= 8 && mc.player != null) {
         this.rememberSavedHotbarSlot();
         if (mc.player.getInventory().getSelectedSlot() != var1) {
            RecoveredQxClass.switchToHotbarSlot(var1);
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean canUseCorrectionStand(BlockPos var1, Player var2) {
      if (mc.level != null && var1 != null && var2 != null) {
         AABB var3 = new AABB(var1.getX() + 0.05, var1.getY(), var1.getZ() + 0.05, var1.getX() + 0.95, var1.getY() + 1.85, var1.getZ() + 0.95);
         if (var3.intersects(var2.getBoundingBox())) {
            return false;
         }

         BlockPos var4 = var1.below();
         BlockState var5 = mc.level.getBlockState(var4);
         int var6 = !var5.isAir() && !var5.canBeReplaced() && !var5.getCollisionShape(mc.level, var4).isEmpty() ? 1 : 0;
         return var6 == 0 ? false : this.canClearCorrectionCell(var1) && this.canClearCorrectionCell(var1.above());
      } else {
         return false;
      }
   }

   private boolean isFailedGoal(CrystalAuraModule_ci.PlaceData var1) {
      return this.failedGoals.containsKey(this.getGoalKey(var1));
   }

   private boolean hasMovementInput() {
      return mc.player == null
         ? false
         : mc.player.input != null && mc.player.input.getMoveVector().lengthSquared() > 1.0E-4F
            || mc.options.keyUp.isDown()
            || mc.options.keyDown.isDown()
            || mc.options.keyLeft.isDown()
            || mc.options.keyRight.isDown();
   }

   private long getCrystalPlaceDelayMs() {
      float var1 = Math.max(0.5F, this.crystalsPerSecond.get().floatValue());
      return Math.max(1L, (long)(1000.0F / var1));
   }

   private boolean isBreakingThroughBlocks() {
      if (this.breakingBlock == null && this.correctionBreakPos == null) {
         return this.lastData != null && this.lastData.placeResult() == CrystalAuraModule_ci.PlaceResult.BREAK
            ? true
            : this.goalData != null && this.goalData.placeResult() == CrystalAuraModule_ci.PlaceResult.BREAK;
      } else {
         return true;
      }
   }

   private boolean holdHotbarItem(Item var1) {
      int var2 = this.resolveItemSlot(var1);
      return this.holdHotbarSlot(var2);
   }

   private void collectAntiExplosionCandidates(Player var1, Player var2, List<CrystalAuraModule_ci.PlaceData> var3) {
      HashSet var4 = new HashSet();
      if (mc.level instanceof ClientLevelMixin_h var5) {
         Int2ObjectMap var15 = var5.skycore$getDestroyingBlocks();
         ObjectIterator var7 = var15.values().iterator();

         while (var7.hasNext()) {
            BlockDestructionProgress var8 = (BlockDestructionProgress)var7.next();
            if (mc.level.getEntity(var8.getId()) instanceof Player var9 && var9 != var2 && !this.isFriend(var9)) {
               this.addAntiExplosionCandidate(var8.getPos(), var9, var1, var2, var3, var4);
            }
         }
      }

      for (Player var16 : mc.level.players()) {
         if (var16 != var2 && !this.isFriend(var16) && var16.swinging) {
            BlockPos var17 = this.getEnemyLookedBlock(var16, this.getReach());
            if (var17 != null) {
               this.addAntiExplosionCandidate(var17, var16, var1, var2, var3, var4);
            }
         }
      }
   }

   private void collectExplosionCandidates(Player var1, Iterable<Entity> var2, List<CrystalAuraModule_ci.PlaceData> var3) {
      for (Entity var5 : var2) {
         if (var5 instanceof EndCrystal var6 && !this.shouldNotExplodeCrystal(var6) && !(var6.distanceToSqr(var1) > 36.0)) {
            RecoveredTdClass var7 = RecoveredTfClass.calculateAngle(RecoveredWtClass.getNearestPoint(var6, this.getBreakReach()));
            double var8 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var6.blockPosition()), var1, false);
            double var10 = var8 + 30.0;
            var10 -= this.heightPenalty(var6.blockPosition(), var1);
            BlockPos var12 = var6.blockPosition().below();
            Direction var13 = Direction.UP;
            int var14 = this.canPlaceThroughSoftWalls(var6.blockPosition()) && this.hasGoodThroughWallDamage(var8) ? 1 : 0;
            if (RecoveredDuClass.isLookingAtEntity(var7, var6, this.getBreakReach())
               || RecoveredDuClass.raycastBlock(RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var12, var13)), var12, this.getReach()) != null
               || var6.distanceToSqr(mc.player) <= this.getBreakReach() * this.getBreakReach()
               || var14 != 0
               || this.withinThroughWallRange(var6.blockPosition())) {
               var3.add(new CrystalAuraModule_ci.PlaceData(var12, var13, var10, CrystalAuraModule_ci.PlaceResult.EXPLOSION, var6));
            }
         }
      }
   }

   private boolean isCrystalTooHigh(BlockPos var1, Player var2) {
      return var1 != null && var2 != null ? var1.getY() + 1.0 > var2.getY() + 0.35 : false;
   }

   private boolean canPlaceThroughSoftWalls(BlockPos var1) {
      if (mc.player != null && mc.level != null && var1 != null) {
         double var2 = this.getReach() + 0.75;
         Vec3 var4 = mc.player.getEyePosition();
         Vec3 var5 = Vec3.atCenterOf(var1);
         return var4.distanceToSqr(var5) > var2 * var2 ? false : !this.pathBlockedByHardBase(var4, var5, var1);
      } else {
         return false;
      }
   }

   private float getActionReach(CrystalAuraModule_ci.PlaceResult var1, BlockPos var2) {
      if (CrystalAuraModule.INSTANCE == null) {
         return this.getReach();
      }

      return switch (var1) {
         case PLACE_CRYSTAL -> Math.max(this.getReach(), CrystalAuraModule.INSTANCE.configuredObsidianPlacementRange());
         case AWAITING -> this.getCrystalBaseReach(var2);
         case PLACE_OBSIDIAN -> this.getBreakReach();
         case BREAK -> Math.max(this.getReach(), CrystalAuraModule.INSTANCE.miningRange());
         default -> this.getReach();
      };
   }

   public void onMoveInput(MovementInputEvent var1) {
      if (this.appliesMovementCorrection()) {
         if (this.isFullCorrectionActive() && this.correctionStandPos != null) {
            this.driveToCorrectionPosition(var1, this.correctionStandPos);
         } else {
            float var2 = RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreeYaw() : mc.player.getYRot();
            RecoveredExClass.apply(var1, mc.player.getYRot(), var2);
         }
      }
   }

   private void collectCrystalCandidatesAround(
      Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4, BlockPos var5, Set<Long> var6
   ) {
      int var7 = this.getScanRadius();
      MutableBlockPos var8 = new MutableBlockPos();

      for (int var9 = -var7; var9 <= var7; var9++) {
         int var10 = var5.getX() + var9;

         for (int var11 = -var7; var11 <= var7; var11++) {
            int var12 = var5.getY() + var11;

            for (int var13 = -var7; var13 <= var7; var13++) {
               var8.set(var10, var12, var5.getZ() + var13);
               if (var6.add(var8.asLong()) && var8.getY() < (int)var1.getY()) {
                  BlockState var14 = mc.level.getBlockState(var8);
                  if (this.isCrystalBase(var14)) {
                     BlockPos var15 = var8.above();
                     BlockState var16 = mc.level.getBlockState(var15);
                     if (!var16.isAir()) {
                        if (this.isProtectedVegetation(var15)) {
                        }
                     } else {
                        Direction var17 = this.isNewMode() ? RecoveredDvClass.getBestVisibleFace(var8, var2) : RecoveredDvClass.getClosestFace(var8, var2);
                        if (RecoveredDuClass.raycastBlock(
                              RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var8, Direction.UP)), var8, this.getCrystalBaseReach(var8)
                           )
                           != null) {
                           var17 = Direction.UP;
                        }

                        if (!this.isBlockedByEntitiesForCrystal(var3, var15, var1)
                           && RecoveredDuClass.canReachBox(
                              new AABB(var15.getX() - 0.5, var15.getY(), var15.getZ() - 0.5, var15.getX() + 2.0, var15.getY() + 1.5, var15.getZ() + 1.5),
                              Math.max(this.getBoxRange(), this.getCrystalBaseReach(var8))
                           )) {
                           double var18 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var15), var1, false) + 19.0;
                           if (!(var18 < this.getMinCrystalDamage())) {
                              BlockPos var20 = var1.blockPosition();
                              if (var8.equals(var20.below()) || var8.distManhattan(var20.below()) <= 2) {
                                 var18 += 12.0;
                              }

                              var4.add(new CrystalAuraModule_ci.PlaceData(var8.immutable(), var17, var18, CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null));
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private EndCrystal findCrystalAt(BlockPos var1) {
      if (mc.level == null) {
         return null;
      }

      for (Entity var3 : mc.level.entitiesForRendering()) {
         if (var3 instanceof EndCrystal var4 && var4.blockPosition().equals(var1)) {
            return var4;
         }
      }

      return null;
   }

   private boolean isNewMode() {
      return this.mode.is("New");
   }

   private double getGoalScore(CrystalAuraModule_ci.PlaceData var1, Player var2, Player var3) {
      if (this.isAntiExplosionGoal(var1)) {
         return var1.damage();
      }

      double var4 = this.getSelfDamage(var2, var1);
      double var6 = this.getTargetDamage(var1, var3);
      return this.isNewMode() ? var6 * 3.0 + var1.damage() - var4 * 2.5 : var1.damage() - var4;
   }

   private boolean shouldDig() {
      return this.autoKrot.get() || this.isNewMode() || this.rage.get();
   }

   private BlockPos findFirstBreakableOnPath(BlockPos var1, Direction var2) {
      if (mc.player != null && mc.level != null && var1 != null && var2 != null) {
         this.requestWebIgnore();
         Vec3 var3 = mc.player.getEyePosition();
         Vec3 var4 = RecoveredDvClass.getFacePoint(var1, var2);
         BlockPos var5 = var1.relative(var2);
         int var6 = this.isNewMode() ? 8 : 4;
         Vec3 var7 = var3;

         for (int var8 = 0; var8 < var6; var8++) {
            BlockHitResult var9 = mc.level.clip(new ClipContext(var7, var4, Block.OUTLINE, Fluid.NONE, mc.player));
            if (var9.getType() != Type.BLOCK) {
               return null;
            }

            BlockPos var10 = var9.getBlockPos();
            if (var10.equals(var1) || var10.equals(var5)) {
               return null;
            }

            if (!this.isCobweb(var10)) {
               if (!this.shouldNotBreak(var10) && this.findBestHotbarToolSlot(var10) != -1) {
                  return var10;
               }

               return null;
            }

            var7 = var9.getLocation().add(var4.subtract(var3).normalize().scale(0.05));
         }

         return null;
      } else {
         return null;
      }
   }

   private void setRotation(RecoveredTdClass var1) {
      if (this.rotate.is("Vanilla")) {
         float var2 = this.rotationYawSpeed();
         float var3 = this.rotationPitchSpeed();
         RecoveredTeClass.update(var1, var2, var3, var2, var3, 100, 999, false);
      }
   }

   private boolean isValidTarget(Player var1) {
      return var1 != null && var1 != mc.player && !var1.isRemoved() && var1.isAlive() && !this.isFriend(var1);
   }

   private boolean isCrystalBase(BlockState var1) {
      return var1.is(Blocks.OBSIDIAN) || var1.is(Blocks.BEDROCK);
   }

   private double heightPenalty(BlockPos var1, Player var2) {
      if (var1 != null && var2 != null) {
         double var3 = var1.getY() + 0.5 - var2.getY();
         return var3 <= 0.25 ? 0.0 : var3 * 18.0;
      } else {
         return 0.0;
      }
   }

   private CrystalAuraModule_ci() {
      super("Crystal Aura", "", Category.COMBAT);
      this.correctionType = new ModeSetting("Коррекция движения", "Свободная", "Свободная", "Сфокусированная", "Полная", "Нет");
      this.crystalsPerSecond = new DoubleSetting("Кристаллов/сек", 8.0, 1.0, 20.0, 0.5);
      this.placeRange = new DoubleSetting("Дистанция постановки", 5.5, 3.0, 6.0, 0.1F);
      this.maxSelfDamage = new DoubleSetting("Макс. урон себе", 6.0, 1.0, 20.0, 0.5);
      this.minHealth = new DoubleSetting("Мин. HP", 4.0, 1.0, 20.0, 0.5);
      this.autoKrot = new BooleanSetting("Делать подкоп", true);
      this.rage = new BooleanSetting("Rage", false);
      this.antiExplosion = new BooleanSetting("AntiExplosion", false);
      this.safety = new ModeSetSetting("Не взрывать", List.of("Друзей", "Ресурсы"), Set.of("Друзей", "Ресурсы"));
      this.savedHotbarSlot = -1;
      this.crystalHotbarSlot = -1;
      this.failedGoals = new HashMap<>();
      this.visualDatas = new ConcurrentLinkedQueue<>();
      this.add(this.mode);
      this.add(this.rotate);
      this.add(this.correctionType);
      this.add(this.crystalsPerSecond);
      this.add(this.placeRange);
      this.add(this.maxSelfDamage);
      this.add(this.minHealth);
      this.add(this.autoKrot);
      this.add(this.rage);
      this.add(this.antiExplosion);
      this.add(this.safety);
      this.autoKrot.visibleWhen(() -> !this.isNewMode() && !this.rage.get());
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onUpdate);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMoveInput);
   }

   private double goalUtility(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 == null) {
         return -Double.MAX_VALUE;
      }

      double var2 = var1.damage();

      return switch (var1.placeResult()) {
         case PLACE_CRYSTAL -> var2 + 4.0;
         case AWAITING -> var2 + 20.0;
         case PLACE_OBSIDIAN -> var2 + 30.0;
         case BREAK -> var2 - 6.0 - Math.min(160.0, RecoveredEmClass.ticks(var1.blockPos()) * 2.5);
         default -> var2 - 10.0;
      };
   }

   private void requestWebIgnore() {
      RecoveredGsClass.INSTANCE.requestTemp(20);
   }

   private void syncGoalVisual() {
      CrystalAuraModule_ci.PlaceData var1 = this.lastData != null ? this.lastData : this.goalData;
      BlockPos var2 = null;
      float[] var3 = RGB_OBSIDIAN;
      int var4 = this.breakingBlock != null
            && mc.gameMode != null
            && mc.gameMode.isDestroying()
            && this.breakingBlock.equals(((MultiPlayerGameModeMixin_u)mc.gameMode).skycore$getDestroyBlockPos())
         ? 1
         : 0;
      if (var4 != 0) {
         var2 = this.breakingBlock;
         var3 = RGB_BREAK;
      } else if (var1 != null && var1.blockPos() != null && var1.face() != null && var1.placeResult() != CrystalAuraModule_ci.PlaceResult.BREAK) {
         var2 = switch (var1.placeResult()) {
            case PLACE_CRYSTAL -> var1.blockPos().relative(var1.face());
            case AWAITING, PLACE_OBSIDIAN -> var1.blockPos().above();
            case BREAK -> var1.blockPos();
            default -> var1.blockPos();
         };

         var3 = switch (var1.placeResult()) {
            case PLACE_CRYSTAL -> RGB_OBSIDIAN;
            case AWAITING, PLACE_OBSIDIAN -> RGB_CRYSTAL;
            case BREAK -> RGB_BREAK;
            default -> RGB_OBSIDIAN;
         };
      }

      if (var4 == 0) {
         this.visualDatas.removeIf(var0 -> var0.r == RGB_BREAK[0] && var0.g == RGB_BREAK[1] && var0.b == RGB_BREAK[2]);
      }

      for (CrystalAuraModule_ci.VisualData var6 : this.visualDatas) {
         if (var2 != null && var6.blockPos.equals(var2)) {
            var6.r = var3[0];
            var6.g = var3[1];
            var6.b = var3[2];
            var6.goalHighlight = true;
            var6.fadeTarget = 1.0F;
            var6.holdUntilMs = Long.MAX_VALUE;
         } else if (var6.goalHighlight) {
            var6.goalHighlight = false;
            var6.fadeTarget = 0.0F;
         }
      }

      if (var2 != null) {
         byte var11 = 0;

         for (CrystalAuraModule_ci.VisualData var7 : this.visualDatas) {
            if (var7.blockPos.equals(var2)) {
               var11 = 1;
               break;
            }
         }

         if (var11 == 0) {
            CrystalAuraModule_ci.VisualData var13 = new CrystalAuraModule_ci.VisualData(var2, var3[0], var3[1], var3[2], true);
            var13.fadeTarget = 1.0F;
            var13.holdUntilMs = Long.MAX_VALUE;
            this.visualDatas.add(var13);
         }
      }
   }

   private void onTargetMoved() {
      this.failedGoals.clear();
      if (this.goalData == null
         || this.goalData.placeResult() != CrystalAuraModule_ci.PlaceResult.EXPLOSION
            && this.goalData.placeResult() != CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
            && this.pendingObsidianPos == null
            && this.pendingCrystalBase == null) {
         this.pendingCrystalBase = null;
         this.crystalPlaceBlocked = false;
         this.pendingObsidianPos = null;
         this.clearFullCorrection();
         if (this.goalData != null && this.goalData.placeResult() != CrystalAuraModule_ci.PlaceResult.EXPLOSION) {
            this.goalData = null;
            this.lastData = null;
         }

         this.stopBreaking();
      }
   }

   private boolean isUnsafeBoomForFriends(Vec3 var1) {
      if (mc.level != null && var1 != null) {
         double var2 = 4.0;

         for (Player var5 : mc.level.players()) {
            if (var5 != mc.player && var5.isAlive() && this.isFriend(var5) && var5.position().distanceTo(var1) < var2) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean canClearCorrectionCell(BlockPos var1) {
      BlockState var2 = mc.level.getBlockState(var1);
      return !var2.isAir() && !var2.canBeReplaced() && !var2.is(Blocks.COBWEB) ? !this.shouldNotBreak(var1) && this.findBestHotbarToolSlot(var1) != -1 : true;
   }

   private CrystalAuraModule_ci.PlaceData resolveExecutableAction(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 != null && var1.blockPos() != null && var1.face() != null) {
         BlockPos var2 = var1.blockPos();
         Direction var3 = var1.face();
         float var4 = this.getActionReach(var1.placeResult(), var2);
         this.requestWebIgnore();
         if (this.canExecutePlaceThroughWalls(var1)) {
            if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
               && this.isCrystalBase(mc.level.getBlockState(var2))
               && mc.level.getBlockState(var2.above()).isAir()) {
               this.stopBreaking();
               return new CrystalAuraModule_ci.PlaceData(var2.immutable(), Direction.UP, var1.damage(), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null);
            }

            if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
               BlockPos var5 = var2.relative(var3);
               BlockState var6 = mc.level.getBlockState(var5);
               BlockState var7 = mc.level.getBlockState(var2);
               int var8 = var6.isAir() || var6.canBeReplaced() && !var6.is(Blocks.COBWEB) ? 1 : 0;
               int var9 = !var7.isAir() && !var7.canBeReplaced() && !var7.is(Blocks.COBWEB) && var7.getFluidState().isEmpty() ? 1 : 0;
               if (var8 != 0 && var9 != 0) {
                  this.stopBreaking();
                  return var1;
               }
            }
         }

         if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
            && this.isCrystalBase(mc.level.getBlockState(var2))
            && mc.level.getBlockState(var2.above()).isAir()
            && mc.player.getEyePosition().distanceTo(Vec3.atCenterOf(var2)) <= var4 + 0.75) {
            return new CrystalAuraModule_ci.PlaceData(var2.immutable(), Direction.UP, var1.damage(), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null);
         }

         if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
            BlockPos var10 = var2.relative(var3);
            BlockState var12 = mc.level.getBlockState(var10);
            BlockState var14 = mc.level.getBlockState(var2);
            int var16 = var12.isAir() || var12.canBeReplaced() && !var12.is(Blocks.COBWEB) ? 1 : 0;
            int var18 = !var14.isAir() && !var14.canBeReplaced() && !var14.is(Blocks.COBWEB) && var14.getFluidState().isEmpty() ? 1 : 0;
            if (var16 != 0 && var18 != 0 && mc.player.getEyePosition().distanceTo(RecoveredDvClass.getFacePoint(var2, var3)) <= var4 + 0.75) {
               return var1;
            }
         }

         RecoveredTdClass var11 = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var2, var3));
         if (RecoveredDuClass.raycastBlock(var11, var2, var4) != null) {
            return var1;
         } else if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.BREAK) {
            return !this.shouldNotBreak(var2) && this.findBestHotbarToolSlot(var2) != -1 ? var1 : null;
         } else if ((
               var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL || var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN
            )
            && this.canExecutePlaceThroughWalls(var1)) {
            this.stopBreaking();
            return var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
               ? new CrystalAuraModule_ci.PlaceData(var2.immutable(), Direction.UP, var1.damage(), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null)
               : var1;
         } else if (!this.shouldDig()) {
            return null;
         } else {
            BlockPos var13 = this.findFirstBreakableOnPath(var2, var3);
            if (var13 == null) {
               return null;
            } else if ((
                  var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL || var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN
               )
               && !this.isCrystalBase(mc.level.getBlockState(var13))
               && !this.isUnbreakable(var13)
               && this.canExecutePlaceThroughWalls(var1)) {
               this.stopBreaking();
               return var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
                  ? new CrystalAuraModule_ci.PlaceData(var2.immutable(), Direction.UP, var1.damage(), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null)
                  : var1;
            } else {
               BlockHitResult var15 = RecoveredDuClass.findObstruction(var2, var3);
               Direction var17 = var15 != null && var15.getBlockPos().equals(var13) ? var15.getDirection() : Direction.UP;
               return new CrystalAuraModule_ci.PlaceData(var13, var17, var1.damage(), CrystalAuraModule_ci.PlaceResult.BREAK, null);
            }
         }
      } else {
         return var1;
      }
   }

   private boolean prepareFullCorrection(CrystalAuraModule_ci.PlaceData var1, Player var2) {
      if (mc.player != null && mc.level != null && var1 != null && var2 != null) {
         if (this.correctionBreakPos != null && mc.level.getBlockState(this.correctionBreakPos).isAir()) {
            this.stopBreaking();
            this.correctionBreakPos = null;
         }

         BlockPos var3 = this.getCorrectionBase(var1, var2);
         if (var3 == null) {
            return true;
         }

         if (this.correctionBasePos == null || !this.correctionBasePos.equals(var3) || this.correctionStandPos == null) {
            this.correctionBasePos = var3.immutable();
            this.correctionStandPos = this.findCorrectionStandPos(var3, var2);
            this.correctionBreakPos = null;
         }

         if (this.correctionStandPos == null) {
            return !this.rage.get();
         } else {
            BlockPos var4 = this.findCorrectionObstruction(this.correctionStandPos, var2);
            if (var4 != null) {
               Direction var5 = RecoveredDvClass.getClosestFace(var4, mc.player);
               CrystalAuraModule_ci.PlaceData var6 = new CrystalAuraModule_ci.PlaceData(
                  var4.immutable(), var5, Math.max(var1.damage(), 1.0), CrystalAuraModule_ci.PlaceResult.BREAK, null
               );
               this.correctionBreakPos = var4.immutable();
               this.lastData = var6;
               this.rotation = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var4, var5));
               this.applyRotation();
               this.handleBreak(var4, var5);
               this.applyRotation();
               return false;
            } else {
               this.correctionBreakPos = null;
               if (!this.hasReachedCorrectionPosition(this.correctionStandPos)) {
                  this.updateGoalRotation(var1);
                  this.applyRotation();
                  return false;
               } else {
                  return true;
               }
            }
         }
      } else {
         return true;
      }
   }

   private RecoveredTdClass getCrystalExplodeRotation(EndCrystal var1) {
      AABB var2 = var1.getBoundingBox();
      Vec3 var3 = mc.player.getEyePosition();
      double var4 = (var2.minY + var2.maxY) * 0.5;
      double var6;
      if (var3.y < var2.minY) {
         var6 = var4 + (var2.maxY - var2.minY) * 0.15;
      } else if (var3.y > var2.maxY) {
         var6 = var4 - (var2.maxY - var2.minY) * 0.1;
      } else {
         var6 = Math.min(var2.maxY - 0.05, var4 + 0.35);
      }

      Vec3 var8 = new Vec3((var2.minX + var2.maxX) * 0.5, var6, (var2.minZ + var2.maxZ) * 0.5);
      return RecoveredTdClass.lookingAt(var8, var3);
   }

   private BlockPos getCorrectionBase(CrystalAuraModule_ci.PlaceData var1, Player var2) {
      if (var1.blockPos() == null) {
         return null;
      }

      return switch (var1.placeResult()) {
         case PLACE_CRYSTAL -> var1.face() != null ? var1.blockPos().relative(var1.face()) : null;
         case AWAITING, PLACE_OBSIDIAN -> var1.blockPos();
         case BREAK -> {
            BlockPos var3 = var1.blockPos();
            yield var3.getY() > var2.blockPosition().getY() ? var3.below() : var3;
         }
         default -> null;
      };
   }

   private boolean collectObsidianAround(
      Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4, BlockPos var5, Set<Long> var6
   ) {
      int var7 = this.getScanRadius();
      MutableBlockPos var8 = new MutableBlockPos();
      byte var9 = 0;

      for (int var10 = -var7; var10 <= var7; var10++) {
         for (int var11 = -var7; var11 <= var7; var11++) {
            for (int var12 = -var7; var12 <= var7; var12++) {
               var8.set(var5.getX() + var10, var5.getY() + var11, var5.getZ() + var12);
               if (var6 == null || var6.add(var8.asLong())) {
                  BlockState var13 = mc.level.getBlockState(var8);
                  if (var13.isRedstoneConductor(mc.level, var8)) {
                     Direction var14 = this.isNewMode()
                        ? RecoveredDvClass.getBestVisibleFaceToObsidian(var8, var1)
                        : RecoveredDvClass.getBestFaceToObsidian(var8, var1);
                     if (var14 != null) {
                        BlockPos var15 = var8.relative(var14);
                        if (var15.getY() < (int)var1.getY()) {
                           BlockPos var16 = var15.above();
                           if (mc.level.getBlockState(var15).isAir()
                              && this.isBlockedByEntitiesForObsidian(var3, var15, var1) != CrystalAuraModule_ci.ReturnResult.PLAYER
                              && this.isBlockedByEntitiesForObsidian(var3, var16, var1) != CrystalAuraModule_ci.ReturnResult.PLAYER
                              && RecoveredDuClass.canReachBox(
                                 new AABB(var15.getX() - 0.5, var15.getY(), var15.getZ() - 0.5, var15.getX() + 2.0, var15.getY() + 1.5, var15.getZ() + 1.5),
                                 this.getBoxRange()
                              )) {
                              double var17 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var16), var1, var15) + 19.0 - 6.0;
                              if (!(var17 < this.getMinObsidianDamage())) {
                                 if (this.isBlockedByEntitiesForObsidian(var3, var16, var1) == CrystalAuraModule_ci.ReturnResult.ITEM) {
                                    var9 = 1;
                                 } else {
                                    var4.add(
                                       new CrystalAuraModule_ci.PlaceData(var8.immutable(), var14, var17, CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN, null)
                                    );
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

      return var9 != 0;
   }

   private void markGoalFailed(CrystalAuraModule_ci.PlaceData var1) {
      long var2 = this.getGoalKey(var1);
      if (var2 != 0L) {
         this.failedGoals.put(var2, 40);
      }
   }

   private BlockPos traceCorrectionObstruction(Vec3 var1, Vec3 var2, Player var3) {
      BlockHitResult var4 = mc.level.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, mc.player));
      if (var4.getType() != Type.BLOCK) {
         return null;
      }

      BlockPos var5 = var4.getBlockPos();
      return this.isCorrectionBreakable(var5, var3) && this.isCorrectionBlockInReach(var5) ? var5.immutable() : null;
   }

   private double getBoxRange() {
      return Math.max(this.getReach(), this.isNewMode() ? 5.0 : 3.0);
   }

   @Override
   public void onDisable() {
      this.rotation = null;
      this.goalData = null;
      this.lastData = null;
      this.stopBreaking();
      this.restoreSavedHotbarSlot();
      this.crystalHotbarSlot = -1;
      this.lastObsidianPlaceMs = 0L;
      this.lastCrystalPlaceMs = 0L;
      this.lastCrystalInteractMs = 0L;
      this.crystalGoalSinceMs = 0L;
      this.pendingObsidianPos = null;
      this.pendingCrystalBase = null;
      this.crystalPlaceBlocked = false;
      this.crystalPlaceBase = null;
      this.clearFullCorrection();
      this.failedGoals.clear();
      this.lastTargetFeet = null;
      this.stopRotation();
      super.onDisable();
   }

   private boolean isCobweb(BlockPos var1) {
      return mc.level != null && var1 != null && mc.level.getBlockState(var1).is(Blocks.COBWEB);
   }

   private boolean isAntiExplosionGoal(CrystalAuraModule_ci.PlaceData var1) {
      return var1 != null && var1.damage() >= 0.0;
   }

   private void drawFilledBlock(BlockPos var1, int var2, float var3) {
      double var4 = var1.getX() + 0.5;
      double var6 = var1.getY() + 0.5;
      double var8 = var1.getZ() + 0.5;
      double var10 = 0.5 * Mth.clamp(0.4F + var3 * 0.6F, 0.05F, 1.0F);
      AABB var12 = new AABB(var4 - var10, var6 - var10, var8 - var10, var4 + var10, var6 + var10, var8 + var10);
      RecoveredQlClass.addFilledBox(var12, RecoveredPmClass.multiplyAlpha(var2, Mth.clamp(var3 * 0.78F, 0.0F, 1.0F)));
   }

   private float rotationPitchSpeed() {
      return this.hasMovementInput() ? 35.0F : 180.0F;
   }

   private boolean isCorrectionBreakable(BlockPos var1, Player var2) {
      if (var1 != null && !var1.equals(this.correctionBasePos) && !var2.blockPosition().equals(var1) && !var2.blockPosition().above().equals(var1)) {
         BlockState var3 = mc.level.getBlockState(var1);
         return this.isCrystalBase(var3)
            ? false
            : !var3.isAir() && !var3.canBeReplaced() && !var3.is(Blocks.COBWEB) && !this.shouldNotBreak(var1) && this.findBestHotbarToolSlot(var1) != -1;
      } else {
         return false;
      }
   }

   private float rotationYawSpeed() {
      return this.hasMovementInput() ? 55.0F : 180.0F;
   }

   private boolean isProtectedVegetation(BlockPos var1) {
      if (mc.level != null && var1 != null) {
         BlockState var2 = mc.level.getBlockState(var1);
         return var2.is(BlockTags.FLOWERS)
            || var2.is(Blocks.SHORT_GRASS)
            || var2.is(Blocks.TALL_GRASS)
            || var2.is(Blocks.FERN)
            || var2.is(Blocks.LARGE_FERN)
            || var2.is(Blocks.SUNFLOWER)
            || var2.is(Blocks.LILAC)
            || var2.is(Blocks.ROSE_BUSH)
            || var2.is(Blocks.PEONY);
      } else {
         return false;
      }
   }

   private void tickFailedGoals() {
      this.failedGoals.entrySet().removeIf(var0 -> {
         int var1 = var0.getValue() - 1;
         if (var1 <= 0) {
            return true;
         }

         var0.setValue(var1);
         return false;
      });
   }

   private void handlePlacement(BlockPos var1, Direction var2, RecoveredTdClass var3, BlockHitResult var4) {
      if (mc.player != null && mc.level != null && mc.gameMode != null && this.goalData != null) {
         CrystalAuraModule_ci.PlaceResult var5 = this.goalData.placeResult();
         if (var5 == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL) {
            this.handleCrystalPlacement(var1);
         } else {
            this.handleObsidianPlacement(var1, var2, var4);
         }
      }
   }

   private void rememberSavedHotbarSlot() {
      if (this.savedHotbarSlot == -1 && mc.player != null) {
         this.savedHotbarSlot = mc.player.getInventory().getSelectedSlot();
      }
   }

   private CrystalAuraModule_ci.PlaceData recoverStuckGoal(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 != null && var1.blockPos() != null && mc.player != null) {
         BlockPos var2 = var1.blockPos();
         float var3 = this.getActionReach(var1.placeResult(), var2);
         Direction var4 = RecoveredDvClass.getClosestFace(var2, mc.player);
         RecoveredTdClass var5 = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var2, var4));
         if (RecoveredDuClass.raycastBlock(var5, var2, var3) != null || this.canExecutePlaceThroughWalls(var1)) {
            return new CrystalAuraModule_ci.PlaceData(var2.immutable(), var4, var1.damage(), var1.placeResult(), var1.entity());
         }

         if (!this.shouldDig()) {
            return null;
         }

         if (this.canExecutePlaceThroughWalls(var1)) {
            return var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
               ? new CrystalAuraModule_ci.PlaceData(var2.immutable(), Direction.UP, var1.damage(), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null)
               : new CrystalAuraModule_ci.PlaceData(var2.immutable(), var4, var1.damage(), var1.placeResult(), var1.entity());
         }

         CrystalAuraModule_ci.PlaceData var6 = this.resolveObstructionBreak(var2, var4, var1.damage());
         if (var6 != null) {
            return var6;
         }

         BlockPos var7 = this.findFirstBreakableOnPath(var2, var4);
         if (var7 == null) {
            return null;
         }

         BlockHitResult var8 = RecoveredDuClass.findObstruction(var2, var4);
         Direction var9 = var8 != null && var8.getBlockPos().equals(var7) ? var8.getDirection() : RecoveredDvClass.getClosestFace(var7, mc.player);
         return new CrystalAuraModule_ci.PlaceData(var7.immutable(), var9, var1.damage(), CrystalAuraModule_ci.PlaceResult.BREAK, null);
      } else {
         return null;
      }
   }

   private double getMinBreakDamage() {
      return this.isNewMode() ? 14.0 : 19.0;
   }

   private double getMaxSelfDamage() {
      return this.maxSelfDamage.get().floatValue();
   }

   private int getScanRadius() {
      return Math.max(this.isNewMode() ? 8 : 5, (int)Math.ceil(Math.max(this.getReach(), CrystalAuraModule.INSTANCE.configuredObsidianPlacementRange())) + 1);
   }

   public BlockPos getBreakPos() {
      if (this.breakingBlock != null) {
         return this.breakingBlock;
      } else {
         return this.lastData != null && this.lastData.placeResult() == CrystalAuraModule_ci.PlaceResult.BREAK ? this.lastData.blockPos() : null;
      }
   }

   private boolean shouldNotExplodeBecauseOfResources(Entity var1) {
      return this.safety.isSelected("Ресурсы") && mc.level != null && var1 != null
         ? mc.level
            .getEntitiesOfClass(ItemEntity.class, var1.getBoundingBox().inflate(5.0), var0 -> true)
            .stream()
            .map(var0 -> var0.getItem().getItem())
            .anyMatch(
               var0 -> var0 == Items.TOTEM_OF_UNDYING
                  || var0 == Items.ENCHANTED_GOLDEN_APPLE
                  || var0 == Items.NETHERITE_HELMET
                  || var0 == Items.NETHERITE_CHESTPLATE
                  || var0 == Items.NETHERITE_LEGGINGS
                  || var0 == Items.NETHERITE_BOOTS
                  || var0 == Items.NETHERITE_SWORD
                  || var0 == Items.DIAMOND_SWORD
                  || var0 == Items.ELYTRA
                  || var0 == Items.TRIDENT
            )
         : false;
   }

   private long getGoalKey(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 != null && var1.blockPos() != null && var1.placeResult() != null) {
         int var2 = var1.face() != null ? var1.face().ordinal() : 0;
         return var1.blockPos().asLong() ^ (long)var1.placeResult().ordinal() << 32 ^ var2;
      } else {
         return 0L;
      }
   }

   private boolean hasObsidianInHotbar() {
      return RecoveredQxClass.findHotbarSlot(Items.OBSIDIAN, -1) != -1;
   }

   public void onGameUpdate() {
      if (this.isEnabled() && mc.player != null && mc.level != null) {
         this.applyRotation();
      }
   }

   private boolean isFriend(Player var1) {
      return RecoveredUeClass.INSTANCE.isFriend(var1.getGameProfile().name());
   }

   private void clearCrystalPending() {
      this.crystalPlaceBase = null;
      this.crystalPlaceBlocked = false;
      this.pendingCrystalBase = null;
      this.crystalGoalSinceMs = 0L;
   }

   private boolean shouldNotBreak(BlockPos var1) {
      return this.isUnbreakable(var1) || this.isProtectedVegetation(var1) || this.isCobweb(var1);
   }

   private boolean isLookingReady(BlockPos var1, Direction var2, Vec3 var3) {
      if (mc.player == null) {
         return false;
      }

      Vec3 var4 = var3 != null ? var3 : RecoveredDvClass.getFacePoint(var1, var2);
      if (!this.rotate.is("Без ротации")) {
         RecoveredTdClass var5 = RecoveredTdClass.lookingAt(var4, mc.player.getEyePosition());
         RecoveredTdClass var6 = new RecoveredTdClass(mc.player.getYRot(), mc.player.getXRot());
         if (var6.getDelta(var5) > 8.0F) {
            return false;
         }
      }

      return this.canPlaceThroughSoftWalls(var1) ? true : this.raycastPlaceHit(var1, var2, var4) != null;
   }

   private boolean isFullCorrectionActive() {
      return this.correctionType.is("Полная") || this.rage.get();
   }

   private int resolveItemSlot(Item var1) {
      int var2 = var1 == Items.END_CRYSTAL ? this.crystalHotbarSlot : -1;
      int var3 = RecoveredQxClass.findHotbarSlot(var1, var2);
      if (var3 != -1 && var1 == Items.END_CRYSTAL) {
         this.crystalHotbarSlot = var3;
      }

      return var3;
   }

   private void updateGoalRotation(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 != null && var1.blockPos() != null && var1.face() != null) {
         if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL) {
            BlockPos var2 = var1.blockPos();
            this.rotation = RecoveredTdClass.lookingAt(new Vec3(var2.getX() + 0.5, var2.getY() + 1.0, var2.getZ() + 0.5), mc.player.getEyePosition());
         } else if (var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
            BlockPos var6 = var1.blockPos().relative(var1.face());
            this.rotation = RecoveredTdClass.lookingAt(this.getHighPlaceHit(var1.blockPos(), var1.face(), var6), mc.player.getEyePosition());
         } else {
            this.rotation = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var1.blockPos(), var1.face()));
         }
      } else {
         this.rotation = null;
      }
   }

   private double movementDirection(float var1, float var2, float var3) {
      if (var2 < 0.0F) {
         var1 += 180.0F;
      }

      float var4 = var2 < 0.0F ? -0.5F : (var2 > 0.0F ? 0.5F : 1.0F);
      if (var3 > 0.0F) {
         var1 -= 90.0F * var4;
      }

      if (var3 < 0.0F) {
         var1 += 90.0F * var4;
      }

      return Math.toRadians(var1);
   }

   private boolean canPlaceCrystalNow() {
      return System.currentTimeMillis() - this.lastCrystalPlaceMs >= this.getCrystalPlaceDelayMs();
   }

   private BlockHitResult clipWalk(Vec3 var1, Vec3 var2) {
      return mc.level != null && mc.player != null ? mc.level.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, mc.player)) : null;
   }

   private boolean hasGoodThroughWallDamage(double var1) {
      return var1 >= 4.0;
   }

   private void addAntiExplosionCandidate(BlockPos var1, Player var2, Player var3, Player var4, List<CrystalAuraModule_ci.PlaceData> var5, Set<Long> var6) {
      if (var6.add(var1.asLong()) && var1.closerThan(var4.blockPosition(), 6.5)) {
         BlockState var7 = mc.level.getBlockState(var1);
         BlockPos var8 = var1.below();
         if (!this.isCrystalBase(mc.level.getBlockState(var8))) {
            if (this.isEnemyBreakingThreat(var1, var2, var4) && mc.level.getBlockState(var8).isRedstoneConductor(mc.level, var8)) {
               Direction var9 = Direction.UP;
               BlockPos var10 = var8.relative(var9);
               RecoveredTdClass var11 = RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var8, var9));
               if (RecoveredDuClass.raycastBlock(var11, var8, this.getReach()) != null || this.isActivelyBrokenByEnemy(var10)) {
                  double var12 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var10.above()), var3, var10);
                  var5.add(new CrystalAuraModule_ci.PlaceData(var8.immutable(), var9, 0.0 + var12, CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN, null));
               }
            }
         } else if (!this.hasCrystalAt(var1) && (var7.isAir() || this.isActivelyBrokenByEnemy(var1))) {
            double var17 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var1), var3, false);
            if (var17 < 8.0) {
               return;
            }

            Direction var18 = Direction.UP;
            if (RecoveredDuClass.raycastBlock(RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var8, var18)), var8, this.getReach()) == null) {
               return;
            }

            var5.add(new CrystalAuraModule_ci.PlaceData(var8.immutable(), var18, 0.0 + var17, CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null));
         }
      }
   }

   private BlockHitResult raycastPlaceHit(BlockPos var1, Direction var2, Vec3 var3) {
      if (mc.player != null && mc.level != null && var1 != null) {
         Vec3 var4 = var3 != null ? var3 : RecoveredDvClass.getFacePoint(var1, var2 != null ? var2 : Direction.UP);
         if (this.canPlaceThroughSoftWalls(var1)) {
            Direction var12 = var2 != null ? var2 : Direction.UP;
            return new BlockHitResult(var4, var12, var1, false);
         }

         BlockHitResult var5 = RecoveredDuClass.raycastBlock(var1, this.getReach());
         if (var5 != null && var5.getBlockPos().equals(var1)) {
            return var5;
         }

         Vec3 var6 = mc.player.getEyePosition();
         Vec3 var7 = var6.add(mc.player.getViewVector(1.0F).scale(this.getReach()));
         BlockHitResult var8 = mc.level.clip(new ClipContext(var6, var7, Block.OUTLINE, Fluid.NONE, mc.player));
         return var8.getType() != Type.BLOCK || !var8.getBlockPos().equals(var1) || var2 != null && var8.getDirection() != var2 && var2 != Direction.UP
            ? null
            : var8;
      } else {
         return null;
      }
   }

   private boolean canFastCrystalChain() {
      return this.isAntiExplosionGoal(this.goalData) || this.isNewMode();
   }

   private void collectCrystalCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4) {
      HashSet var5 = new HashSet();
      this.collectCrystalCandidatesAround(var1, var2, var3, var4, var2.blockPosition(), var5);
      BlockPos var6 = var1.blockPosition();
      if (!var6.equals(var2.blockPosition())) {
         this.collectCrystalCandidatesAround(var1, var2, var3, var4, var6, var5);
      }
   }

   private LivingEntity findTarget() {
      Player var1 = AutoWebTrapModule.INSTANCE.crystalAuraTarget();
      if (var1 != null && mc.player.distanceToSqr(var1) <= 64.0) {
         return var1;
      }

      if (mc.player != null && mc.level != null) {
         Player var2 = null;
         double var3 = 64.0;

         for (Player var6 : mc.level.players()) {
            if (this.isValidTarget(var6)) {
               double var7 = mc.player.distanceToSqr(var6);
               if (var7 <= var3) {
                  var3 = var7;
                  var2 = var6;
               }
            }
         }

         for (Player var13 : RecoveredClClass.INSTANCE.getFakePlayers()) {
            if (this.isValidTarget(var13)) {
               double var14 = mc.player.distanceToSqr(var13);
               if (var14 <= var3) {
                  var3 = var14;
                  var2 = var13;
               }
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   private boolean isBlockedByEntitiesForBreak(Iterable<Entity> var1, BlockPos var2, Player var3) {
      for (Entity var5 : var1) {
         if (var5 != var3 && RecoveredDtClass.intersectsEntityBox(var2, var5) && !(var5 instanceof ItemEntity)) {
            return true;
         }
      }

      return false;
   }

   private boolean hasVisual(BlockPos var1) {
      for (CrystalAuraModule_ci.VisualData var3 : this.visualDatas) {
         if (var3.blockPos.equals(var1)) {
            return true;
         }
      }

      return false;
   }

   private void handleExplosion() {
      if (mc.player != null && this.goalData != null) {
         LocalPlayer var1 = mc.player;
         EndCrystal var2 = this.goalData.entity() instanceof EndCrystal var3 ? var3 : null;
         if (var2 == null || !var2.isAlive()) {
            this.goalData = null;
            this.lastData = null;
            this.rotation = null;
         } else if (this.shouldNotExplodeCrystal(var2)) {
            this.markGoalFailed(this.goalData);
            this.goalData = null;
            this.lastData = null;
            this.rotation = null;
         } else if (!this.isAntiExplosionGoal(this.goalData)
            && !this.isSelfDamageAllowed(var1, RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var2.blockPosition()), var1, false))) {
            this.markGoalFailed(this.goalData);
            this.goalData = null;
            this.lastData = null;
            this.rotation = null;
         } else {
            RecoveredTdClass var12 = this.getCrystalExplodeRotation(var2);
            this.rotation = var12;
            if (this.rotate.is("Vanilla")) {
               this.setRotation(var12);
            }

            int var13 = !RecoveredDuClass.canReachBox(var2.getBoundingBox(), this.getBreakReach())
                  && !(var2.distanceToSqr(mc.player) <= this.getBreakReach() * this.getBreakReach())
               ? 0
               : 1;
            if (var13 == 0) {
               this.applyRotation();
            } else {
               boolean var5 = RecoveredDuClass.isLookingAtEntity(var2, this.getBreakReach());
               boolean var6 = RecoveredDuClass.rayTrace(var12, this.getBreakReach(), var2.getBoundingBox());
               int var7 = this.canPlaceThroughSoftWalls(var2.blockPosition()) && this.hasGoodThroughWallDamage(this.goalData.damage()) ? 1 : 0;
               int var8 = !this.rotate.is("Без ротации") && !var5 && !var6 && var7 == 0 ? 0 : 1;
               if (CrystalAuraModule.INSTANCE.isVanillaModeActive() && CrystalAuraModule.INSTANCE.isRaytraceEnabled()) {
                  var8 = RecoveredEjClass.attackRay(RecoveredEbClass.previousYaw(), RecoveredEbClass.previousPitch(), this.getBreakReach(), var2) ? 1 : 0;
               }

               if (var8 == 0) {
                  this.applyRotation();
               } else {
                  mc.gameMode.attack(mc.player, var2);
                  mc.player.swing(InteractionHand.MAIN_HAND);
                  this.clearCrystalPending();
                  this.pendingObsidianPos = null;
                  this.failedGoals.clear();
                  this.goalData = null;
                  this.lastData = null;
                  this.rotation = null;
               }
            }
         }
      }
   }

   private boolean isGoalLocked() {
      long var1 = System.currentTimeMillis();
      if (this.breakingBlock != null) {
         return true;
      }

      if (this.isFullCorrectionActive()
         && this.correctionStandPos != null
         && !this.isBreakingThroughBlocks()
         && !this.hasReachedCorrectionPosition(this.correctionStandPos)) {
         return true;
      }

      if (this.pendingObsidianPos != null) {
         if (mc.level == null || !this.isCrystalBase(mc.level.getBlockState(this.pendingObsidianPos))) {
            if (var1 - this.lastObsidianPlaceMs >= 100L) {
               if (this.goalData != null) {
                  this.markGoalFailed(this.goalData);
               }

               this.pendingObsidianPos = null;
               this.goalData = null;
               this.lastData = null;
               this.clearCrystalPending();
               return false;
            } else {
               return true;
            }
         }

         BlockPos var3 = this.pendingObsidianPos.immutable();
         this.pendingObsidianPos = null;
         this.promoteObsidianToCrystal(var3);
      }

      if (this.goalData != null
         && this.goalData.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL
         && this.crystalPlaceBase != null
         && this.crystalGoalSinceMs > 0L) {
         BlockPos var7 = this.crystalPlaceBase.above();
         if (this.hasCrystalAt(var7)) {
            return false;
         } else if (var1 - this.crystalGoalSinceMs >= 100L) {
            this.markGoalFailed(this.goalData);
            this.clearCrystalPending();
            this.goalData = null;
            this.lastData = null;
            return false;
         } else {
            return true;
         }
      } else {
         return this.pendingCrystalBase != null && var1 - this.lastCrystalInteractMs < 350L;
      }
   }

   private void stopRotation() {
      RecoveredTeClass.INSTANCE.stopRotation();
   }

   private BlockPos getEnemyLookedBlock(Player var1, double var2) {
      if (mc.level != null && var1 != null) {
         Vec3 var4 = var1.getEyePosition();
         Vec3 var5 = var4.add(var1.getViewVector(1.0F).scale(var2));
         BlockHitResult var6 = mc.level.clip(new ClipContext(var4, var5, Block.OUTLINE, Fluid.NONE, var1));
         return var6.getType() != Type.BLOCK ? null : var6.getBlockPos().immutable();
      } else {
         return null;
      }
   }

   private boolean isSolidWalk(BlockPos var1) {
      if (mc.level != null && var1 != null) {
         BlockState var2 = mc.level.getBlockState(var1);
         return !var2.isAir() && !var2.is(Blocks.COBWEB) && !var2.canBeReplaced() ? !var2.getCollisionShape(mc.level, var1).isEmpty() : false;
      } else {
         return false;
      }
   }

   private int findBestHotbarToolSlot(BlockPos var1) {
      if (mc.player != null && mc.level != null && var1 != null) {
         BlockState var2 = mc.level.getBlockState(var1);
         if (this.shouldNotBreak(var1)) {
            return -1;
         }

         if (this.isCobweb(var1)) {
            int var11 = mc.player.getInventory().getSelectedSlot();
            float var12 = mc.player.getInventory().getItem(var11).getDestroySpeed(var2);

            for (int var13 = 0; var13 < 9; var13++) {
               ItemStack var14 = mc.player.getInventory().getItem(var13);
               if (!var14.isEmpty()) {
                  float var15 = var14.getDestroySpeed(var2);
                  if (var15 >= var12) {
                     var12 = var15;
                     var11 = var13;
                  }
               }
            }

            return var11;
         } else {
            int var3 = -1;
            float var4 = 1.0F;

            for (int var5 = 0; var5 < 9; var5++) {
               ItemStack var6 = mc.player.getInventory().getItem(var5);
               if (!var6.isEmpty()) {
                  float var7 = var6.getDestroySpeed(var2);
                  if (var7 > var4) {
                     var4 = var7;
                     var3 = var5;
                  }
               }
            }

            return var3;
         }
      } else {
         return -1;
      }
   }

   private void applyRotation() {
      if (this.rotation != null && this.rotate.is("Vanilla")) {
         float var1 = this.rotationYawSpeed();
         float var2 = this.rotationPitchSpeed();
         RecoveredTeClass.update(this.rotation, var1, var2, var1, var2, 100, 999, false);
      }
   }

   public void renderWorld() {
      if (this.isEnabled() && mc.level != null && mc.player != null) {
         RecoveredQlClass.beginFrame();
         this.syncGoalVisual();
         long var1 = System.currentTimeMillis();
         this.visualDatas.removeIf(var2 -> {
            if (!var2.goalHighlight && var2.fadeTarget >= 1.0F && var1 >= var2.holdUntilMs) {
               var2.fadeTarget = 0.0F;
            }

            var2.animation.update(var2.fadeTarget);
            return var2.fadeTarget <= 0.0F && var2.animation.getValue() <= 0.01F && var2.animation.isDone();
         });

         for (CrystalAuraModule_ci.VisualData var4 : this.visualDatas) {
            float var5 = var4.animation.getValue();
            if (!(var5 <= 0.01F)) {
               int var6 = (int)(var4.r * 255.0F) << 16 | (int)(var4.g * 255.0F) << 8 | (int)(var4.b * 255.0F);
               this.drawFilledBlock(var4.blockPos, 0xFF000000 | var6, var5);
            }
         }

         RecoveredQlClass.endFrame();
      }
   }

   private void handleCrystalPlacement(BlockPos var1) {
      this.requestWebIgnore();
      BlockPos var2 = var1.above();
      if (!this.isCrystalBase(mc.level.getBlockState(var1))) {
         this.clearCrystalPending();
         this.lastData = null;
      } else if (!mc.level.getBlockState(var2).isAir()) {
         if (this.isCobweb(var2)) {
            this.requestWebIgnore();
         } else if (this.shouldDig() && !this.shouldNotBreak(var2) && this.findBestHotbarToolSlot(var2) != -1) {
            this.handleBreak(var2, RecoveredDvClass.getClosestFace(var2, mc.player));
         } else {
            this.clearCrystalPending();
            this.lastData = null;
         }
      } else if (this.hasCrystalAt(var2)) {
         EndCrystal var3 = this.findCrystalAt(var2);
         this.clearCrystalPending();
         if (var3 != null) {
            this.goalData = new CrystalAuraModule_ci.PlaceData(
               var1.immutable(),
               Direction.UP,
               Math.max(this.goalData != null ? this.goalData.damage() : 40.0, 40.0),
               CrystalAuraModule_ci.PlaceResult.EXPLOSION,
               var3
            );
            this.lastData = this.goalData;
            this.handleExplosion();
         }
      } else {
         long var10 = System.currentTimeMillis();
         if (this.crystalGoalSinceMs <= 0L) {
            this.crystalGoalSinceMs = var10;
         }

         if (var10 - this.crystalGoalSinceMs >= 100L) {
            if (this.goalData != null) {
               this.markGoalFailed(this.goalData);
            }

            this.clearCrystalPending();
            this.pendingObsidianPos = null;
            this.goalData = null;
            this.lastData = null;
            this.rotation = null;
         } else {
            if (this.pendingCrystalBase != null && this.pendingCrystalBase.equals(var1)) {
               if (var10 - this.lastCrystalInteractMs < 300L) {
                  return;
               }

               if (!this.canPlaceCrystalNow()) {
                  return;
               }
            } else if (!this.canPlaceCrystalNow()) {
               return;
            }

            if (this.holdHotbarItem(Items.END_CRYSTAL)) {
               Vec3 var5 = mc.player.getEyePosition();
               Direction var6 = Direction.UP;
               Vec3 var7 = new Vec3(var1.getX() + 0.5, var1.getY() + 1.0, var1.getZ() + 0.5);
               if (!this.canPlaceThroughSoftWalls(var1)) {
                  var7 = RecoveredSlClass.getClosestVec(var5, new AABB(var1));
                  Vec3 var8 = var7.subtract(var5).reverse();
                  var6 = Direction.getApproximateNearest(var8.x, var8.y, var8.z);
               }

               Vec3 var11 = new Vec3(var1.getX() + 0.5, var1.getY() + 1.35, var1.getZ() + 0.5);
               this.rotation = RecoveredTdClass.lookingAt(var11, var5);
               this.applyRotation();
               this.stopBreaking();
               RecoveredQzClass.setItemUseCooldown(0);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var7, var6, var1, false));
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.lastCrystalPlaceMs = var10;
               this.lastCrystalInteractMs = var10;
               this.crystalPlaceBase = var1.immutable();
               this.pendingCrystalBase = var1.immutable();
               this.crystalPlaceBlocked = true;
               this.upsertVisual(var2, RGB_CRYSTAL[0], RGB_CRYSTAL[1], RGB_CRYSTAL[2]);
               EndCrystal var9 = this.findCrystalAt(var2);
               if (var9 != null) {
                  this.clearCrystalPending();
                  this.goalData = new CrystalAuraModule_ci.PlaceData(var1.immutable(), Direction.UP, 80.0, CrystalAuraModule_ci.PlaceResult.EXPLOSION, var9);
                  this.lastData = this.goalData;
                  this.handleExplosion();
               }
            }
         }
      }
   }

   private boolean isSelfDamageAllowed(Player var1, double var2) {
      if (var1 == null || var1.isCreative() || var1.isSpectator()) {
         return true;
      }

      if (var2 > this.getMaxSelfDamage()) {
         return false;
      }

      float var4 = var1.getHealth() + var1.getAbsorptionAmount() - (float)var2;
      return var4 >= this.getMinHealth();
   }

   private double getTargetDamage(CrystalAuraModule_ci.PlaceData var1, Player var2) {
      if (var1 != null && var1.blockPos() != null && var1.face() != null && var2 != null && mc.level != null) {
         BlockPos var3 = var1.blockPos();
         Direction var4 = var1.face();

         return switch (var1.placeResult()) {
            case PLACE_CRYSTAL -> {
               BlockPos var11 = var3.relative(var4);
               yield RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var11.above()), var2, var11);
            }
            case AWAITING -> RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var3.above()), var2, false);
            case PLACE_OBSIDIAN -> var1.entity() instanceof EndCrystal var10
               ? RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var10.blockPosition()), var2, false)
               : 0.0;
            case BREAK -> {
               BlockPos var5 = mc.level.getBlockState(var3.above()).isAir() ? var3.above() : var3;
               if (!mc.level.getBlockState(var5).isAir() && !this.isCrystalBase(mc.level.getBlockState(var3))) {
                  yield RecoveredDtClass.getDamageIgnoringBlock(Vec3.atCenterOf(var5), var2, var5);
               } else {
                  BlockPos var6 = mc.level.getBlockState(var3.above()).isAir() ? var3 : var3.below();
                  yield RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var6.above()), var2, false);
               }
            }
            default -> 0.0;
         };
      } else {
         return 0.0;
      }
   }

   private boolean shouldNotExplodeCrystal(Entity var1) {
      if (var1 == null) {
         return true;
      }

      Vec3 var2 = var1.getBoundingBox().getCenter();
      return this.safety.isSelected("Друзей") && this.isUnsafeBoomForFriends(var2) ? true : this.shouldNotExplodeBecauseOfResources(var1);
   }

   private boolean isSafeSelfDamage(Player var1, CrystalAuraModule_ci.PlaceData var2) {
      return this.isSelfDamageAllowed(var1, this.getSelfDamage(var1, var2));
   }

   private boolean isEnemyBreakingThreat(BlockPos var1, Player var2, Player var3) {
      if (mc.level != null && var2 != null && var3 != null) {
         BlockPos var4 = var1.below();
         if (this.isCrystalBase(mc.level.getBlockState(var4))) {
            return RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var1), var3, false) >= 14.0;
         }

         double var5 = RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var1.above()), var3, var1);
         return var5 >= 14.0
            ? true
            : var2.distanceToSqr(Vec3.atCenterOf(var1)) <= 36.0 && RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var1.above()), var3, false) >= 14.0;
      } else {
         return false;
      }
   }

   private void collectSideCrystalCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4) {
      if (mc.level != null) {
         BlockPos var5 = var1.blockPosition();

         for (int var6 = -2; var6 <= 2; var6++) {
            for (int var7 = -2; var7 <= 2; var7++) {
               if (var6 != 0 || var7 != 0) {
                  for (int var8 = -2; var8 <= 0; var8++) {
                     BlockPos var9 = var5.offset(var6, var8, var7);
                     if (this.isCrystalBase(mc.level.getBlockState(var9))
                        && mc.level.getBlockState(var9.above()).isAir()
                        && !this.isBlockedByEntitiesForCrystal(var3, var9.above(), var1)
                        && (RecoveredDuClass.canReachBox(new AABB(var9), this.getCrystalBaseReach(var9) + 0.5) || this.canPlaceThroughSoftWalls(var9))) {
                        float var10 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var9.above()), var1, false);
                        if (!(var10 < 2.0F)
                           && (RecoveredDuClass.canReachBox(new AABB(var9), this.getCrystalBaseReach(var9) + 0.5) || this.hasGoodThroughWallDamage(var10))) {
                           int var11 = Math.abs(var6) + Math.abs(var7);
                           double var12 = var10 + 90.0 - var9.distSqr(var5) * 2.0 - var11 * 3.0;
                           var12 -= this.heightPenalty(var9.above(), var1);
                           if (this.isCrystalTooHigh(var9, var1)) {
                              var12 -= 35.0;
                           }

                           if (var11 == 1) {
                              var12 += 20.0;
                           }

                           if (var8 <= -1) {
                              var12 += 15.0;
                           }

                           var4.add(
                              new CrystalAuraModule_ci.PlaceData(var9.immutable(), Direction.UP, var12, CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null)
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void restoreSavedHotbarSlot() {
      if (this.savedHotbarSlot != -1 && mc.player != null) {
         if (mc.player.getInventory().getSelectedSlot() != this.savedHotbarSlot) {
            RecoveredQxClass.switchToHotbarSlot(this.savedHotbarSlot);
         }

         this.savedHotbarSlot = -1;
      } else {
         this.savedHotbarSlot = -1;
      }
   }

   private double getMinCrystalDamage() {
      return this.isNewMode() ? 22.0 : 31.0;
   }

   private void resetCombatState() {
      this.goalData = null;
      this.lastData = null;
      this.rotation = null;
      this.pendingObsidianPos = null;
      this.clearCrystalPending();
      this.stopBreaking();
      this.failedGoals.clear();
      this.lastTargetFeet = null;
      this.clearFullCorrection();
      this.restoreSavedHotbarSlot();
      this.stopRotation();
   }

   private void upsertVisual(BlockPos var1, float var2, float var3, float var4) {
      long var5 = System.currentTimeMillis() + 450L;

      for (CrystalAuraModule_ci.VisualData var8 : this.visualDatas) {
         if (var8.blockPos.equals(var1)) {
            var8.r = var2;
            var8.g = var3;
            var8.b = var4;
            var8.fadeTarget = 1.0F;
            if (!var8.goalHighlight) {
               var8.holdUntilMs = var5;
            }

            return;
         }
      }

      CrystalAuraModule_ci.VisualData var12 = new CrystalAuraModule_ci.VisualData(var1, var2, var3, var4, false);
      var12.fadeTarget = 1.0F;
      var12.holdUntilMs = var5;
      this.visualDatas.add(var12);
   }

   private boolean collectObsidianCandidates(Player var1, Player var2, Iterable<Entity> var3, List<CrystalAuraModule_ci.PlaceData> var4) {
      HashSet var5 = this.isNewMode() ? new HashSet() : null;
      if (this.collectObsidianAround(var1, var2, var3, var4, var2.blockPosition(), var5)) {
         return true;
      }

      if (this.isNewMode()) {
         BlockPos var6 = var1.blockPosition();
         if (!var6.equals(var2.blockPosition()) && this.collectObsidianAround(var1, var2, var3, var4, var6, var5)) {
            return true;
         }
      }

      for (Entity var7 : var3) {
         if (var7 instanceof EndCrystal var8) {
            RecoveredTdClass var9 = RecoveredTfClass.calculateAngle(RecoveredWtClass.getNearestPoint(var8, this.getBreakReach()));
            double var10 = RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var8.blockPosition()), var1, false) + 30.0;
            BlockPos var12 = var8.blockPosition().below();
            Direction var13 = Direction.UP;
            if (!this.shouldNotExplodeCrystal(var8)
               && (
                  RecoveredDuClass.isLookingAtEntity(var9, var8, this.getBreakReach())
                     || RecoveredDuClass.raycastBlock(RecoveredTfClass.calculateAngle(RecoveredDvClass.getFacePoint(var12, var13)), var12, this.getReach())
                        != null
               )) {
               var4.add(new CrystalAuraModule_ci.PlaceData(var12, var13, var10, CrystalAuraModule_ci.PlaceResult.EXPLOSION, var8));
            }
         }
      }

      return false;
   }

   private boolean pathBlockedByHardBase(Vec3 var1, Vec3 var2, BlockPos var3) {
      Vec3 var4 = var1;
      Vec3 var5 = var2.subtract(var1);
      double var6 = var5.length();
      if (var6 < 1.0E-6) {
         return false;
      }

      Vec3 var8 = var5.normalize().scale(0.08);
      int var9 = 0;

      while (var9 < 16) {
         BlockHitResult var10 = mc.level.clip(new ClipContext(var4, var2, Block.COLLIDER, Fluid.NONE, mc.player));
         if (var10.getType() != Type.BLOCK) {
            return false;
         }

         BlockPos var11 = var10.getBlockPos();
         if (!var11.equals(var3) && !var11.equals(var3.above()) && !var11.equals(var3.below()) && !var11.closerThan(var3, 1.1)) {
            BlockState var12 = mc.level.getBlockState(var11);
            if (!this.isCrystalBase(var12) && !this.isUnbreakable(var11)) {
               var4 = var10.getLocation().add(var8);
               if (var4.distanceToSqr(var2) < 1.0E-4) {
                  return false;
               }

               var9++;
               continue;
            }

            return true;
         }

         return false;
      }

      return false;
   }

   private double getSelfDamage(Player var1, CrystalAuraModule_ci.PlaceData var2) {
      if (var2 != null && var2.blockPos() != null && var2.face() != null && var1 != null && mc.level != null) {
         BlockPos var3 = var2.blockPos();
         Direction var4 = var2.face();

         return switch (var2.placeResult()) {
            case PLACE_CRYSTAL -> {
               BlockPos var11 = var3.relative(var4);
               yield RecoveredDtClass.getDamageOfGhostBlock(Vec3.atCenterOf(var11.above()), var1, var11);
            }
            case AWAITING -> RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var3.above()), var1, false);
            case PLACE_OBSIDIAN -> var2.entity() instanceof EndCrystal var10
               ? RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var10.blockPosition()), var1, false)
               : 0.0;
            case BREAK -> {
               BlockPos var5 = mc.level.getBlockState(var3.above()).isAir() ? var3.above() : var3;
               if (!mc.level.getBlockState(var5).isAir() && !this.isCrystalBase(mc.level.getBlockState(var3))) {
                  yield RecoveredDtClass.getDamageIgnoringBlock(Vec3.atCenterOf(var5), var1, var5);
               } else {
                  BlockPos var6 = mc.level.getBlockState(var3.above()).isAir() ? var3 : var3.below();
                  yield RecoveredDtClass.getExplosionDamage(Vec3.atCenterOf(var6.above()), var1, false);
               }
            }
            default -> 0.0;
         };
      } else {
         return 0.0;
      }
   }

   private boolean isPlacementStateValid(CrystalAuraModule_ci.PlaceData var1) {
      BlockPos var2 = var1.blockPos();
      Direction var3 = var1.face();
      if (var2 != null && var3 != null) {
         return switch (var1.placeResult()) {
            case PLACE_CRYSTAL -> {
               BlockPos var4 = var2.relative(var3);
               BlockState var5 = mc.level.getBlockState(var4);
               yield !var5.isAir() && (!var5.canBeReplaced() || var5.is(Blocks.COBWEB))
                  ? this.isAntiExplosionGoal(var1) && this.isActivelyBrokenByEnemy(var4)
                  : true;
            }
            case AWAITING -> this.isCrystalBase(mc.level.getBlockState(var2)) && mc.level.getBlockState(var2.above()).isAir();
            default -> true;
            case BREAK -> !this.shouldNotBreak(var2) && this.findBestHotbarToolSlot(var2) != -1;
         };
      } else {
         return false;
      }
   }

   private void stopBreaking() {
      if (this.breakingBlock != null && mc.gameMode != null) {
         mc.gameMode.stopDestroyBlock();
      }

      this.breakingBlock = null;
      this.breakingDirection = null;
   }

   private boolean correctionSideIsClear(Vec3 var1, Vec3 var2) {
      BlockPos var3 = BlockPos.containing(var2.x, var1.y + 0.01, var2.z);
      if (this.isSolidWalk(var3) || this.isSolidWalk(var3.above())) {
         return false;
      }

      if (!this.isSolidWalk(var3.below())) {
         return false;
      }

      BlockHitResult var4 = this.clipWalk(var1.add(0.0, 0.51, 0.0), new Vec3(var2.x, var1.y + 0.51, var2.z));
      return var4 == null || var4.getType() != Type.BLOCK || var1.distanceTo(var4.getLocation()) > 0.9;
   }

   private boolean isBlockedByEntitiesForCrystal(Iterable<Entity> var1, BlockPos var2, Player var3) {
      for (Entity var5 : var1) {
         if (var5 != var3 && RecoveredDtClass.intersectsEntityBox(var2, var5)) {
            return true;
         }
      }

      return false;
   }

   private void handleObsidianPlacement(BlockPos var1, Direction var2, BlockHitResult var3) {
      this.requestWebIgnore();
      BlockPos var4 = var1.relative(var2);
      BlockState var5 = mc.level.getBlockState(var4);
      int var6 = var5.isAir() || var5.canBeReplaced() && !var5.is(Blocks.COBWEB) ? 1 : 0;
      if (var6 == 0) {
         if (this.isCrystalBase(var5)) {
            this.pendingObsidianPos = null;
            this.promoteObsidianToCrystal(var4);
         }
      } else {
         long var7 = System.currentTimeMillis();
         if (this.pendingObsidianPos != null && this.pendingObsidianPos.equals(var4)) {
            BlockState var9 = mc.level.getBlockState(var4);
            if (this.isCrystalBase(var9)) {
               this.pendingObsidianPos = null;
               this.promoteObsidianToCrystal(var4);
               return;
            }

            if (var7 - this.lastObsidianPlaceMs < 120L) {
               return;
            }

            this.pendingObsidianPos = null;
         }

         Direction var17 = var2;
         BlockPos var10 = var1;
         BlockState var11 = mc.level.getBlockState(var10);
         if (var11.isAir() || var11.canBeReplaced() || !var11.getFluidState().isEmpty()) {
            CrystalAuraModule_ci.PlacementHit var12 = this.findSolidNeighborHit(var4);
            if (var12 == null) {
               return;
            }

            var10 = var12.neighbor();
            var17 = var12.face();
         }

         int var18 = !this.canPlaceThroughSoftWalls(var4) && !this.canPlaceThroughSoftWalls(var10) ? 0 : 1;
         if (var18 == 0) {
            BlockPos var13 = var4.below();
            BlockState var14 = mc.level.getBlockState(var13);
            if (!var14.isAir() && !var14.canBeReplaced() && var14.getFluidState().isEmpty()) {
               var10 = var13;
               var17 = Direction.UP;
            }
         } else if (var17 != Direction.UP) {
            BlockPos var19 = var4.below();
            BlockState var21 = mc.level.getBlockState(var19);
            if (!var21.isAir() && !var21.canBeReplaced() && var21.getFluidState().isEmpty()) {
               var10 = var19;
               var17 = Direction.UP;
            }
         }

         Vec3 var20 = this.getHighPlaceHit(var10, var17, var4);
         if (this.holdHotbarItem(Items.OBSIDIAN)) {
            this.rotation = RecoveredTdClass.lookingAt(var20, mc.player.getEyePosition());
            this.applyRotation();
            this.stopBreaking();
            RecoveredQzClass.setItemUseCooldown(0);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var20, var17, var10, false));
            mc.player.swing(InteractionHand.MAIN_HAND);
            this.pendingObsidianPos = var4.immutable();
            this.lastObsidianPlaceMs = var7;
            this.upsertVisual(var4, RGB_OBSIDIAN[0], RGB_OBSIDIAN[1], RGB_OBSIDIAN[2]);
            if (mc.level.getBlockState(var4).is(Blocks.OBSIDIAN)) {
               this.pendingObsidianPos = null;
               this.promoteObsidianToCrystal(var4);
            }
         }
      }
   }

   private void clearFullCorrection() {
      this.correctionStandPos = null;
      this.correctionBasePos = null;
      this.correctionBreakPos = null;
   }

   private void driveToCorrectionPosition(MovementInputEvent var1, BlockPos var2) {
      if (mc.player != null && var1 != null && var2 != null) {
         if (this.hasReachedCorrectionPosition(var2)) {
            var1.clearMovement(true, var1.keyPresses().shift());
         } else {
            Vec3 var3 = new Vec3(var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5);
            Vec3 var4 = this.steerAroundObstacles(var3);
            double var5 = var4.x - mc.player.getX();
            double var7 = var4.z - mc.player.getZ();
            float var9 = (float)(Math.toDegrees(Math.atan2(var7, var5)) - 90.0);
            float var10 = mc.player.getYRot();
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = Float.MAX_VALUE;

            for (float var14 = -1.0F; var14 <= 1.0F; var14++) {
               for (float var15 = -1.0F; var15 <= 1.0F; var15++) {
                  if (var14 != 0.0F || var15 != 0.0F) {
                     float var16 = (float)Math.toDegrees(this.movementDirection(var10, var14, var15));
                     float var17 = Math.abs(Mth.wrapDegrees(var9 - var16));
                     if (var17 < var13) {
                        var13 = var17;
                        var11 = var14;
                        var12 = var15;
                     }
                  }
               }
            }

            double var21 = Math.hypot(var2.getX() + 0.5 - mc.player.getX(), var2.getZ() + 0.5 - mc.player.getZ());
            int var22 = var21 > 2.0 ? 1 : 0;
            boolean var23 = var1.keyPresses().jump();
            var1.setMoveVector(new Vec2(var12, var11));
            var1.setKeyPresses(new Input(var11 > 0.0F, var11 < 0.0F, var12 > 0.0F, var12 < 0.0F, var23, false, var22 != 0));
         }
      }
   }

   private CrystalAuraModule_ci.PlaceData selectGoal(Player var1, Player var2, Iterable<Entity> var3) {
      ArrayList<CrystalAuraModule_ci.PlaceData> var4 = new ArrayList<>();
      if (this.antiExplosion.get()) {
         this.collectAntiExplosionCandidates(var1, var2, var4);
      }

      this.collectExplosionCandidates(var1, var3, var4);
      this.collectSideCrystalCandidates(var1, var2, var3, var4);
      byte var5 = 0;

      for (Object recoveredElement2714 : var4) {
         CrystalAuraModule_ci.PlaceData var7 = (CrystalAuraModule_ci.PlaceData)recoveredElement2714;
         if (var7.placeResult() == CrystalAuraModule_ci.PlaceResult.EXPLOSION) {
            var5 = 1;
            break;
         }

         if (var7.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL && !this.isCrystalTooHigh(var7.blockPos(), var1) && var7.damage() >= 6.0) {
            var5 = 1;
            break;
         }
      }

      if (var5 == 0) {
         this.collectSideObsidianCandidates(var1, var2, var3, var4, true);
         byte var13 = 0;

         for (Object recoveredElement2730 : var4) {
            CrystalAuraModule_ci.PlaceData var8 = (CrystalAuraModule_ci.PlaceData)recoveredElement2730;
            if (var8.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
               var13 = 1;
               break;
            }
         }

         if (this.shouldDig()) {
            this.collectRecessDigCandidates(var1, var2, var3, var4);
         }

         byte var16 = 0;

         for (Object recoveredElement2743 : var4) {
            CrystalAuraModule_ci.PlaceData var9 = (CrystalAuraModule_ci.PlaceData)recoveredElement2743;
            if (var9.placeResult() == CrystalAuraModule_ci.PlaceResult.BREAK) {
               var16 = 1;
               break;
            }
         }

         if (var13 == 0 && var16 == 0) {
            this.collectSideObsidianCandidates(var1, var2, var3, var4, false);
         }
      }

      var4.sort((var1x, var2x) -> Double.compare(this.goalUtility(var2x), this.goalUtility(var1x)));

      for (Object recoveredElement2757 : var4) {
         CrystalAuraModule_ci.PlaceData var17 = (CrystalAuraModule_ci.PlaceData)recoveredElement2757;
         if (!this.isFailedGoal(var17)
            && this.isGoalExecutable(var17, var1)
            && (this.isAntiExplosionGoal(var17) || this.isFullCorrectionActive() || this.isSafeSelfDamage(var2, var17))) {
            return var17;
         }
      }

      return null;
   }

   private long getObsidianPlaceDelayMs() {
      return this.isNewMode() ? 100L : 500L;
   }

   private boolean isActivelyBrokenByEnemy(BlockPos var1) {
      if (mc.level != null && mc.levelRenderer != null) {
         if (mc.level instanceof ClientLevelMixin_h var2) {
            ObjectIterator var10 = var2.skycore$getDestroyingBlocks().values().iterator();

            while (var10.hasNext()) {
               BlockDestructionProgress var4 = (BlockDestructionProgress)var10.next();
               if (var4.getPos().equals(var1) && mc.level.getEntity(var4.getId()) instanceof Player var5 && var5 != mc.player && !this.isFriend(var5)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private Vec3 getHighPlaceHit(BlockPos var1, Direction var2, BlockPos var3) {
      double var4 = var1.getX() + 0.5 + var2.getStepX() * 0.49;
      double var6 = var1.getZ() + 0.5 + var2.getStepZ() * 0.49;
      double var8;
      if (var2 == Direction.UP) {
         var8 = var1.getY() + 1.0;
      } else if (var2 == Direction.DOWN) {
         var8 = var1.getY();
      } else {
         var8 = Math.max(var1.getY() + 0.92, var3.getY() + 0.85);
      }

      return new Vec3(var4, var8, var6);
   }

   private boolean canExecutePlaceThroughWalls(CrystalAuraModule_ci.PlaceData var1) {
      if (var1 != null && var1.blockPos() != null && var1.face() != null) {
         if (var1.placeResult() != CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL && var1.placeResult() != CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN) {
            return false;
         } else if (this.canPlaceThroughSoftWalls(var1.blockPos())) {
            return true;
         } else {
            return var1.placeResult() == CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN
               ? this.canPlaceThroughSoftWalls(var1.blockPos().relative(var1.face()))
               : this.canPlaceThroughSoftWalls(var1.blockPos().above());
         }
      } else {
         return false;
      }
   }

   private void tryPromoteDigToCrystal(BlockPos var1) {
      if (mc.level != null && this.goalData != null) {
         BlockPos var2 = var1;
         if (this.isCrystalBase(mc.level.getBlockState(var2))) {
            if (mc.level.getBlockState(var2.above()).isAir()) {
               this.goalData = new CrystalAuraModule_ci.PlaceData(
                  var2.immutable(), Direction.UP, Math.max(this.goalData.damage(), 45.0), CrystalAuraModule_ci.PlaceResult.PLACE_CRYSTAL, null
               );
               this.lastData = this.goalData;
               this.crystalPlaceBase = null;
               this.crystalPlaceBlocked = false;
            }
         } else {
            BlockState var3 = mc.level.getBlockState(var2);
            if (var3.isAir() || var3.canBeReplaced() && !var3.is(Blocks.COBWEB)) {
               if (!mc.level.getBlockState(var2.above()).isAir()) {
                  return;
               }

               CrystalAuraModule_ci.PlacementHit var4 = this.findSolidNeighborHit(var2);
               if (var4 != null && this.hasObsidianInHotbar()) {
                  this.goalData = new CrystalAuraModule_ci.PlaceData(
                     var4.neighbor().immutable(), var4.face(), Math.max(this.goalData.damage(), 45.0), CrystalAuraModule_ci.PlaceResult.PLACE_OBSIDIAN, null
                  );
                  this.lastData = this.goalData;
               }
            }
         }
      }
   }

   private BlockPos findCorrectionObstruction(BlockPos var1, Player var2) {
      if (mc.player != null && mc.level != null) {
         BlockPos[] var3 = new BlockPos[]{var1, var1.above()};

         for (BlockPos var7 : var3) {
            if (this.isCorrectionBreakable(var7, var2) && this.isCorrectionBlockInReach(var7)) {
               return var7.immutable();
            }
         }

         Vec3 var13 = mc.player.position().add(0.0, 0.55, 0.0);
         Vec3 var14 = Vec3.atLowerCornerWithOffset(var1, 0.5, 0.55, 0.5);
         BlockPos var15 = this.traceCorrectionObstruction(var13, var14, var2);
         Vec3 var16 = mc.player.getEyePosition();
         Vec3 var8 = Vec3.atLowerCornerWithOffset(var1, 0.5, 1.55, 0.5);
         BlockPos var9 = this.traceCorrectionObstruction(var16, var8, var2);
         if (var15 == null) {
            return var9;
         } else if (var9 == null) {
            return var15;
         } else {
            return mc.player.distanceToSqr(Vec3.atCenterOf(var15)) <= mc.player.distanceToSqr(Vec3.atCenterOf(var9)) ? var15 : var9;
         }
      } else {
         return null;
      }
   }

   private BlockPos findCorrectionStandPos(BlockPos var1, Player var2) {
      if (mc.player != null && mc.level != null) {
         Direction var3 = Direction.getApproximateNearest(var1.getX() - var2.getX(), 0.0, var1.getZ() - var2.getZ());
         if (var3.getAxis().isVertical()) {
            var3 = Direction.fromYRot(mc.player.getYRot()).getOpposite();
         }

         Direction[] var4 = new Direction[]{var3, var3.getClockWise(), var3.getCounterClockWise(), var3.getOpposite()};
         BlockPos var5 = null;
         double var6 = Double.MAX_VALUE;

         for (int var8 = 0; var8 < var4.length; var8++) {
            BlockPos var9 = var1.relative(var4[var8]);
            if (this.canUseCorrectionStand(var9, var2)) {
               double var10 = mc.player.distanceToSqr(Vec3.atCenterOf(var9)) + var8 * 2.0;
               BlockState var12 = mc.level.getBlockState(var9);
               if (!var12.isAir() && !var12.canBeReplaced() && !var12.is(Blocks.COBWEB)) {
                  var10 -= 12.0;
               }

               if (var10 < var6) {
                  var6 = var10;
                  var5 = var9.immutable();
               }
            }
         }

         return var5;
      } else {
         return null;
      }
   }

   private float getBreakReach() {
      return CrystalAuraModule.INSTANCE == null ? 3.0F : CrystalAuraModule.INSTANCE.configuredCrystalBreakRange();
   }

   public record PlaceData(BlockPos blockPos, Direction face, double damage, CrystalAuraModule_ci.PlaceResult placeResult, Entity entity) {
      public PlaceData {
      }
   }

   public enum PlaceResult {
      PLACE_CRYSTAL,
      AWAITING,
      PLACE_OBSIDIAN,
      BREAK,
      EXPLOSION;

      PlaceResult() {
      }
   }

   public record PlacementHit(BlockPos neighbor, Direction face, BlockHitResult hitResult, Vec3 hit) {
      public PlacementHit {
      }
   }

   public enum ReturnResult {
      PLAYER,
      NONE,
      ITEM;

      ReturnResult() {
      }
   }

   public static final class VisualData {
      private final RecoveredRxClass animation = new RecoveredRxClass(280L, RecoveredRyClass.CUBIC_OUT);
      private float r;
      private float fadeTarget;
      private long holdUntilMs;
      private float g;
      private boolean goalHighlight;
      private final BlockPos blockPos;
      private float b;

      private VisualData(BlockPos var1, float var2, float var3, float var4, boolean var5) {
         this.blockPos = var1;
         this.r = var2;
         this.g = var3;
         this.b = var4;
         this.goalHighlight = var5;
         this.fadeTarget = 0.0F;
         this.holdUntilMs = var5 ? Long.MAX_VALUE : 0L;
      }
   }
}
