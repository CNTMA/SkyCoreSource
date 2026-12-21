package ru.skycore.module.combat;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredSlClass;
import ru.skycore.recovered.RecoveredSwClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;

public final class CriticalsModule extends Module {
   private static final double POSITION_OFFSET = 1.0E-9;
   private int clientTick;
   private int lastSentMovementTick;
   private boolean lavaSprintSyncPending;
   private final RecoveredSwClass<Packet<?>> packetState;
   private static final float CRITICAL_FALL_DISTANCE = 0.001F;
   private final ModeSetSetting workWhen = this.add(
      new ModeSetSetting("Работать если", List.of("В паутине", "В лаве", "С плавным падением"), Set.of("В паутине", "В лаве", "С плавным падением"))
   );
   private static final double LAVA_UP_NUDGE = 1.0E-5;
   private static final float ACCELERATION_RANGE = 2.5F;
   private static final double ACCELERATION_MAX_Y = -0.085F;
   private static final String MODE_SLOW_FALLING = "С плавным падением";
   private static final double MAX_LAVA_MOVEMENT_GAP = 0.25;
   private static final double ACCELERATION_MIN_Y = -0.15F;
   private static final String MODE_COBWEB = "В паутине";
   private static final String MODE_LAVA = "В лаве";
   private boolean cobwebPostAttackPending;
   private static final double LAVA_RISING_FALL_STEP = 0.03125;
   private double lastSentMovementY;
   private final BooleanSetting accelerateAttacks = this.add(new BooleanSetting("Ускорение ударов", false));
   public static final CriticalsModule INSTANCE = new CriticalsModule();
   private static final int MAX_LAVA_MOVEMENT_AGE_TICKS = 3;
   private static final float ACCELERATION_TIMER = 0.6F;

   public boolean cobwebModeActive(Player var1) {
      return this.isEnabled() && this.workWhen.isSelected("В паутине") && var1 != null && Minecraft.getInstance().player == var1 && this.isInsideCobweb();
   }

   private void flushDeferredPackets() {
      this.packetState.flush(RecoveredRcClass::sendSilentPacket);
   }

   private boolean canUseLavaCritical(Player var1) {
      return this.lavaModeActive(var1)
         && !var1.onGround()
         && !var1.isInWater()
         && !var1.isFallFlying()
         && !var1.getAbilities().flying
         && !var1.onClimbable()
         && !var1.isPassenger()
         && !var1.hasEffect(MobEffects.BLINDNESS)
         && !var1.hasEffect(MobEffects.LEVITATION)
         && (!this.isLavaSneaking(var1) || var1.getDeltaMovement().y < 0.0 && var1.fallDistance > 0.0);
   }

   private void ensureCriticalFallDistance() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.player.fallDistance <= 0.0) {
         var1.player.fallDistance = 0.001F;
      }
   }

   public boolean usesSlowFallingMode(Player var1) {
      return this.isEnabled()
         && this.workWhen.isSelected("С плавным падением")
         && var1 != null
         && var1.hasEffect(MobEffects.SLOW_FALLING)
         && !this.cobwebModeActive(var1);
   }

   @Override
   public void onDisable() {
      this.flushDeferredPackets();
      this.resetPacketState();
      this.lavaSprintSyncPending = false;
   }

   public boolean lavaModeActive(Player var1) {
      return this.isEnabled() && this.workWhen.isSelected("В лаве") && var1 != null && var1.isInLava();
   }

   private boolean shouldDeferSlowFallingPackets() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.usesSlowFallingMode(var1.player)
         && var1.player.connection != null
         && !var1.player.onGround()
         && !var1.player.isInWater()
         && !var1.player.isInLava()
         && this.currentAuraTarget() != null
         && this.packetState.descending()) {
         boolean var2 = this.packetState.recentSmallMovement(this.clientTick);
         return (this.isMovementKeyDown() || var2) && !this.isInsideCobweb();
      } else {
         return false;
      }
   }

   private LivingEntity currentAuraTarget() {
      return SkycoreClient.modules().get(AttackAuraModule.class).map(AttackAuraModule::currentTarget).orElse(null);
   }

   private boolean isMovementKeyDown() {
      Minecraft var1 = Minecraft.getInstance();
      return var1.options.keyUp.isDown()
         || var1.options.keyDown.isDown()
         || var1.options.keyLeft.isDown()
         || var1.options.keyRight.isDown()
         || var1.options.keyJump.isDown();
   }

   private boolean isRisingInLava(Player var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1.getDeltaMovement().y > 0.0 || var2.options != null && var2.options.keyJump.isDown();
   }

   public void onPacketSend(PacketEventBf var1) {
      if (this.isEnabled() && !var1.isCancelled()) {
         Packet var2 = var1.getPacket();
         if (!TriggerBotModule.isVanillaClickActive() || !(var2 instanceof ServerboundAttackPacket) && !(var2 instanceof ServerboundSwingPacket)) {
            if (var2 instanceof ServerboundMovePlayerPacket var8) {
               this.packetState.movement(var8.hasPosition(), var8.getX(Double.NaN), var8.getY(Double.NaN), var8.getZ(Double.NaN), this.clientTick);
            } else if (var2 instanceof ServerboundAttackPacket || var2 instanceof ServerboundSwingPacket) {
               boolean var7 = this.shouldDeferCobwebPackets();
               if (this.packetState.interaction(var2, var2 instanceof ServerboundSwingPacket, var7)) {
                  var1.cancel();
               }
            } else if (var2 instanceof ServerboundPongPacket) {
               byte var3 = 0;
               if (this.packetState.pong(var2, var3 != 0, RecoveredRcClass::sendSilentPacket)) {
                  var1.cancel();
               }
            }
         }
      }
   }

   private boolean canUseCobwebCritical(Player var1) {
      return this.canAttemptCobwebCritical(var1)
         && var1.fallDistance > 0.0
         && var1.getDeltaMovement().y < 0.0
         && !var1.isSprinting()
         && !this.lavaSprintSyncPending;
   }

   private boolean isLavaSneaking(Player var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1.isShiftKeyDown() || var1.isCrouching() || var2.options != null && var2.options.keyShift.isDown();
   }

   public void onPacketSent(Packet<?> var1) {
      if (this.isEnabled()) {
         if (var1 instanceof ServerboundMovePlayerPacket var2 && var2.hasPosition()) {
            double var3 = var2.getY(Double.NaN);
            if (Double.isFinite(var3)) {
               this.lastSentMovementY = var3;
               this.lastSentMovementTick = this.clientTick;
            }
         }

         if (var1 instanceof ServerboundClientTickEndPacket) {
            this.packetState.endTick(RecoveredRcClass::sendSilentPacket);
         }
      }
   }

   private void resetPacketState() {
      this.packetState.reset();
      this.lastSentMovementY = Double.NaN;
      this.lastSentMovementTick = Integer.MIN_VALUE;
      this.cobwebPostAttackPending = false;
   }

   private boolean canAttemptCobwebCritical(Player var1) {
      return this.cobwebModeActive(var1)
         && !var1.onGround()
         && !var1.isInWater()
         && !var1.isInLava()
         && !var1.isFallFlying()
         && !var1.getAbilities().flying
         && !var1.onClimbable()
         && !var1.isPassenger()
         && !var1.hasEffect(MobEffects.BLINDNESS)
         && !var1.hasEffect(MobEffects.LEVITATION);
   }

   public void onClientTickStart() {
      this.clientTick++;
      this.packetState.flushPongs(RecoveredRcClass::sendSilentPacket);
   }

   @Native
   public boolean allowsAuraCritical(Player var1) {
      if (!this.isEnabled() || var1 == null) {
         return false;
      } else if (this.cobwebModeActive(var1)) {
         return this.canUseCobwebCritical(var1);
      } else if (this.canUseLavaCritical(var1)) {
         return !var1.isSprinting() && !this.lavaSprintSyncPending && (!this.isRisingInLava(var1) || this.canAnchorLavaDescent(var1));
      } else if (this.usesSlowFallingMode(var1) && !var1.onGround()) {
         return !var1.isInWater()
               && !var1.isInLava()
               && !var1.getAbilities().flying
               && !var1.onClimbable()
               && !var1.isPassenger()
               && !var1.hasEffect(MobEffects.BLINDNESS)
               && !var1.hasEffect(MobEffects.LEVITATION)
            ? var1.getDeltaMovement().y < 0.0 && var1.fallDistance > 0.0 && !var1.isSprinting()
            : false;
      } else {
         return false;
      }
   }

   public CriticalsModule() {
      super("Criticals", "Позволяет наносить критические удары", Category.COMBAT);
      this.lastSentMovementY = Double.NaN;
      this.lastSentMovementTick = Integer.MIN_VALUE;
      this.packetState = new RecoveredSwClass<>();
      this.accelerateAttacks.visibleWhen(() -> this.workWhen.isSelected("С плавным падением"));
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.packetState.flushPongs(RecoveredRcClass::sendSilentPacket);
         this.resetPacketState();
      });
   }

   private boolean isInsideCobweb() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         AABB var2 = var1.player.getBoundingBox();
         int var3 = Mth.floor(var2.minX);
         int var4 = Mth.floor(var2.minY);
         int var5 = Mth.floor(var2.minZ);
         int var6 = Mth.floor(var2.maxX);
         int var7 = Mth.floor(var2.maxY);
         int var8 = Mth.floor(var2.maxZ);
         MutableBlockPos var9 = new MutableBlockPos();

         for (int var10 = var3; var10 <= var6; var10++) {
            for (int var11 = var4; var11 <= var7; var11++) {
               for (int var12 = var5; var12 <= var8; var12++) {
                  if (var1.level.getBlockState(var9.set(var10, var11, var12)).is(Blocks.COBWEB)) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.resetPacketState();
      this.lavaSprintSyncPending = false;
   }

   public void prepareLavaSprint(Player var1) {
      if (!this.shouldSuppressLavaSprint(var1)) {
         this.lavaSprintSyncPending = false;
      } else if (var1.isSprinting()) {
         var1.setSprinting(false);
         this.lavaSprintSyncPending = true;
      }
   }

   public void beforeSilentPacket(Packet<?> var1) {
      if (var1 instanceof ServerboundPongPacket) {
         this.packetState.flushPongs(RecoveredRcClass::sendSilentPacket);
      }
   }

   private boolean shouldDeferCobwebPackets() {
      return this.cobwebPostAttackPending;
   }

   public void onLavaSprintSynchronized() {
      this.lavaSprintSyncPending = false;
   }

   private boolean canAnchorLavaDescent(Player var1) {
      if (Double.isFinite(this.lastSentMovementY) && this.clientTick >= this.lastSentMovementTick && this.clientTick - this.lastSentMovementTick <= 3) {
         double var2 = var1.getY() - this.lastSentMovementY;
         return var2 >= -0.25 && var2 <= 0.25;
      } else {
         return false;
      }
   }

   public float timerSpeedOverride() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.isEnabled()
         && var1.player != null
         && !var1.player.isFallFlying()
         && !var1.player.isInWater()
         && !var1.player.isInLava()
         && this.accelerateAttacks.get()
         && this.workWhen.isSelected("С плавным падением")
         && var1.player.hasEffect(MobEffects.SLOW_FALLING)
         && !var1.player.onGround()) {
         LivingEntity var2 = this.currentAuraTarget();
         if (var2 != null && !((float)RecoveredSlClass.getStrictDistance(var2) > 2.5)) {
            double var3 = var1.player.getDeltaMovement().y;
            return var3 <= -0.085F && var3 >= -0.15F ? 0.6F : Float.NaN;
         } else {
            return Float.NaN;
         }
      } else {
         return Float.NaN;
      }
   }

   @Native
   public void onAttackPre(Entity var1) {
      if (this.isEnabled() && var1 instanceof LivingEntity) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.player != null && var2.level != null && var2.player.connection != null && !var2.player.isFallFlying() && !var2.player.isInWater()) {
            double var3 = var2.player.getX();
            double var5 = var2.player.getY();
            double var7 = var2.player.getZ();
            LocalPlayer var9 = var2.player;
            if (this.cobwebModeActive(var9)) {
               this.cobwebPostAttackPending = true;
            } else if (var2.player.isInLava()
               && this.canUseLavaCritical(var2.player)
               && !var2.player.isSprinting()
               && !this.lavaSprintSyncPending
               && !this.isLavaSneaking(var2.player)
               && (!(var2.player.getDeltaMovement().y < 0.0) || !(var2.player.fallDistance > 0.0))) {
               if (!this.isRisingInLava(var2.player)) {
                  var2.player.connection.send(new Pos(var3, var5 + 1.0E-5, var7, false, var2.player.horizontalCollision));
                  var2.player.connection.send(new Pos(var3, var5 - 1.0E-9, var7, false, var2.player.horizontalCollision));
                  this.ensureCriticalFallDistance();
               } else if (this.canAnchorLavaDescent(var2.player)) {
                  double var10 = Math.min(var5 - 1.0E-9, this.lastSentMovementY - 0.03125);
                  var2.player.connection.send(new Pos(var3, var10, var7, false, var2.player.horizontalCollision));
                  this.ensureCriticalFallDistance();
               }
            }
         }
      }
   }

   public void onPlayerPreTick() {
      if (this.isEnabled() && !this.shouldDeferSlowFallingPackets()) {
         this.flushDeferredPackets();
      }
   }

   public void onAttackPost(Entity var1) {
      if (this.cobwebPostAttackPending) {
         this.cobwebPostAttackPending = false;
         this.flushDeferredPackets();
      }
   }

   public boolean shouldSuppressLavaSprint(Player var1) {
      AttackAuraModule var2 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
      return var2 != null
         && var2.isEnabled()
         && var2.currentTarget() != null
         && (this.canUseLavaCritical(var1) || this.canAttemptCobwebCritical(var1) && var1.fallDistance > 0.0);
   }

   private static int __adl_guard_ea95076a8aed55f8() {
      return 958533899;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/combat/CriticalsModule", CriticalsModule.class);
   }
}
