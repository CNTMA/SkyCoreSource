package ru.skycore.module.combat;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredJrClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredSoClass;
import ru.skycore.recovered.RecoveredSpClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredTbClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.NumberSetting;

public final class TargetPearlModule extends Module implements RecoveredRaClass {
   private static final double THROW_SPEED = 1.5;
   private static final int PENDING_FORECAST_GRACE_TICKS = 4;
   private int pendingForecastGraceTicks;
   private static final double AIR_DRAG = 0.99;
   private TargetPearlModule.ThrowSolution pendingSolution;
   private final Deque<TargetPearlModule.MotionSample> motionHistory;
   private final Map<Integer, Integer> recentThrowers;
   private UUID diagnosticPearlUuid;
   private static final double LOCKED_LANDING_RECALC_DELTA = 1.35;
   private static final int MOVEMENT_STOP_TICKS = 2;
   private final Map<Integer, Integer> pearlOwnerById;
   private boolean awaitingThrow;
   private Vec3 diagnosticExpectedLanding;
   public static final TargetPearlModule INSTANCE = new TargetPearlModule();
   private double cachedConfidence;
   private Vec2 server;
   private static final int MAX_ROTATION_WAIT_TICKS = 10;
   private long lastThrowTime;
   private final BooleanSetting onlyTarget = new BooleanSetting("Target Only", false);
   private static final int MAX_SIM_TICKS = 220;
   private int adaptiveSamples;
   private static final int MAX_EARLY_GAP_TICKS = 8;
   private int solutionRecalcTicks;
   private int diagnosticAge;
   private boolean isThrowing;
   private static final float ROTATION_SPEED = 360.0F;
   private float pendingYaw;
   private final NumberSetting distance = new NumberSetting("Min Distance", 10.0, 8.0, 20.0, 1.0);
   private static final int MAX_LATE_GAP_TICKS = 12;
   private int movementStopTicks;
   private static final int ROTATION_PRIORITY = 60;
   private static final int SOLUTION_RECALC_INTERVAL_TICKS = 2;
   private int rotationWaitTicks;
   private static final float ROTATION_EPSILON = 3.0F;
   private static final double WATER_DRAG = 0.8;
   private static final long TARGET_MEMORY_DURATION_MS = 10000L;
   private long rememberedTargetTime;
   private static final int REQUIRED_STABLE_SAMPLES = 2;
   private final Map<UUID, TargetPearlModule.LandingStability> landingStability;
   private RecoveredJrClass.Forecast cachedForecast;
   private static final int SERVER_ROTATION_STABLE_TICKS = 1;
   private int rotationReadyTicks;
   private static final double RECOMPUTE_LANDING_DELTA = 0.75;
   private float pendingPitch;
   private Vec3 lockedLanding;
   private long lastPearlScan;
   private ThrownEnderpearl targetPearl;
   public Entity rememberedTarget;
   private Vec3 cachedLanding;
   private static final long THROW_COOLDOWN_MS = 2000L;
   private boolean pearlRequested;
   private UUID trackedPearlUuid;
   private static final int IDEAL_FOLLOW_DELAY_TICKS = 2;
   private static final double STABILITY_TOLERANCE = 0.85;
   private Vec3 adaptiveBias;
   private final Map<Integer, Double> pearlOwnerConfidence;
   private static final double GRAVITY = 0.03;
   private static final int PEARL_SCAN_INTERVAL_MS = 25;

   private void updateDiagnostics() {
      if (this.diagnosticExpectedLanding != null) {
         if (this.diagnosticPearlUuid == null) {
            ThrownEnderpearl var1 = null;
            int var2 = Integer.MAX_VALUE;

            for (Entity var4 : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(8.0), var0 -> var0 instanceof ThrownEnderpearl)) {
               if (var4 instanceof ThrownEnderpearl var5) {
                  Entity var6 = var5.getOwner();
                  if (var6 != null && this.isSameEntity(var6, mc.player) && var5.tickCount < var2) {
                     var1 = var5;
                     var2 = var5.tickCount;
                  }
               }
            }

            if (var1 != null && var1.tickCount <= 4) {
               this.diagnosticPearlUuid = var1.getUUID();
            }
         }

         this.diagnosticAge++;
         if (this.diagnosticPearlUuid != null) {
            RecoveredJrClass.Forecast var10 = RecoveredJrClass.INSTANCE.forecast(this.diagnosticPearlUuid);
            if (var10 != null && var10.blockImpact() && !var10.unknownTerrain()) {
               if (var10.missing() || var10.remainingTicks() <= 1 || this.diagnosticAge > 24) {
                  Vec3 var11 = var10.landing().subtract(this.diagnosticExpectedLanding);
                  this.updateAdaptiveBias(var11);
                  this.clearDiagnostics();
               }

               return;
            }
         }

         if (this.diagnosticAge > 30) {
            this.clearDiagnostics();
         }
      }
   }

   private double minimumPendingConfidence() {
      return this.onlyTarget.get() ? 0.44 : 0.4;
   }

   private Entity findBestRecentThrower(double var1, double var3, double var5, int var7) {
      Entity var8 = null;
      double var9 = 20.25;

      for (Entry var12 : this.recentThrowers.entrySet()) {
         if ((Integer)var12.getValue() >= var7) {
            Entity var13 = mc.level.getEntity((Integer)var12.getKey());
            if (var13 instanceof Player && var13 != mc.player) {
               double var14 = Math.min(var13.getEyePosition().distanceToSqr(var1, var3, var5), var13.position().distanceToSqr(var1, var3, var5));
               if (var14 < var9) {
                  var9 = var14;
                  var8 = var13;
               }
            }
         }
      }

      return var8;
   }

   private boolean check() {
      return this.isEnabled() && this.isThrowing && this.server != null;
   }

   private TargetPearlModule.PearlCandidate findBestPearl() {
      List<Entity> var1 = mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(130.0), var0 -> var0 instanceof ThrownEnderpearl);
      double var2 = this.distance.get();
      LivingEntity var4 = this.onlyTarget.get() ? this.resolveAuraTarget() : null;
      if (this.onlyTarget.get() && var4 == null) {
         return null;
      }

      TargetPearlModule.PearlCandidate var5 = null;
      double var6 = Double.MAX_VALUE;

      for (Object recoveredElement189 : var1) {
         Entity var9 = (Entity)recoveredElement189;
         if (var9 instanceof ThrownEnderpearl var10 && var10.isAlive()) {
            this.assignPearlOwner(var10);
            Entity var11 = this.getPearlShooter(var10);
            if (var11 instanceof Player var12 && !this.isSameEntity(var11, mc.player) && !RecoveredUeClass.INSTANCE.isFriend(var12.getGameProfile().name())) {
               double var13 = this.getOwnerConfidence(var10);
               if (!this.onlyTarget.get() || this.isSameEntity(var11, var4) && !(var13 < 0.7)) {
                  RecoveredJrClass.Forecast var15 = RecoveredJrClass.INSTANCE.forecast(var10.getUUID());
                  if (var15 != null && var15.blockImpact() && !var15.unknownTerrain()) {
                     Vec3 var16 = var15.landing();
                     double var17 = mc.player.position().distanceTo(var16);
                     if (!(var17 < var2) && !(var17 > 120.0)) {
                        double var19 = this.computeForecastConfidence(var15, var10) * var13;
                        TargetPearlModule.LandingStability var21 = this.landingStability
                           .computeIfAbsent(var10.getUUID(), var0 -> new TargetPearlModule.LandingStability());
                        var21.update(var16);
                        if (var21.lastDelta > 0.85) {
                           var19 *= 0.65;
                        }

                        if (!(var19 < 0.48)) {
                           double var22 = var17 + (1.0 - var19) * 30.0;
                           if (this.onlyTarget.get()) {
                              var22 -= var19 * 8.0;
                           }

                           if (var22 < var6) {
                              var6 = var22;
                              var5 = new TargetPearlModule.PearlCandidate(var10, var15, var16, var19);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   private void onMoveInput(MovementInputEvent var1) {
      if (this.isEnabled() && var1 != null && mc.player != null && mc.level != null && !mc.player.isFallFlying()) {
         if (this.movementStopTicks > 0 || this.pearlRequested) {
            var1.setMoveVector(Vec2.ZERO);
            var1.setKeyPresses(new Input(false, false, false, false, false, false, var1.keyPresses().sprint()));
         } else if (this.check()) {
            RecoveredSoClass.fixMovement(var1, this.server.x);
         }
      }
   }

   private static TargetPearlModule.ThrowSolution chooseBetter(TargetPearlModule.ThrowSolution var0, TargetPearlModule.ThrowSolution var1) {
      if (var0 == null) {
         return var1;
      } else if (var1 == null) {
         return var0;
      } else {
         double var2 = Math.abs(var0.error - var1.error);
         if (var2 > 0.08) {
            return var0.error < var1.error ? var0 : var1;
         } else if (Math.abs(var0.score - var1.score) > 1.0E-6) {
            return var0.score < var1.score ? var0 : var1;
         } else {
            return var0.ticks <= var1.ticks ? var0 : var1;
         }
      }
   }

   private boolean loadedSegment(Vec3 var1, Vec3 var2) {
      if (isFinite(var1) && isFinite(var2)) {
         double var3 = var1.distanceTo(var2);
         int var5 = Math.max(1, (int)Math.ceil(var3 / 8.0));

         for (int var6 = 0; var6 <= var5; var6++) {
            double var7 = (double)var6 / var5;
            Vec3 var9 = var1.lerp(var2, var7);
            BlockPos var10 = BlockPos.containing(var9);
            if (!mc.level.hasChunk(var10.getX() >> 4, var10.getZ() >> 4)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private double getOwnerConfidence(ThrownEnderpearl var1) {
      Entity var2 = var1.getOwner();
      return var2 != null && var2.isAlive() ? 1.0 : this.pearlOwnerConfidence.getOrDefault(var1.getId(), 0.35);
   }

   private boolean hasNearbyCollision(Vec3 var1, double var2) {
      BlockPos var4 = BlockPos.containing(var1);

      for (int var5 = -1; var5 <= 1; var5++) {
         for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
               BlockPos var8 = var4.offset(var5, var6, var7);
               if (!mc.level.getBlockState(var8).getCollisionShape(mc.level, var8).isEmpty()) {
                  Vec3 var9 = new Vec3(var8.getX() + 0.5, var8.getY() + 0.5, var8.getZ() + 0.5);
                  if (var9.distanceTo(var1) <= 0.866 + var2) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static float angleDelta(float var0, float var1) {
      return Math.abs(Mth.wrapDegrees(var0 - var1));
   }

   private Entity getPearlShooter(ThrownEnderpearl var1) {
      this.assignPearlOwner(var1);
      Entity var2 = var1.getOwner();
      if (var2 != null && var2.isAlive()) {
         return var2;
      }

      Integer var3 = this.pearlOwnerById.get(var1.getId());
      return var3 != null && mc.level != null ? mc.level.getEntity(var3) : null;
   }

   private TargetPearlModule.TrajectoryResult simulateOwnTrajectory(float var1, float var2, int var3) {
      Vec3 var4 = this.projectedThrowOrigin(var3, var1);
      Vec3 var5 = this.getThrowMotion(var1, var2, var3);
      boolean var6 = this.isWaterAt(var4);
      byte var7 = 0;

      for (int var8 = 0; var8 < 220; var8++) {
         Vec3 var9 = var4.add(var5);
         if (!this.loadedSegment(var4, var9)) {
            return new TargetPearlModule.TrajectoryResult(var9, var8 + 1, false, true, var7 != 0);
         }

         BlockHitResult var10 = mc.level.clip(new ClipContext(var4, var9, Block.COLLIDER, Fluid.NONE, mc.player));
         if (var10.getType() == Type.BLOCK) {
            Vec3 var11 = var10.getLocation();
            return new TargetPearlModule.TrajectoryResult(var11, var8 + 1, true, false, var7 != 0);
         }

         if (var9.y < mc.level.getMinY() - 5) {
            return new TargetPearlModule.TrajectoryResult(var9, var8 + 1, false, false, var7 != 0);
         }

         if (var7 == 0 && this.hasNearbyCollision(var9, 0.18)) {
            var7 = 1;
         }

         var6 = this.isWaterAt(var9);
         var5 = var5.scale(var6 ? 0.8 : 0.99).add(0.0, -0.03, 0.0);
         var4 = var9;
      }

      return null;
   }

   private void tryThrow() {
      if (System.currentTimeMillis() - this.lastThrowTime >= 2000L && this.canThrow()) {
         this.updateTargetPearl();
         if (this.cachedLanding != null && !(this.cachedConfidence < this.minimumConfidenceForThrow())) {
            TargetPearlModule.ThrowSolution var1 = this.solveThrow(this.cachedLanding, this.cachedForecast, true);
            if (var1 != null) {
               this.pendingSolution = var1;
               this.pendingYaw = var1.yaw;
               this.pendingPitch = var1.pitch;
               this.isThrowing = true;
               this.server = new Vec2(this.pendingYaw, this.pendingPitch);
               this.awaitingThrow = true;
               this.rotationWaitTicks = 0;
               this.rotationReadyTicks = 0;
               this.applyThrowRotation(this.pendingYaw, this.pendingPitch);
            }
         }
      }
   }

   public boolean isManagingRotation() {
      return this.isEnabled() && (this.awaitingThrow || this.isThrowing);
   }

   public static boolean isRotationActive() {
      return SkycoreClient.modules().get(TargetPearlModule.class).map(TargetPearlModule::isManagingRotation).orElse(false);
   }

   private void finishThrowAndReleaseLook() {
      this.awaitingThrow = false;
      this.pearlRequested = false;
      this.isThrowing = false;
      this.server = null;
      this.rotationWaitTicks = 0;
      this.rotationReadyTicks = 0;
      this.pendingSolution = null;
      this.releaseLookAfterThrow();
   }

   @Override
   public void onDisable() {
      this.awaitingThrow = false;
      this.pearlRequested = false;
      this.movementStopTicks = 0;
      this.isThrowing = false;
      this.targetPearl = null;
      this.trackedPearlUuid = null;
      this.cachedLanding = null;
      this.cachedForecast = null;
      this.cachedConfidence = 0.0;
      this.server = null;
      this.pendingSolution = null;
      this.rememberedTarget = null;
      this.rememberedTargetTime = 0L;
      this.rotationWaitTicks = 0;
      this.rotationReadyTicks = 0;
      this.pearlOwnerById.clear();
      this.pearlOwnerConfidence.clear();
      this.recentThrowers.clear();
      this.landingStability.clear();
      this.motionHistory.clear();
      this.clearDiagnostics();
      this.adaptiveBias = Vec3.ZERO;
      this.adaptiveSamples = 0;
      if (RecoveredTeClass.INSTANCE != null) {
         RecoveredTeClass.INSTANCE.stopRotationIfPriority(60);
      }

      RecoveredTbClass.setActive(false);
      super.onDisable();
   }

   private void clearDiagnostics() {
      this.diagnosticPearlUuid = null;
      this.diagnosticExpectedLanding = null;
      this.diagnosticAge = 0;
   }

   private Vec3 projectedThrowOrigin(int var1, float var2) {
      Vec3 var3 = mc.player.position();
      Vec3 var4 = mc.player.getDeltaMovement();
      Vec3 var5 = this.estimateRecentAcceleration();

      for (int var6 = 0; var6 < var1; var6++) {
         var3 = var3.add(var4);
         if (mc.player.isFallFlying()) {
            var4 = var4.add(var5.scale(0.72)).scale(0.99);
         } else {
            var4 = new Vec3(var4.x * 0.91, var4.y, var4.z * 0.91);
         }
      }

      float var16 = (float)Math.toRadians(var2);
      double var7 = var3.x - Mth.cos(var16) * 0.16;
      double var9 = var3.y + mc.player.getEyeHeight(mc.player.getPose()) - 0.1;
      double var11 = var3.z - Mth.sin(var16) * 0.16;
      return new Vec3(var7, var9, var11);
   }

   private Entity findNearestThrower(double var1, double var3, double var5, double var7) {
      Player var9 = null;
      double var10 = var7 * var7;

      for (Player var13 : mc.level.players()) {
         if (var13 != mc.player) {
            double var14 = var13.getEyePosition().distanceToSqr(var1, var3, var5);
            double var16 = var13.position().distanceToSqr(var1, var3, var5);
            double var18 = Math.min(var14, var16);
            if (var18 < var10) {
               var10 = var18;
               var9 = var13;
            }
         }
      }

      return var9;
   }

   private void cleanupPearlTracking() {
      if (mc.player != null && mc.level != null) {
         int var1 = mc.player.tickCount;
         this.recentThrowers.entrySet().removeIf(var1xx -> var1xx.getValue() < var1);
         this.pearlOwnerById.entrySet().removeIf(var0 -> mc.level.getEntity(var0.getKey()) == null);
         this.pearlOwnerConfidence.keySet().removeIf(var0 -> mc.level.getEntity(var0) == null);
         this.landingStability.entrySet().removeIf(var0 -> {
            RecoveredJrClass.Forecast var1x = RecoveredJrClass.INSTANCE.forecast(var0.getKey());
            return var1x == null;
         });
      }
   }

   private TargetPearlModule() {
      super("Target Pearl", "Throws a pearl toward the target's pearl landing position", Category.COMBAT);
      this.pearlOwnerById = new HashMap<>();
      this.pearlOwnerConfidence = new HashMap<>();
      this.recentThrowers = new HashMap<>();
      this.landingStability = new HashMap<>();
      this.motionHistory = new ArrayDeque<>(20);
      this.adaptiveBias = Vec3.ZERO;
      this.addSettings(this.onlyTarget, this.distance);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMoveInput);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
   }

   private boolean canThrow() {
      return !mc.player.getCooldowns().isOnCooldown(Items.ENDER_PEARL.getDefaultInstance()) && RecoveredQxClass.getItemSlot(Items.ENDER_PEARL) != -1;
   }

   private boolean isSameEntity(Entity var1, Entity var2) {
      return var1 != null && var2 != null && (var1 == var2 || var1.getId() == var2.getId() || var1.getUUID().equals(var2.getUUID()));
   }

   private Vec3 projectPlayerMotion(int var1) {
      Vec3 var2 = mc.player.getDeltaMovement();
      if (var1 <= 0) {
         return var2;
      }

      Vec3 var3 = this.estimateRecentAcceleration();

      for (int var4 = 0; var4 < var1; var4++) {
         if (mc.player.isFallFlying()) {
            var2 = var2.add(var3.scale(0.72)).scale(0.99);
         } else {
            var2 = new Vec3(var2.x * 0.91, var2.y, var2.z * 0.91);
         }
      }

      return var2;
   }

   private void cancelPendingThrow() {
      this.awaitingThrow = false;
      this.pearlRequested = false;
      this.movementStopTicks = 0;
      this.isThrowing = false;
      this.server = null;
      this.rotationWaitTicks = 0;
      this.rotationReadyTicks = 0;
      this.pendingSolution = null;
      this.releaseLookAfterThrow();
   }

   private Vec3 estimateRecentAcceleration() {
      if (this.motionHistory.size() < 3) {
         return Vec3.ZERO;
      }

      TargetPearlModule.MotionSample[] var1 = this.motionHistory.toArray(new TargetPearlModule.MotionSample[0]);
      int var2 = Math.max(1, var1.length - 6);
      Vec3 var3 = Vec3.ZERO;
      int var4 = 0;

      for (int var5 = var2; var5 < var1.length; var5++) {
         TargetPearlModule.MotionSample var6 = var1[var5 - 1];
         TargetPearlModule.MotionSample var7 = var1[var5];
         if (var6.gliding && var7.gliding) {
            Vec3 var8 = var7.velocity.subtract(var6.velocity);
            if (!(var8.length() > 0.65)) {
               var3 = var3.add(var8);
               var4++;
            }
         }
      }

      if (var4 == 0) {
         return Vec3.ZERO;
      }

      Vec3 var13 = var3.scale(1.0 / var4);
      double var14 = 0.18;
      double var15 = var13.length();
      return var15 > var14 ? var13.scale(var14 / var15) : var13;
   }

   private void onPacket(PacketEventBe var1) {
      if (this.isEnabled() && mc.level != null) {
         Packet var2 = var1.getPacket();
         int var3 = mc.player != null ? mc.player.tickCount : 0;
         if (var2 instanceof ClientboundAnimatePacket var4 && var4.getAction() == 0) {
            this.recentThrowers.put(var4.getId(), var3 + 12);
         } else if (var2 instanceof ClientboundAddEntityPacket var11 && var11.getType() == EntityTypes.ENDER_PEARL) {
            int var5 = var11.getData();
            if (var5 != 0) {
               this.pearlOwnerById.put(var11.getId(), var5);
               this.pearlOwnerConfidence.put(var11.getId(), 1.0);
            } else {
               Entity var6 = this.findBestRecentThrower(var11.getX(), var11.getY(), var11.getZ(), var3);
               if (var6 != null) {
                  this.pearlOwnerById.put(var11.getId(), var6.getId());
                  this.pearlOwnerConfidence.put(var11.getId(), 0.82);
               } else {
                  Entity var7 = this.findNearestThrower(var11.getX(), var11.getY(), var11.getZ(), 3.25);
                  if (var7 != null) {
                     this.pearlOwnerById.put(var11.getId(), var7.getId());
                     this.pearlOwnerConfidence.put(var11.getId(), 0.45);
                  }
               }
            }
         }
      }
   }

   private void updateTargetPearl() {
      this.cleanupPearlTracking();
      long var1 = System.currentTimeMillis();
      if (var1 - this.lastPearlScan < 25L && this.trackedPearlUuid != null && this.cachedLanding != null) {
         this.refreshTrackedForecast(false);
      } else {
         this.lastPearlScan = var1;
         this.cachedLanding = null;
         this.cachedForecast = null;
         this.cachedConfidence = 0.0;
         TargetPearlModule.PearlCandidate var3 = this.findBestPearl();
         if (var3 == null) {
            if (this.trackedPearlUuid != null) {
               this.refreshTrackedForecast(false);
            }
         } else {
            this.targetPearl = var3.pearl;
            this.trackedPearlUuid = var3.pearl.getUUID();
            this.cachedForecast = var3.forecast;
            this.cachedLanding = var3.landing;
            this.cachedConfidence = var3.confidence;
         }
      }
   }

   private boolean isWaterAt(Vec3 var1) {
      return mc.level.getFluidState(BlockPos.containing(var1)).is(FluidTags.WATER);
   }

   private double computeForecastConfidence(RecoveredJrClass.Forecast var1, ThrownEnderpearl var2) {
      if (var1 != null && var1.blockImpact() && !var1.unknownTerrain()) {
         double var3 = 1.0;
         if (var1.uncertain()) {
            var3 *= 0.82;
         }

         if (var1.missing()) {
            var3 *= 0.84;
         }

         if (var1.remainingTicks() > 100) {
            var3 *= 0.88;
         }

         if (var2 != null) {
            Vec3 var5 = var2.getDeltaMovement();
            if (!isFinite(var5) || var5.lengthSqr() < 1.0E-6) {
               var3 *= 0.7;
            }
         }

         return Mth.clamp(var3, 0.0, 1.0);
      } else {
         return 0.0;
      }
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }

   private boolean isValidLanding(Vec3 var1) {
      if (var1 != null && isFinite(var1)) {
         BlockPos var2 = BlockPos.containing(var1);
         if (!mc.level.hasChunk(var2.getX() >> 4, var2.getZ() >> 4)) {
            return false;
         }

         for (int var3 = 0; var3 <= 4; var3++) {
            BlockPos var4 = var2.below(var3);
            if (!mc.level.getBlockState(var4).getCollisionShape(mc.level, var4).isEmpty()) {
               return true;
            }
         }

         return var1.y <= mc.level.getMinY() + 2.0;
      } else {
         return false;
      }
   }

   private boolean applyThrowRotation(float var1, float var2) {
      float var3 = Mth.clamp(var2, -90.0F, 90.0F);
      RecoveredTdClass var4 = new RecoveredTdClass(var1, var3);
      return !RecoveredTeClass.updateSourceSnap(var4, 60, Integer.MAX_VALUE)
         ? false
         : new RecoveredTdClass(RecoveredSsClass.getServerYaw(), RecoveredSsClass.getServerPitch()).getDelta(var4) <= 3.0F;
   }

   private static float yawTo(Vec3 var0, Vec3 var1) {
      double var2 = var1.x - var0.x;
      double var4 = var1.z - var0.z;
      return (float)Math.toDegrees(Math.atan2(var4, var2)) - 90.0F;
   }

   private TargetPearlModule.ThrowSolution evaluateSolution(Vec3 var1, float var2, float var3, int var4, double var5, boolean var7, boolean var8) {
      TargetPearlModule.TrajectoryResult var9 = this.simulateOwnTrajectory(var2, var3, var7 ? this.estimatedReleaseDelayTicks() : 0);
      if (var9 != null && !var9.unknownTerrain && var9.blockImpact) {
         double var10 = var9.impact.distanceTo(var1);
         if (var10 > var5 * 1.75) {
            return null;
         }

         int var12 = 0;
         double var13 = 0.0;
         if (var4 >= 0) {
            int var15 = var4 + 2;
            var12 = var9.ticks - var15;
            if (var4 <= 3 && var9.ticks - var4 > 12) {
               return null;
            }

            var13 = Math.abs(var12) * 0.018;
            if (var12 < -3) {
               var13 += Math.abs(var12 + 3) * 0.035;
            }
         }

         double var20 = var10 * 10.0 + var13;
         var20 += var9.nearObstacle ? 0.45 : 0.0;
         var20 += var8 ? 0.05 : 0.0;
         var20 += var9.ticks * 8.0E-4;
         return new TargetPearlModule.ThrowSolution(var2, Mth.clamp(var3, -90.0F, 90.0F), var9.impact, var10, var9.ticks, var12, var20, var8);
      } else {
         return null;
      }
   }

   private void releaseLookAfterThrow() {
      if (mc.player == null) {
         if (RecoveredTeClass.INSTANCE != null) {
            RecoveredTeClass.INSTANCE.stopRotationIfPriority(60);
         }
      } else {
         float var1 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreeYaw() : mc.player.getYRot();
         float var2 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreePitch() : mc.player.getXRot();
         mc.player.setYRot(var1);
         mc.player.setXRot(var2);
         mc.player.yHeadRot = var1;
         mc.player.yBodyRot = var1;
         if (RecoveredTeClass.INSTANCE != null) {
            RecoveredTeClass.INSTANCE.stopRotationIfPriority(60);
         }

         RecoveredTbClass.setActive(false);
         RecoveredTbClass.setFreeYaw(var1);
         RecoveredTbClass.setFreePitch(var2);
      }
   }

   private Vec3 getThrowMotion(float var1, float var2, int var3) {
      float var4 = (float)Math.toRadians(var1);
      float var5 = (float)Math.toRadians(var2);
      Vec3 var6 = new Vec3(-Mth.sin(var4) * Mth.cos(var5) * 1.5, -Mth.sin(var5) * 1.5, Mth.cos(var4) * Mth.cos(var5) * 1.5);
      Vec3 var7 = this.projectPlayerMotion(var3);
      double var8 = mc.player.onGround() && !mc.player.isFallFlying() ? 0.0 : var7.y;
      return var6.add(var7.x, var8, var7.z);
   }

   private TargetPearlModule.ThrowSolution searchArc(Vec3 var1, float var2, boolean var3, int var4, double var5, boolean var7) {
      Vec3 var8 = this.projectedThrowOrigin(var7 ? this.estimatedReleaseDelayTicks() : 0, var2);
      double var9 = var8.distanceTo(var1);
      float var11 = var3 ? -88.0F : -30.0F;
      float var12 = var3 ? -30.0F : 75.0F;
      float var13 = var3 ? 2.5F : (var9 > 70.0 ? 2.0F : 1.5F);
      TargetPearlModule.ThrowSolution var14 = null;

      for (float var15 = var11; var15 <= var12 + 0.001F; var15 += var13) {
         TargetPearlModule.ThrowSolution var16 = this.evaluateSolution(var1, var2, var15, var4, var5, var7, var3);
         var14 = chooseBetter(var14, var16);
      }

      if (var14 == null) {
         return null;
      }

      float var28 = var9 > 80.0 ? 1.5F : (var9 > 45.0 ? 1.0F : 0.75F);
      float var29 = 0.25F;
      float var17 = var3 ? 2.5F : 2.0F;
      float var18 = 0.2F;
      TargetPearlModule.ThrowSolution var19 = var14;

      for (float var20 = -var28; var20 <= var28 + 0.001F; var20 += var29) {
         float var21 = var2 + var20;

         for (float var22 = -var17; var22 <= var17 + 0.001F; var22 += var18) {
            float var23 = Mth.clamp(var14.pitch + var22, -89.0F, 89.0F);
            TargetPearlModule.ThrowSolution var24 = this.evaluateSolution(var1, var21, var23, var4, var5, var7, var3);
            var19 = chooseBetter(var19, var24);
         }
      }

      return var19;
   }

   private void processPendingThrow() {
      if (this.canThrow() && this.trackedPearlUuid != null) {
         this.refreshTrackedForecast(true);
         int var1 = this.cachedLanding != null && this.cachedConfidence >= this.minimumPendingConfidence() ? 1 : 0;
         if (var1 == 0) {
            this.pendingForecastGraceTicks++;
            if (this.pendingForecastGraceTicks > 4 || this.pendingSolution == null) {
               this.cancelPendingThrow();
               return;
            }
         } else {
            this.pendingForecastGraceTicks = 0;
         }

         this.solutionRecalcTicks++;
         if (var1 != 0) {
            double var2 = this.lockedLanding == null ? Double.MAX_VALUE : this.cachedLanding.distanceTo(this.lockedLanding);
            int var4 = this.pendingSolution == null || var2 > 1.35 || this.solutionRecalcTicks >= 2 && this.rotationReadyTicks == 0 ? 1 : 0;
            if (var4 != 0) {
               TargetPearlModule.ThrowSolution var5 = this.solveThrow(this.cachedLanding, this.cachedForecast, true);
               if (var5 == null) {
                  if (this.pendingSolution == null) {
                     this.cancelPendingThrow();
                     return;
                  }
               } else {
                  int var6 = this.pendingSolution != null
                        && !(angleDelta(var5.yaw, this.pendingYaw) > 2.75F)
                        && !(Math.abs(var5.pitch - this.pendingPitch) > 2.75F)
                        && !(var5.impact.distanceTo(this.pendingSolution.impact) > 0.75)
                     ? 0
                     : 1;
                  if (var6 != 0) {
                     this.pendingSolution = var5;
                     this.pendingYaw = var5.yaw;
                     this.pendingPitch = var5.pitch;
                     this.server = new Vec2(this.pendingYaw, this.pendingPitch);
                     this.rotationReadyTicks = 0;
                  }

                  this.lockedLanding = this.cachedLanding;
                  this.solutionRecalcTicks = 0;
               }
            }
         }

         boolean var7 = this.applyThrowRotation(this.pendingYaw, this.pendingPitch);
         if (!var7) {
            this.rotationReadyTicks = 0;
            this.rotationWaitTicks++;
            if (this.rotationWaitTicks < 10) {
               return;
            }
         } else {
            this.rotationReadyTicks++;
            if (this.rotationReadyTicks < 1) {
               return;
            }
         }

         this.rotationWaitTicks = 0;
         boolean var3 = mc.player.isFallFlying();
         if (!this.pearlRequested) {
            this.pearlRequested = true;
            if (!var3) {
               this.movementStopTicks = 2;
               return;
            }
         }

         if (var3 || !RecoveredSpClass.hasPlayerMovement()) {
            this.refreshTrackedForecast(true);
            if (this.cachedLanding != null
               && this.cachedConfidence >= this.minimumPendingConfidence()
               && this.lockedLanding != null
               && this.cachedLanding.distanceTo(this.lockedLanding) > 1.35) {
               TargetPearlModule.ThrowSolution var8 = this.solveThrow(this.cachedLanding, this.cachedForecast, false);
               if (var8 != null && (angleDelta(var8.yaw, this.pendingYaw) > 3.25F || Math.abs(var8.pitch - this.pendingPitch) > 3.25F)) {
                  this.pendingSolution = var8;
                  this.pendingYaw = var8.yaw;
                  this.pendingPitch = var8.pitch;
                  this.server = new Vec2(this.pendingYaw, this.pendingPitch);
                  this.lockedLanding = this.cachedLanding;
                  this.pearlRequested = false;
                  this.rotationReadyTicks = 0;
                  return;
               }
            }

            if (!mc.player.getCooldowns().isOnCooldown(Items.ENDER_PEARL.getDefaultInstance()) && RecoveredQxClass.getItemSlot(Items.ENDER_PEARL) != -1) {
               this.diagnosticExpectedLanding = this.pendingSolution != null ? this.pendingSolution.impact : this.cachedLanding;
               this.diagnosticPearlUuid = null;
               this.diagnosticAge = 0;
               RecoveredQxClass.inventorySwapClick(Items.ENDER_PEARL);
               this.lastThrowTime = System.currentTimeMillis();
               this.finishThrowAndReleaseLook();
            } else {
               this.cancelPendingThrow();
            }
         }
      } else {
         this.cancelPendingThrow();
      }
   }

   private void updateAdaptiveBias(Vec3 var1) {
      if (isFinite(var1) && !(var1.length() > 8.0)) {
         double var2 = this.adaptiveSamples < 5 ? 0.22 : 0.1;
         Vec3 var4 = this.adaptiveBias.scale(1.0 - var2).add(var1.scale(var2));
         this.adaptiveBias = new Vec3(Mth.clamp(var4.x, -1.25, 1.25), Mth.clamp(var4.y, -0.75, 0.75), Mth.clamp(var4.z, -1.25, 1.25));
         this.adaptiveSamples++;
      }
   }

   private TargetPearlModule.ThrowSolution solveThrow(Vec3 var1, RecoveredJrClass.Forecast var2, boolean var3) {
      if (var1 != null && mc.player != null && mc.level != null) {
         Vec3 var4 = var1.subtract(this.adaptiveBias.scale(0.35));
         Vec3 var5 = this.projectedThrowOrigin(var3 ? this.estimatedReleaseDelayTicks() : 0, 0.0F);
         double var6 = var5.distanceTo(var4);
         double var8 = this.allowedError(var6, var4.y - var5.y);
         float var10 = yawTo(var5, var4);
         int var11 = var2 != null ? var2.remainingTicks() : -1;
         TargetPearlModule.ThrowSolution var12 = this.searchArc(var4, var10, false, var11, var8, var3);
         TargetPearlModule.ThrowSolution var13 = null;
         if (var12 == null || var12.error > Math.max(0.55, var8 * 0.72)) {
            var13 = this.searchArc(var4, var10, true, var11, var8, var3);
         }

         TargetPearlModule.ThrowSolution var14 = chooseBetter(var12, var13);
         if (var14 != null && !(var14.error > var8)) {
            return var11 >= 0 && var11 <= 3 && var14.ticks - var11 > 12 ? null : var14;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private double allowedError(double var1, double var3) {
      double var5;
      if (var1 <= 30.0) {
         var5 = 0.8;
      } else if (var1 <= 60.0) {
         var5 = 1.15;
      } else if (var1 <= 90.0) {
         var5 = 1.55;
      } else {
         var5 = 2.1;
      }

      if (Math.abs(var3) > 12.0) {
         var5 += 0.25;
      }

      return var5;
   }

   private void recordMotionSample() {
      Vec3 var1 = mc.player.getDeltaMovement();
      if (isFinite(var1)) {
         if (this.motionHistory.size() >= 20) {
            this.motionHistory.removeFirst();
         }

         this.motionHistory.addLast(new TargetPearlModule.MotionSample(var1, mc.player.isFallFlying()));
      }
   }

   private LivingEntity resolveAuraTarget() {
      long var1 = System.currentTimeMillis();
      LivingEntity var3 = SkycoreClient.modules().get(AttackAuraModule.class).map(AttackAuraModule::currentTarget).orElse(null);
      if (var3 != null && var3.isAlive() && !var3.isRemoved()) {
         this.rememberedTarget = var3;
         this.rememberedTargetTime = var1;
         return var3;
      }

      if (this.rememberedTarget != null) {
         if (!this.rememberedTarget.isAlive() || this.rememberedTarget.isRemoved()) {
            this.rememberedTarget = null;
            this.rememberedTargetTime = 0L;
            return null;
         }

         if (var1 - this.rememberedTargetTime < 10000L) {
            return (LivingEntity)this.rememberedTarget;
         }

         this.rememberedTarget = null;
         this.rememberedTargetTime = 0L;
      }

      return null;
   }

   private static boolean isFinite(Vec3 var0) {
      return Double.isFinite(var0.x) && Double.isFinite(var0.y) && Double.isFinite(var0.z);
   }

   private void onPreTick(PlayerEventBj var1) {
      if (this.isEnabled() && var1 != null && mc.player != null && mc.level != null) {
         this.recordMotionSample();
         RecoveredJrClass.INSTANCE.update(mc);
         this.updateDiagnostics();
         if (this.movementStopTicks > 0) {
            this.movementStopTicks--;
         }

         if (this.awaitingThrow) {
            this.processPendingThrow();
         } else {
            this.tryThrow();
         }
      }
   }

   private void refreshTrackedForecast(boolean var1) {
      RecoveredJrClass.INSTANCE.update(mc);
      if (this.trackedPearlUuid == null) {
         this.cachedLanding = null;
         this.cachedForecast = null;
         this.cachedConfidence = 0.0;
      } else {
         RecoveredJrClass.Forecast var2 = RecoveredJrClass.INSTANCE.forecast(this.trackedPearlUuid);
         if (var2 != null && var2.blockImpact() && !var2.unknownTerrain()) {
            Vec3 var3 = var2.landing();
            double var4 = this.computeForecastConfidence(var2, this.targetPearl);
            TargetPearlModule.LandingStability var6 = this.landingStability
               .computeIfAbsent(this.trackedPearlUuid, var0 -> new TargetPearlModule.LandingStability());
            var6.update(var3);
            if (var1 && var6.samples < 2 && !var2.missing()) {
               var4 *= 0.72;
            }

            if (var6.lastDelta > 0.85) {
               var4 *= Mth.clamp(1.0 - (var6.lastDelta - 0.85) * 0.22, 0.45, 1.0);
            }

            if (!this.isValidLanding(var3)) {
               var4 *= 0.55;
            }

            this.cachedForecast = var2;
            this.cachedLanding = var3;
            this.cachedConfidence = var4;
         } else {
            this.cachedLanding = null;
            this.cachedForecast = var2;
            this.cachedConfidence = 0.0;
         }
      }
   }

   private int estimatedReleaseDelayTicks() {
      if (mc.player == null) {
         return 0;
      } else if (mc.player.isFallFlying()) {
         return 1;
      } else {
         return RecoveredSpClass.hasPlayerMovement() ? 3 : 1;
      }
   }

   private double minimumConfidenceForThrow() {
      return this.onlyTarget.get() ? 0.54 : 0.48;
   }

   private void assignPearlOwner(ThrownEnderpearl var1) {
      if (var1 != null && mc.level != null) {
         Entity var2 = var1.getOwner();
         if (var2 != null && var2.isAlive()) {
            this.pearlOwnerById.put(var1.getId(), var2.getId());
            this.pearlOwnerConfidence.put(var1.getId(), 1.0);
         } else {
            Integer var3 = this.pearlOwnerById.get(var1.getId());
            if (var3 != null) {
               Entity var4 = mc.level.getEntity(var3);
               if (var4 != null && var4.isAlive()) {
                  var1.setOwner(var4);
                  return;
               }
            }

            if (var1.tickCount <= 8) {
               int var10 = mc.player != null ? mc.player.tickCount : 0;
               Entity var5 = this.findBestRecentThrower(var1.getX(), var1.getY(), var1.getZ(), var10);
               if (var5 != null) {
                  var1.setOwner(var5);
                  this.pearlOwnerById.put(var1.getId(), var5.getId());
                  this.pearlOwnerConfidence.put(var1.getId(), 0.82);
               } else {
                  Entity var6 = this.findNearestThrower(var1.getX(), var1.getY(), var1.getZ(), 3.25);
                  if (var6 != null) {
                     var1.setOwner(var6);
                     this.pearlOwnerById.put(var1.getId(), var6.getId());
                     this.pearlOwnerConfidence.put(var1.getId(), 0.45);
                  }
               }
            }
         }
      }
   }

   public static final class LandingStability {
      private Vec3 last;
      private int samples;
      private double lastDelta;

      private LandingStability() {
      }

      private void update(Vec3 var1) {
         if (var1 != null) {
            if (this.last != null) {
               this.lastDelta = this.last.distanceTo(var1);
               if (this.lastDelta <= 0.85) {
                  this.samples = Math.min(8, this.samples + 1);
               } else {
                  this.samples = 0;
               }
            } else {
               this.samples = 1;
               this.lastDelta = 0.0;
            }

            this.last = var1;
         }
      }
   }

   public record MotionSample(Vec3 velocity, boolean gliding) {
      public MotionSample {
      }
   }

   public record PearlCandidate(ThrownEnderpearl pearl, RecoveredJrClass.Forecast forecast, Vec3 landing, double confidence) {
      public PearlCandidate {
      }
   }

   public record ThrowSolution(float yaw, float pitch, Vec3 impact, double error, int ticks, int timingGap, double score, boolean highArc) {
      public ThrowSolution {
      }
   }

   public record TrajectoryResult(Vec3 impact, int ticks, boolean blockImpact, boolean unknownTerrain, boolean nearObstacle) {
      public TrajectoryResult {
      }
   }
}
