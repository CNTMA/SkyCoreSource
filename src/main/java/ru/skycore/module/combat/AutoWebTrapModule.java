package ru.skycore.module.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Vector2f;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.BlockStatePredictionHandlerMixin_c;
import ru.skycore.mixin.ClientLevelMixin_g;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredDzClass;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEbClass;
import ru.skycore.recovered.RecoveredEjClass;
import ru.skycore.recovered.RecoveredFaClass;
import ru.skycore.recovered.RecoveredFeClass;
import ru.skycore.recovered.RecoveredFfClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSoClass;
import ru.skycore.recovered.RecoveredStClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;

public final class AutoWebTrapModule extends Module implements RecoveredRaClass {
   private static final int MAX_CANDIDATES = 24;
   private int lastAttemptTick;
   private final Map<BlockPos, Integer> blockedUntil;
   private boolean rotationReady;
   private LivingEntity target;
   private int preparedTick;
   private static final double PLACE_RANGE = 4.5;
   private AutoWebTrapModule.Placement preparedPlacement;
   private final BooleanSetting matrixBypass;
   private static final double TARGET_RANGE = 8.0;
   public static final AutoWebTrapModule INSTANCE = new AutoWebTrapModule();
   private AutoWebTrapModule.TrapPlan plan;
   private ClientLevel lastWorld;
   private int swapSource;
   private double confirmationTicks;
   private final RecoveredFfClass handoff = new RecoveredFfClass();
   private static final Direction[] DIRECTIONS = new Direction[]{
      Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP
   };
   private final Map<BlockPos, Integer> failures;
   private int lastPlanningTick;
   private static final int MAX_CHAIN = 3;
   private int crystalDeferTick;
   private int swapReadyTick;
   private int aimTick;
   private long nextPlanId;
   private final Map<BlockPos, Integer> pending = new LinkedHashMap<>();
   private static final int ROTATION_PRIORITY = 50;

   private Vec3 snapToFace(Vec3 var1, BlockPos var2, Direction var3, AABB var4) {
      double var5 = var1.x;
      double var7 = var1.y;
      double var9 = var1.z;
      if (var3.getAxis() == Axis.X) {
         var5 = var2.getX() + (var3 == Direction.EAST ? var4.maxX : var4.minX);
      } else if (var3.getAxis() == Axis.Y) {
         var7 = var2.getY() + (var3 == Direction.UP ? var4.maxY : var4.minY);
      } else {
         var9 = var2.getZ() + (var3 == Direction.SOUTH ? var4.maxZ : var4.minZ);
      }

      return new Vec3(var5, var7, var9);
   }

   private boolean hasWebAtHeight(AABB var1, double var2) {
      BlockPos var4 = BlockPos.containing(var1.minX + 1.0E-5, var2, var1.minZ + 1.0E-5);
      BlockPos var5 = BlockPos.containing(var1.maxX - 1.0E-5, var2, var1.maxZ - 1.0E-5);

      for (BlockPos var7 : BlockPos.betweenClosed(var4, var5)) {
         if (this.confirmedWeb(var7)) {
            return true;
         }
      }

      return false;
   }

   private void reject(BlockPos var1, int var2) {
      int var3 = this.failures.merge(var1.immutable(), 1, Integer::sum);
      this.blockedUntil.put(var1.immutable(), var2 + (var3 >= 3 ? 40 : 6));
   }

   private BlockHitResult sentRayHit(AutoWebTrapModule.Placement var1) {
      float var2 = RecoveredFaClass.lastSentYaw();
      float var3 = RecoveredFaClass.lastSentPitch();
      if (Float.isFinite(var2) && Float.isFinite(var3)) {
         Vec3 var4 = mc.player.getEyePosition();
         Vec3 var5 = var1.hit().subtract(var4);
         double var6 = Math.min(4.5, mc.player.blockInteractionRange());
         if (var5.lengthSqr() > var6 * var6) {
            return null;
         }

         Vec3 var8 = var4.add(Vec3.directionFromRotation(var3, var2).scale(var6));
         BlockHitResult var9 = mc.level.getBlockState(var1.supportPos()).getShape(mc.level, var1.supportPos()).clip(var4, var8, var1.supportPos());
         return var9 != null
               && var9.getType() == Type.BLOCK
               && var9.getBlockPos().equals(var1.supportPos())
               && var9.getBlockPos().relative(var9.getDirection()).equals(var1.placePos())
            ? var9
            : null;
      } else {
         return null;
      }
   }

   private void clearPrepared() {
      this.preparedPlacement = null;
      this.preparedTick = -1;
      this.aimTick = -1;
      this.rotationReady = false;
   }

   private List<BlockPos> predictedColumns(LivingEntity var1) {
      if (!(var1 instanceof Player var2)) {
         return List.of();
      } else {
         double var3 = Math.clamp(this.confirmationTicks, 0.0, 8.0);
         double var5 = var3 + 0.5 + (this.matrixBypass.get() ? 1.0 : 0.0);
         double var7 = Math.max(1.0, Math.ceil(var3)) + 1.0 + (this.matrixBypass.get() ? 1.0 : 0.0);
         double var9 = var5 + 2.0 * var7 + 3.0;
         List<AABB> var11 = RecoveredStClass.predictOtherPlayerBoxes(var2, (int)Math.ceil(var9 + 1.0));
         ArrayList<Entry<BlockPos, Double>> var12 = new ArrayList<>();

         for (Object recoveredElement157 : RecoveredFeClass.candidates(var11, var5, var9)) {
            BlockPos var14 = (BlockPos)recoveredElement157;
            if (this.canReplace(var14)) {
               RecoveredFeClass.Interval var15 = RecoveredFeClass.arrival(var11, var14, var5, var9);
               if (var15 != null) {
                  var12.add(Map.entry(var14, var15.enter()));
               }
            }
         }

         var12.sort(Comparator.comparingDouble(Entry::getValue));
         LinkedHashMap var29 = new LinkedHashMap();
         List<BlockPos> var30 = List.of();
         double var31 = Double.POSITIVE_INFINITY;
         int var17 = 0;

         for (Object recoveredElement172 : var12) {
            Entry var19 = (Entry)recoveredElement172;
            if (var17++ >= 24) {
               break;
            }

            List var20 = RecoveredFeClass.supportChain((BlockPos)var19.getKey(), 3, this::canReplace, var2x -> {
               if (!var29.containsKey(var2x)) {
                  var29.put(var2x, this.getPlacement(var2x));
               }

               return var29.get(var2x) != null;
            });
            if (!var20.isEmpty()) {
               double var21 = var5 + (var20.size() - 1) * var7;
               RecoveredFeClass.Interval var23 = RecoveredFeClass.arrival(var11, (BlockPos)var19.getKey(), var21, var21 + 3.0);
               if (var23 != null && !(var23.exit() - var23.enter() < 0.25)) {
                  double var24 = var23.enter()
                     - var5
                     + (var20.size() - 1) * 0.75
                     - Math.min(2.0, var23.exit() - var23.enter()) * 0.5
                     + mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf((Vec3i)var20.getFirst())) * 0.02;
                  if (var24 < var31) {
                     var31 = var24;
                     var30 = var20;
                  }
               }
            }
         }

         return var30;
      }
   }

   private boolean confirmedWeb(BlockPos var1) {
      return mc.level != null && mc.level.getBlockState(var1).is(Blocks.COBWEB) && !this.predictedBlock(var1);
   }

   @Override
   public void onDisable() {
      this.restoreSwap(true);
      this.crystalDeferTick = -100;
      this.lastPlanningTick = -100;
      this.lastAttemptTick = -1;
      this.pending.clear();
      this.blockedUntil.clear();
      this.failures.clear();
      this.lastWorld = null;
      this.resetTrapCycle();
      super.onDisable();
   }

   public Player crystalAuraTarget() {
      return this.isEnabled() && this.target instanceof Player var1 && this.isValidTarget(var1) && this.hasFeetWeb(var1) ? var1 : null;
   }

   private void restoreSwap(boolean var1) {
      if (var1 && mc.player != null && mc.gameMode != null && this.swapSource != -1 && RecoveredEaClass.select(this.swapSource)) {
         this.clearSwap();
      }
   }

   public boolean canTakeReallyWorldPriority() {
      return this.canRun();
   }

   private AutoWebTrapModule() {
      super("AutoWebTrap", "Traps the target in cobwebs and hands it to CrystalAura", Category.COMBAT);
      this.blockedUntil = new LinkedHashMap<>();
      this.failures = new LinkedHashMap<>();
      this.confirmationTicks = 2.0;
      this.matrixBypass = this.add(new BooleanSetting("Matrix Bypass", false));
      this.preparedTick = -1;
      this.aimTick = -1;
      this.lastAttemptTick = -1;
      this.crystalDeferTick = -100;
      this.lastPlanningTick = -100;
      this.swapSource = -1;
      this.swapReadyTick = -1;
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.runCombatTick());
   }

   private boolean canClick(BlockPos var1) {
      BlockState var2 = mc.level.getBlockState(var1);
      return !var2.isAir() && !var2.getShape(mc.level, var1).isEmpty();
   }

   private boolean isValidTarget(LivingEntity var1) {
      if (var1 instanceof Player var2
         && var2 != mc.player
         && var2.isAlive()
         && !var2.isSpectator()
         && !var2.isRemoved()
         && !var2.isCreative()
         && var2.tickCount >= 3
         && var2.level() == mc.level
         && !AntiBotModule.isBot(var2)) {
         return distanceToBoxSqr(mc.player.getEyePosition(), var2.getBoundingBox()) > 64.0
            ? false
            : !RecoveredUeClass.INSTANCE.isFriend(var2.getGameProfile().name());
      } else {
         return false;
      }
   }

   public boolean shouldDeferCrystalAura(List<Player> var1, boolean var2, boolean var3, boolean var4, int var5, boolean var6) {
      if (!this.canRun()) {
         return false;
      }

      if (var6) {
         this.clearPrepared();
      }

      if (this.target == null || this.hasFeetWeb(this.target)) {
         return this.crystalDeferTick == var5;
      }

      if (!this.isValidTarget(this.target)) {
         return false;
      }

      if (this.preparedPlacement == null && this.pending.isEmpty() && this.lastAttemptTick != var5) {
         return false;
      }

      this.crystalDeferTick = var5;
      return true;
   }

   private AutoWebTrapModule.Placement getPlacement(BlockPos var1) {
      if (!this.canReplace(var1)) {
         return null;
      }

      AutoWebTrapModule.Placement var2 = null;
      double var3 = Double.POSITIVE_INFINITY;
      double var5 = Math.min(4.5, mc.player.blockInteractionRange());
      Vec3 var7 = mc.player.getEyePosition();

      for (Direction var11 : DIRECTIONS) {
         BlockPos var12 = var1.relative(var11.getOpposite());
         if (this.canClick(var12)) {
            AABB var13 = mc.level.getBlockState(var12).getShape(mc.level, var12).bounds();
            Vec3 var14 = this.snapToFace(
               new Vec3(
                  var12.getX() + (var13.minX + var13.maxX) * 0.5,
                  var12.getY() + (var13.minY + var13.maxY) * 0.5,
                  var12.getZ() + (var13.minZ + var13.maxZ) * 0.5
               ),
               var12,
               var11,
               var13
            );
            double var15 = var7.distanceToSqr(var14);
            Vec3 var17 = var14.subtract(var7).normalize();
            BlockHitResult var18 = mc.level.getBlockState(var12).getShape(mc.level, var12).clip(var7, var14.add(var17.scale(0.001)), var12);
            if (var18 != null && var18.getType() == Type.BLOCK && var18.getBlockPos().equals(var12) && var18.getDirection() == var11) {
               BlockHitResult var19 = var18;
               if (var15 <= var5 * var5 && var15 < var3) {
                  var3 = var15;
                  var2 = new AutoWebTrapModule.Placement(var1.immutable(), var12.immutable(), var19, var19.getLocation());
               }
            }
         }
      }

      return var2;
   }

   private LivingEntity findTarget() {
      if (this.target != null && this.isValidTarget(this.target)) {
         return this.target;
      }

      Player var1 = null;
      double var2 = 64.0;

      for (Player var5 : mc.level.players()) {
         if (this.isValidTarget(var5)) {
            double var6 = distanceToBoxSqr(mc.player.getEyePosition(), var5.getBoundingBox());
            if (var6 < var2) {
               var1 = var5;
               var2 = var6;
            }
         }
      }

      return var1;
   }

   private boolean predictedBlock(BlockPos var1) {
      return mc.level instanceof ClientLevelMixin_g var3
         && var3.skycore$getBlockStatePredictionHandler() instanceof BlockStatePredictionHandlerMixin_c var2
         && var2.skycore$pendingBlockStates().containsKey(var1.asLong());
   }

   public boolean isFullyTrapped(LivingEntity var1) {
      if (var1 != null && mc.level != null) {
         AABB var2 = var1.getBoundingBox();
         double var3 = var2.minY + Math.min(0.2, var2.getYsize() * 0.2);
         double var5 = var2.maxY - Math.min(0.05, var2.getYsize() * 0.1);
         return this.hasWebAtHeight(var2, var3) && this.hasWebAtHeight(var2, var5);
      } else {
         return false;
      }
   }

   private void updatePending(int var1) {
      this.blockedUntil.entrySet().removeIf(var1xx -> var1xx.getValue() <= var1);
      Iterator<Entry<BlockPos, Integer>> var2 = this.pending.entrySet().iterator();

      while (var2.hasNext()) {
         Entry var3 = var2.next();
         BlockPos var4 = (BlockPos)var3.getKey();
         int var5 = var1 - (Integer)var3.getValue();
         if (this.confirmedWeb(var4)) {
            double var6 = Math.clamp(var5, 1, 8);
            this.confirmationTicks = this.confirmationTicks + (var6 - this.confirmationTicks) * (var6 > this.confirmationTicks ? 0.5 : 0.15);
            this.failures.remove(var4);
            var2.remove();
         } else if (var5 > 20 || var5 >= 2 && !this.predictedBlock(var4)) {
            this.reject(var4, var1);
            var2.remove();
         }
      }
   }

   public void applyFinalMovementCorrection(MovementInputEvent var1) {
      if (this.isEnabled() && mc.player != null && RecoveredTeClass.INSTANCE.isAimingAtPriority(50)) {
         RecoveredSoClass.fixMovement(var1, mc.player.getYRot());
      }
   }

   public void runCombatTick() {
      if (!this.canRun()) {
         this.restoreSwap(true);
         this.resetTrapCycle();
         this.pending.clear();
         this.crystalDeferTick = -100;
      } else {
         int var1 = mc.player.tickCount;
         if (this.lastWorld != mc.level || var1 < this.lastPlanningTick) {
            this.restoreSwap(true);
            this.resetTrapCycle();
            this.pending.clear();
            this.blockedUntil.clear();
            this.failures.clear();
            this.confirmationTicks = 2.0;
            this.lastPlanningTick = -100;
            this.lastWorld = mc.level;
         }

         if (var1 == this.lastPlanningTick) {
            this.aimPreparedPlacement();
         } else {
            this.lastPlanningTick = var1;
            this.updatePending(var1);
            this.updatePlanFromWorld(var1);
            LivingEntity var2 = this.findTarget();
            if (var2 == null) {
               this.restoreSwap(true);
               this.resetTrapCycle();
            } else {
               if (this.target != var2) {
                  this.plan = null;
                  this.handoff.reset();
                  this.clearPrepared();
               }

               this.target = var2;
               boolean var3 = this.isFullyTrapped(var2);
               this.handoff.update(var2.getUUID(), var1, var3, this.hasFeetWeb(var2));
               if (!var3 && (!CrystalAuraModule.INSTANCE.isReallyWorldModeActive() || !this.hasFeetWeb(var2))) {
                  this.refreshPlan(var2, var1);
                  if (this.plan == null) {
                     this.clearPrepared();
                     this.restoreSwap(true);
                     RecoveredEbClass.release(this);
                  } else {
                     if (this.preparedPlacement != null && var1 - this.preparedTick > 20) {
                        this.reject(this.preparedPlacement.placePos(), var1);
                        this.plan.setState(this.preparedPlacement.placePos(), AutoWebTrapModule.PlanState.TIMED_OUT, var1);
                        this.clearPrepared();
                     }

                     AutoWebTrapModule.Placement var4 = this.findPlacement(this.plan);
                     if (var4 == null) {
                        this.clearPrepared();
                        this.restoreSwap(true);
                        RecoveredEbClass.release(this);
                     } else {
                        if (this.preparedPlacement == null || !this.preparedPlacement.sameFace(var4)) {
                           this.preparedPlacement = var4;
                           this.preparedTick = var1;
                           this.plan.setState(var4.placePos(), AutoWebTrapModule.PlanState.PREPARED, var1);
                        }

                        int var5 = this.findWebSlot();
                        if (var5 != -1) {
                           this.armWebSlot(var5, var1);
                        }

                        this.aimPreparedPlacement();
                     }
                  }
               } else {
                  this.clearPrepared();
                  this.restoreSwap(true);
                  RecoveredEbClass.release(this);
               }
            }
         }
      }
   }

   private boolean canReplace(BlockPos var1) {
      if (this.pending.containsKey(var1) || this.blockedUntil.getOrDefault(var1, -1) > mc.player.tickCount) {
         return false;
      }

      if (RecoveredDzClass.reserved(var1)) {
         return false;
      }

      BlockState var2 = mc.level.getBlockState(var1);
      if (var2.canBeReplaced() && !var2.is(Blocks.COBWEB)) {
         if (mc.player.getBoundingBox().inflate(0.05).intersects(new AABB(var1))) {
            return false;
         }

         double var3 = Math.min(4.5, mc.player.blockInteractionRange());
         return distanceToBoxSqr(mc.player.getEyePosition(), new AABB(var1)) <= var3 * var3;
      } else {
         return false;
      }
   }

   public void beforeCombatTick() {
      if (!this.canRun()) {
         this.restoreSwap(true);
      } else if (CrystalAuraModule.INSTANCE.isReallyWorldModeActive() && this.target != null && this.hasFeetWeb(this.target)) {
         this.clearPrepared();
         RecoveredEbClass.release(this);
      } else if (this.preparedPlacement != null && this.plan != null) {
         int var1 = mc.player.tickCount;
         if (this.isValidTarget(this.target)
            && this.rotationReady
            && RecoveredEbClass.claimedRecently(this, 1)
            && RecoveredTeClass.INSTANCE.isAimingAtPriority(50)) {
            AutoWebTrapModule.Placement var2 = this.preparedPlacement;
            BlockHitResult var3 = this.sentRayHit(var2);
            if (var1 != this.lastAttemptTick && var3 != null) {
               int var4 = this.findWebSlot();
               if (var4 != -1 && this.armWebSlot(var4, var1)) {
                  this.lastAttemptTick = var1;
                  if (this.canReplace(var2.placePos()) && this.canClick(var2.supportPos())) {
                     BlockPlaceContext var5 = new BlockPlaceContext(mc.player, InteractionHand.MAIN_HAND, mc.player.getMainHandItem(), var3);
                     if (var5.getClickedPos().equals(var2.placePos()) && var5.canPlace()) {
                        byte var6 = (byte)(RecoveredEjClass.placementOk(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var3)) ? 1 : 0);
                        if (var6 != 0 && mc.level.getBlockState(var2.placePos()).is(Blocks.COBWEB)) {
                           this.pending.putIfAbsent(var2.placePos(), var1);
                           mc.player.swing(InteractionHand.MAIN_HAND);
                        } else {
                           var6 = 0;
                           this.reject(var2.placePos(), var1);
                        }

                        this.plan
                           .setState(var2.placePos(), var6 != 0 ? AutoWebTrapModule.PlanState.WAITING_SERVER : AutoWebTrapModule.PlanState.REJECTED, var1);
                        if (var6 != 0) {
                           RecoveredEbClass.markAction();
                        } else {
                           this.restoreSwap(true);
                        }

                        this.clearPrepared();
                     } else {
                        this.reject(var2.placePos(), var1);
                        this.plan.setState(var2.placePos(), AutoWebTrapModule.PlanState.REJECTED, var1);
                        this.restoreSwap(true);
                        this.clearPrepared();
                     }
                  } else {
                     this.reject(var2.placePos(), var1);
                     this.plan.setState(var2.placePos(), AutoWebTrapModule.PlanState.REJECTED, var1);
                     this.restoreSwap(true);
                     this.clearPrepared();
                  }
               }
            }
         }
      }
   }

   private void clearSwap() {
      this.swapSource = -1;
      this.swapReadyTick = -1;
   }

   private boolean armWebSlot(int var1, int var2) {
      int var3 = mc.player.getInventory().getSelectedSlot();
      int var4 = mc.player.getMainHandItem().is(Items.COBWEB) ? var3 : var1;
      if (!RecoveredEaClass.select(var4)) {
         return false;
      }

      if (var3 != var4 && this.swapSource == -1) {
         this.swapSource = var3;
         this.swapReadyTick = var2 + (this.matrixBypass.get() ? 1 : 0);
      }

      return var2 >= this.swapReadyTick && mc.player.getMainHandItem().is(Items.COBWEB);
   }

   private AutoWebTrapModule.Placement findPlacement(AutoWebTrapModule.TrapPlan var1) {
      for (BlockPos var3 : var1.positions()) {
         AutoWebTrapModule.PlanState var4 = var1.state(var3);
         if (var4 != AutoWebTrapModule.PlanState.CONFIRMED
            && var4 != AutoWebTrapModule.PlanState.WAITING_SERVER
            && var4 != AutoWebTrapModule.PlanState.SKIPPED
            && var4 != AutoWebTrapModule.PlanState.TIMED_OUT) {
            if (this.confirmedWeb(var3)) {
               var1.setState(var3, AutoWebTrapModule.PlanState.CONFIRMED, mc.player.tickCount);
            } else {
               AutoWebTrapModule.Placement var5 = this.getPlacement(var3);
               if (var5 != null) {
                  return var5;
               }
            }
         }
      }

      return null;
   }

   private void refreshPlan(LivingEntity var1, int var2) {
      if (this.plan == null || !this.plan.matches(var1, var2) || !this.plan.hasPending() || this.findPlacement(this.plan) == null) {
         List<BlockPos> var3 = this.predictedColumns(var1);
         if (var3.isEmpty()) {
            this.plan = null;
         } else {
            this.plan = new AutoWebTrapModule.TrapPlan(++this.nextPlanId, var1, var3, var2, var2 + 20);
            this.clearPrepared();
         }
      }
   }

   private void resetTrapCycle() {
      this.handoff.reset();
      this.target = null;
      this.plan = null;
      this.clearPrepared();
      RecoveredEbClass.release(this);
   }

   public boolean blocksReallyWorldAura() {
      return this.canRun()
         && this.target instanceof Player var1
         && this.isValidTarget(var1)
         && !this.hasFeetWeb(var1)
         && (this.preparedPlacement != null || !this.pending.isEmpty());
   }

   private boolean canRun() {
      return this.isEnabled() && mc.player != null && mc.level != null && mc.gameMode != null && !mc.player.isSpectator() && !mc.player.isUsingItem()
         ? this.findWebSlot() != -1
         : false;
   }

   private int findWebSlot() {
      if (mc.player == null) {
         return -1;
      }

      for (int var1 = 0; var1 < 9; var1++) {
         if (!mc.player.getInventory().getItem(var1).isEmpty() && mc.player.getInventory().getItem(var1).is(Items.COBWEB)) {
            return var1;
         }
      }

      return -1;
   }

   public BlockPos nextTrapPos(LivingEntity var1) {
      if (var1 != null && mc.level != null && mc.player != null) {
         AutoWebTrapModule.TrapPlan var2 = this.plan != null && this.plan.targetId.equals(var1.getUUID())
            ? this.plan
            : new AutoWebTrapModule.TrapPlan(-1L, var1, this.predictedColumns(var1), mc.player.tickCount, mc.player.tickCount + 8);
         AutoWebTrapModule.Placement var3 = this.findPlacement(var2);
         return var3 == null ? null : var3.placePos();
      } else {
         return null;
      }
   }

   private static double distanceToBoxSqr(Vec3 var0, AABB var1) {
      double var2 = Mth.clamp(var0.x, var1.minX, var1.maxX);
      double var4 = Mth.clamp(var0.y, var1.minY, var1.maxY);
      double var6 = Mth.clamp(var0.z, var1.minZ, var1.maxZ);
      return var0.distanceToSqr(var2, var4, var6);
   }

   private void updatePlanFromWorld(int var1) {
      if (this.plan != null) {
         for (BlockPos var3 : this.plan.positions()) {
            AutoWebTrapModule.PlanState var4 = this.plan.state(var3);
            if (this.confirmedWeb(var3)) {
               this.plan.setState(var3, AutoWebTrapModule.PlanState.CONFIRMED, var1);
            } else if (var4 == AutoWebTrapModule.PlanState.WAITING_SERVER && !this.pending.containsKey(var3)) {
               this.plan.setState(var3, AutoWebTrapModule.PlanState.REJECTED, var1);
            }
         }
      }
   }

   public boolean hasFeetWeb(LivingEntity var1) {
      if (var1 != null && mc.level != null) {
         AABB var2 = var1.getBoundingBox().deflate(1.0E-5);

         for (BlockPos var4 : BlockPos.betweenClosed(BlockPos.containing(var2.minX, var2.minY, var2.minZ), BlockPos.containing(var2.maxX, var2.maxY, var2.maxZ))) {
            if (this.confirmedWeb(var4)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void aimPreparedPlacement() {
      if (this.preparedPlacement != null && this.isValidTarget(this.target) && this.aimTick != mc.player.tickCount) {
         this.aimTick = mc.player.tickCount;
         RecoveredStClass var1 = RecoveredStClass.simulateLocalPlayer(1);
         Vec3 var2 = var1.pos.add(0.0, mc.player.getEyeHeight(), 0.0);
         RecoveredTdClass var3 = RecoveredTdClass.lookingAt(this.preparedPlacement.hit(), var2);
         Vector2f var4 = new Vector2f(var3.getYaw(), var3.getPitch());
         this.rotationReady = RecoveredEbClass.claim(this, var4);
      }
   }

   public Direction nextTrapFace(LivingEntity var1) {
      if (var1 != null && mc.level != null && mc.player != null) {
         AutoWebTrapModule.TrapPlan var2 = this.plan != null && this.plan.targetId.equals(var1.getUUID())
            ? this.plan
            : new AutoWebTrapModule.TrapPlan(-1L, var1, this.predictedColumns(var1), mc.player.tickCount, mc.player.tickCount + 8);
         AutoWebTrapModule.Placement var3 = this.findPlacement(var2);
         return var3 == null ? null : var3.hitResult().getDirection();
      } else {
         return null;
      }
   }

   public record Placement(BlockPos placePos, BlockPos supportPos, BlockHitResult hitResult, Vec3 hit) {
      public Placement {
      }

      private boolean sameFace(AutoWebTrapModule.Placement var1) {
         return var1 != null
            && this.placePos.equals(var1.placePos)
            && this.supportPos.equals(var1.supportPos)
            && this.hitResult.getDirection() == var1.hitResult.getDirection();
      }
   }

   public enum PlanState {
      PREPARED,
      TIMED_OUT,
      WAITING_SERVER,
      SKIPPED,
      PENDING,
      CONFIRMED,
      REJECTED;

      PlanState() {
      }
   }

   public static final class TrapPlan {
      private final List<BlockPos> columns;
      private final UUID targetId;
      private final Map<Long, Integer> stateTicks;
      private final List<BlockPos> positions;
      private final long id;
      private final int expiresTick;
      private final Map<Long, AutoWebTrapModule.PlanState> states = new LinkedHashMap<>();
      private final Vec3 targetOrigin;

      private void setState(BlockPos var1, AutoWebTrapModule.PlanState var2, int var3) {
         this.states.put(var1.asLong(), var2);
         this.stateTicks.put(var1.asLong(), var3);
      }

      private List<BlockPos> positions() {
         return this.positions;
      }

      private int stateTick(BlockPos var1) {
         return this.stateTicks.getOrDefault(var1.asLong(), 0);
      }

      private AutoWebTrapModule.PlanState state(BlockPos var1) {
         return this.states.getOrDefault(var1.asLong(), AutoWebTrapModule.PlanState.PENDING);
      }

      private TrapPlan(long var1, LivingEntity var3, List<BlockPos> var4, int var5, int var6) {
         this.stateTicks = new LinkedHashMap<>();
         this.id = var1;
         this.targetId = var3.getUUID();
         this.targetOrigin = var3.position();
         this.columns = List.copyOf(var4);
         this.expiresTick = var6;
         LinkedHashSet var7 = new LinkedHashSet();

         for (BlockPos var9 : var4) {
            var7.add(var9.immutable());
         }

         this.positions = List.copyOf(var7);

         for (BlockPos var11 : this.positions) {
            this.states.put(var11.asLong(), AutoWebTrapModule.PlanState.PENDING);
            this.stateTicks.put(var11.asLong(), var5);
         }
      }

      private boolean waitingForServer() {
         return this.states.containsValue(AutoWebTrapModule.PlanState.WAITING_SERVER);
      }

      private boolean matches(LivingEntity var1, int var2) {
         return this.targetId.equals(var1.getUUID()) && var2 <= this.expiresTick && this.targetOrigin.distanceToSqr(var1.position()) <= 0.25;
      }

      private boolean hasPending() {
         for (AutoWebTrapModule.PlanState var2 : this.states.values()) {
            if (var2 == AutoWebTrapModule.PlanState.PENDING
               || var2 == AutoWebTrapModule.PlanState.PREPARED
               || var2 == AutoWebTrapModule.PlanState.WAITING_SERVER
               || var2 == AutoWebTrapModule.PlanState.REJECTED) {
               return true;
            }
         }

         return false;
      }
   }
}
