package ru.skycore.module.combat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.CancellablePlayerEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredCuClass;
import ru.skycore.recovered.RecoveredCvClass;
import ru.skycore.recovered.RecoveredCwClass;
import ru.skycore.recovered.RecoveredSoClass;
import ru.skycore.recovered.RecoveredTbClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredTzClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetSetting;

public final class AimbotModule extends Module {
   private final Map<LivingEntity, AimbotModule.MotionSample> motionSamples;
   private long lastShotMillis;
   private final ModeSetSetting targets;
   private final DoubleSetting shotPause;
   private AimbotModule.Shot shot;
   private final BooleanSetting autoShot;
   private final ModeSetSetting weapons = this.add(new ModeSetSetting("Оружие", List.of("Лук", "Арбалет", "Трезубец"), Set.of("Лук", "Арбалет")));
   private static final long ROTATION_HOLD_MILLIS = 120L;
   private final DoubleSetting chargeTicks;
   private static final String FRIENDS = "Друзья";
   private static final String MOBS = "Мобы";
   private static final int SHOT_DELAY_TICKS = 2;
   private final Map<LivingEntity, ArrayDeque<AimbotModule.MotionSample>> motionHistory;
   private long lastAimMillis;
   private Integer chargeOffset;
   private static final int SHOT_TIMEOUT_TICKS = 12;
   private boolean replayingShot;
   private static final String PLAYERS = "Игроки";
   private final Random random;
   private final BooleanSetting requireHit;
   private ItemStack deferredCharge;
   private static final String TRIDENT = "Трезубец";
   private AimbotModule.TargetAim tracking;
   private final DoubleSetting chargeRandom;
   private final DoubleSetting range = this.add(new DoubleSetting("Дальность наведения", 15.0, 1.0, 200.0, 1.0));
   private RecoveredTdClass crossbowBeforeMovement;
   private long releasedAtTick;
   private static final String BOW = "Лук";
   private static final String CROSSBOW = "Арбалет";
   private static final int ROTATION_PRIORITY = 50;
   private final RecoveredCvClass shotRotation;
   private boolean crossbowFallback;
   public static final AimbotModule INSTANCE = new AimbotModule();
   private boolean chargingRotationOnly;
   private LivingEntity target;
   private AimbotModule.PreparedRelease preparedRelease;
   private Vec3 visibleAimPoint;

   private LivingEntity findTarget(LocalPlayer var1, AimbotModule.Weapon var2) {
      ClientLevel var3 = Minecraft.getInstance().level;
      Vec3 var4 = var1.getEyePosition();
      ArrayList<LivingEntity> var5 = new ArrayList<>(
         var3.getEntitiesOfClass(LivingEntity.class, var1.getBoundingBox().inflate(this.range.get()), var2x -> this.validTarget(var1, var2x))
      );
      var5.sort(Comparator.comparingDouble(var1x -> var4.distanceToSqr(center(var1x))));

      for (Object recoveredElement101 : var5) {
         LivingEntity var7 = (LivingEntity)recoveredElement101;
         RecoveredCuClass.Aim var8 = this.solve(var1, var2, var7, this.aimPoint(var1, var7));
         if (var8.reachable()) {
            return var7;
         }
      }

      return null;
   }

   private static boolean ready(LocalPlayer var0, AimbotModule.Weapon var1) {
      ItemStack var2 = var0.getMainHandItem();
      return var1 == AimbotModule.Weapon.CROSSBOW
         ? CrossbowItem.isCharged(var2)
         : var0.isUsingItem()
            && var0.getUseItem() == var2
            && (var1 == AimbotModule.Weapon.BOW ? BowItem.getPowerForTime(var0.getTicksUsingItem()) > 0.0F : var0.getTicksUsingItem() >= 10);
   }

   public void beforePlayerPhysics() {
      if (this.isEnabled()) {
         this.preparedRelease = null;
         this.crossbowBeforeMovement = null;
         this.crossbowFallback = false;
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (!this.canAim(var1)) {
            this.target = null;
            this.visibleAimPoint = null;
            this.tracking = null;
         } else {
            AimbotModule.Weapon var2 = this.weapon(var1.getMainHandItem());
            AimbotModule.Shot var3 = this.shot;
            if (var3 != null
               && (var3.weapon() != var2 || var3.stack() != var1.getMainHandItem() || !ready(var1, var2) || !var3.manual() && !this.autoShot.get())) {
               this.shot = null;
               var3 = null;
            }

            this.target = var3 != null && this.validTarget(var1, var3.target())
               ? var3.target()
               : (var2 != null && ready(var1, var2) ? this.findTarget(var1, var2) : null);
            this.updateVisibleAimPoint(var1);
            this.tracking = this.target == null ? null : this.aim(var1, var2, this.target);
            if (var3 == null && this.tracking != null && this.autoShot.get() && this.canAutoShoot(var1, var2, this.tracking.aim())) {
               this.queueShot(var1, var2, false);
            }

            RecoveredTdClass var4 = this.shotRotation.useThisTick();
            if (var4 != null && var2 != null) {
               boolean var5 = this.ownsRotation();
               if (this.applyExact(var4) && !var5) {
                  this.chargingRotationOnly = true;
               }
            } else {
               this.advanceShot(var1, var2);
            }
         }
      }
   }

   public boolean ownsRotation() {
      return this.isEnabled() && hasSnapRotation();
   }

   private boolean applySnap(RecoveredTdClass var1) {
      if (!RecoveredTeClass.updateSourceSnap(var1, 50, Integer.MAX_VALUE)) {
         return false;
      }

      this.lastAimMillis = System.currentTimeMillis();
      return true;
   }

   private boolean applyExact(RecoveredTdClass var1) {
      if (!RecoveredTeClass.updateExact(var1, 50, Integer.MAX_VALUE)) {
         return false;
      }

      this.lastAimMillis = System.currentTimeMillis();
      return true;
   }

   private void resumeDeferredCharge() {
      ItemStack var1 = this.deferredCharge;
      if (var1 != null && this.shotRotation.completedTicks() != this.releasedAtTick) {
         this.deferredCharge = null;
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (this.canAim(var3) && var1 == var3.getMainHandItem() && var2.options.keyUse.isDown()) {
            var2.gameMode.useItem(var3, InteractionHand.MAIN_HAND);
         }
      }
   }

   private void updateVisibleAimPoint(LocalPlayer var1) {
      this.visibleAimPoint = this.target == null ? null : this.visiblePoint(Minecraft.getInstance(), var1, var1.getEyePosition(), this.target.getBoundingBox());
   }

   private void prepareRelease(LocalPlayer var1, AimbotModule.Shot var2, boolean var3) {
      if (var3 && !var2.manual()) {
         this.shot = null;
      } else if (var3 || this.tracking != null) {
         RecoveredTdClass var4 = !var3
            ? this.tracking.aim().rotation()
            : (
               RecoveredTbClass.isActive()
                  ? new RecoveredTdClass(RecoveredTbClass.getFreeYaw(), RecoveredTbClass.getFreePitch())
                  : new RecoveredTdClass(var1.getYRot(), var1.getXRot())
            );
         if (this.applySnap(var4)) {
            RecoveredTdClass var5 = new RecoveredTdClass(var1.getYRot(), var1.getXRot());
            this.preparedRelease = new AimbotModule.PreparedRelease(this.shotRotation.completedTicks(), var5, var3);
         }
      }
   }

   private boolean canAutoShoot(LocalPlayer var1, AimbotModule.Weapon var2, RecoveredCuClass.Aim var3) {
      if ((!this.requireHit.get() || var3.reachable())
         && System.currentTimeMillis() - this.lastShotMillis >= (long)(this.shotPause.get().floatValue() * 1000.0F)) {
         if (var2 == AimbotModule.Weapon.CROSSBOW) {
            return true;
         }

         int var4 = var1.getTicksUsingItem();
         return var4 >= this.requiredCharge() && (var2 != AimbotModule.Weapon.BOW || BowItem.getPowerForTime(var4) >= 0.1F);
      } else {
         return false;
      }
   }

   private RecoveredCuClass.Aim solve(LocalPlayer var1, AimbotModule.Weapon var2, LivingEntity var3, Vec3 var4) {
      int var5 = 0;
      if (this.shot != null) {
         var5 = Math.max(1, 2 - (var1.tickCount - this.shot.started()));
      } else if (var2 == AimbotModule.Weapon.BOW && this.autoShot.get()) {
         var5 = Math.max(0, this.requiredCharge() - var1.getTicksUsingItem());
      }

      return this.trajectory(var1, var2, var3, var4, null, var5);
   }

   public void onClientTickStart() {
      this.commitPreparedRelease();
      this.resumeDeferredCharge();
      if (this.ownsRotation() && System.currentTimeMillis() - this.lastAimMillis >= 120L) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 != null) {
            RecoveredTdClass var2 = new RecoveredTdClass(RecoveredTbClass.getFreeYaw(), RecoveredTbClass.getFreePitch());
            if (RecoveredTeClass.updateSourceSnap(var2, 50, Integer.MAX_VALUE)
               && Math.abs(Mth.wrapDegrees(var2.getYaw() - var1.getYRot())) <= 5.0F
               && Math.abs(var2.getPitch() - var1.getXRot()) <= 5.0F) {
               RecoveredTeClass.INSTANCE.stopRotationIfPriority(50);
            }
         }
      }
   }

   private RecoveredCuClass.Aim trajectory(LocalPlayer var1, AimbotModule.Weapon var2, LivingEntity var3, Vec3 var4, RecoveredTdClass var5, int var6) {
      Minecraft var7 = Minecraft.getInstance();
      Vec3 var8 = var1.getEyePosition(1.0F).add(0.0, -0.1F, 0.0);
      Vec3 var9 = this.shotRotation.position();
      if (var9 != null) {
         var8 = var8.add(var9.subtract(var1.position()));
      }

      Vec3 var10 = this.shotRotation.velocity(var1.getKnownMovement());
      float var11 = currentTps(var7);
      double var12 = var11 / 20.0;
      int var14 = Math.max(0, (int)Math.round(var6 * var12));
      if (var14 > 0) {
         if (var1.isFallFlying()) {
            for (int var15 = 0; var15 < var14; var15++) {
               var10 = RecoveredTzClass.flightStep(var1, var10, 3.2);
               var8 = var8.add(var10);
            }
         } else {
            var8 = var8.add(var10.scale(var14));
         }
      }

      Vec3 var29 = var2 == AimbotModule.Weapon.CROSSBOW ? Vec3.ZERO : new Vec3(var10.x, var1.onGround() ? 0.0 : var10.y, var10.z);
      Vec3 var16 = var3.getDeltaMovement();
      Vec3 var17 = Vec3.ZERO;
      AABB var18 = var3.getBoundingBox();
      int var19 = !(var3 instanceof Player) && !var3.isFallFlying() ? 0 : 1;
      if (var19 != 0 && var3.getInterpolation() != null) {
         Vec3 var20 = var3.getPositionCodec().getBase();
         if (var20.distanceToSqr(var3.position()) > 64.0) {
            var20 = var3.getInterpolation().position();
         }

         Vec3 var21 = var20.subtract(var3.position());
         AimbotModule.MotionEstimate var22 = this.sampleMotion(var3, var20, var16);
         var16 = var22.velocity();
         var17 = var22.acceleration();
         var18 = var18.move(var21);
         if (var4 != null) {
            var4 = var4.add(var21);
         }
      }

      if (var19 == 0 || var3.getInterpolation() == null) {
         AimbotModule.MotionEstimate var31 = this.sampleMotion(var3, var3.position(), var16);
         var16 = var31.velocity();
         var17 = var31.acceleration();
      }

      int var32 = var1.getTicksUsingItem() + var6;
      int var33 = var14 + (this.shot != null && var2 != AimbotModule.Weapon.CROSSBOW && var19 != 0 ? 1 : 0);
      float var34 = var2 == AimbotModule.Weapon.BOW ? Math.max(0.05F, BowItem.getPowerForTime(var32) * var2.speed) : var2.speed;
      Vec3 var23 = var4 != null ? var4 : var18.getCenter();
      double var24 = var8.distanceTo(var23) / Math.max(0.05, var34);
      double var26 = Math.max(0.0, var24 + var33);
      Vec3 var28 = var19 != 0 && var3.getInterpolation() != null
         ? Vec3.directionFromRotation(var3.getInterpolation().xRot(), var3.getInterpolation().yRot())
         : Vec3.directionFromRotation(var3.getXRot(), var3.getYRot());
      var16 = this.adaptiveVelocity(var3, var16, var17, var28, var26);
      if (var5 != null) {
         return var19 != 0
            ? RecoveredCuClass.traceTickHitbox(
               var8, var5, var16, var29, var34, var33, var18, var7.level.getMinY(), (var2x, var3x) -> blockHit(var7, var1, var2x, var3x)
            )
            : RecoveredCuClass.trace(var8, var5, var16, var29, var34, var14, var18, var7.level.getMinY(), (var2x, var3x) -> blockHit(var7, var1, var2x, var3x));
      } else {
         return !var1.isFallFlying() && var19 == 0
            ? RecoveredCuClass.solve(var8, var4, var16, var29, var34, var14, var18, var7.level.getMinY(), (var2x, var3x) -> blockHit(var7, var1, var2x, var3x))
            : RecoveredCuClass.solveMoving(
               var8, var4, var16, var29, var34, var33, var18, var7.level.getMinY(), (var2x, var3x) -> blockHit(var7, var1, var2x, var3x), var19 != 0
            );
      }
   }

   private boolean validTarget(LocalPlayer var1, LivingEntity var2) {
      if (var2 != var1
         && !var2.isDeadOrDying()
         && var2.isAlive()
         && var2.tickCount >= 3
         && !(var2.getEyePosition().distanceToSqr(var1.getEyePosition()) > this.range.get() * this.range.get())) {
         return var2 instanceof Player var3
            ? this.targets.isSelected("Игроки")
               && !AntiBotModule.isBot(var3)
               && (this.targets.isSelected("Друзья") || !RecoveredUeClass.INSTANCE.isFriend(var3.getName().getString()))
            : var2 instanceof Mob && this.targets.isSelected("Мобы");
      } else {
         return false;
      }
   }

   private int requiredCharge() {
      if (this.chargeOffset == null) {
         this.rollChargeOffset();
      }

      return Math.max(0, this.chargeTicks.get().intValue() + this.chargeOffset);
   }

   public void beforeMovement(LocalPlayer var1) {
      RecoveredTdClass var2 = this.crossbowBeforeMovement;
      boolean var3 = this.crossbowFallback;
      int var4 = var3 || var2 != null && var1.getYRot() == var2.getYaw() && var1.getXRot() == var2.getPitch() ? 1 : 0;
      this.crossbowBeforeMovement = null;
      this.crossbowFallback = false;
      if (var4 != 0
         && this.shot != null
         && this.canAim(var1)
         && ready(var1, AimbotModule.Weapon.CROSSBOW)
         && this.shot.stack() == var1.getMainHandItem()
         && this.shotRotation.useThisTick() == null
         && (
            var3
               || this.target != null
                  && this.validTarget(var1, this.target)
                  && this.trajectory(var1, AimbotModule.Weapon.CROSSBOW, this.target, null, var2, 0).reachable()
         )) {
         this.fireShot(var1, AimbotModule.Weapon.CROSSBOW);
      }
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void afterMovementTick() {
      if (this.chargingRotationOnly) {
         this.chargingRotationOnly = false;
         if (hasSnapRotation()) {
            RecoveredTeClass.INSTANCE.stopRotationIfPriority(50);
         }
      }
   }

   private void commitPreparedRelease() {
      AimbotModule.PreparedRelease var1 = this.preparedRelease;
      this.preparedRelease = null;
      AimbotModule.Shot var2 = this.shot;
      if (var1 != null && var2 != null) {
         LocalPlayer var3 = Minecraft.getInstance().player;
         if (this.canAim(var3) && var3.tickCount - var2.started() >= 2 && var2.stack() == var3.getMainHandItem() && ready(var3, var2.weapon())) {
            RecoveredTdClass var4 = this.shotRotation.rotationAfterTick(var1.previousTick());
            if (var4 != null
               && var4.getYaw() == var1.angle().getYaw()
               && var4.getPitch() == var1.angle().getPitch()
               && (
                  var1.manualFallback()
                     || this.target != null
                        && this.validTarget(var3, this.target)
                        && this.trajectory(var3, var2.weapon(), this.target, null, var4, 0).reachable()
               )) {
               this.fireShot(var3, var2.weapon());
            }
         }
      }
   }

   public boolean deferWeaponUse(LocalPlayer var1, InteractionHand var2) {
      if (var2 == InteractionHand.MAIN_HAND && !this.replayingShot && this.canAim(var1)) {
         ItemStack var3 = var1.getMainHandItem();
         AimbotModule.Weapon var4 = this.weapon(var3);
         if (var4 == null) {
            return false;
         }

         if (this.shotRotation.completedTicks() == this.releasedAtTick) {
            this.deferredCharge = var3;
            return true;
         }

         if (var4 != AimbotModule.Weapon.CROSSBOW || !ready(var1, var4)) {
            return false;
         }

         if (this.shot != null) {
            return true;
         }

         this.refreshManualAim(var1);
         if (this.tracking == null) {
            return false;
         }

         this.queueShot(var1, AimbotModule.Weapon.CROSSBOW, true);
         return true;
      } else {
         return false;
      }
   }

   private void refreshManualAim(LocalPlayer var1) {
      AimbotModule.Weapon var2 = this.weapon(var1.getMainHandItem());
      if (this.target == null || !this.target.isAlive()) {
         this.target = var2 == null ? null : this.findTarget(var1, var2);
         this.updateVisibleAimPoint(var1);
      }

      this.tracking = var2 != null && this.target != null ? this.aim(var1, var2, this.target) : null;
   }

   private boolean canAim(LocalPlayer var1) {
      if (this.isEnabled() && var1 != null) {
         Minecraft var2 = Minecraft.getInstance();
         return var1 == var2.player && var1.isAlive() && !var1.isPassenger() && var2.level != null && var2.gameMode != null && var2.getConnection() != null;
      } else {
         return false;
      }
   }

   private static float currentTps(Minecraft var0) {
      return var0.level == null ? 20.0F : Mth.clamp(var0.level.tickRateManager().tickrate(), 1.0F, 20.0F);
   }

   private AimbotModule.MotionEstimate sampleMotion(LivingEntity var1, Vec3 var2, Vec3 var3) {
      AimbotModule.MotionSample var4 = this.motionSamples.get(var1);
      int var5 = var1.tickCount;
      if (var4 == null) {
         Vec3 var13 = var3.lengthSqr() <= 16.0 ? var3 : Vec3.ZERO;
         this.recordMotion(var1, new AimbotModule.MotionSample(var2, var13, Vec3.ZERO, var5));
         return new AimbotModule.MotionEstimate(var13, Vec3.ZERO);
      } else {
         int var6 = var5 - var4.tick();
         if (var2.equals(var4.position())) {
            double var15 = RecoveredCwClass.motionFreshness(var6);
            return new AimbotModule.MotionEstimate(var4.velocity().scale(var15), var4.acceleration().scale(0.7 * var15));
         } else if (var6 == 0) {
            return new AimbotModule.MotionEstimate(var4.velocity(), var4.acceleration());
         } else if (var6 >= 0 && var6 <= 8) {
            Vec3 var14 = RecoveredCwClass.measuredNetworkVelocity(var4.position(), var2, var6, var3);
            Vec3 var8 = var14.subtract(var4.velocity().scale(RecoveredCwClass.motionFreshness(var6))).scale(1.0 / var6);
            Vec3 var9 = clampAcceleration(var8).scale(0.75).add(var4.acceleration().scale(0.25));
            this.recordMotion(var1, new AimbotModule.MotionSample(var2, var14, var9, var5));
            return new AimbotModule.MotionEstimate(var14, var9);
         } else {
            Vec3 var7 = var3.lengthSqr() <= 16.0 ? var3 : Vec3.ZERO;
            this.motionHistory.remove(var1);
            this.recordMotion(var1, new AimbotModule.MotionSample(var2, var7, Vec3.ZERO, var5));
            return new AimbotModule.MotionEstimate(var7, Vec3.ZERO);
         }
      }
   }

   private static boolean hasSnapRotation() {
      return RecoveredTeClass.INSTANCE.isSourceRotation() && RecoveredTeClass.INSTANCE.isAimingAtPriority(50);
   }

   private void reset() {
      this.shot = null;
      this.preparedRelease = null;
      this.deferredCharge = null;
      this.releasedAtTick = -1L;
      this.chargingRotationOnly = false;
      this.motionSamples.clear();
      this.motionHistory.clear();
      this.crossbowBeforeMovement = null;
      this.crossbowFallback = false;
      this.target = null;
      this.visibleAimPoint = null;
      this.tracking = null;
      if (hasSnapRotation()) {
         RecoveredTeClass.INSTANCE.stopRotationIfPriority(50);
      }

      this.chargeOffset = null;
      this.lastShotMillis = System.currentTimeMillis();
   }

   private AimbotModule.TargetAim aim(LocalPlayer var1, AimbotModule.Weapon var2, LivingEntity var3) {
      return new AimbotModule.TargetAim(var3, this.solve(var1, var2, var3, this.aimPoint(var1, var3)));
   }

   private AimbotModule.Weapon weapon(ItemStack var1) {
      if (var1.getItem() instanceof BowItem && this.weapons.isSelected("Лук")) {
         return AimbotModule.Weapon.BOW;
      } else if (var1.getItem() instanceof CrossbowItem && this.weapons.isSelected("Арбалет")) {
         return AimbotModule.Weapon.CROSSBOW;
      } else {
         return var1.getItem() instanceof TridentItem && this.weapons.isSelected("Трезубец") ? AimbotModule.Weapon.TRIDENT : null;
      }
   }

   private static Vec3 clampAcceleration(Vec3 var0) {
      double var1 = Math.hypot(var0.x, var0.z);
      double var3 = 0.18;
      double var5 = var1 > var3 ? var3 / var1 : 1.0;
      return new Vec3(var0.x * var5, Mth.clamp(var0.y, -0.22, 0.22), var0.z * var5);
   }

   private void recordMotion(LivingEntity var1, AimbotModule.MotionSample var2) {
      this.motionSamples.put(var1, var2);
      ArrayDeque var3 = this.motionHistory.computeIfAbsent(var1, var0 -> new ArrayDeque<>());

      while (!var3.isEmpty() && var2.tick() - ((AimbotModule.MotionSample)var3.peekFirst()).tick() >= 30) {
         var3.removeFirst();
      }

      if (var3.size() >= 30) {
         var3.removeFirst();
      }

      var3.addLast(var2);
   }

   private void rollChargeOffset() {
      int var1 = this.chargeRandom.get().intValue();
      this.chargeOffset = var1 == 0 ? 0 : Mth.clamp((int)Math.round(this.random.nextGaussian() * (var1 / 2.0)), -var1, var1);
   }

   private AimbotModule() {
      super("Aimbot", "Наводит лук, арбалет и трезубец с учётом траектории", Category.COMBAT);
      this.targets = this.add(new ModeSetSetting("Таргеты", List.of("Игроки", "Мобы", "Друзья"), Set.of("Игроки")));
      this.autoShot = this.add(new BooleanSetting("Авто выстрел", true));
      this.chargeTicks = this.add(new DoubleSetting("Сколько тиков ждать", 15.0, 3.0, 20.0, 1.0));
      this.chargeRandom = this.add(new DoubleSetting("Рандом заряда", 0.0, 0.0, 10.0, 1.0));
      this.shotPause = this.add(new DoubleSetting("Пауза между выстрелами", 0.0, 0.0, 5.0, 0.1));
      this.requireHit = this.add(new BooleanSetting("Требуется попадание", false));
      this.random = new Random();
      this.shotRotation = new RecoveredCvClass();
      this.motionSamples = new WeakHashMap<>();
      this.motionHistory = new WeakHashMap<>();
      this.releasedAtTick = -1L;
      this.lastShotMillis = System.currentTimeMillis();
      this.chargeTicks.visibleWhen(this.autoShot::get);
      this.chargeRandom.visibleWhen(this.autoShot::get);
      this.shotPause.visibleWhen(this.autoShot::get);
      this.requireHit.visibleWhen(this.autoShot::get);
      SkycoreClient.events().subscribe(CancellablePlayerEvent.class, this::onStopUsingItem);
      SkycoreClient.events().subscribe(MovementInputEvent.class, var1 -> {
         if (this.ownsRotation() && RecoveredTbClass.isActive()) {
            RecoveredSoClass.fixMovement(var1, RecoveredTbClass.getFreeYaw());
            var1.setMoveVector(var1.moveVector().normalized());
         }
      });
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.shotRotation.reset();
         if (this.isEnabled()) {
            this.reset();
         }
      });
   }

   private void fireShot(LocalPlayer var1, AimbotModule.Weapon var2) {
      MultiPlayerGameMode var3 = Minecraft.getInstance().gameMode;
      this.replayingShot = true;

      try {
         if (var2 == AimbotModule.Weapon.CROSSBOW) {
            var3.useItem(var1, InteractionHand.MAIN_HAND);
         } else {
            var3.releaseUsingItem(var1);
            this.releasedAtTick = this.shotRotation.completedTicks();
         }
      } finally {
         this.replayingShot = false;
         this.shot = null;
      }

      this.lastShotMillis = System.currentTimeMillis();
      this.rollChargeOffset();
   }

   public void onPacketSent(Packet<?> var1) {
      this.shotRotation.sent(var1);
   }

   private Vec3 slowFallingFlightVelocity(LivingEntity var1, Vec3 var2, Vec3 var3, Vec3 var4, double var5) {
      double var7 = Mth.clamp(var5, 0.0, 12.0);
      if (!(var7 < 1.0E-6) && !(var4.lengthSqr() < 1.0E-6)) {
         Vec3 var9 = var4.normalize();
         double var10 = -Math.asin(Mth.clamp(var9.y, -1.0, 1.0));
         double var12 = var9.horizontalDistance();
         double var14 = Math.cos(var10);
         double var16 = var14 * var14;
         double var18 = var1.getGravity();
         Vec3 var20 = var2;
         Vec3 var21 = Vec3.ZERO;
         double var22 = var7;
         MobEffectInstance var24 = var1.getEffect(MobEffects.SLOW_FALLING);
         int var25 = var24 == null ? 0 : var24.getDuration();
         int var26 = var2.lengthSqr() > 0.0225 && var3.dot(var2) / var2.length() > 0.045 ? 1 : 0;

         for (int var27 = 0; var22 > 1.0E-6; var27++) {
            double var28 = Math.min(1.0, var22);
            int var30 = var25 >= 0 && var27 >= var25 ? 0 : 1;
            double var31 = var30 != 0 && var20.y <= 0.0 ? Math.min(var18, 0.01) : var18;
            double var33 = var20.horizontalDistance();
            Vec3 var35 = var20.add(0.0, var31 * (-1.0 + var16 * 0.75), 0.0);
            if (var12 > 1.0E-6) {
               double var36 = var9.x / var12;
               double var38 = var9.z / var12;
               if (var35.y < 0.0) {
                  double var40 = -var35.y * 0.1 * var16;
                  var35 = var35.add(var36 * var40, var40, var38 * var40);
               }

               if (var10 < 0.0) {
                  double var55 = var33 * -Math.sin(var10) * 0.04;
                  var35 = var35.add(-var36 * var55, var55 * 3.2, -var38 * var55);
               }

               var35 = var35.add((var36 * var33 - var35.x) * 0.1, 0.0, (var38 * var33 - var35.z) * 0.1);
            }

            var35 = var35.multiply(0.99, 0.98, 0.99);
            if (var26 != 0 && var27 < 3) {
               var35 = var35.add(var3.scale(0.35 * (1.0 - var27 / 3.0)));
            }

            var20 = var20.lerp(var35, var28);
            var21 = var21.add(var20.scale(var28));
            var22 -= var28;
         }

         Vec3 var47 = var21.scale(1.0 / var7);
         double var48 = var2.horizontalDistance();
         double var49 = var47.horizontalDistance();
         if (!(var48 < 1.0E-6) && !(var49 < 1.0E-6) && var26 == 0) {
            double var32 = 0.0;
            ArrayDeque var34 = this.motionHistory.get(var1);
            if (var34 != null) {
               for (Object recoveredElement677 : var34) {
                  AimbotModule.MotionSample var53 = (AimbotModule.MotionSample)recoveredElement677;
                  int var37 = var1.tickCount - var53.tick();
                  if (var37 >= 3 && var37 <= 5) {
                     var32 = Math.max(var32, (var53.velocity().horizontalDistance() - var48) / var37);
                  }
               }
            }

            double var52 = Mth.clamp(var48 / 0.65, 0.0, 1.0);
            double var54 = Mth.clamp(var32 / 0.035, 0.0, 1.0);
            double var39 = Math.min(0.8, var52 * (0.5 + 0.3 * var54));
            double var41 = Math.max(1.0, var5);
            double var43 = Math.min(var49 * 0.65, var39 / var41);
            double var45 = 1.0 - var43 / var49;
            return new Vec3(var47.x * var45, var47.y, var47.z * var45);
         } else {
            return var47;
         }
      } else {
         return var2;
      }
   }

   private void queueShot(LocalPlayer var1, AimbotModule.Weapon var2, boolean var3) {
      this.shot = new AimbotModule.Shot(var2, var1.getMainHandItem(), this.target, var1.tickCount, var3);
   }

   private Vec3 visiblePoint(Minecraft var1, LocalPlayer var2, Vec3 var3, AABB var4) {
      double var5 = Math.min(0.1, var4.getXsize() * 0.25);
      double var7 = Math.min(0.1, var4.getYsize() * 0.25);
      double var9 = Math.min(0.1, var4.getZsize() * 0.25);
      Vec3 var11 = null;
      double var12 = Double.POSITIVE_INFINITY;

      for (double var14 = var4.minX + var5; var14 <= var4.maxX - var5; var14 += 0.19) {
         for (double var16 = var4.minY + var7; var16 <= var4.maxY - var7; var16 += 0.19) {
            for (double var18 = var4.minZ + var9; var18 <= var4.maxZ - var9; var18 += 0.19) {
               Vec3 var20 = new Vec3(var14, var16, var18);
               double var21 = var3.distanceToSqr(var20);
               if (var21 < var12 && blockHit(var1, var2, var3, var20) == null) {
                  var11 = var20;
                  var12 = var21;
               }
            }
         }
      }

      return var11;
   }

   public void renderWorld(TargetESPModule var1) {
      AimbotModule.TargetAim var2 = this.tracking;
      LivingEntity var3 = this.isEnabled() && var2 != null && var2.target().isAlive() ? var2.target() : null;
      var1.renderAimbotTarget(var3);
   }

   private void onStopUsingItem(CancellablePlayerEvent var1) {
      if (var1.player() instanceof LocalPlayer var2 && this.canAim(var2) && !this.replayingShot) {
         AimbotModule.Weapon var7 = this.weapon(var2.getMainHandItem());
         if (var7 != null && var7 != AimbotModule.Weapon.CROSSBOW && ready(var2, var7)) {
            if (this.shot != null) {
               var1.cancel();
            } else {
               this.refreshManualAim(var2);
               if (this.tracking != null) {
                  var1.cancel();
                  this.queueShot(var2, var7, true);
               }
            }
         }
      }
   }

   private Vec3 adaptiveVelocity(LivingEntity var1, Vec3 var2, Vec3 var3, Vec3 var4, double var5) {
      ArrayDeque var7 = this.motionHistory.get(var1);
      if (var1.isFallFlying() && var1.hasEffect(MobEffects.SLOW_FALLING)) {
         return this.slowFallingFlightVelocity(var1, var2, var3, var4, var5);
      }

      if (var2.lengthSqr() < 4.0E-4 && var3.lengthSqr() < 4.0E-4) {
         return Vec3.ZERO;
      }

      Vec3 var8 = Vec3.ZERO;
      double var9 = 0.0;
      if (var7 != null) {
         for (Object recoveredElement763 : var7) {
            AimbotModule.MotionSample var12 = (AimbotModule.MotionSample)recoveredElement763;
            int var13 = var1.tickCount - var12.tick();
            if (var13 >= 0 && var13 < 30) {
               double var14 = Math.exp(-var13 / 5.0);
               var8 = var8.add(var12.velocity().scale(var14));
               var9 += var14;
            }
         }
      }

      if (var9 > 0.0) {
         var8 = var8.scale(1.0 / var9);
      } else {
         var8 = var2;
      }

      double var22 = var2.length();
      int var23 = var22 > 0.04 && var8.length() > 0.04 && var2.dot(var8) / (var22 * var8.length()) < 0.88 ? 1 : 0;
      Vec3 var24 = var23 != 0 ? var2 : var2.lerp(var8, 0.18);
      if (!var1.isFallFlying()) {
         return var24;
      }

      int var15 = var22 > 0.15 && var3.dot(var2) / var22 > 0.045 ? 1 : 0;
      if (var15 != 0) {
         return RecoveredCwClass.predictVelocity(var24, var3, var4, true, Math.min(var5, 6.0));
      }

      if (var23 != 0) {
         return RecoveredCwClass.predictVelocity(var24, var3, var4, true, Math.min(var5, 2.0));
      }

      if (var4.lengthSqr() < 1.0E-6) {
         return var24;
      }

      float var16 = (float)Math.toDegrees(-Math.asin(Mth.clamp(var4.normalize().y, -1.0, 1.0)));
      Vec3 var17 = RecoveredTzClass.simulate(var24, var4, var16, var1.getGravity(), var1.hasEffect(MobEffects.SLOW_FALLING)).scale(0.125);
      return var24.lerp(var17, Mth.clamp(var5 / 8.0, 0.0, 1.0));
   }

   private static Vec3 center(LivingEntity var0) {
      return var0.position().add(0.0, var0.getBbHeight() * 0.5, 0.0);
   }

   private Vec3 aimPoint(LocalPlayer var1, LivingEntity var2) {
      AABB var3 = var2.getBoundingBox();
      int var4 = !var1.isFallFlying() && !var2.isFallFlying() ? 0 : 1;
      Vec3 var5 = new Vec3((var3.minX + var3.maxX) * 0.5, var3.minY + var3.getYsize() * (var4 != 0 ? 0.5 : 0.3), (var3.minZ + var3.maxZ) * 0.5);
      if (blockHit(Minecraft.getInstance(), var1, var1.getEyePosition(), var5) != null) {
         AABB var6 = var4 != 0
            ? var3
            : new AABB(var3.minX, var3.minY + var3.getYsize() * 0.2, var3.minZ, var3.maxX, var3.minY + var3.getYsize() * 0.4, var3.maxZ);
         Vec3 var7 = this.visiblePoint(Minecraft.getInstance(), var1, var1.getEyePosition(), var6);
         if (var7 != null) {
            return var7;
         }
      }

      return var5;
   }

   private void advanceShot(LocalPlayer var1, AimbotModule.Weapon var2) {
      AimbotModule.Shot var3 = this.shot;
      if (var3 != null) {
         int var4 = var1.tickCount - var3.started();
         int var5 = var4 >= 12 || this.tracking == null && var4 >= 2 ? 1 : 0;
         if (var2 != AimbotModule.Weapon.CROSSBOW) {
            this.prepareRelease(var1, var3, var5 != 0);
         } else if (var5 != 0) {
            if (!var3.manual()) {
               this.shot = null;
            } else {
               this.crossbowFallback = true;
            }
         } else {
            if (var4 >= 2 && this.target != null) {
               RecoveredCuClass.Aim var6 = this.trajectory(var1, var2, this.target, this.aimPoint(var1, this.target), null, 0);
               if (var6.reachable() && this.applySnap(var6.rotation())) {
                  RecoveredTdClass var7 = new RecoveredTdClass(var1.getYRot(), var1.getXRot());
                  if (this.trajectory(var1, var2, this.target, null, var7, 0).reachable()) {
                     this.crossbowBeforeMovement = var7;
                     return;
                  }
               }
            }

            if (this.tracking != null) {
               this.applySnap(this.tracking.aim().rotation());
            }
         }
      }
   }

   private static Vec3 blockHit(Minecraft var0, LocalPlayer var1, Vec3 var2, Vec3 var3) {
      BlockHitResult var4 = var0.level.clip(new ClipContext(var2, var3, Block.COLLIDER, Fluid.NONE, var1));
      return var4.getType() == Type.MISS ? null : var4.getLocation();
   }

   public record MotionEstimate(Vec3 velocity, Vec3 acceleration) {
      public MotionEstimate {
      }
   }

   public record MotionSample(Vec3 position, Vec3 velocity, Vec3 acceleration, int tick) {
      public MotionSample {
      }
   }

   public record PreparedRelease(long previousTick, RecoveredTdClass angle, boolean manualFallback) {
      public PreparedRelease {
      }
   }

   public record Shot(AimbotModule.Weapon weapon, ItemStack stack, LivingEntity target, int started, boolean manual) {
      public Shot {
      }
   }

   public record TargetAim(LivingEntity target, RecoveredCuClass.Aim aim) {
      public TargetAim {
      }
   }

   public enum Weapon {
      CROSSBOW(3.15F),
      BOW(3.0F),
      TRIDENT(2.5F);

      private final float speed;

      Weapon(float nullxx) {
         this.speed = nullxx;
      }
   }
}
