package ru.skycore.module.combat;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.WebIgnoreModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredDcClass;
import ru.skycore.recovered.RecoveredDeClass;
import ru.skycore.recovered.RecoveredDfClass;
import ru.skycore.recovered.RecoveredDgClass;
import ru.skycore.recovered.RecoveredDkClass;
import ru.skycore.recovered.RecoveredDlClass;
import ru.skycore.recovered.RecoveredDpClass;
import ru.skycore.recovered.RecoveredDsClass;
import ru.skycore.recovered.RecoveredDxClass;
import ru.skycore.recovered.RecoveredDyClass;
import ru.skycore.recovered.RecoveredDzClass;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredEbClass;
import ru.skycore.recovered.RecoveredEdClass;
import ru.skycore.recovered.RecoveredEeClass;
import ru.skycore.recovered.RecoveredEfClass;
import ru.skycore.recovered.RecoveredEgClass;
import ru.skycore.recovered.RecoveredEhClass;
import ru.skycore.recovered.RecoveredEjClass;
import ru.skycore.recovered.RecoveredEkClass;
import ru.skycore.recovered.RecoveredElClass;
import ru.skycore.recovered.RecoveredEnClass;
import ru.skycore.recovered.RecoveredEoClass;
import ru.skycore.recovered.RecoveredEpClass;
import ru.skycore.recovered.RecoveredErClass;
import ru.skycore.recovered.RecoveredEsClass;
import ru.skycore.recovered.RecoveredEuClass;
import ru.skycore.recovered.RecoveredEvClass;
import ru.skycore.recovered.RecoveredFaClass;
import ru.skycore.recovered.RecoveredPvClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.recovered.RecoveredXsClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class CrystalAuraModule extends Module implements RecoveredRaClass {
   private int crystalAttemptCount;
   private int lastAttackedCrystalId;
   private static final int PREDICT_TICKS = 2;
   private Item pendingItem;
   private final ModeSetting auraMode = this.add(new ModeSetting("Режим", "ReallyWorld", "ReallyWorld", "Vannila"));
   private final BooleanSetting test;
   private BlockPos lastCrystalTryBase;
   private final DoubleSetting targetRange;
   private final BooleanSetting obsidian;
   private int emptyTicks;
   private final ModeSetting movementCorrection;
   private int breakAfterMovementId;
   private int rapidPostDigTargetId;
   private BlockPos pendingBase;
   private final DoubleSetting digRange;
   private boolean burrowFlattenActive;
   private final BooleanSetting hiding;
   private final RecoveredEhClass digOptions;
   private int lastCrystalTryTick;
   private int focusFails;
   private BlockPos lastPlacedSupport;
   private final HashMap<BlockPos, Integer> failedDig;
   private final DoubleSetting breakRange;
   private int legitSlot;
   private BlockPos ownCrystal;
   private BlockPos burrowFollowupStand;
   private final BooleanSetting reallyworld12111;
   private BlockPos crystalAfterMovement;
   private int skycoreLastActionTick;
   private BlockPos earlyMiningPos;
   private int pendingFootRetryStartTick;
   private int earlyMiningTick;
   private BlockPos lastRequestedSupport;
   private BlockPos cycleBase;
   private BlockPos crystalAttemptBase;
   private final BooleanSetting autoDig;
   private BlockPos footCrystalAfter;
   private final RecoveredPvClass animations;
   private CrystalAuraModule.FootSpot refreshedFootSpot;
   private final RecoveredDxClass timer;
   private final RecoveredDkClass readyCrystalRetry;
   public static final CrystalAuraModule INSTANCE = new CrystalAuraModule();
   private final List<CrystalAuraModule.PlacementPulse> pulses;
   private final DoubleSetting obsidianRange;
   private final CrystalAuraModule_ci vanillaAura;
   private final BooleanSetting rage;
   private final DoubleSetting minDamage;
   private final HashMap<BlockPos, Integer> failedCrystalBases;
   private int burrowFollowupTargetId;
   private int ownCrystalTick;
   private int burrowFollowupTick;
   private int lastCrystalActionTick;
   private BlockPos supportStackTarget;
   private int supportTick;
   private final DoubleSetting maxSelfDamage;
   private BlockPos footDigBase;
   private final HashMap<BlockPos, Integer> brokenDig;
   private final RecoveredEeClass miner;
   private long noPlaceSinceMs;
   private int aimedCrystalId;
   private BlockPos burrowLegsPos;
   private boolean earlyMiningResult;
   private final DoubleSetting delay;
   private BlockPos miningPulse;
   private int pendingTick;
   private int lockedTargetId;
   private boolean skycoreTestRunning;
   private final BooleanSetting raytrace;
   private BlockPos lockedFootBase;
   private int displacedTick;
   private final DoubleSetting placeRange;
   private final BooleanSetting legit;
   private final ModeSetting animationMode = this.add(new ModeSetting("Анимации", "Текущая", "Текущая", "Новая"));
   private BlockPos forceDigPos;
   private int rapidPostDigTick;
   private BlockPos displacedBase;
   private static final float SAFE_INTERACTION_RANGE = 3.0F;
   private boolean pendingCrystal;
   private int lastAttackedCrystalTick;
   private BlockPos lastAttackedCrystalBase;
   private int crystalClaimFailures;
   private float miningProgress;
   private int aimedCrystalTick;
   private final RecoveredEkClass interaction;
   private BlockPos pendingFootRetryCell;
   private BlockPos lockedTargetStand;
   private BlockPos stickyBase;
   private BlockPos focusSpot;
   private long miningPulseTime;
   private static final int FOCUS_FAIL_LIMIT = 2;
   private boolean yieldingToWebTrap;
   private int requestedSupportTick;
   private boolean crystalAwaitingSpawn;
   private static final long NO_PLACE_DIG_MS = 100L;
   private boolean supportAwaitingConfirmation;
   private BlockPos rapidPostDigBase;
   private BlockPos footDigUpper;
   private final RecoveredDsClass testFootLock;
   private float breakAfterMovementRange;
   private BlockPos crystalAfterSupport;
   private static final int[][] FOOT_NEIGHBORS = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
   private float displacedDamage;

   private void markCrystalAction() {
      if (Minecraft.getInstance().player != null) {
         this.lastCrystalActionTick = Minecraft.getInstance().player.tickCount;
      }

      this.timer.reset();
   }

   private boolean isBlacklisted(BlockPos var1) {
      Integer var2 = this.failedDig.get(var1);
      if (var2 == null) {
         return false;
      }

      if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.tickCount <= var2) {
         return true;
      }

      this.failedDig.remove(var1);
      return false;
   }

   private boolean tryQueueFootCrystal() {
      return this.tryStickyReadyExplode(
         Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
         RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F),
         this.crystalCycleReady()
      );
   }

   @Native
   private boolean attackCrystal(EndCrystal var1, float var2) {
      if (!RecoveredEaClass.canInteract()) {
         return false;
      }

      if (this.waitingForCrystalRemoval(var1)) {
         return false;
      }

      if (this.canAttackCrystalRay(var1, var2)) {
         return this.hitCrystal(var1);
      }

      Vec3 var3 = Minecraft.getInstance().player.getEyePosition();
      Vec3 var4 = RecoveredEjClass.visibleCrystalBreakAim(var1, var3, var2);
      if (var4 == null) {
         return false;
      }

      Vector2f var5 = RecoveredEjClass.aim(var3, var4);
      if (!this.claimCrystalRotation(var5)) {
         if (!RecoveredEbClass.claimedRecently(this, 0)) {
            return false;
         }

         this.breakAfterMovementId = var1.getId();
         this.breakAfterMovementRange = var2;
         return true;
      } else {
         double var6 = RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), RecoveredEvClass.crystalBounds(var1.position()));
         if (var6 > (double)var2 * var2) {
            this.aimedCrystalId = -1;
            this.aimedCrystalTick = -100;
            RecoveredEbClass.reopenClaimForTick();
            return false;
         }

         if (this.canAttackCrystalRay(var1, var2)) {
            return this.hitCrystal(var1);
         }

         this.breakAfterMovementId = var1.getId();
         this.breakAfterMovementRange = var2;
         return true;
      }
   }

   private void abandonFocusSpot() {
      BlockPos var1 = this.focusSpot;
      this.focusSpot = null;
      this.focusFails = 0;
      if (var1 != null) {
         this.blacklistDig(var1);
         this.blacklistDig(var1.above());
         this.clearStickyIf(var1);
         if (var1.equals(this.lockedFootBase)) {
            this.clearFootLock();
         }

         if (var1.equals(this.forceDigPos) || var1.equals(this.footDigBase) || var1.equals(this.footDigUpper)) {
            this.forceDigPos = null;
            this.footDigBase = null;
            this.footDigUpper = null;
         }
      }

      this.abortFootDig();
      this.clearPending();
      this.emptyTicks = 0;
   }

   private void rejectItemBlockedSupport(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         this.failedDig.put(var1.immutable(), Minecraft.getInstance().player.tickCount + 12);
         this.clearStickyIf(var1);
         if (var1.equals(this.lockedFootBase)) {
            this.clearFootLock();
         }

         if (var1.equals(this.forceDigPos)) {
            this.forceDigPos = null;
         }

         if (var1.equals(this.footDigBase)) {
            this.footDigBase = null;
         }

         if (var1.equals(this.supportStackTarget)) {
            this.supportStackTarget = null;
         }
      }
   }

   private boolean tryFastConfirmedCycle(boolean var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var1
         && var2
         && var3.player != null
         && var3.level != null
         && !this.crystalAwaitingSpawn
         && !this.supportAwaitingConfirmation
         && this.pendingItem == null
         && this.lastAttackedCrystalBase != null
         && this.lastAttackedCrystalBase.equals(this.cycleBase)
         && var3.player.tickCount - this.lastAttackedCrystalTick <= this.crystalSpawnWaitTicks() + 2
         && var3.level.getEntity(this.lastAttackedCrystalId) == null) {
         BlockPos var4 = this.lastAttackedCrystalBase;
         return !this.isFailedCrystalBase(var4)
               && !this.awaitingSupport(var4)
               && var3.level.getBlockState(var4.above()).isAir()
               && !RecoveredEdClass.occupied(var4.above())
            ? this.tryReplaceAfterExplode(true)
            : false;
      } else {
         return false;
      }
   }

   private CrystalAuraModule.FootSpot findReadyFootCrystal(List var1, Vec3 var2, float var3, List var4) {
      Player var5 = this.nearestTarget(var1);
      if (var5 != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
         double var6 = this.searchRange();
         if (RecoveredEdClass.distanceSquared(var2, var5.getBoundingBox()) > var6 * var6) {
            return null;
         }

         BlockPos var8 = RecoveredEdClass.standingBlock(var5);
         double var9 = this.searchRange();
         double var10000 = var9 * var9;
         float var13 = -Float.MAX_VALUE;
         CrystalAuraModule.FootSpot var14 = null;

         for (int[] var18 : FOOT_NEIGHBORS) {
            for (int var19 = -1; var19 <= 0; var19++) {
               BlockPos var20 = var8.offset(var18[0], var19, var18[1]);
               if (!(RecoveredEdClass.distanceSquared(var2, var20) > this.crystalPlacementRange(var20) * this.crystalPlacementRange(var20))
                  && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var20))
                  && !this.isFailedCrystalBase(var20)
                  && Minecraft.getInstance().level.getBlockState(var20.above()).isAir()
                  && !this.crystalCellBlocked(var20)) {
                  Vec3 var21 = RecoveredEdClass.blast(var20);
                  float var22 = RecoveredEdClass.damage(var21, var5, var5.getBoundingBox());
                  if (!(var22 < (this.rageFootMode() ? 0.0F : this.minDamage.get().floatValue()))) {
                     float var23 = RecoveredEdClass.damage(var21, Minecraft.getInstance().player, Minecraft.getInstance().player.getBoundingBox());
                     float var24 = 0.0F;
                     if (var4 != null) {
                        for (Object var26 : var4) {
                           if (var26 instanceof LivingEntity var27 && var27 != Minecraft.getInstance().player) {
                              var24 = Math.max(var24, RecoveredEdClass.damage(var21, var27, var27.getBoundingBox()));
                           }
                        }
                     }

                     if (!RecoveredEfClass.rejected(var23, var24, var22, this.maxSelfDamage.get().floatValue(), var3)) {
                        float var31 = var22 * 10.0F - var23 - var24 * 4.0F;
                        if (var31 > var13) {
                           var13 = var31;
                           var14 = new CrystalAuraModule.FootSpot(var8, var20.immutable(), var22, CrystalAuraModule.FootAction.CRYSTAL);
                        }
                     }
                  }
               }
            }
         }

         return var14;
      } else {
         return null;
      }
   }

   private BlockPos recentSupport() {
      return this.lastRequestedSupport != null && Minecraft.getInstance().player.tickCount - this.requestedSupportTick <= 20 ? this.lastRequestedSupport : null;
   }

   private void syncFootTarget(List var1) {
      Player var2 = this.nearestTarget(var1);
      BlockPos var3 = var2 == null ? null : RecoveredEdClass.standingBlock(var2);
      if (this.burrowFollowupStand != null
         && (
            var2 == null
               || !RecoveredDcClass.eligible(
                  this.burrowFollowupTargetId, var2.getId(), this.burrowFollowupStand, var3, Minecraft.getInstance().player.tickCount - this.burrowFollowupTick
               )
         )) {
         this.burrowFollowupStand = null;
         this.burrowFollowupTargetId = -1;
      }

      if (this.lockedTargetStand != null) {
         if (var2 != null
            && var2.getId() == this.lockedTargetId
            && var3 != null
            && this.lockedFootBase != null
            && RecoveredEdClass.footBaseRelevantToMovingTarget(this.lockedFootBase, var3)) {
            this.lockedTargetStand = var3.immutable();
         } else if (var2 == null || !RecoveredEdClass.sameTargetPosition(this.lockedTargetId, this.lockedTargetStand, var2.getId(), var3)) {
            BlockPos var4 = this.lockedFootBase;
            this.abortFootDig();
            this.clearPending();
            this.supportAwaitingConfirmation = false;
            this.crystalAfterSupport = null;
            this.supportStackTarget = null;
            this.lastPlacedSupport = null;
            this.ownCrystal = null;
            this.crystalAwaitingSpawn = false;
            this.crystalAttemptBase = null;
            this.crystalAttemptCount = 0;
            if (var4 != null) {
               this.clearStickyIf(var4);
            }

            this.cycleBase = null;
            this.clearFootLock();
            RecoveredEbClass.release(this);
         }
      }
   }

   private int crystalSpawnWaitTicks() {
      Minecraft var1 = Minecraft.getInstance();
      int var2 = 0;
      if (var1.getConnection() != null && var1.player != null) {
         PlayerInfo var3 = var1.getConnection().getPlayerInfo(var1.player.getUUID());
         if (var3 != null) {
            var2 = var3.getLatency();
         }
      }

      return RecoveredDlClass.waitTicks(var2);
   }

   public boolean isVanillaModeActive() {
      return this.isEnabled() && !this.test.get() && this.auraMode.is("Vannila");
   }

   public void onCrystalSpawnApplied(ClientboundAddEntityPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && var1 != null
         && var1.getType() == EntityTypes.END_CRYSTAL
         && var2.level != null
         && var2.player != null
         && var2.level.getEntity(var1.getId()) instanceof EndCrystal) {
         BlockPos var3 = BlockPos.containing(var1.getX(), var1.getY() - 1.0, var1.getZ());
         if (var3.equals(this.crystalAttemptBase)) {
            this.confirmCrystalSpawn(var3);
         } else if (this.failedCrystalBases.containsKey(var3)) {
            this.failedCrystalBases.remove(var3);
            this.failedDig.remove(var3);
         }
      }
   }

   private boolean isFullyInsideBlocks(Player var1) {
      if (var1 != null && Minecraft.getInstance().level != null) {
         BlockPos var2 = this.legsBlock(var1);
         BlockPos var3 = BlockPos.containing(var1.getX(), var1.getY() + 0.95, var1.getZ());
         return this.isOccupyingSolid(var2, Minecraft.getInstance().level.getBlockState(var2))
            && this.isOccupyingSolid(var3, Minecraft.getInstance().level.getBlockState(var3));
      } else {
         return false;
      }
   }

   public boolean isRotating() {
      if (this.isVanillaModeActive()) {
         return this.vanillaAura.isVanillaRotating();
      }

      int var1 = !RecoveredEbClass.claimedRecently(this, 2) && !RecoveredEbClass.claimedRecently(this.miner, 2) ? 0 : 1;
      return this.isReallyWorldModeActive() && (this.isBusy() || var1 != 0 || RecoveredFaClass.ownsRotationLoop());
   }

   private boolean recordCrystalPlacementFailure(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         if (this.crystalAttemptBase != null && this.crystalAttemptBase.equals(var1)) {
            this.crystalAttemptCount++;
         } else {
            this.crystalAttemptBase = var1.immutable();
            this.crystalAttemptCount = 1;
         }

         if (Minecraft.getInstance().level != null && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1))) {
            this.crystalAwaitingSpawn = false;
            this.ownCrystal = null;
            if (RecoveredDlClass.exhausted(this.crystalAttemptCount)) {
               this.suppressUnconfirmedCrystalBase(var1);
               return true;
            } else {
               this.armCycleBase(var1);
               this.crystalAfterSupport = var1.immutable();
               return false;
            }
         } else {
            return this.crystalAttemptCount >= 2;
         }
      } else {
         return false;
      }
   }

   private float searchRange() {
      return Math.max(this.actionRange(), Math.max(this.obsidianActionRange(), this.digActionRange()));
   }

   private boolean releasePlayerOccupiedSupport(BlockPos var1) {
      if (!this.playerOccupiesSupport(var1)) {
         return false;
      }

      this.displacedBase = var1.immutable();
      this.displacedDamage = this.supportDamage(var1);
      this.displacedTick = Minecraft.getInstance().player.tickCount;
      if (var1.equals(this.pendingBase)) {
         this.clearPending();
      }

      if (var1.equals(this.lockedFootBase)) {
         this.clearFootLock();
      }

      this.clearStickyIf(var1);
      if (var1.equals(this.crystalAfterSupport)) {
         this.crystalAfterSupport = null;
      }

      if (var1.equals(this.cycleBase)) {
         this.cycleBase = null;
      }

      if (var1.equals(this.supportStackTarget)) {
         this.supportStackTarget = null;
      }

      if (var1.equals(this.lastPlacedSupport)) {
         this.lastPlacedSupport = null;
         this.supportAwaitingConfirmation = false;
         this.supportTick = -100;
      }

      if (var1.equals(this.forceDigPos) || var1.above().equals(this.forceDigPos) || var1.equals(this.footDigBase)) {
         this.abortFootDig();
      }

      BlockPos var2 = this.miner.method10();
      if (var1.equals(var2) || var1.above().equals(var2)) {
         this.miner.method8(this);
      }

      return true;
   }

   private void primeCrystalRotation(BlockPos var1) {
      if (var1 != null && RecoveredEjClass.findItem(Items.END_CRYSTAL, true) != -1 && Minecraft.getInstance().player != null) {
         this.claimCrystalPlacementRotation(var1);
         this.crystalAfterMovement = var1.immutable();
      }
   }

   public CrystalAuraModule() {
      super("Crystal Aura", "Allax babax", Category.COMBAT);
      this.animations = new RecoveredPvClass();
      this.targetRange = this.add(new DoubleSetting("Радиус цели", 8.0, 4.0, 12.0, 0.5));
      this.placeRange = this.add(new DoubleSetting("Дальность установки", 3.0, 1.0, 6.0, 0.1));
      this.obsidianRange = this.add(new DoubleSetting("Дальность обсидиана", 3.0, 1.0, 6.0, 0.1));
      this.digRange = this.add(new DoubleSetting("Дистанция подкопа", 3.0, 1.0, 6.0, 0.1));
      this.breakRange = this.add(new DoubleSetting("Дальность взрыва", 3.0, 1.0, 6.0, 0.1));
      this.minDamage = this.add(new DoubleSetting("Мин. урон врагу", 3.0, 1.0, 20.0, 0.5));
      this.maxSelfDamage = this.add(new DoubleSetting("Макс. урон себе", 8.0, 0.0, 20.0, 0.5));
      this.delay = this.add(new DoubleSetting("Задержка в тиках", 0.0, 0.0, 5.0, 1.0));
      this.rage = this.add(new BooleanSetting("Rage", true));
      this.raytrace = this.add(new BooleanSetting("Рейтрейс", false));
      this.hiding = this.add(new BooleanSetting("Скрытие", false));
      this.obsidian = this.add(new BooleanSetting("Ставить обсидиан", true));
      this.legit = this.add(new BooleanSetting("Легитный", false));
      this.movementCorrection = this.add(new ModeSetting("Коррекция движения", "Сфокусированная", "Выкл", "Сфокусированная"));
      this.reallyworld12111 = this.add(new BooleanSetting("Reallyworld 1.21.11", false));
      this.autoDig = this.add(new BooleanSetting("Авто подкоп", true));
      this.test = this.add(new BooleanSetting("Test", false));
      this.testFootLock = new RecoveredDsClass();
      this.skycoreLastActionTick = -100;
      this.vanillaAura = CrystalAuraModule_ci.INSTANCE;
      this.supportTick = -100;
      this.pendingTick = -100;
      this.breakAfterMovementId = -1;
      this.aimedCrystalId = -1;
      this.aimedCrystalTick = -100;
      this.timer = new RecoveredDxClass();
      this.interaction = new RecoveredEkClass();
      this.lastCrystalTryTick = -100;
      this.rapidPostDigTick = -100;
      this.rapidPostDigTargetId = -1;
      this.pendingFootRetryStartTick = -100;
      this.lockedTargetId = -1;
      this.earlyMiningTick = -100;
      this.readyCrystalRetry = new RecoveredDkClass();
      this.burrowFollowupTargetId = -1;
      this.burrowFollowupTick = -100;
      this.lastCrystalActionTick = -100;
      this.lastAttackedCrystalId = -1;
      this.lastAttackedCrystalTick = -100;
      this.displacedTick = -100;
      this.animationMode.visibleWhen(() -> true);
      this.rage.visibleWhen(() -> this.auraMode.is("ReallyWorld") && !this.test.get());
      this.hiding.visibleWhen(() -> this.auraMode.is("ReallyWorld") || this.test.get());
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.onDisable();
         RecoveredElClass.reset();
      });
      SkycoreClient.events().subscribe(MovementInputEvent.class, RecoveredElClass::fixInput);
      this.miner = RecoveredEeClass.INSTANCE;
      this.digOptions = new RecoveredEhClass();
      this.legitSlot = -1;
      this.failedDig = new HashMap<>();
      this.brokenDig = new HashMap<>();
      this.failedCrystalBases = new HashMap<>();
      this.ownCrystalTick = -100;
      this.requestedSupportTick = -100;
      this.pulses = new ArrayList<>();
   }

   private boolean hitCrystal(EndCrystal var1) {
      if (!RecoveredEaClass.canInteract() || this.waitingForCrystalRemoval(var1) || !this.canAttackCrystalRay(var1, this.breakActionRange())) {
         return false;
      }

      if (this.legit.get() && !this.equipLegit()) {
         return false;
      }

      Minecraft.getInstance().gameMode.attack(Minecraft.getInstance().player, var1);
      if (RecoveredEaClass.canInteract()) {
         return false;
      }

      this.lastAttackedCrystalId = var1.getId();
      this.lastAttackedCrystalTick = Minecraft.getInstance().player.tickCount;
      this.lastAttackedCrystalBase = BlockPos.containing(var1.getX(), var1.getY() - 0.2, var1.getZ());
      if (this.animationMode.is("Новая")) {
         this.animations.attack(var1);
      }

      Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
      RecoveredEbClass.markAction();
      this.primePlacementAfterAttack(var1);
      this.aimedCrystalId = -1;
      this.aimedCrystalTick = -100;
      return true;
   }

   private void expireDigState() {
      if (Minecraft.getInstance().player != null) {
         int var1 = Minecraft.getInstance().player.tickCount;
         if (!this.failedDig.isEmpty()) {
            this.failedDig.values().removeIf(var1xx -> var1 > var1xx);
         }

         if (!this.brokenDig.isEmpty()) {
            this.brokenDig.values().removeIf(var1xx -> var1 - var1xx > 6);
         }

         if (!this.failedCrystalBases.isEmpty()) {
            this.failedCrystalBases.values().removeIf(var1xx -> var1 > var1xx);
         }
      }
   }

   private List<Player> combatTargets() {
      List<Player> var1 = RecoveredEjClass.targets(this.targetRange.get().floatValue());
      Player var2 = AutoWebTrapModule.INSTANCE.crystalAuraTarget();
      return var2 != null && var1.contains(var2) ? List.of(var2) : var1;
   }

   private List<RecoveredErClass> predictTargets(List<Player> var1) {
      byte var2 = 2;
      ArrayList var3 = new ArrayList<>(var1);
      var3.sort(
         Comparator.<Player>comparingDouble(var0 -> RecoveredEjClass.eyeDistance(var0))
            .thenComparing((var0, var1x) -> Float.compare(var1x.getHealth() + var1x.getAbsorptionAmount(), var0.getHealth() + var0.getAbsorptionAmount()))
      );
      ArrayList var4 = new ArrayList();
      int var5 = Math.min(var3.size(), 6);

      for (int var6 = 0; var6 < var5; var6++) {
         Player var7 = (Player)var3.get(var6);
         AABB var8;
         if (!RecoveredEjClass.containsBlock(var7.getBoundingBox(), Blocks.COBWEB)) {
            RecoveredEpClass var9 = RecoveredEpClass.predict(var7, var2);
            var8 = var9.box != null ? var9.box : var7.getBoundingBox();
         } else {
            var8 = var7.getBoundingBox();
         }

         var4.add(new RecoveredErClass(var7, var8));
      }

      return var4;
   }

   private boolean recentlyBroken(BlockPos var1) {
      Integer var2 = this.brokenDig.get(var1);
      return var2 != null && Minecraft.getInstance().player != null && Minecraft.getInstance().player.tickCount - var2 <= 4;
   }

   private boolean isFootDigCell(BlockPos var1) {
      return var1 != null && (var1.equals(this.footDigBase) || var1.equals(this.footDigUpper));
   }

   private boolean serviceActiveDig(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      BlockPos var3 = this.miner.method10();
      if (var3 != null && var2.player != null && var2.level != null && this.pendingItem == null) {
         if (this.miner.method13() == RecoveredEeClass.State.STUCK) {
            this.requestDig(var3);
            this.blacklistDig(var3);
            return false;
         }

         if (this.miner.method13() != RecoveredEeClass.State.BROKEN
            && RecoveredEdClass.mineable(var2.level.getBlockState(var3))
            && !this.isBlacklisted(var3)
            && !(RecoveredEdClass.distanceSquared(var1, var3) > this.digActionRange() * this.digActionRange())) {
            this.miner.method7(this);
            this.advanceMiningOncePerTick(var3);
            if (this.miner.method13() == RecoveredEeClass.State.STUCK) {
               this.requestDig(var3);
               this.blacklistDig(var3);
               return false;
            } else {
               return var3.equals(this.miner.method10())
                  && this.miner.method13() != RecoveredEeClass.State.BROKEN
                  && RecoveredEdClass.mineable(var2.level.getBlockState(var3));
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void onSourcePreTick() {
      if (this.isEnabled()) {
         this.crystalAfterMovement = null;
         this.breakAfterMovementId = -1;
         WebIgnoreModule.INSTANCE.requestTemp(20);
         if (!this.test.get() && this.skycoreTestRunning) {
            this.skycoreTestRunning = false;
            this.resetReallyWorldRuntime();
         }

         if (this.isVanillaModeActive()) {
            if (!this.vanillaAura.isEnabled()) {
               this.resetReallyWorldRuntime();
               Module.runSilently(() -> this.vanillaAura.setEnabled(true));
            }
         } else {
            if (this.vanillaAura.isEnabled()) {
               Module.runSilently(() -> this.vanillaAura.setEnabled(false));
            }

            if (this.test.get()) {
               if (!this.skycoreTestRunning) {
                  this.resetReallyWorldRuntime();
                  this.skycoreTestRunning = true;
               }

               this.runSkycoreTestTick();
            } else {
               if (this.skycoreTestRunning) {
                  this.resetReallyWorldRuntime();
                  this.skycoreTestRunning = false;
               }

               this.yieldingToWebTrap = false;
               if (Minecraft.getInstance().player != null
                  && Minecraft.getInstance().level != null
                  && Minecraft.getInstance().gameMode != null
                  && !Minecraft.getInstance().player.isSpectator()) {
                  this.expireDigState();
                  this.tickUnconfirmedCrystalSpawn();
                  AutoWebTrapModule.INSTANCE.runCombatTick();
                  Vec3 var1 = Minecraft.getInstance().player.getEyePosition();
                  List<Player> var2 = this.combatTargets();
                  if (var2.isEmpty()) {
                     AutoWebTrapModule.INSTANCE.runCombatTick();
                     this.stickyBase = null;
                     this.emptyTicks = 0;
                     this.noPlaceSinceMs = 0L;
                     this.forceDigPos = null;
                     this.footDigBase = null;
                     this.footDigUpper = null;
                     this.clearFootLock();
                     this.refreshedFootSpot = null;
                     this.footCrystalAfter = null;
                     this.focusSpot = null;
                     this.focusFails = 0;
                     this.burrowLegsPos = null;
                     this.burrowFlattenActive = false;
                     this.burrowFollowupStand = null;
                     this.burrowFollowupTargetId = -1;
                     this.cycleBase = null;
                     this.displacedBase = null;
                     this.displacedDamage = 0.0F;
                     this.displacedTick = -100;
                     this.supportAwaitingConfirmation = false;
                     this.crystalAfterSupport = null;
                     this.restoreLegit();
                     this.miner.method8(this);
                     RecoveredEbClass.release(this);
                     RecoveredFaClass.abandon();
                     return;
                  }

                  float var3 = Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F);
                  List<Player> var4 = RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F);
                  this.syncFootTarget(var2);
                  float var5 = this.actionRange();
                  boolean var6 = this.crystalCycleReady();
                  int var7 = RecoveredEjClass.findItem(Items.END_CRYSTAL, true) != -1 ? 1 : 0;
                  int var8 = RecoveredEjClass.findItem(Items.OBSIDIAN, true) != -1 ? 1 : 0;
                  if (AutoWebTrapModule.INSTANCE.shouldDeferCrystalAura(var2, var6, var7 != 0, var8 != 0, Minecraft.getInstance().player.tickCount, false)) {
                     this.yieldingToWebTrap = true;
                     this.clearPending();
                     this.miner.method8(this);
                     this.forceDigPos = null;
                     this.footDigBase = null;
                     this.footDigUpper = null;
                     this.clearFootLock();
                     this.refreshedFootSpot = null;
                     this.focusSpot = null;
                     this.crystalAfterSupport = null;
                     this.supportAwaitingConfirmation = false;
                     this.supportStackTarget = null;
                     this.cycleBase = null;
                     this.stickyBase = null;
                     this.footCrystalAfter = null;
                     this.burrowFollowupStand = null;
                     this.burrowFollowupTargetId = -1;
                     RecoveredEbClass.release(this);
                     AutoWebTrapModule.INSTANCE.runCombatTick();
                     return;
                  }

                  if (this.tryFastConfirmedCycle(var6, var7 != 0)) {
                     this.emptyTicks = 0;
                     RecoveredDzClass.touch();
                     return;
                  }

                  RecoveredDyClass var9 = RecoveredEdClass.bestBreak(
                     var2, var1, this.breakActionRange(), this.maxSelfDamage.get().floatValue(), this.minDamage.get().floatValue(), var3, var4
                  );
                  if (var9 != null) {
                     boolean var10 = this.attackCrystal(var9.crystal());
                     int var11 = var10 && this.breakAfterMovementId == var9.crystal().getId() ? 1 : 0;
                     if (var10 && var11 == 0) {
                        this.abortFootDig();
                        this.miner.method8(this);
                        this.aimedCrystalId = -1;
                        RecoveredDzClass.touch();
                        BlockPos var21 = BlockPos.containing(var9.crystal().getX(), var9.crystal().getY() - 0.2, var9.crystal().getZ());
                        if (RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var21))) {
                           this.armCycleBase(var21);
                        }

                        if (var7 != 0) {
                           this.tryReplaceAfterExplode(this.crystalCycleReady());
                        }

                        return;
                     }

                     if (var11 != 0) {
                        int var12 = Minecraft.getInstance().player.tickCount;
                        if (this.aimedCrystalId != var9.crystal().getId()) {
                           this.aimedCrystalId = var9.crystal().getId();
                           this.aimedCrystalTick = var12;
                        }

                        if (var12 - this.aimedCrystalTick <= 2) {
                           this.keepMiner();
                           return;
                        }

                        this.breakAfterMovementId = -1;
                     }
                  }

                  if (this.finishOwnCrystal(var3)) {
                     this.abortFootDig();
                     this.miner.method8(this);
                     RecoveredDzClass.touch();
                     if (var7 != 0 && this.tryReplaceAfterExplode(this.crystalCycleReady())) {
                        return;
                     }

                     return;
                  }

                  if (this.resolveSupportAttempt()) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (this.tryCrystalImmediatelyAfterSupport()) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (var7 != 0 && this.tryReplaceAfterExplode(var6)) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (var8 != 0 && this.tryRapidPostDigSupport(var2, var1, var3, var4)) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (var7 != 0 && this.tryUseOpenedDig(var2, var1, var3, var4, var8 != 0, var6)) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (this.crystalAwaitingSpawn || this.supportAwaitingConfirmation || this.pendingItem != null) {
                     this.keepMiner();
                     return;
                  }

                  RecoveredEoClass var16 = null;
                  if (var7 != 0) {
                     List<RecoveredErClass> var17 = this.predictTargets(var2);
                     if (!this.crystalAwaitingSpawn && this.pendingItem == null && !this.supportAwaitingConfirmation && this.forceDigPos == null) {
                        RecoveredEoClass var19 = RecoveredEdClass.bestPlacement(
                           var17,
                           var1,
                           var5,
                           this.breakActionRange(),
                           this.maxSelfDamage.get().floatValue(),
                           this.minDamage.get().floatValue(),
                           false,
                           var3,
                           var4,
                           this.existingSupportOptions()
                        );
                        if (var19 != null && !var19.obsidian() && var19.chain().isEmpty() && this.runWorldPlan(var19, var6)) {
                           this.emptyTicks = 0;
                           RecoveredDzClass.touch();
                           return;
                        }
                     }

                     if (this.serviceActiveDig(var1)) {
                        this.emptyTicks = 0;
                        RecoveredDzClass.touch();
                        return;
                     }

                     var16 = RecoveredEdClass.bestPlacement(
                        var17,
                        var1,
                        var5,
                        this.breakActionRange(),
                        this.maxSelfDamage.get().floatValue(),
                        this.minDamage.get().floatValue(),
                        this.obsidian.get() && var8 != 0,
                        var3,
                        var4,
                        this.digOptions(var2)
                     );
                  }

                  if (var7 == 0 && this.serviceActiveDig(var1)) {
                     this.emptyTicks = 0;
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (this.autoDig.get()
                     && this.obsidian.get()
                     && var8 != 0
                     && var7 != 0
                     && (var16 == null || this.preferFootUndercut(var16, var2))
                     && this.runFootSideUndercut(var2, var1, var6, var7 != 0, null)) {
                     this.emptyTicks = 0;
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (var16 != null && this.runWorldPlan(var16, var6)) {
                     this.emptyTicks = 0;
                     RecoveredDzClass.touch();
                     return;
                  }

                  this.emptyTicks++;
                  Player var18 = this.nearestTarget(var2);
                  double var20 = this.searchRange() * this.searchRange();
                  int var14 = var18 != null && RecoveredEdClass.distanceSquared(var1, var18.getBoundingBox()) <= var20 ? 1 : 0;
                  int var15 = var14 != 0 && this.continuePreviousDig() ? 1 : 0;
                  if (this.emptyTicks > 4 && var15 == 0) {
                     this.stickyBase = null;
                     this.emptyTicks = 0;
                     this.miner.method8(this);
                     this.focusSpot = null;
                     this.focusFails = 0;
                     this.forceDigPos = null;
                     this.footDigBase = null;
                     this.footDigUpper = null;
                     this.clearFootLock();
                     this.clearPending();
                     RecoveredEbClass.release(this);
                     RecoveredFaClass.abandon();
                  } else if (var15 == 0) {
                     this.miner.method8(this);
                     RecoveredEbClass.release(this);
                     RecoveredFaClass.abandon();
                  }
               } else {
                  this.miner.method8(this);
               }
            }
         }
      }
   }

   private boolean executePlacement(RecoveredEoClass var1, boolean var2) {
      if (var1 == null || this.releasePlayerOccupiedSupport(var1.base())) {
         return false;
      }

      if (this.pendingItem != null) {
         this.keepMiner();
         return true;
      }

      if (!var2 && !var1.obsidian()) {
         this.keepMiner();
         return false;
      }

      boolean var3 = var1.obsidian() ? this.queueSupport(var1.base(), Items.OBSIDIAN) : this.queueCrystal(var1.base());
      if (!var3) {
         this.keepMiner();
         return false;
      }

      this.miner.method8(this);
      this.stickyBase = var1.base().immutable();
      RecoveredDzClass.touch();
      RecoveredDzClass.reserve(var1.base());
      RecoveredDzClass.reserve(var1.base().above());
      if (var1.obsidian()) {
         this.lastRequestedSupport = var1.base().immutable();
         this.requestedSupportTick = Minecraft.getInstance().player.tickCount;
         this.footCrystalAfter = var1.base().immutable();
         this.timer.reset();
      }

      return true;
   }

   private boolean releaseItemBlockedCrystal(BlockPos var1) {
      if (!this.onlyDroppedItemsBlockCrystal(var1)) {
         return false;
      }

      if (var1.equals(this.lockedFootBase)) {
         this.clearFootLock();
      }

      this.clearStickyIf(var1);
      if (var1.equals(this.crystalAfterSupport)) {
         this.crystalAfterSupport = null;
      }

      if (var1.equals(this.cycleBase)) {
         this.cycleBase = null;
      }

      return true;
   }

   private boolean hasAnyReadySupport(List var1, Vec3 var2, float var3, List var4) {
      BlockPos var5 = this.pickStickyReadyBase();
      if (var5 != null && this.supportDealsEnough(var5)) {
         return true;
      }

      CrystalAuraModule.FootSpot var6 = this.findReadyFootCrystal(var1, var2, var3, var4);
      return var6 != null;
   }

   private RecoveredEoClass bestWorldSupport(List<RecoveredErClass> var1, Vec3 var2, float var3, List var4) {
      if (Minecraft.getInstance().level != null && Minecraft.getInstance().player != null && var1 != null && !var1.isEmpty()) {
         float var5 = this.actionRange();
         float var6 = var5;
         double var7 = var5 * var5;
         double var9 = var6 * var6;
         float var11 = this.minDamage.get().floatValue();
         float var12 = this.maxSelfDamage.get().floatValue();
         int var13 = Mth.ceil(var5) + 1;
         BlockPos var14 = Minecraft.getInstance().player.blockPosition();
         float var16 = -Float.MAX_VALUE;
         RecoveredEoClass var17 = null;
         float var18 = -Float.MAX_VALUE;

         for (int var19 = var14.getX() - var13; var19 <= var14.getX() + var13; var19++) {
            for (int var20 = var14.getY() - var13; var20 <= var14.getY() + var13; var20++) {
               for (int var21 = var14.getZ() - var13; var21 <= var14.getZ() + var13; var21++) {
                  BlockPos var22 = new BlockPos(var19, var20, var21);
                  if (!this.isFailedCrystalBase(var22)
                     && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var22))
                     && !(RecoveredEdClass.distanceSquared(var2, var22) > var7)) {
                     Vec3 var23 = RecoveredEdClass.blast(var22);
                     if (!(var2.distanceToSqr(var23) > var9)
                        && Minecraft.getInstance().level.getBlockState(var22.above()).isAir()
                        && !RecoveredEdClass.occupied(var22.above())) {
                        float var24 = 0.0F;
                        double var25 = Double.MAX_VALUE;
                        byte var27 = 0;

                        for (RecoveredErClass var29 : var1) {
                           float var30 = RecoveredEdClass.damage(var23, var29.entity, var29.box);
                           if (var30 > var24) {
                              var24 = var30;
                           }

                           var25 = Math.min(var25, var23.distanceTo(var29.feet));
                           BlockPos var31 = RecoveredEdClass.standingBlock(var29.entity);
                           int var32 = Math.abs(var22.getX() - var31.getX());
                           int var33 = Math.abs(var22.getZ() - var31.getZ());
                           if (var22.getY() == var31.getY() && var32 + var33 == 1) {
                              var27 = 1;
                           }
                        }

                        if (!(var24 < var11)) {
                           float var35 = RecoveredEdClass.damage(var23, Minecraft.getInstance().player, Minecraft.getInstance().player.getBoundingBox());
                           float var36 = RecoveredEdClass.friendDamage(var23, var4);
                           if (!RecoveredEfClass.rejected(var35, var36, var24, var12, var3)) {
                              double var37 = Math.sqrt(RecoveredEdClass.distanceSquared(var2, var22));
                              float var38 = var24 * 12.0F - var35 * 8.0F - var36 * 5.0F - (float)var37 * 3.0F - (float)var25 * 4.0F;
                              if (this.displacedBase != null && Minecraft.getInstance().player.tickCount - this.displacedTick <= 40) {
                                 double var39 = Math.sqrt(var22.distSqr(this.displacedBase));
                                 var38 += Math.max(0.0F, 48.0F - (float)var39 * 12.0F - Math.abs(var24 - this.displacedDamage) * 5.0F);
                              }

                              if (var27 != 0 && var38 > var18) {
                                 var18 = var38;
                                 var17 = new RecoveredEoClass(var22.immutable(), var23, false, List.of(), var24, var35);
                              } else if (var27 == 0 && var38 > var16) {
                                 var16 = var38;
                                 new RecoveredEoClass(var22.immutable(), var23, false, List.of(), var24, var35);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var17;
      } else {
         return null;
      }
   }

   private boolean canAttackCrystalRay(EndCrystal var1, float var2) {
      return RecoveredEjClass.strictCrystalAttackRay(RecoveredEbClass.previousYaw(), RecoveredEbClass.previousPitch(), var2, var1);
   }

   private CrystalAuraModule.FootSpot findBurrowFollowupSpot(List var1, Vec3 var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (this.burrowFollowupStand != null && var3.level != null && var3.player != null) {
         Player var4 = this.nearestTarget(var1);
         BlockPos var5 = var4 == null ? null : RecoveredEdClass.standingBlock(var4);
         if (var4 == null
            || !RecoveredDcClass.eligible(
               this.burrowFollowupTargetId, var4.getId(), this.burrowFollowupStand, var5, var3.player.tickCount - this.burrowFollowupTick
            )) {
            this.burrowFollowupStand = null;
            this.burrowFollowupTargetId = -1;
            return null;
         }

         if (RecoveredEdClass.distanceSquared(var2, var4.getBoundingBox()) > this.searchRange() * this.searchRange()) {
            return null;
         }

         float var6 = Math.max(0.0F, var3.player.getHealth() + var3.player.getAbsorptionAmount() - 1.0F);
         List<Player> var7 = RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F);
         CrystalAuraModule.FootSpot var8 = this.findReadyFootCrystal(var1, var2, var6, var7);
         return var8 != null ? var8 : this.findFootSideSpot(var1, var2, var6, var7);
      } else {
         return null;
      }
   }

   public boolean isVisualHidingEnabled() {
      return this.isReallyWorldModeActive() && this.hiding.get();
   }

   private boolean playerOccupiesSupport(BlockPos var1) {
      return RecoveredEdClass.playerOccupiesCrystalColumn(var1);
   }

   private boolean finishForceDig(boolean var1) {
      if (this.forceDigPos == null) {
         return false;
      }

      if (this.burrowFlattenActive && this.forceDigPos.equals(this.burrowLegsPos)) {
         BlockPos var5 = this.forceDigPos;
         BlockState var6 = Minecraft.getInstance().level.getBlockState(var5);
         if (!var6.isAir() && !var6.canBeReplaced()) {
            if (RecoveredEeClass.State.BROKEN == this.miner.method13() && var5.equals(this.miner.method10())) {
               this.brokenDig.put(var5.immutable(), Minecraft.getInstance().player.tickCount);
               this.blacklistDig(var5);
               this.miner.method8(this);
               this.burrowFlattenActive = false;
               this.burrowLegsPos = null;
               this.burrowFollowupStand = null;
               this.burrowFollowupTargetId = -1;
               this.forceDigPos = null;
               return true;
            } else if (!RecoveredEdClass.mineable(var6)) {
               this.miner.method8(this);
               this.burrowFlattenActive = false;
               this.burrowLegsPos = null;
               this.forceDigPos = null;
               return true;
            } else {
               return false;
            }
         } else {
            this.brokenDig.put(var5.immutable(), Minecraft.getInstance().player.tickCount);
            this.miner.method8(this);
            this.burrowFlattenActive = false;
            this.burrowLegsPos = null;
            this.forceDigPos = null;
            return true;
         }
      } else {
         BlockPos var2 = this.forceDigPos;
         BlockState var3 = Minecraft.getInstance().level.getBlockState(var2);
         if ((var3.isAir() || var3.canBeReplaced()) && var2.equals(this.miner.method10()) && this.miner.method13() != RecoveredEeClass.State.BROKEN) {
            return true;
         }

         if (RecoveredEdClass.isSupport(var3) && !this.isFootDigCell(var2)) {
            this.miner.method8(this);
            this.forceDigPos = null;
            this.footCrystalAfter = var2.immutable();
            return true;
         }

         if (RecoveredEeClass.State.BROKEN == this.miner.method13() && var2.equals(this.miner.method10())) {
            this.brokenDig.put(var2.immutable(), Minecraft.getInstance().player.tickCount);
            this.miner.method8(this);
            if (!var3.isAir() && !var3.canBeReplaced()) {
               this.blacklistDig(var2);
               BlockPos var4 = this.footDigBase;
               this.forceDigPos = null;
               this.footDigBase = null;
               this.footDigUpper = null;
               if (var4 != null && var4.equals(this.lockedFootBase)) {
                  this.clearStickyIf(var4);
                  this.clearFootLock();
               }

               return true;
            } else {
               this.finishFootDig(var2, var1);
               return true;
            }
         } else if (!RecoveredEdClass.mineable(var3) || RecoveredEdClass.isSupport(var3) && !this.isFootDigCell(var2)) {
            this.miner.method8(this);
            if (!var3.canBeReplaced() || !var2.equals(this.footDigBase) && !var2.equals(this.footDigUpper)) {
               if (var3.canBeReplaced() && var1) {
                  this.placeAfterForceDig(var2);
               } else if (RecoveredEdClass.isSupport(var3)) {
                  this.forceDigPos = null;
                  this.footCrystalAfter = var2.immutable();
               } else {
                  this.forceDigPos = null;
               }
            } else {
               this.finishFootDig(var2, var1);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private void keepMiner() {
      if (this.miner.method9()) {
         if (this.miner.method14()) {
            this.miner.method8(this);
         } else {
            this.miner.method7(this);
         }
      }
   }

   public int visualActionSlot() {
      return this.isVisualHidingEnabled() && this.legitSlot >= 0 && Minecraft.getInstance().player != null ? this.legitSlot : -1;
   }

   private void resetReallyWorldRuntime() {
      this.rapidPostDigBase = null;
      this.rapidPostDigTargetId = -1;
      this.yieldingToWebTrap = false;
      this.testFootLock.reset();
      this.clearLegitSlot();
      this.miner.method8(this);
      this.interaction.end();
      RecoveredEbClass.release(this);
      this.pulses.clear();
      this.animations.clear();
      this.miningPulse = null;
      this.ownCrystal = null;
      this.lastRequestedSupport = null;
      this.stickyBase = null;
      this.emptyTicks = 0;
      this.noPlaceSinceMs = 0L;
      this.forceDigPos = null;
      this.footDigBase = null;
      this.footDigUpper = null;
      this.lockedFootBase = null;
      this.lockedTargetId = -1;
      this.lockedTargetStand = null;
      this.refreshedFootSpot = null;
      this.footCrystalAfter = null;
      this.focusSpot = null;
      this.focusFails = 0;
      this.burrowLegsPos = null;
      this.burrowFlattenActive = false;
      this.burrowFollowupStand = null;
      this.burrowFollowupTargetId = -1;
      this.cycleBase = null;
      this.displacedBase = null;
      this.displacedDamage = 0.0F;
      this.displacedTick = -100;
      this.lastCrystalActionTick = -100;
      this.lastAttackedCrystalId = -1;
      this.lastAttackedCrystalTick = -100;
      this.lastAttackedCrystalBase = null;
      this.lastCrystalTryTick = -100;
      this.lastCrystalTryBase = null;
      this.crystalAfterMovement = null;
      this.breakAfterMovementId = -1;
      this.earlyMiningTick = -100;
      this.earlyMiningPos = null;
      this.earlyMiningResult = false;
      this.crystalClaimFailures = 0;
      this.aimedCrystalId = -1;
      this.aimedCrystalTick = -100;
      this.supportAwaitingConfirmation = false;
      this.crystalAfterSupport = null;
      this.supportStackTarget = null;
      this.failedDig.clear();
      this.brokenDig.clear();
      this.failedCrystalBases.clear();
      this.crystalAttemptBase = null;
      this.crystalAttemptCount = 0;
      this.crystalAwaitingSpawn = false;
      this.clearPending();
      RecoveredEuClass.INSTANCE.invalidate();
      if (!AutoWebTrapModule.INSTANCE.isEnabled()) {
         RecoveredEbClass.reset();
      }

      RecoveredDzClass.reset();
      RecoveredEgClass.INSTANCE.method432();
      if (!AutoWebTrapModule.INSTANCE.isEnabled()) {
         RecoveredFaClass.hardReset();
      }

      this.lastPlacedSupport = null;
      this.supportTick = -100;
   }

   private boolean isFootDigTarget(BlockState var1, BlockPos var2) {
      if (var1.is(Blocks.COBWEB) || !RecoveredEdClass.mineable(var1) || RecoveredEdClass.isSupport(var1)) {
         return false;
      } else if (this.stickyBase != null && this.stickyBase.equals(var2)) {
         return false;
      } else {
         return this.lastPlacedSupport != null && this.lastPlacedSupport.equals(var2)
            ? false
            : this.footCrystalAfter == null || !this.footCrystalAfter.equals(var2);
      }
   }

   private RecoveredEhClass readyOnlyDigOptions() {
      this.digOptions.rejectedCrystalBases = this.failedCrystalBases.keySet();
      this.digOptions.enabled = false;
      this.digOptions.currentBlock = null;
      this.digOptions.progress = 0.0F;
      this.digOptions.blacklist = this.failedDig.keySet();
      this.digOptions.stickyBase = this.stickyBase != null ? this.stickyBase : this.recentSupport();
      this.applyReplacementPreference();
      this.digOptions.preferMaximumDamage = this.rage.get() || this.obsidian.get();
      this.digOptions.preferReadyPlacement = false;
      this.digOptions.fastExposure = true;
      this.digOptions.maxBlocks = 0;
      this.digOptions.maxAttempts = 0;
      this.digOptions.footY = Integer.MIN_VALUE;
      this.digOptions.standBlock = null;
      return this.digOptions;
   }

   private boolean isFootLevelPlan(RecoveredEoClass var1, List var2) {
      Player var3 = this.nearestTarget(var2);
      return var3 != null && var1 != null ? this.isFootLevelBase(var1.base(), var2) : false;
   }

   private boolean tryRapidPostDigSupport(List var1, Vec3 var2, float var3, List var4) {
      Minecraft var5 = Minecraft.getInstance();
      BlockPos var6 = this.rapidPostDigBase;
      if (var6 != null && var5.player != null && var5.level != null) {
         int var7 = var5.player.tickCount - this.rapidPostDigTick;
         Player var8 = this.nearestTarget(var1);
         if (var7 >= 0 && var7 <= 7 && var8 != null && var8.getId() == this.rapidPostDigTargetId && this.isFootLevelBase(var6, var1) && this.obsidian.get()) {
            BlockState var9 = var5.level.getBlockState(var6);
            if (RecoveredEdClass.isSupport(var9)) {
               this.rapidPostDigBase = null;
               this.stickyBase = var6.immutable();
               this.footCrystalAfter = var6.immutable();
               this.crystalAfterSupport = var6.immutable();
               return false;
            }

            if (var9.canBeReplaced() && this.pendingItem == null && var5.level.getBlockState(var6.above()).isAir()) {
               double var10 = this.obsidianActionRange() * this.obsidianActionRange();
               if (!(RecoveredEdClass.distanceSquared(var2, var6) > var10)
                  && RecoveredEdClass.placementFace(var6, var2, this.obsidianActionRange()) != null
                  && !this.releasePlayerOccupiedSupport(var6)
                  && !this.crystalCellBlocked(var6)) {
                  Vec3 var12 = RecoveredEdClass.blast(var6);
                  float var13 = RecoveredEdClass.damageWithVirtualSupport(var12, var8, var8.getBoundingBox(), var6, List.of());
                  if (var13 < (this.rageFootMode() ? 0.0F : this.minDamage.get().floatValue())) {
                     this.rapidPostDigBase = null;
                     return false;
                  }

                  float var14 = RecoveredEdClass.damageWithVirtualSupport(var12, var5.player, var5.player.getBoundingBox(), var6, List.of());
                  float var15 = 0.0F;
                  if (var4 != null) {
                     for (Object var17 : var4) {
                        if (var17 instanceof LivingEntity var18 && var18 != var5.player) {
                           var15 = Math.max(var15, RecoveredEdClass.damageWithVirtualSupport(var12, var18, var18.getBoundingBox(), var6, List.of()));
                        }
                     }
                  }

                  if (RecoveredEfClass.rejected(var14, var15, var13, this.maxSelfDamage.get().floatValue(), var3)) {
                     this.rapidPostDigBase = null;
                     return false;
                  }

                  if (var6.equals(this.miner.method10()) && var9.canBeReplaced()) {
                     this.miner.method8(this);
                  }

                  if (!this.queueSupport(var6, Items.OBSIDIAN)) {
                     return false;
                  }

                  this.rapidPostDigBase = null;
                  this.forceDigPos = null;
                  this.footDigBase = null;
                  this.footDigUpper = null;
                  this.lastRequestedSupport = var6.immutable();
                  this.requestedSupportTick = var5.player.tickCount;
                  this.stickyBase = var6.immutable();
                  this.footCrystalAfter = var6.immutable();
                  this.crystalAfterSupport = var6.immutable();
                  this.skycoreLastActionTick = var5.player.tickCount;
                  return true;
               } else {
                  return false;
               }
            } else {
               if (!var9.canBeReplaced()) {
                  this.rapidPostDigBase = null;
               }

               return false;
            }
         } else {
            this.rapidPostDigBase = null;
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean resolveSupportAttempt() {
      if (this.supportAwaitingConfirmation && this.lastPlacedSupport != null && Minecraft.getInstance().player != null && Minecraft.getInstance().level != null
         )
       {
         BlockPos var1 = this.lastPlacedSupport;
         BlockState var2 = Minecraft.getInstance().level.getBlockState(var1);
         boolean var3 = RecoveredEsClass.isPredictionPending(var1);
         if (RecoveredEdClass.isSupport(var2) && !var3) {
            this.pulses.add(new CrystalAuraModule.PlacementPulse(var1, false, System.currentTimeMillis()));
            if (this.animationMode.is("Новая")) {
               this.animations.place(var1, false);
            }

            this.supportAwaitingConfirmation = false;
            this.supportTick = -100;
            BlockPos var4 = this.supportStackTarget;
            int var5 = var4 != null && !var1.equals(var4) ? 1 : 0;
            this.resetAfterOwnSupport(var1);
            if (var5 != 0) {
               this.lastPlacedSupport = null;
               this.crystalAfterSupport = null;
               this.cycleBase = null;
               this.stickyBase = var4.immutable();
               this.footCrystalAfter = var4.immutable();
               if (this.queueSupport(var4, Items.OBSIDIAN)) {
                  this.lastRequestedSupport = var4.immutable();
                  this.requestedSupportTick = Minecraft.getInstance().player.tickCount;
               }

               return true;
            } else {
               this.supportStackTarget = null;
               if (RecoveredEjClass.findItem(Items.END_CRYSTAL, true) != -1) {
                  if (!this.queueCrystal(var1) && !this.playerOccupiesSupport(var1) && !this.onlyDroppedItemsBlockCrystal(var1)) {
                     this.crystalAfterSupport = var1.immutable();
                     this.primeCrystalRotation(var1);
                  }

                  return true;
               } else {
                  return false;
               }
            }
         } else {
            if (Minecraft.getInstance().player.tickCount - this.supportTick < (var3 ? Math.max(8, this.crystalSpawnWaitTicks() * 2) : 3)) {
               return true;
            }

            this.supportAwaitingConfirmation = false;
            this.lastPlacedSupport = null;
            this.supportTick = -100;
            if (RecoveredEdClass.onlyDroppedItemsAt(var1)) {
               this.rejectItemBlockedSupport(var1);
            } else if (var2.canBeReplaced()) {
               this.failedDig.put(var1.immutable(), Minecraft.getInstance().player.tickCount + 4);
               if (var1.equals(this.forceDigPos)) {
                  this.forceDigPos = null;
               }

               if (var1.equals(this.footDigBase)) {
                  this.footDigBase = null;
               }

               if (var1.equals(this.lockedFootBase)) {
                  this.clearFootLock();
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public float configuredCrystalBreakRange() {
      return this.breakRange.get().floatValue();
   }

   private void applyReplacementPreference() {
      if (Minecraft.getInstance().player != null && this.displacedBase != null && Minecraft.getInstance().player.tickCount - this.displacedTick <= 40) {
         this.digOptions.preferredBase = this.displacedBase;
         this.digOptions.preferredDamage = this.displacedDamage;
      } else {
         this.displacedBase = null;
         this.digOptions.preferredBase = null;
         this.digOptions.preferredDamage = 0.0F;
      }
   }

   public boolean isRaytraceEnabled() {
      return this.raytrace.get();
   }

   private boolean isOccupyingSolid(BlockPos var1, BlockState var2) {
      if (var2 != null && !var2.isAir() && !var2.canBeReplaced()) {
         return var2.getBlock() instanceof LiquidBlock
            ? false
            : !var2.getCollisionShape(Minecraft.getInstance().level, var1).isEmpty() || RecoveredEdClass.mineable(var2);
      } else {
         return false;
      }
   }

   private RecoveredEhClass existingSupportOptions() {
      this.digOptions.rejectedCrystalBases = this.failedCrystalBases.keySet();
      this.digOptions.supportRange = this.obsidianActionRange();
      this.digOptions.digRange = 0.0F;
      this.digOptions.enabled = false;
      this.digOptions.currentBlock = null;
      this.digOptions.progress = 0.0F;
      this.digOptions.blacklist = null;
      this.digOptions.stickyBase = this.stickyBase != null ? this.stickyBase : this.recentSupport();
      this.applyReplacementPreference();
      this.digOptions.preferMaximumDamage = this.rage.get() || this.obsidian.get();
      this.digOptions.preferReadyPlacement = false;
      this.digOptions.fastExposure = true;
      this.digOptions.maxBlocks = 0;
      this.digOptions.maxAttempts = 0;
      this.digOptions.footY = Integer.MIN_VALUE;
      this.digOptions.standBlock = null;
      return this.digOptions;
   }

   private void rememberActionSlot() {
      if (Minecraft.getInstance().player != null) {
         int var1 = this.legitSlot == -1 ? 1 : 0;
         if (var1 != 0) {
            this.legitSlot = Minecraft.getInstance().player.getInventory().getSelectedSlot();
         }

         if (this.hiding.get()) {
            if (var1 != 0) {
               RecoveredRoClass.hold(this.legitSlot, 8);
            } else {
               RecoveredRoClass.ensureHold(this.legitSlot, 8);
            }
         }
      }
   }

   public boolean isReallyWorldModeActive() {
      return this.isEnabled() && (this.test.get() || this.auraMode.is("ReallyWorld"));
   }

   private boolean attackCrystal(EndCrystal var1) {
      return this.attackCrystal(var1, this.breakActionRange());
   }

   private void suppressUnconfirmedCrystalBase(BlockPos var1) {
      this.suppressFailedCrystalBase(var1);
      Minecraft var2 = Minecraft.getInstance();
      if (var1 != null && var2.player != null) {
         int var3 = RecoveredDlClass.cooldownUntil(var2.player.tickCount);
         this.failedCrystalBases.put(var1.immutable(), var3);
         this.failedDig.put(var1.immutable(), var3);
         if (var1.equals(this.testFootLock.chosenBase())) {
            this.testFootLock.reset();
         }
      }
   }

   private boolean tryReplaceAfterExplode(boolean var1) {
      if (var1
         && !this.crystalAwaitingSpawn
         && this.pendingItem == null
         && !this.supportAwaitingConfirmation
         && this.cycleBase != null
         && Minecraft.getInstance().level != null) {
         BlockPos var2 = this.cycleBase;
         double var3 = this.crystalPlacementRange(var2);
         if (RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var2) > var3 * var3) {
            this.clearStickyIf(var2);
            if (var2.equals(this.lockedFootBase)) {
               this.clearFootLock();
            }

            this.cycleBase = null;
            return false;
         } else {
            if (!RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var2))) {
               this.cycleBase = null;
               return false;
            }

            if (this.releasePlayerOccupiedSupport(var2)) {
               return false;
            }

            if (this.releaseItemBlockedCrystal(var2)) {
               return false;
            }

            if (!this.supportDealsEnough(var2)) {
               this.clearStickyIf(var2);
               this.cycleBase = null;
               return false;
            }

            if (this.findOwnCrystal(var2.above()) == null && !RecoveredEdClass.occupied(var2.above())) {
               Vec3 var5 = RecoveredEdClass.blast(var2);
               float var6 = Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F);
               if (RecoveredEfClass.rejected(
                  RecoveredEdClass.damage(var5, Minecraft.getInstance().player),
                  RecoveredEdClass.friendDamage(var5, RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F)),
                  0.0F,
                  this.maxSelfDamage.get().floatValue(),
                  var6
               )) {
                  return false;
               } else if (this.pendingItem == null && !this.awaitingSupport(var2)) {
                  this.miner.method8(this);
                  this.armCycleBase(var2);
                  return this.queueCrystal(var2);
               } else {
                  this.armCycleBase(var2);
                  return true;
               }
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private boolean switchActionSlot(int var1) {
      if (var1 < 0 || var1 > 8 || Minecraft.getInstance().player == null) {
         return false;
      }

      if (!RecoveredEaClass.canSelect(var1)) {
         return false;
      }

      this.rememberActionSlot();
      return RecoveredEaClass.select(var1);
   }

   private boolean supportDealsEnough(BlockPos var1) {
      return this.rageFootMode() || this.supportDamage(var1) >= this.minDamage.get().floatValue();
   }

   private void abortFootDig() {
      if (this.burrowFlattenActive) {
         this.footDigBase = null;
         this.footDigUpper = null;
         if (this.forceDigPos != null && !this.forceDigPos.equals(this.burrowLegsPos)) {
            this.forceDigPos = this.burrowLegsPos;
         }
      } else if (this.forceDigPos != null || this.footDigBase != null || this.footDigUpper != null || this.miner.method9()) {
         boolean var1 = this.miner.method9();
         this.forceDigPos = null;
         this.footDigBase = null;
         this.footDigUpper = null;
         this.miner.method8(this);
         if (var1) {
            RecoveredFaClass.finish();
         }
      }
   }

   private void showMiningPulse(BlockPos var1) {
      this.miningPulse = var1.immutable();
      this.miningProgress = Mth.clamp(this.miner.method11(), 0.0F, 1.0F);
      this.miningPulseTime = System.currentTimeMillis();
   }

   private boolean runFootSideUndercut(List var1, Vec3 var2, boolean var3, boolean var4, CrystalAuraModule.FootSpot var5) {
      if (this.pendingItem != null) {
         this.keepMiner();
         return true;
      }

      if (this.lockedFootBase != null) {
         BlockPos var6 = this.lockedFootBase;
         double var7 = this.searchRange();
         boolean var9 = this.releasePlayerOccupiedSupport(var6);
         if (var9
            || Minecraft.getInstance().level.getBlockState(var6).is(Blocks.COBWEB)
            || Minecraft.getInstance().level.getBlockState(var6.above()).is(Blocks.COBWEB)
            || !this.isFootLevelBase(var6, var1)
            || RecoveredEdClass.distanceSquared(var2, var6) > var7 * var7
            || this.isBlacklisted(var6) && !RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var6))) {
            this.clearStickyIf(var6);
            this.clearFootLock();
            if (var6.equals(this.forceDigPos) || var6.above().equals(this.forceDigPos) || var6.equals(this.footDigBase)) {
               this.abortFootDig();
            }
         }
      }

      BlockPos var13 = var5 == null ? this.pickStickyReadyBase() : null;
      if (var13 != null && this.releasePlayerOccupiedSupport(var13)) {
         var13 = null;
      }

      if (var13 != null && this.lockedFootBase != null && !var13.equals(this.lockedFootBase)) {
         var13 = null;
      }

      if (var13 != null && !this.isFootLevelBase(var13, var1)) {
         this.clearStickyIf(var13);
         if (var13.equals(this.cycleBase)) {
            this.cycleBase = null;
         }

         var13 = null;
      }

      if (var4 && var13 != null && this.footUpperObstruction(var13) == null) {
         return this.tryStickyReadyExplode(
            Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
            RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F),
            var3
         );
      }

      if (var5 == null && var4 && this.lockedFootBase == null) {
         CrystalAuraModule.FootSpot var14 = this.findReadyFootCrystal(
            var1,
            var2,
            Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
            RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F)
         );
         if (var14 != null) {
            this.abortFootDig();
            this.lockFootSpot(var14, var1);
            this.footCrystalAfter = var14.pos().immutable();
            this.stickyBase = var14.pos().immutable();
            return this.tryStickyReadyExplode(
               Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
               RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F),
               var3
            );
         }
      }

      if (this.forceDigPos != null) {
         double var15 = this.digActionRange();
         if (RecoveredEdClass.distanceSquared(var2, this.forceDigPos) > var15 * var15 || this.isBlacklisted(this.forceDigPos)) {
            this.abortFootDig();
            this.clearFootLock();
            this.forceDigPos = null;
            this.footDigBase = null;
            this.footDigUpper = null;
         }
      }

      if (this.finishForceDig(RecoveredEjClass.findItem(Items.OBSIDIAN, true) != -1)) {
         return true;
      }

      if (this.forceDigPos != null) {
         BlockPos var17 = this.forceDigPos;
         BlockState var18 = Minecraft.getInstance().level.getBlockState(var17);
         if (RecoveredEdClass.isSupport(var18) && !this.isFootDigCell(var17)) {
            this.miner.method8(this);
            this.forceDigPos = null;
            this.footCrystalAfter = var17.immutable();
            this.stickyBase = var17.immutable();
            return true;
         } else {
            return this.requestResponsiveFootDig(var17);
         }
      } else {
         CrystalAuraModule.FootSpot var16 = var5;
         if (var16 == null && this.lockedFootBase != null) {
            var16 = this.footSpotForLockedBase(var1);
            if (var16 == null) {
               this.clearFootLock();
            }
         }

         if (var16 == null) {
            var16 = this.findFootSideSpot(
               var1,
               var2,
               Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
               RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F)
            );
         }

         if (var16 == null) {
            return false;
         }

         if (this.lockedFootBase == null) {
            this.lockFootSpot(var16, var1);
         }

         RecoveredDzClass.reserve(var16.pos());
         RecoveredDzClass.reserve(var16.pos().above());
         if (var16.action() == CrystalAuraModule.FootAction.CRYSTAL) {
            this.footCrystalAfter = var16.pos().immutable();
            this.stickyBase = var16.pos().immutable();
            return this.tryStickyReadyExplode(
               Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F),
               RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F),
               var3
            );
         }

         this.emptyTicks = 0;
         this.noPlaceSinceMs = 0L;
         this.digOptions.footY = var16.stand().getY();
         BlockState var8 = Minecraft.getInstance().level.getBlockState(var16.pos());
         if (var16.action() == CrystalAuraModule.FootAction.CLEAR_UPPER) {
            BlockPos var21 = this.footUpperObstruction(var16.pos());
            if (var21 != null
               && this.canClearFootUpper(var21)
               && !(RecoveredEdClass.distanceSquared(var2, var21) > this.digActionRange() * this.digActionRange())) {
               this.footDigBase = var16.pos().immutable();
               this.footDigUpper = var21.immutable();
               this.forceDigPos = var21.immutable();
               return this.requestResponsiveFootDig(var21);
            } else {
               return false;
            }
         } else if (var16.action() != CrystalAuraModule.FootAction.DIG && var16.action() != CrystalAuraModule.FootAction.DIG_SUPPORT) {
            if (var16.action() != CrystalAuraModule.FootAction.PLACE) {
               return false;
            }

            if (RecoveredEjClass.findItem(Items.OBSIDIAN, true) == -1) {
               return true;
            }

            BlockPos var20 = this.footUpperObstruction(var16.pos());
            if (var20 == null) {
               Blocks.AIR.defaultBlockState();
            } else {
               Minecraft.getInstance().level.getBlockState(var20);
            }

            if (var8.canBeReplaced()) {
               this.footDigBase = null;
               this.footDigUpper = null;
               this.forceDigPos = null;
               this.placeAfterForceDig(var16.pos());
               return true;
            } else if (var20 != null
               && this.canClearFootUpper(var20)
               && !(RecoveredEdClass.distanceSquared(var2, var20) > this.digActionRange() * this.digActionRange())) {
               this.footDigBase = var16.pos().immutable();
               this.footDigUpper = var20.immutable();
               this.forceDigPos = var20.immutable();
               return this.requestResponsiveFootDig(var20);
            } else {
               return false;
            }
         } else {
            int var19 = var16.action() == CrystalAuraModule.FootAction.DIG_SUPPORT
               ? (var8.is(Blocks.OBSIDIAN) && RecoveredEdClass.mineable(var8) ? 1 : 0)
               : (this.isFootDigTarget(var8, var16.pos()) ? 1 : 0);
            if (var19 == 0) {
               return false;
            }

            BlockPos var10 = var16.pos().immutable();
            BlockPos var11 = this.footUpperObstruction(var10);
            BlockState var12 = var11 == null ? Blocks.AIR.defaultBlockState() : Minecraft.getInstance().level.getBlockState(var11);
            this.footDigBase = var10;
            if (RecoveredEdClass.mineable(var12)) {
               this.footDigUpper = var11;
               this.forceDigPos = var11;
               if (!this.requestResponsiveFootDig(var11)) {
                  return false;
               }
            } else {
               if (!var12.isAir()) {
                  this.footDigBase = null;
                  return false;
               }

               this.footDigUpper = null;
               this.forceDigPos = var10;
               if (!this.requestResponsiveFootDig(var10)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private void blacklistDig(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         this.failedDig.put(var1.immutable(), Minecraft.getInstance().player.tickCount + 2);
      }
   }

   private void confirmCrystalSpawn(BlockPos var1) {
      if (this.crystalAttemptBase == null || this.crystalAttemptBase.equals(var1)) {
         int var2 = this.crystalAwaitingSpawn && var1 != null && var1.equals(this.crystalAttemptBase) ? 1 : 0;
         this.crystalAwaitingSpawn = false;
         this.crystalAttemptBase = null;
         this.crystalAttemptCount = 0;
         if (var1 != null) {
            if (var2 != 0) {
               this.pulses.add(new CrystalAuraModule.PlacementPulse(var1.above(), true, System.currentTimeMillis()));
               if (this.animationMode.is("Новая")) {
                  this.animations.place(var1.above(), true);
               }
            }

            this.failedCrystalBases.remove(var1);
            this.failedDig.remove(var1);
            if (var1.equals(this.crystalAfterSupport)) {
               this.crystalAfterSupport = null;
            }

            this.noteSpotSuccess(var1);
         }
      }
   }

   private BlockPos legsBlock(Player var1) {
      return BlockPos.containing(var1.getX(), var1.getY() + 0.05, var1.getZ());
   }

   private boolean crystalCycleReady() {
      return Minecraft.getInstance().player != null;
   }

   public boolean focusedMovementCorrection() {
      return this.isReallyWorldModeActive() && this.movementCorrection.is("Сфокусированная");
   }

   private boolean isFootLevelBase(BlockPos var1, List var2) {
      Player var3 = this.nearestTarget(var2);
      if (var3 != null && var1 != null) {
         BlockPos var4 = RecoveredEdClass.standingBlock(var3);
         int var5 = Math.abs(var1.getX() - var4.getX());
         int var6 = Math.abs(var1.getZ() - var4.getZ());
         return (var1.getY() == var4.getY() || var1.getY() == var4.getY() - 1) && var5 <= 1 && var6 <= 1 && var5 + var6 >= 1;
      } else {
         return false;
      }
   }

   private void placeAfterForceDig(BlockPos var1) {
      this.noPlaceSinceMs = 0L;
      this.emptyTicks = 0;
      if (!this.releasePlayerOccupiedSupport(var1)) {
         if (Minecraft.getInstance().level.getBlockState(var1).canBeReplaced()) {
            if (this.queueSupport(var1, Items.OBSIDIAN)) {
               this.forceDigPos = null;
               this.lastRequestedSupport = var1;
               this.requestedSupportTick = Minecraft.getInstance().player.tickCount;
               this.stickyBase = var1.immutable();
               this.footCrystalAfter = var1.immutable();
               this.timer.reset();
            } else {
               this.forceDigPos = null;
               this.footDigBase = null;
               this.footDigUpper = null;
               this.stickyBase = var1.immutable();
               this.footCrystalAfter = var1.immutable();
            }
         } else if (RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1))) {
            this.forceDigPos = null;
            this.stickyBase = var1.immutable();
            this.footCrystalAfter = var1.immutable();
            this.armCycleBase(var1);
            this.crystalAfterSupport = var1.immutable();
            this.primeCrystalRotation(var1);
            this.noteSpotSuccess(var1);
         } else {
            this.forceDigPos = null;
         }
      }
   }

   private boolean restoreLegit() {
      if (this.legitSlot == -1) {
         return true;
      }

      if (!RecoveredEaClass.select(this.legitSlot)) {
         return false;
      }

      if (this.hiding.get()) {
         RecoveredRoClass.refresh(4);
      }

      return true;
   }

   private void requestDig(BlockPos var1) {
      this.rememberActionSlot();
      if (this.recentlyBroken(var1)) {
         this.blacklistDig(var1);
         this.miner.method8(this);
         if (var1.equals(this.forceDigPos)) {
            this.forceDigPos = null;
            this.footDigBase = null;
            this.footDigUpper = null;
         }

         if (var1.equals(this.lockedFootBase) || this.lockedFootBase != null && var1.equals(this.lockedFootBase.above())) {
            this.clearStickyIf(this.lockedFootBase);
            this.clearFootLock();
         }
      } else {
         RecoveredDzClass.touch();
         RecoveredDzClass.reserve(var1);
         BlockPos var2 = this.miner.method10();
         RecoveredEeClass.State var3 = this.miner.method13();
         if (var3 == RecoveredEeClass.State.BROKEN && var1.equals(var2)) {
            this.brokenDig.put(var1.immutable(), Minecraft.getInstance().player.tickCount);
            BlockState var7 = Minecraft.getInstance().level.getBlockState(var1);
            int var5 = !var7.isAir() && !var7.canBeReplaced() ? 0 : 1;
            this.miner.method8(this);
            if (var5 == 0) {
               this.blacklistDig(var1);
               if (var1.equals(this.forceDigPos)) {
                  this.forceDigPos = null;
                  this.footDigBase = null;
                  this.footDigUpper = null;
               }

               if (var1.equals(this.lockedFootBase) || this.lockedFootBase != null && var1.equals(this.lockedFootBase.above())) {
                  this.clearStickyIf(this.lockedFootBase);
                  this.clearFootLock();
               }

               return;
            }

            this.noteSpotSuccess(var1);
            if (this.burrowFlattenActive && var1.equals(this.burrowLegsPos)) {
               this.burrowFlattenActive = false;
               this.burrowLegsPos = null;
               this.forceDigPos = null;
            } else if (this.forceDigPos != null && this.forceDigPos.equals(var1)) {
               this.finishFootDig(var1, true);
            }
         } else if (var3 == RecoveredEeClass.State.STUCK) {
            if (this.miner.method11() > 0.0F) {
               this.blacklistDig(var1);
            }

            this.noteSpotFailure(var1);
            if (this.burrowFlattenActive && var1.equals(this.burrowLegsPos)) {
               this.burrowFlattenActive = false;
               this.burrowLegsPos = null;
               this.burrowFollowupStand = null;
               this.burrowFollowupTargetId = -1;
            }

            if (this.forceDigPos != null && this.forceDigPos.equals(var1)) {
               this.forceDigPos = null;
            }

            this.miner.method8(this);
            RecoveredEbClass.release(this.miner);
            RecoveredFaClass.finish();
         } else {
            boolean var4 = this.miner.method6(this, var1);
            if ((var4 || var1.equals(this.miner.method10()) && this.miner.method13() == RecoveredEeClass.State.MINING) && this.pendingItem == null) {
               this.advanceMiningOncePerTick(var1);
            }
         }
      }
   }

   private boolean awaitingSupport(BlockPos var1) {
      return RecoveredEsClass.isPredictionPending(var1)
         || RecoveredEsClass.isPredictionPending(var1.above())
         || this.supportAwaitingConfirmation
            && var1.equals(this.lastPlacedSupport)
            && !RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1));
   }

   private float crystalPlacementRange(BlockPos var1) {
      return var1 != null && Minecraft.getInstance().level != null
         ? RecoveredEdClass.crystalSupportRange(Minecraft.getInstance().level.getBlockState(var1), this.actionRange(), this.obsidianActionRange())
         : this.actionRange();
   }

   private BlockPos findLowestVanillaStackCell(BlockPos var1, float var2) {
      if (var1 != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
         Vec3 var3 = Minecraft.getInstance().player.getEyePosition();

         for (int var4 = 1; var4 <= 4; var4++) {
            BlockPos var5 = var1.below(var4);
            BlockState var6 = Minecraft.getInstance().level.getBlockState(var5);
            if (!var6.canBeReplaced()) {
               if (!var6.isFaceSturdy(Minecraft.getInstance().level, var5, Direction.UP)) {
                  return null;
               }

               BlockPos var7 = var5.above();
               if (!Minecraft.getInstance().level.getBlockState(var7).canBeReplaced()) {
                  return null;
               }

               Vec3 var8 = new Vec3(var5.getX() + 0.5, var5.getY() + 1.0, var5.getZ() + 0.5);
               return var3.distanceToSqr(var8) <= var2 * var2 ? var7.immutable() : null;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public boolean isBusy() {
      return this.isEnabled() && (this.pendingItem != null || this.miner.method9());
   }

   private float breakActionRange() {
      return this.breakRange.get().floatValue();
   }

   private boolean canClearFootUpper(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().level != null) {
         BlockState var2 = Minecraft.getInstance().level.getBlockState(var1);
         return !var2.isAir()
            && !var2.is(Blocks.COBWEB)
            && RecoveredEdClass.mineable(var2)
            && !this.isBlacklisted(var1)
            && (this.lastPlacedSupport == null || !this.lastPlacedSupport.equals(var1));
      } else {
         return false;
      }
   }

   private void claimCrystalPlacementRotation(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         Vec3 var2 = RecoveredEjClass.visibleCrystalPlacementAim(var1, this.crystalPlacementRange(var1));
         if (var2 == null) {
            return;
         }

         Vector2f var3 = RecoveredEjClass.aim(Minecraft.getInstance().player.getEyePosition(), var2);
         RecoveredEbClass.reopenClaimForTick();
         RecoveredEbClass.claim(this, var3);
      }
   }

   public static float clampInteractionRange(float var0, float var1) {
      return Math.max(0.0F, Math.min(var0, var1));
   }

   private boolean tryUseOpenedDig(List var1, Vec3 var2, float var3, List var4, boolean var5, boolean var6) {
      BlockPos var7 = this.miner.method10();
      if (var7 != null && this.miner.method13() == RecoveredEeClass.State.BROKEN && Minecraft.getInstance().level.getBlockState(var7).canBeReplaced()) {
         BlockPos var8 = RecoveredEdClass.openedDigBase(
            var7, this.stickyBase, RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var7.below()))
         );
         BlockState var9 = Minecraft.getInstance().level.getBlockState(var8);
         int var10 = !RecoveredEdClass.isSupport(var9) ? 1 : 0;
         if ((var10 == 0 || this.obsidian.get() && var5 && var9.canBeReplaced())
            && Minecraft.getInstance().level.getBlockState(var8.above()).isAir()
            && !this.releasePlayerOccupiedSupport(var8)
            && !RecoveredEdClass.occupied(var8.above())) {
            double var11 = this.actionRange();
            Vec3 var13 = RecoveredEdClass.blast(var8);
            if (!(RecoveredEdClass.distanceSquared(var2, var8) > var11 * var11)
               && !(RecoveredEdClass.blastDistanceSquared(var2, var13) > this.breakActionRange() * this.breakActionRange())
               && (var10 == 0 || RecoveredEdClass.placementFace(var8, var2, (float)var11) != null)) {
               float var14 = 0.0F;

               for (Object var16 : var1) {
                  if (var16 instanceof Player var17) {
                     var14 = Math.max(
                        var14,
                        var10 != 0
                           ? RecoveredEdClass.damageWithVirtualSupport(var13, var17, var17.getBoundingBox(), var8, List.of())
                           : RecoveredEdClass.damage(var13, var17)
                     );
                  }
               }

               float var22 = var10 != 0
                  ? RecoveredEdClass.damageWithVirtualSupport(
                     var13, Minecraft.getInstance().player, Minecraft.getInstance().player.getBoundingBox(), var8, List.of()
                  )
                  : RecoveredEdClass.damage(var13, Minecraft.getInstance().player);
               float var23 = 0.0F;

               for (Object var18 : var4) {
                  if (var18 instanceof Player var19) {
                     var23 = Math.max(
                        var23,
                        var10 != 0
                           ? RecoveredEdClass.damageWithVirtualSupport(var13, var19, var19.getBoundingBox(), var8, List.of())
                           : RecoveredEdClass.damage(var13, var19)
                     );
                  }
               }

               if (!(var14 < this.minDamage.get().floatValue()) && !RecoveredEfClass.rejected(var22, var23, var14, this.maxSelfDamage.get().floatValue(), var3)
                  )
                {
                  this.brokenDig.put(var7.immutable(), Minecraft.getInstance().player.tickCount);
                  return this.executePlacement(new RecoveredEoClass(var8.immutable(), var13, var10 != 0, List.of(), var14, var22), var6);
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean noteSpotFailure(BlockPos var1) {
      return this.noteSpotFailure(var1, 2);
   }

   private boolean advanceMiningOncePerTick(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 != null && var2.player != null && var2.level != null && var2.gameMode != null) {
         int var3 = var2.player.tickCount;
         if (this.earlyMiningTick == var3 && var1.equals(this.earlyMiningPos)) {
            return this.earlyMiningResult;
         }

         this.earlyMiningTick = var3;
         this.earlyMiningPos = var1.immutable();
         this.earlyMiningResult = this.miner.method15(this.isTestModeActive());
         return this.earlyMiningResult;
      } else {
         return false;
      }
   }

   private void expireUnconfirmedCrystalSpawn(BlockPos var1) {
      if (var1 != null) {
         this.crystalAwaitingSpawn = false;
         this.ownCrystal = null;
         if (var1.equals(this.crystalAttemptBase) && RecoveredDlClass.exhausted(this.crystalAttemptCount)) {
            this.suppressUnconfirmedCrystalBase(var1);
         } else {
            this.armCycleBase(var1);
            this.crystalAfterSupport = var1.immutable();
            RecoveredEbClass.release(this);
         }
      }
   }

   private void noteSpotSuccess(BlockPos var1) {
      if (var1 != null && this.focusSpot != null && this.focusSpot.equals(var1)) {
         this.focusSpot = null;
         this.focusFails = 0;
      } else if (this.focusSpot == null) {
         this.focusFails = 0;
      }
   }

   private boolean queueCrystal(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 == null || var2.player == null || var2.level == null || var2.gameMode == null) {
         return false;
      }

      if (this.crystalAwaitingSpawn) {
         return false;
      }

      if (this.crystalCycleReady() && !this.isFailedCrystalBase(var1) && !this.awaitingSupport(var1)) {
         if (RecoveredEdClass.isSupport(var2.level.getBlockState(var1)) && var2.level.getBlockState(var1.above()).isAir()) {
            float var3 = this.crystalPlacementRange(var1);
            if (RecoveredEdClass.distanceSquared(var2.player.getEyePosition(), var1) > var3 * var3) {
               return false;
            }

            if (!this.releasePlayerOccupiedSupport(var1) && !this.releaseItemBlockedCrystal(var1) && !RecoveredEdClass.occupied(var1.above())) {
               int var4 = RecoveredEjClass.findItem(Items.END_CRYSTAL, true);
               if (var4 == -1) {
                  return false;
               }

               int var5 = RecoveredEaClass.canSelect(var4) && RecoveredEaClass.canInteract() ? 1 : 0;
               if (var5 != 0 && RecoveredEjClass.strictCrystalPick(var1, var3) != null && this.commitCrystal(var1)) {
                  return true;
               }

               if (!this.crystalAwaitingSpawn && !this.isFailedCrystalBase(var1)) {
                  Vec3 var6 = RecoveredEjClass.visibleCrystalPlacementAim(var1, var3);
                  if (var6 == null) {
                     return false;
                  }

                  Vector2f var7 = RecoveredEjClass.aim(var2.player.getEyePosition(), var6);
                  boolean var8 = this.claimCrystalRotation(var7);
                  if (this.crystalAwaitingSpawn || this.isFailedCrystalBase(var1)) {
                     return false;
                  }

                  if (!var8 && !RecoveredEbClass.claimedRecently(this, 0)) {
                     return false;
                  }

                  this.crystalAfterMovement = var1.immutable();
                  return true;
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      this.skycoreTestRunning = false;
      this.skycoreLastActionTick = -100;
      this.testFootLock.reset();
      if (this.vanillaAura.isEnabled()) {
         Module.runSilently(() -> this.vanillaAura.setEnabled(false));
      }

      this.resetReallyWorldRuntime();
   }

   private Player nearestTarget(List var1) {
      if (var1 != null && !var1.isEmpty()) {
         Player var2 = null;
         double var3 = Double.MAX_VALUE;

         for (Object var6 : var1) {
            if (var6 instanceof Player var7) {
               double var8 = RecoveredEjClass.eyeDistance(var7);
               if (var8 < var3) {
                  var3 = var8;
                  var2 = var7;
               }
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   private boolean tryRageFootBreak(List var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.level != null) {
         List<Player> var3 = RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F);

         for (Entity var5 : var2.level.entitiesForRendering()) {
            if (var5 instanceof EndCrystal var6 && var6.isAlive()) {
               BlockPos var7 = BlockPos.containing(var6.getX(), var6.getY() - 0.2, var6.getZ());
               byte var8 = 0;

               for (Object var10 : var1) {
                  if (var10 instanceof Player var11) {
                     BlockPos var12 = RecoveredEdClass.standingBlock(var11);
                     if (var7.getY() == var12.getY() && Math.abs(var7.getX() - var12.getX()) + Math.abs(var7.getZ() - var12.getZ()) == 1) {
                        var8 = 1;
                        break;
                     }
                  }
               }

               if (var8 != 0 && !(RecoveredEdClass.friendDamage(var6.position(), var3) > this.maxSelfDamage.get().floatValue()) && this.attackCrystal(var6)) {
                  this.armCycleBase(var7);
                  RecoveredDzClass.touch();
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public boolean isTestModeActive() {
      return this.isEnabled() && this.test.get();
   }

   private boolean continuePreviousDig() {
      BlockPos var1 = this.miner.method10();
      if (var1 != null && !this.isBlacklisted(var1)) {
         BlockState var2 = Minecraft.getInstance().level.getBlockState(var1);
         if (!RecoveredEdClass.mineable(var2)) {
            return false;
         }

         float var3 = this.digActionRange();
         if (RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var1) > var3 * var3) {
            return false;
         }

         this.requestDig(var1);
         return true;
      } else {
         return false;
      }
   }

   private BlockPos footUpperObstruction(BlockPos var1) {
      return var1 != null && Minecraft.getInstance().level != null
         ? RecoveredDeClass.nextObstruction(var1, Minecraft.getInstance().level.getBlockState(var1.above()).isAir(), true)
         : null;
   }

   private boolean tryCrystalImmediatelyAfterSupport() {
      if (this.crystalAfterSupport != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
         BlockPos var1 = this.crystalAfterSupport;
         if (this.awaitingSupport(var1)) {
            return false;
         }

         if (this.releasePlayerOccupiedSupport(var1)) {
            return false;
         }

         if (this.releaseItemBlockedCrystal(var1)) {
            return false;
         }

         if (!RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1))) {
            if (Minecraft.getInstance().player.tickCount - this.supportTick < 1) {
               this.primeCrystalRotation(var1);
               return true;
            } else {
               this.crystalAfterSupport = null;
               return false;
            }
         } else {
            double var2 = this.crystalPlacementRange(var1);
            if (RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var1) > var2 * var2) {
               this.crystalAfterSupport = null;
               return false;
            }

            EndCrystal var4 = this.findOwnCrystal(var1.above());
            if (var4 != null) {
               this.crystalAfterSupport = null;
               this.confirmCrystalSpawn(var1);
               return false;
            }

            if (!this.crystalAwaitingSpawn || !var1.above().equals(this.ownCrystal)) {
               float var5 = Math.max(0.0F, Minecraft.getInstance().player.getHealth() + Minecraft.getInstance().player.getAbsorptionAmount() - 1.0F);
               Vec3 var6 = RecoveredEdClass.blast(var1);
               if (!this.isFailedCrystalBase(var1)
                  && Minecraft.getInstance().level.getBlockState(var1.above()).isAir()
                  && !RecoveredEdClass.occupied(var1.above())
                  && (var1.equals(this.lockedFootBase) || this.supportDealsEnough(var1))
                  && !RecoveredEfClass.rejected(
                     RecoveredEdClass.damage(var6, Minecraft.getInstance().player),
                     RecoveredEdClass.friendDamage(var6, RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F)),
                     0.0F,
                     this.maxSelfDamage.get().floatValue(),
                     var5
                  )) {
                  this.lockedFootBase = var1.immutable();
                  this.stickyBase = var1.immutable();
                  this.footCrystalAfter = var1.immutable();
                  this.miner.method8(this);
                  boolean var7 = this.queueCrystal(var1);
                  if (var7 && var1.above().equals(this.ownCrystal)) {
                     this.readyCrystalRetry.reset();
                     return true;
                  }

                  if (this.readyCrystalRetry.timedOut(var1, Minecraft.getInstance().player.tickCount)) {
                     this.suppressFailedCrystalBase(var1);
                     this.readyCrystalRetry.reset();
                     return false;
                  }

                  if (!var7) {
                     this.primeCrystalRotation(var1);
                  }

                  return true;
               } else {
                  this.crystalAfterSupport = null;
                  this.clearStickyIf(var1);
                  if (var1.equals(this.lockedFootBase)) {
                     this.clearFootLock();
                  }

                  return false;
               }
            } else {
               if (Minecraft.getInstance().player.tickCount - this.ownCrystalTick < this.crystalSpawnWaitTicks()) {
                  return true;
               }

               this.expireUnconfirmedCrystalSpawn(var1);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public void applyFinalMovementCorrection(MovementInputEvent var1) {
      if (this.focusedMovementCorrection()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.player != null && !RecoveredXsClass.isTarget117x()) {
            RecoveredEbClass.onClaimTickMoveFix(var1);
         }
      }
   }

   private void clearFootLock() {
      this.lockedFootBase = null;
      this.lockedTargetId = -1;
      this.lockedTargetStand = null;
   }

   public float miningRange() {
      return this.digRange.get().floatValue();
   }

   private float remainingFootDigTicks(BlockPos var1) {
      if (var1 == null) {
         return 0.0F;
      }

      float var2 = RecoveredEdClass.digTicks(var1);
      BlockPos var3 = this.miner.method10();
      float var4 = var3 != null && var3.equals(var1) && this.miner.method13() == RecoveredEeClass.State.MINING ? this.miner.method11() : 0.0F;
      return RecoveredDgClass.remaining(var2, var4);
   }

   private boolean noteBlockedSpot(BlockPos var1) {
      return this.noteSpotFailure(var1, 1);
   }

   private void clearPending() {
      this.pendingBase = null;
      this.pendingItem = null;
      this.pendingCrystal = false;
      this.pendingTick = -100;
   }

   @Native
   private boolean commitSupport(BlockPos var1, Item var2) {
      if (!RecoveredEsClass.isPredictionPending(var1) && RecoveredEaClass.canInteract()) {
         BlockState var3 = Minecraft.getInstance().level.getBlockState(var1);
         if (RecoveredEdClass.isSupport(var3)) {
            return this.queueCrystal(var1);
         }

         if (var3.canBeReplaced() && !this.releasePlayerOccupiedSupport(var1)) {
            float var4 = this.obsidianActionRange();
            RecoveredEnClass var5 = RecoveredEdClass.placementFace(var1, Minecraft.getInstance().player.getEyePosition(), var4);
            if (var5 != null && !RecoveredEsClass.isPredictionPending(var5.block())) {
               BlockHitResult var6 = RecoveredEjClass.strictSupportPick(var1, var4);
               if (var6 != null && !RecoveredEsClass.isPredictionPending(var6.getBlockPos())) {
                  int var7 = RecoveredEjClass.findItem(var2, true);
                  if (var7 != -1 && this.switchActionSlot(var7)) {
                     if (!Minecraft.getInstance().player.getMainHandItem().is(var2)) {
                        return false;
                     }

                     this.interaction.begin(var6.getBlockPos());
                     boolean var8 = false;

                     try {
                        InteractionResult var9 = Minecraft.getInstance().gameMode.useItemOn(Minecraft.getInstance().player, InteractionHand.MAIN_HAND, var6);
                        if (RecoveredEjClass.placementOk(var9)) {
                           Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
                           RecoveredDzClass.action();
                           RecoveredEbClass.markAction();
                           var8 = true;
                        }
                     } finally {
                        this.interaction.end();
                     }

                     if (var8) {
                        this.lastPlacedSupport = var1;
                        this.supportTick = Minecraft.getInstance().player.tickCount;
                        this.supportAwaitingConfirmation = true;
                        boolean var13 = this.supportStackTarget != null && !var1.equals(this.supportStackTarget);
                        BlockPos var10 = var13 ? this.supportStackTarget : var1;
                        this.stickyBase = var10.immutable();
                        this.footCrystalAfter = var10.immutable();
                        if (var13) {
                           this.crystalAfterSupport = null;
                           return true;
                        } else {
                           this.crystalAfterSupport = var1.immutable();
                           this.primeCrystalRotation(var1);
                           return true;
                        }
                     } else {
                        if (RecoveredEdClass.onlyDroppedItemsAt(var1)) {
                           this.rejectItemBlockedSupport(var1);
                           return false;
                        }

                        if (Minecraft.getInstance().level.getBlockState(var1).canBeReplaced()) {
                           this.failedDig.put(var1.immutable(), Minecraft.getInstance().player.tickCount + 3);
                           if (var1.equals(this.forceDigPos)) {
                              this.forceDigPos = null;
                           }
                        }

                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private CrystalAuraModule.FootSpot footSpotForLockedBase(List var1) {
      if (this.lockedFootBase != null && Minecraft.getInstance().level != null) {
         Player var2 = this.nearestTarget(var1);
         if (var2 == null || !this.isFootLevelBase(this.lockedFootBase, var1)) {
            return null;
         }

         if (!this.playerOccupiesSupport(this.lockedFootBase) && !RecoveredEdClass.occupiedExceptItems(this.lockedFootBase.above())) {
            BlockState var3 = Minecraft.getInstance().level.getBlockState(this.lockedFootBase);
            if (!var3.is(Blocks.COBWEB) && !Minecraft.getInstance().level.getBlockState(this.lockedFootBase.above()).is(Blocks.COBWEB)) {
               CrystalAuraModule.FootAction var4;
               if (RecoveredEdClass.isSupport(var3)) {
                  BlockPos var5 = this.footUpperObstruction(this.lockedFootBase);
                  if (var5 == null) {
                     var4 = CrystalAuraModule.FootAction.CRYSTAL;
                  } else {
                     if (!this.canClearFootUpper(var5)
                        || !(
                           RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var5)
                              <= this.digActionRange() * this.digActionRange()
                        )) {
                        return null;
                     }

                     var4 = CrystalAuraModule.FootAction.CLEAR_UPPER;
                  }
               } else if (var3.canBeReplaced()) {
                  var4 = CrystalAuraModule.FootAction.PLACE;
               } else {
                  if (!this.isFootDigTarget(var3, this.lockedFootBase)) {
                     return null;
                  }

                  var4 = CrystalAuraModule.FootAction.DIG;
               }
               float var10 = switch (var4) {
                  case CLEAR_UPPER -> this.crystalPlacementRange(this.lockedFootBase);
                  case CRYSTAL -> this.obsidianActionRange();
                  case DIG_SUPPORT, DIG, PLACE -> this.digActionRange();
               };
               BlockPos var6 = var4 == CrystalAuraModule.FootAction.CLEAR_UPPER ? this.footUpperObstruction(this.lockedFootBase) : this.lockedFootBase;
               return var6 != null && !(RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), var6) > var10 * var10)
                  ? new CrystalAuraModule.FootSpot(RecoveredEdClass.standingBlock(var2), this.lockedFootBase.immutable(), 0.0F, var4)
                  : null;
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

   private void finishFootDig(BlockPos var1, boolean var2) {
      if (var1.equals(this.footDigUpper)) {
         BlockPos var3 = this.footDigBase != null ? this.footDigBase : var1.below();
         BlockPos var4 = this.footUpperObstruction(var3);
         if (var4 != null) {
            if (!var4.equals(var1) && this.canClearFootUpper(var4)) {
               this.footDigUpper = var4.immutable();
               this.forceDigPos = var4.immutable();
               return;
            }

            this.footDigUpper = null;
            this.footDigBase = null;
            this.forceDigPos = null;
            return;
         }

         this.footDigUpper = null;
         BlockState var5 = Minecraft.getInstance().level.getBlockState(var3);
         if (RecoveredEdClass.isSupport(var5)) {
            this.footDigBase = null;
            this.forceDigPos = null;
            this.placeAfterForceDig(var3);
         } else if (RecoveredEdClass.mineable(var5)) {
            this.footDigBase = var3.immutable();
            this.forceDigPos = var3.immutable();
         } else if (var5.canBeReplaced() && var2) {
            this.footDigBase = null;
            this.forceDigPos = null;
            this.placeAfterForceDig(var3);
         } else {
            this.footDigBase = null;
            this.forceDigPos = null;
         }
      } else if (var1.equals(this.footDigBase) || this.forceDigPos != null && this.forceDigPos.equals(var1)) {
         if (this.test.get()) {
            this.testFootLock.mined(var1);
         }

         BlockPos var9 = var1.above();
         BlockState var10 = Minecraft.getInstance().level.getBlockState(var9);
         this.footDigBase = null;
         this.footDigUpper = null;
         this.forceDigPos = null;
         if (var2) {
            this.placeAfterForceDig(var1);
         } else {
            this.forceDigPos = null;
         }
      } else if (var2) {
         this.placeAfterForceDig(var1);
      } else {
         this.forceDigPos = null;
      }
   }

   @Native
   private boolean runWorldPlan(RecoveredEoClass var1, boolean var2) {
      if (var1 == null || Minecraft.getInstance().level == null || Minecraft.getInstance().player == null) {
         return false;
      }

      if (this.releasePlayerOccupiedSupport(var1.base())) {
         return false;
      }

      if (this.pendingItem != null) {
         this.keepMiner();
         return true;
      }

      BlockState var3 = Minecraft.getInstance().level.getBlockState(var1.base());
      boolean var4 = RecoveredEdClass.isSupport(var3);
      BlockPos var5 = this.miner.method10();
      if (var5 != null && (var5.equals(var1.base()) || var5.equals(var1.base().above()))) {
         BlockState var6 = Minecraft.getInstance().level.getBlockState(var5);
         if (var6.isAir() || var6.canBeReplaced()) {
            if (this.miner.method13() != RecoveredEeClass.State.BROKEN) {
               this.keepMiner();
               return true;
            }

            this.brokenDig.put(var5.immutable(), Minecraft.getInstance().player.tickCount);
            this.miner.method8(this);
         }
      }

      BlockPos var12 = null;
      float var7 = Float.MAX_VALUE;

      for (BlockPos var9 : var1.chain()) {
         if (!var4 || !var9.equals(var1.base())) {
            BlockState var10 = Minecraft.getInstance().level.getBlockState(var9);
            if (RecoveredEdClass.mineable(var10) && !this.isBlacklisted(var9)) {
               if (var9.equals(this.miner.method10())) {
                  var12 = var9.immutable();
                  break;
               }

               float var11 = RecoveredEdClass.digTicks(var9);
               if (var11 < var7) {
                  var7 = var11;
                  var12 = var9.immutable();
               }
            }
         }
      }

      if (var12 == null) {
         RecoveredEoClass var13 = var1;
         if (!var1.chain().isEmpty()) {
            for (BlockPos var17 : var1.chain()) {
               if (!var4 || !var17.equals(var1.base())) {
                  BlockState var19 = Minecraft.getInstance().level.getBlockState(var17);
                  if (!var19.isAir() && !var19.canBeReplaced()) {
                     return false;
                  }
               }
            }

            BlockState var15 = Minecraft.getInstance().level.getBlockState(var1.base().above());
            if (!var15.isAir() && !var15.canBeReplaced()) {
               return false;
            }

            if (!var4 && (!var3.canBeReplaced() || !var1.obsidian())) {
               return false;
            }

            var13 = new RecoveredEoClass(var1.base(), var1.blast(), !var4, List.of(), var1.enemyDamage(), var1.selfDamage());
         }

         if (this.miner.method9()) {
            this.miner.method8(this);
         }

         this.forceDigPos = null;
         this.footDigBase = null;
         this.footDigUpper = null;
         BlockState var16 = Minecraft.getInstance().level.getBlockState(var1.base());
         boolean var18 = RecoveredEdClass.isSupport(var16);
         if (var18 && var1.obsidian()) {
            return this.executePlacement(new RecoveredEoClass(var1.base(), var1.blast(), false, List.of(), var1.enemyDamage(), var1.selfDamage()), var2);
         } else {
            return !RecoveredEdClass.isSupport(var16) && !var16.canBeReplaced() ? false : this.executePlacement(var13, var2);
         }
      } else {
         if (this.preserveDig(var12)) {
            return true;
         }

         this.stickyBase = var1.base().immutable();
         this.forceDigPos = null;
         this.footDigBase = null;
         this.footDigUpper = null;
         this.requestDig(var12);
         return true;
      }
   }

   private boolean tryStickyReadyExplode(float var1, List var2, boolean var3) {
      BlockPos var4 = this.pickStickyReadyBase();
      if (var4 == null) {
         this.readyCrystalRetry.reset();
         return false;
      }

      if (this.isFailedCrystalBase(var4)) {
         this.clearStickyIf(var4);
         if (var4.equals(this.lockedFootBase)) {
            this.clearFootLock();
         }

         return false;
      } else {
         if (this.releasePlayerOccupiedSupport(var4)) {
            return false;
         }

         if (this.releaseItemBlockedCrystal(var4)) {
            return false;
         }

         if (!RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var4))) {
            this.clearStickyIf(var4);
            return false;
         }

         float var5 = this.supportDamage(var4);
         this.failedDig.remove(var4);
         this.failedDig.remove(var4.above());
         if (!var4.equals(this.lockedFootBase) && var5 < this.minDamage.get().floatValue()) {
            this.clearStickyIf(var4);
            return false;
         }

         if (this.forceDigPos != null && !var4.equals(this.forceDigPos) && !var4.above().equals(this.forceDigPos)) {
            this.abortFootDig();
         }

         BlockPos var6 = var4.above();
         BlockState var7 = Minecraft.getInstance().level.getBlockState(var6);
         if (RecoveredEdClass.occupied(var6)) {
            this.displacedBase = var4.immutable();
            this.displacedDamage = var5;
            this.displacedTick = Minecraft.getInstance().player.tickCount;
            this.noteBlockedSpot(var4);
            this.clearStickyIf(var4);
            if (var4.equals(this.lockedFootBase)) {
               this.clearFootLock();
            }

            return false;
         } else if (this.crystalCellBlocked(var4)) {
            this.noteBlockedSpot(var4);
            this.clearStickyIf(var4);
            if (var4.equals(this.lockedFootBase)) {
               this.clearFootLock();
            }

            return false;
         } else if (!var7.isAir()) {
            this.displacedBase = var4.immutable();
            this.displacedDamage = var5;
            this.displacedTick = Minecraft.getInstance().player.tickCount;
            this.clearStickyIf(var4);
            if (var4.equals(this.lockedFootBase)) {
               this.clearFootLock();
            }

            return false;
         } else {
            if (this.pendingItem != null) {
               return true;
            }

            if (this.awaitingSupport(var4)) {
               this.footCrystalAfter = var4.immutable();
               return true;
            }

            if (!var3) {
               this.armCycleBase(var4);
               return true;
            }

            this.miner.method8(this);
            this.footCrystalAfter = var4.immutable();
            this.stickyBase = var4.immutable();
            this.cycleBase = var4.immutable();
            boolean var8 = this.queueCrystal(var4);
            if (var8 && var4.above().equals(this.ownCrystal)) {
               this.readyCrystalRetry.reset();
               return true;
            }

            if (this.readyCrystalRetry.timedOut(var4, Minecraft.getInstance().player.tickCount)) {
               this.suppressFailedCrystalBase(var4);
               this.readyCrystalRetry.reset();
               return false;
            }

            if (!var8) {
               this.primeCrystalRotation(var4);
            }

            return true;
         }
      }
   }

   @Native
   private boolean commitCrystal(BlockPos var1) {
      return this.commitCrystal(var1, true);
   }

   private void runSkycoreTestTick() {
      this.tickUnconfirmedCrystalSpawn();
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.gameMode != null && !var1.player.isSpectator()) {
         this.expireDigState();
         AutoWebTrapModule.INSTANCE.runCombatTick();
         BlockPos var2 = this.miner.method10();
         RecoveredDpClass.Options var3 = new RecoveredDpClass.Options(
            this.targetRange.get(),
            this.actionRange(),
            this.breakActionRange(),
            this.minDamage.get(),
            this.maxSelfDamage.get(),
            2,
            this.obsidian.get(),
            RecoveredDpClass.allowDigForTest(this.test.get(), this.autoDig.get()),
            true,
            RecoveredDpClass.stickyCandidate(this.stickyBase, this.lastRequestedSupport, var1.player.tickCount, this.requestedSupportTick),
            Set.copyOf(this.failedDig.keySet()),
            var2,
            this.miner.method11()
         );
         List<Player> var4 = RecoveredDpClass.eligibleTargets(var3);
         if (var4.isEmpty()) {
            this.testFootLock.reset();
            this.clearFootLock();
            this.miner.method8(this);
            this.clearPending();
            this.stickyBase = null;
            this.crystalAfterSupport = null;
         } else {
            Player var5 = this.nearestTarget(var4);
            BlockPos var6 = var5 == null ? null : RecoveredEdClass.standingBlock(var5);
            if (this.testFootLock.track(var5 == null ? -1 : var5.getId(), var6)) {
               this.abortFootDig();
               this.clearFootLock();
               this.clearPending();
               this.stickyBase = null;
               this.footCrystalAfter = null;
               this.crystalAfterSupport = null;
            }

            int var7 = var1.player.tickCount - this.skycoreLastActionTick >= (this.test.get() ? 1 : this.delay.get().intValue()) ? 1 : 0;
            int var8 = RecoveredEjClass.findItem(Items.END_CRYSTAL, true) != -1 ? 1 : 0;
            int var9 = RecoveredEjClass.findItem(Items.OBSIDIAN, true) != -1 ? 1 : 0;
            if (AutoWebTrapModule.INSTANCE.shouldDeferCrystalAura(var4, var7 != 0, var8 != 0, var9 != 0, var1.player.tickCount, false)) {
               this.clearPending();
               this.miner.method8(this);
            } else {
               if (this.tryFastConfirmedCycle(var7 != 0, var8 != 0)) {
                  RecoveredDzClass.touch();
                  return;
               }

               if (this.supportAwaitingConfirmation && this.resolveSupportAttempt()) {
                  RecoveredDzClass.touch();
                  return;
               }

               RecoveredDpClass.Goal var10 = var7 != 0 ? RecoveredDpClass.bestBreak(var3) : null;
               if (var10 != null && var10.crystal() != null && this.attackCrystal(var10.crystal())) {
                  this.miner.method8(this);
                  this.skycoreLastActionTick = var1.player.tickCount;
                  RecoveredDzClass.touch();
               } else {
                  if (var9 != 0
                     && this.tryRapidPostDigSupport(
                        var4,
                        var1.player.getEyePosition(),
                        Math.max(0.0F, var1.player.getHealth() + var1.player.getAbsorptionAmount() - 1.0F),
                        RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F)
                     )) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  BlockPos var11 = this.crystalAfterSupport;
                  if (var11 != null && this.isFailedCrystalBase(var11)) {
                     this.crystalAfterSupport = null;
                     this.readyCrystalRetry.reset();
                     var11 = null;
                  }

                  if (var11 != null && this.pendingItem == null) {
                     BlockState var12 = var1.level.getBlockState(var11);
                     if (RecoveredEdClass.isSupport(var12) && var1.level.getBlockState(var11.above()).isAir() && !RecoveredEdClass.occupied(var11.above())) {
                        this.miner.method8(this);
                        if (var7 != 0 && this.queueCrystal(var11)) {
                           if (var11.above().equals(this.ownCrystal)) {
                              this.stickyBase = null;
                              this.crystalAfterSupport = null;
                              this.skycoreLastActionTick = var1.player.tickCount;
                              this.readyCrystalRetry.reset();
                              RecoveredDzClass.touch();
                              return;
                           }

                           RecoveredDzClass.touch();
                        }

                        if (this.crystalAwaitingSpawn || this.awaitingSupport(var11) || var7 == 0) {
                           return;
                        }

                        if (!this.readyCrystalRetry.timedOut(var11, var1.player.tickCount)) {
                           return;
                        }

                        this.suppressFailedCrystalBase(var11);
                        this.readyCrystalRetry.reset();
                        this.crystalAfterSupport = null;
                     }

                     if (var1.player.tickCount - this.requestedSupportTick > 22) {
                        this.crystalAfterSupport = null;
                     }
                  }

                  if (this.crystalAwaitingSpawn || this.supportAwaitingConfirmation || this.pendingItem != null) {
                     this.keepMiner();
                     return;
                  }

                  if (this.serviceActiveDig(var1.player.getEyePosition())) {
                     RecoveredDzClass.touch();
                     return;
                  }

                  if (this.pendingItem == null) {
                     if (this.test.get()
                        && var5 != null
                        && (this.burrowFlattenActive || this.isFullyInsideBlocks(var5))
                        && this.tryBurrowFlatten(var4, var1.player.getEyePosition())) {
                        RecoveredDzClass.touch();
                     } else {
                        if (this.test.get()
                           && this.burrowFollowupStand != null
                           && var5 != null
                           && var5.getId() == this.burrowFollowupTargetId
                           && (this.testFootLock.chosenBase() != null || this.findBurrowFollowupSpot(var4, var1.player.getEyePosition()) != null)) {
                           this.runTestFootSideCycle(var4, var7 != 0, var8 != 0, var9 != 0);
                           RecoveredDzClass.touch();
                           return;
                        }

                        if (this.test.get() && var7 != 0 && var8 != 0) {
                           RecoveredDpClass.Options var15 = new RecoveredDpClass.Options(
                              var3.targetRange(),
                              var3.placeRange(),
                              var3.breakRange(),
                              var3.minDamage(),
                              var3.maxSelfDamage(),
                              var3.predictTicks(),
                              var9 != 0 && this.obsidian.get(),
                              false,
                              var3.antiSuicide(),
                              null,
                              var3.failedBases(),
                              null,
                              0.0F
                           );
                           RecoveredDpClass.Goal var13 = RecoveredDpClass.bestPlacement(var15);
                           if (var13 != null && var13.base() != null) {
                              byte var14 = 0;
                              if (var13.action() == RecoveredDpClass.Action.CRYSTAL) {
                                 var14 = (byte)(this.queueCrystal(var13.base()) ? 1 : 0);
                              } else if (var13.action() == RecoveredDpClass.Action.OBSIDIAN && var9 != 0 && this.obsidian.get()) {
                                 var14 = (byte)(this.queueSupport(var13.base(), Items.OBSIDIAN) ? 1 : 0);
                                 if (var14 != 0) {
                                    this.lastRequestedSupport = var13.base().immutable();
                                    this.requestedSupportTick = var1.player.tickCount;
                                    this.crystalAfterSupport = var13.base().immutable();
                                 }
                              }

                              if (var14 != 0) {
                                 this.miner.method8(this);
                                 this.skycoreLastActionTick = var1.player.tickCount;
                                 RecoveredDzClass.touch();
                                 return;
                              }
                           }
                        }

                        if (this.test.get()) {
                           this.runTestFootSideCycle(var4, var7 != 0, var8 != 0, var9 != 0);
                        } else {
                           RecoveredDpClass.Goal var16 = RecoveredDpClass.bestPlacement(var3);
                           if (var16 == null) {
                              if (var2 != null
                                 && this.miner.method13() == RecoveredEeClass.State.MINING
                                 && RecoveredDpClass.retainCurrentDig(this.miner.method11(), this.miner.method12(), true)) {
                                 this.requestDig(var2);
                              } else {
                                 this.miner.method8(this);
                              }
                           } else if (var16.action() == RecoveredDpClass.Action.DIG) {
                              BlockPos var17 = var16.dig();
                              if (var17 != null) {
                                 if (var2 != null
                                    && !var2.equals(var17)
                                    && this.miner.method13() == RecoveredEeClass.State.MINING
                                    && RecoveredDpClass.retainCurrentDig(this.miner.method11(), this.miner.method12(), true)) {
                                    this.requestDig(var2);
                                 } else {
                                    this.stickyBase = RecoveredDpClass.stickyBaseAfterCommit(this.stickyBase, var16, true);
                                    this.requestDig(var17);
                                    RecoveredDzClass.touch();
                                 }
                              }
                           } else if (var7 != 0) {
                              if (var16.action() == RecoveredDpClass.Action.OBSIDIAN && this.obsidian.get()) {
                                 this.miner.method8(this);
                                 if (this.queueSupport(var16.base(), Items.OBSIDIAN)) {
                                    this.stickyBase = RecoveredDpClass.stickyBaseAfterCommit(this.stickyBase, var16, true);
                                    this.lastRequestedSupport = var16.base().immutable();
                                    this.requestedSupportTick = var1.player.tickCount;
                                    this.crystalAfterSupport = var16.base().immutable();
                                    this.skycoreLastActionTick = var1.player.tickCount;
                                    RecoveredDzClass.touch();
                                 }
                              } else if (var16.action() == RecoveredDpClass.Action.CRYSTAL) {
                                 this.miner.method8(this);
                                 if (this.queueCrystal(var16.base())) {
                                    this.stickyBase = RecoveredDpClass.stickyBaseAfterCommit(this.stickyBase, var16, true);
                                    this.skycoreLastActionTick = var1.player.tickCount;
                                    RecoveredDzClass.touch();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.miner.method8(this);
      }
   }

   private boolean onlyDroppedItemsBlockCrystal(BlockPos var1) {
      return var1 != null && RecoveredEdClass.occupied(var1.above()) && !RecoveredEdClass.occupiedExceptItems(var1.above());
   }

   private boolean commitCrystal(BlockPos var1, boolean var2) {
      if (var1 != null && !this.crystalAwaitingSpawn && !this.awaitingSupport(var1)) {
         int var3 = Minecraft.getInstance().player.tickCount;
         if (var3 == this.lastCrystalTryTick && var1.equals(this.lastCrystalTryBase)) {
            return false;
         }

         if (RecoveredEaClass.canInteract() && !this.isFailedCrystalBase(var1)) {
            if (RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1))
               && Minecraft.getInstance().level.getBlockState(var1.above()).isAir()
               && !RecoveredEdClass.occupied(var1.above())) {
               Vec3 var4 = Minecraft.getInstance().player.getEyePosition();
               if (RecoveredEdClass.distanceSquared(var4, var1) > this.crystalPlacementRange(var1) * this.crystalPlacementRange(var1)) {
                  return false;
               }

               if (this.releasePlayerOccupiedSupport(var1)) {
                  return false;
               }

               if (RecoveredEjClass.findItem(Items.END_CRYSTAL, true) == -1) {
                  return false;
               }

               BlockHitResult var5 = RecoveredEjClass.strictCrystalPick(var1, this.crystalPlacementRange(var1));
               if (var5 == null) {
                  return false;
               }

               boolean var6 = this.legit.get();
               if (var6) {
                  if (!this.equipLegit()) {
                     return false;
                  }
               } else if (!this.switchActionSlot(RecoveredEjClass.findItem(Items.END_CRYSTAL, true))) {
                  return false;
               }

               if (!Minecraft.getInstance().player.getMainHandItem().is(Items.END_CRYSTAL)) {
                  return false;
               }

               this.interaction.begin(var1);
               byte var7 = 0;

               try {
                  if (RecoveredEjClass.strictCrystalPick(var1, this.crystalPlacementRange(var1)) == null) {
                     return false;
                  }

                  this.lastCrystalTryTick = var3;
                  this.lastCrystalTryBase = var1.immutable();
                  if (RecoveredEjClass.placementOk(RecoveredEsClass.useItemOn(Minecraft.getInstance().player, InteractionHand.MAIN_HAND, var5))) {
                     Minecraft.getInstance().player.swing(InteractionHand.MAIN_HAND);
                     RecoveredDzClass.action();
                     RecoveredEbClass.markAction();
                     var7 = 1;
                  }
               } finally {
                  this.interaction.end();
               }

               if (var7 != 0) {
                  this.displacedBase = null;
                  this.displacedDamage = 0.0F;
                  this.displacedTick = -100;
                  this.ownCrystal = var1.above();
                  this.ownCrystalTick = Minecraft.getInstance().player.tickCount;
                  if (this.crystalAttemptBase != null && this.crystalAttemptBase.equals(var1)) {
                     this.crystalAttemptCount++;
                  } else {
                     this.crystalAttemptBase = var1.immutable();
                     this.crystalAttemptCount = 1;
                  }

                  this.crystalAwaitingSpawn = true;
                  this.cycleBase = var1.immutable();
                  this.stickyBase = var1.immutable();
                  this.footCrystalAfter = var1.immutable();
                  this.markCrystalAction();
                  EndCrystal var8 = this.findOwnCrystal(this.ownCrystal);
                  if (var8 != null && var2) {
                     this.confirmCrystalSpawn(var1);
                     this.attackCrystal(var8, this.breakRange.get().floatValue());
                  }
               } else {
                  this.recordCrystalPlacementFailure(var1);
               }

               return var7 != 0;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void armCycleBase(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().level != null && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var1))) {
         this.cycleBase = var1.immutable();
         this.stickyBase = var1.immutable();
         this.footCrystalAfter = var1.immutable();
      }
   }

   private static int miningAlpha(float var0, float var1) {
      return (int)((0.45F + 0.4F * var0) * var1 * 255.0F);
   }

   private void resetAfterOwnSupport(BlockPos var1) {
      this.miner.method8(this);
      this.clearPending();
      RecoveredEbClass.release(this);
      this.crystalClaimFailures = 0;
      this.aimedCrystalId = -1;
      this.aimedCrystalTick = -100;
      this.failedDig.remove(var1);
      this.failedDig.remove(var1.above());
      this.brokenDig.remove(var1);
      this.brokenDig.remove(var1.above());
      this.focusSpot = null;
      this.focusFails = 0;
      this.emptyTicks = 0;
      this.noPlaceSinceMs = 0L;
      this.forceDigPos = null;
      this.footDigBase = null;
      this.footDigUpper = null;
      this.ownCrystal = null;
      this.crystalAttemptBase = null;
      this.crystalAttemptCount = 0;
      this.crystalAwaitingSpawn = false;
      this.stickyBase = var1.immutable();
      this.footCrystalAfter = var1.immutable();
      this.cycleBase = var1.immutable();
      this.lastCrystalActionTick = -100;
      this.noteSpotSuccess(var1);
   }

   private void tickUnconfirmedCrystalSpawn() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.crystalAwaitingSpawn && var1.player != null && var1.level != null) {
         if (this.ownCrystal == null) {
            this.crystalAwaitingSpawn = false;
         } else {
            BlockPos var2 = this.ownCrystal.below();
            if (this.findOwnCrystal(this.ownCrystal) != null) {
               this.confirmCrystalSpawn(var2);
            } else if (var1.player.tickCount - this.ownCrystalTick >= this.crystalSpawnWaitTicks()) {
               this.expireUnconfirmedCrystalSpawn(var2);
            }
         }
      }
   }

   private void clearLegitSlot() {
      if (this.restoreLegit()) {
         this.legitSlot = -1;
      }
   }

   private boolean crystalCellBlocked(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().level != null) {
         BlockState var2 = Minecraft.getInstance().level.getBlockState(var1);
         return RecoveredEdClass.occupied(var1.above()) || !RecoveredEdClass.isSupport(var2) && RecoveredEdClass.obsidianObstructed(var1);
      } else {
         return false;
      }
   }

   private void queuePlacement(BlockPos var1, Item var2, boolean var3) {
      this.pendingBase = var1;
      this.pendingItem = var2;
      this.pendingCrystal = var3;
      this.pendingTick = Minecraft.getInstance().player.tickCount;
   }

   public float configuredObsidianPlacementRange() {
      return this.obsidianRange.get().floatValue();
   }

   @Native
   private float safeInteractionRange() {
      return this.placeRange.get().floatValue();
   }

   public void onBlockDestroyed(BlockPos var1) {
      if (this.isReallyWorldModeActive()
         && this.footDigBase != null
         && this.footDigBase.equals(var1)
         && !this.burrowFlattenActive
         && Minecraft.getInstance().player != null) {
         Player var2 = this.nearestTarget(this.combatTargets());
         if (var2 != null) {
            this.rapidPostDigBase = var1.immutable();
            this.rapidPostDigTick = Minecraft.getInstance().player.tickCount;
            this.rapidPostDigTargetId = var2.getId();
         }
      }
   }

   private boolean claimCrystalRotation(Vector2f var1) {
      if (!RecoveredEbClass.claim(this, var1)) {
         if (++this.crystalClaimFailures >= 3) {
            RecoveredEbClass.release(this);
            this.crystalClaimFailures = 0;
         }

         return false;
      } else {
         this.crystalClaimFailures = 0;
         float var2 = RecoveredFaClass.lastSentYaw();
         float var3 = RecoveredFaClass.lastSentPitch();
         if (Float.isFinite(var2) && Float.isFinite(var3)) {
            float var4 = Math.abs(Mth.wrapDegrees(var1.x - var2));
            float var5 = Math.abs(var1.y - var3);
            return var4 <= 3.0F && var5 <= 3.0F;
         } else {
            return false;
         }
      }
   }

   private boolean requestResponsiveFootDig(BlockPos var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 != null && var2.player != null && var2.level != null) {
         this.requestDig(var1);
         if (var1.equals(this.miner.method10()) && this.miner.method13() != RecoveredEeClass.State.STUCK) {
            this.pendingFootRetryCell = null;
            return true;
         }

         int var3 = RecoveredEdClass.mineable(var2.level.getBlockState(var1))
               && !this.isBlacklisted(var1)
               && RecoveredEdClass.distanceSquared(var2.player.getEyePosition(), var1) <= this.digActionRange() * this.digActionRange()
            ? 1
            : 0;
         if (var3 != 0) {
            if (!var1.equals(this.pendingFootRetryCell)) {
               this.pendingFootRetryCell = var1.immutable();
               this.pendingFootRetryStartTick = var2.player.tickCount;
            }

            if (var2.player.tickCount - this.pendingFootRetryStartTick < 10) {
               if (this.miner.method13() == RecoveredEeClass.State.STUCK) {
                  this.miner.method8(this);
               }

               this.keepMiner();
               return true;
            }

            this.blacklistDig(var1);
         }

         this.pendingFootRetryCell = null;
         if (var1.equals(this.forceDigPos)) {
            this.forceDigPos = null;
         }

         this.footDigBase = null;
         this.footDigUpper = null;
         this.clearFootLock();
         return false;
      } else {
         return false;
      }
   }

   private BlockPos pickStickyReadyBase() {
      if (this.footCrystalAfter != null && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(this.footCrystalAfter))) {
         return this.footCrystalAfter;
      } else if (this.stickyBase != null && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(this.stickyBase))) {
         return this.stickyBase;
      } else {
         return this.lastPlacedSupport != null
               && Minecraft.getInstance().player.tickCount - this.supportTick <= 40
               && RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(this.lastPlacedSupport))
            ? this.lastPlacedSupport
            : null;
      }
   }

   private boolean equipLegit() {
      int var1 = RecoveredEjClass.findItem(Items.END_CRYSTAL, true);
      if (var1 == -1) {
         return false;
      }

      this.miner.method8(this);
      return this.switchActionSlot(var1);
   }

   private void runTestFootSideCycle(List var1, boolean var2, boolean var3, boolean var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null && var3) {
         Player var6 = this.nearestTarget(var1);
         if (var6 != null) {
            Vec3 var7 = var5.player.getEyePosition();
            float var8 = Math.max(0.0F, var5.player.getHealth() + var5.player.getAbsorptionAmount() - 1.0F);
            List<Player> var9 = RecoveredEjClass.friends(this.targetRange.get().floatValue() + 8.0F);
            BlockPos var10 = this.testFootLock.chosenBase();
            CrystalAuraModule.FootSpot var11;
            if (var10 == null) {
               var11 = this.burrowFollowupStand != null ? this.findBurrowFollowupSpot(var1, var7) : null;
               if (var11 == null) {
                  var11 = this.findFootSideSpot(var1, var7, var8, var9);
               }

               if (var11 == null || var11.action() != CrystalAuraModule.FootAction.CRYSTAL && !var4 || !this.testFootLock.choose(var11.pos())) {
                  this.keepMiner();
                  return;
               }

               this.lockFootSpot(var11, var1);
            } else {
               if (!var10.equals(this.lockedFootBase)) {
                  this.lockFootSpot(new CrystalAuraModule.FootSpot(RecoveredEdClass.standingBlock(var6), var10, 0.0F, CrystalAuraModule.FootAction.DIG), var1);
               }

               var11 = this.footSpotForLockedBase(var1);
               if (var11 == null) {
                  if (this.finishForceDig(var4)) {
                     return;
                  }

                  BlockState var12 = var5.level.getBlockState(var10);
                  if (var12.canBeReplaced() && var5.level.getBlockState(var10.above()).isAir() && var4 && !this.playerOccupiesSupport(var10)) {
                     this.placeAfterForceDig(var10);
                     return;
                  }

                  if (RecoveredEdClass.isSupport(var12) && var5.level.getBlockState(var10.above()).isAir()) {
                     this.footCrystalAfter = var10.immutable();
                     this.stickyBase = var10.immutable();
                     this.tryStickyReadyExplode(var8, var9, var2);
                     return;
                  }

                  if (this.forceDigPos == null || !this.testFootLock.mayMine(var10) && !this.forceDigPos.equals(var10.above())) {
                     this.keepMiner();
                  } else {
                     this.requestDig(this.forceDigPos);
                  }

                  return;
               }

               if (var11.action() == CrystalAuraModule.FootAction.DIG && !this.testFootLock.mayMine(var10)) {
                  this.keepMiner();
                  return;
               }
            }

            if (this.runFootSideUndercut(var1, var7, var2, var3, var11)) {
               RecoveredDzClass.touch();
            } else {
               this.keepMiner();
            }
         }
      }
   }

   private EndCrystal findOwnCrystal(BlockPos var1) {
      AABB var2 = new AABB(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1.0, var1.getY() + 2.0, var1.getZ() + 1.0);
      List var3 = Minecraft.getInstance()
         .level
         .getEntitiesOfClass(EndCrystal.class, var2, var1xx -> var1xx.isAlive() && !var1xx.isRemoved() && BlockPos.containing(var1xx.position()).equals(var1));
      return var3.isEmpty() ? null : (EndCrystal)var3.get(0);
   }

   private CrystalAuraModule.FootSpot findFootSideSpot(List var1, Vec3 var2, float var3, List var4) {
      Player var5 = this.nearestTarget(var1);
      if (var5 != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
         double var6 = this.searchRange();
         if (RecoveredEdClass.distanceSquared(var2, var5.getBoundingBox()) > var6 * var6) {
            return null;
         }

         BlockPos var8 = RecoveredEdClass.standingBlock(var5);
         RecoveredEpClass var9 = RecoveredEpClass.predict(var5, 2);
         BlockPos var10 = var9.position == null ? var8 : RecoveredEdClass.standingBlock(var9.position);
         if (Math.abs(var10.getX() - var8.getX()) > 1 || Math.abs(var10.getY() - var8.getY()) > 1 || Math.abs(var10.getZ() - var8.getZ()) > 1) {
            var10 = var8;
         }

         BlockPos var11 = var10;
         int var12 = var8.getY();
         BlockPos var13 = RecoveredEdClass.standingBlock(Minecraft.getInstance().player);
         int var14 = var13.getY() == var12 ? 1 : 0;
         double var15 = this.searchRange();
         double var17 = var15 * var15;
         float var19 = this.maxSelfDamage.get().floatValue();
         float var20 = this.minDamage.get().floatValue();
         AABB var21 = var5.getBoundingBox();
         AABB var22 = Minecraft.getInstance().player.getBoundingBox();
         CrystalAuraModule.FootSpot var23 = null;
         float var24 = -Float.MAX_VALUE;
         float var25 = Float.MAX_VALUE;
         CrystalAuraModule.FootSpot var26 = null;
         float var27 = -Float.MAX_VALUE;
         CrystalAuraModule.FootSpot var28 = null;
         float var29 = -Float.MAX_VALUE;
         float var30 = Float.MAX_VALUE;
         ArrayList var31 = new ArrayList(16);

         for (int[] var35 : FOOT_NEIGHBORS) {
            for (int var36 = -1; var36 <= 0; var36++) {
               var31.add(new CrystalAuraModule.DirectionalFootChoice(var8.offset(var35[0], var36, var35[1]), false));
            }
         }

         var31.sort(Comparator.<CrystalAuraModule.DirectionalFootChoice>comparingDouble(var1x -> RecoveredDfClass.preference(var1x.pos(), var11)).reversed());
         Iterator var56 = var31.iterator();

         while (true) {
            Vec3 var63;
            ArrayList var64;
            BlockPos var38;
            int var39;
            BlockPos var57;
            CrystalAuraModule.FootAction var58;
            while (true) {
               int var40;
               while (true) {
                  while (true) {
                     if (!var56.hasNext()) {
                        if (this.test.get()) {
                           if (var26 != null) {
                              return var26;
                           }

                           if (var23 == null) {
                              return var28;
                           }

                           if (var28 == null) {
                              return var23;
                           }

                           return RecoveredDgClass.preferDig(var25, var23.damage(), var30, var28.damage()) ? var23 : var28;
                        }

                        if (var26 != null) {
                           return var26;
                        }

                        if (var28 == null) {
                           return var23;
                        }

                        if (var23 == null) {
                           return var28;
                        }

                        if (RecoveredDgClass.preferDig(var25, var23.damage(), var30, var28.damage())) {
                           return var23;
                        }

                        return var28;
                     }

                     CrystalAuraModule.DirectionalFootChoice var59 = (CrystalAuraModule.DirectionalFootChoice)var56.next();
                     var57 = var59.pos();
                     BlockState var61 = Minecraft.getInstance().level.getBlockState(var57);
                     if ((!this.isBlacklisted(var57) || RecoveredEdClass.isSupport(var61))
                        && !(RecoveredEdClass.distanceSquared(var2, var57) > var17)
                        && !RecoveredEdClass.occupiedExceptItems(var57.above())
                        && (!RecoveredEdClass.isSupport(var61) || !this.isFailedCrystalBase(var57))
                        && !var61.is(Blocks.COBWEB)
                        && !Minecraft.getInstance().level.getBlockState(var57.above()).is(Blocks.COBWEB)) {
                        if (var59.digSupport()) {
                           var58 = CrystalAuraModule.FootAction.DIG_SUPPORT;
                           break;
                        }

                        if (RecoveredEdClass.isSupport(var61)) {
                           BlockPos var37 = this.footUpperObstruction(var57);
                           if (var37 == null) {
                              var58 = CrystalAuraModule.FootAction.CRYSTAL;
                              break;
                           }

                           if (this.canClearFootUpper(var37) && RecoveredEdClass.distanceSquared(var2, var37) <= this.digActionRange() * this.digActionRange()) {
                              var58 = CrystalAuraModule.FootAction.CLEAR_UPPER;
                              break;
                           }
                        } else {
                           if (var61.canBeReplaced()) {
                              var58 = CrystalAuraModule.FootAction.PLACE;
                              break;
                           }

                           if (this.isFootDigTarget(var61, var57)) {
                              var58 = CrystalAuraModule.FootAction.DIG;
                              break;
                           }
                        }
                     }
                  }
                  float var60 = switch (var58) {
                     case CLEAR_UPPER -> this.crystalPlacementRange(var57);
                     case CRYSTAL -> this.obsidianActionRange();
                     case DIG_SUPPORT, DIG, PLACE -> this.digActionRange();
                  };
                  BlockPos var62 = var58 == CrystalAuraModule.FootAction.CLEAR_UPPER ? this.footUpperObstruction(var57) : var57;
                  if (!(RecoveredEdClass.distanceSquared(var2, var62) > var60 * var60)) {
                     var63 = RecoveredEdClass.blast(var57);
                     var38 = this.footUpperObstruction(var57);
                     var39 = var38 == null ? 1 : 0;
                     var40 = var39 == 0 ? 1 : 0;
                     if (var40 == 0) {
                        break;
                     }

                     double var41 = this.digActionRange() * this.digActionRange();
                     if (this.canClearFootUpper(var38) && !(RecoveredEdClass.distanceSquared(var2, var38) > var41)) {
                        if (!var38.equals(var57.above(2))) {
                           break;
                        }

                        BlockPos var43 = var57.above();
                        if (Minecraft.getInstance().level.getBlockState(var43).isAir()
                           || this.canClearFootUpper(var43) && !(RecoveredEdClass.distanceSquared(var2, var43) > var41)) {
                           break;
                        }
                     }
                  }
               }

               if ((var58 != CrystalAuraModule.FootAction.CRYSTAL || var40 == 0) && (var40 == 0 || this.canClearFootUpper(var38))) {
                  var64 = new ArrayList(2);
                  if (var58 == CrystalAuraModule.FootAction.DIG) {
                     var64.add(var57);
                  }

                  if (var39 != 0 || !this.canClearFootUpper(var38)) {
                     break;
                  }

                  var64.add(var38);
                  if (!var38.equals(var57.above(2))) {
                     break;
                  }

                  BlockPos var42 = var57.above();
                  if (Minecraft.getInstance().level.getBlockState(var42).isAir()) {
                     break;
                  }

                  if (this.canClearFootUpper(var42)) {
                     var64.add(var42);
                     break;
                  }
               }
            }

            int var65 = var58 != CrystalAuraModule.FootAction.CRYSTAL && var58 != CrystalAuraModule.FootAction.CLEAR_UPPER ? 1 : 0;
            float var66 = var65 != 0
               ? RecoveredEdClass.damageWithVirtualSupport(var63, var5, var21, var57, var64)
               : RecoveredEdClass.damageWithDig(var63, var5, var21, var64);
            if (var9.box != null && !var10.equals(var8)) {
               float var44 = var65 != 0
                  ? RecoveredEdClass.damageWithVirtualSupport(var63, var5, var9.box, var57, var64)
                  : RecoveredEdClass.damageWithDig(var63, var5, var9.box, var64);
               var66 = Math.max(var66, var44 * 0.85F);
            }

            float var67 = var65 != 0
               ? RecoveredEdClass.damageWithVirtualSupport(var63, Minecraft.getInstance().player, var22, var57, var64)
               : RecoveredEdClass.damageWithDig(var63, Minecraft.getInstance().player, var22, var64);
            float var45 = 0.0F;
            if (var4 != null) {
               for (Object var47 : var4) {
                  if (var47 instanceof LivingEntity var48 && var48 != Minecraft.getInstance().player) {
                     float var49 = var65 != 0
                        ? RecoveredEdClass.damageWithVirtualSupport(var63, var48, var48.getBoundingBox(), var57, var64)
                        : RecoveredEdClass.damageWithDig(var63, var48, var48.getBoundingBox(), var64);
                     var45 = Math.max(var45, var49);
                  }
               }
            }

            int var68 = var8.getY() < var13.getY() ? 1 : 0;
            if (!RecoveredEfClass.rejected(var67, var45, var66, var19, var3) && var66 >= var20) {
               float var69 = var3 - var67;
               float var70 = var58 != CrystalAuraModule.FootAction.DIG && var58 != CrystalAuraModule.FootAction.DIG_SUPPORT
                  ? 0.0F
                  : this.remainingFootDigTicks(var57);
               float var71 = var38 == null ? 0.0F : this.remainingFootDigTicks(var38);
               float var50 = var38 != null && var38.equals(var57.above(2)) && !Minecraft.getInstance().level.getBlockState(var57.above()).isAir()
                  ? this.remainingFootDigTicks(var57.above())
                  : 0.0F;
               float var51 = RecoveredDgClass.completion(
                  var70, var71, var50, var58 != CrystalAuraModule.FootAction.CRYSTAL && var58 != CrystalAuraModule.FootAction.CLEAR_UPPER
               );
               if (var51 != Float.MAX_VALUE) {
                  float var52 = this.test.get() ? var66 * 20.0F - var67 * 0.3F : (this.rageFootMode() ? var66 * 20.0F : var69 * 25.0F + var66);
                  var52 += (float)(4.0 * RecoveredDfClass.preference(var57, var11));
                  if (this.displacedBase != null && Minecraft.getInstance().player.tickCount - this.displacedTick <= 40) {
                     double var53 = Math.sqrt(var57.distSqr(this.displacedBase));
                     float var55 = Math.abs(var66 - this.displacedDamage);
                     var52 += Math.max(0.0F, 64.0F - (float)var53 * 16.0F - var55 * 7.0F);
                  }

                  boolean var76 = RecoveredEdClass.hasFaceCover(var2, var57);
                  float var54 = RecoveredEdClass.coverAdvantage(var63, var22, var21);
                  if (var14 != 0) {
                     if (!var76 && !(var54 > 0.15F)) {
                        var52 -= 10.0F;
                     } else {
                        var52 += 40.0F + var54 * 45.0F;
                     }
                  }

                  if (var68 != 0) {
                     var52 += 20.0F;
                  }

                  if (var58 == CrystalAuraModule.FootAction.CRYSTAL) {
                     var52 += 0.05F;
                     if (var39 != 0 && var66 >= var20 && var52 > var27) {
                        var27 = var52;
                        var26 = new CrystalAuraModule.FootSpot(var8, var57.immutable(), var66, var58);
                     }
                  } else if (var58 == CrystalAuraModule.FootAction.PLACE) {
                     var52 += 0.02F;
                     if (var66 >= var20 && (var51 < var30 - 0.25F || Math.abs(var51 - var30) <= 0.25F && var52 > var29)) {
                        var30 = var51;
                        var29 = var52;
                        var28 = new CrystalAuraModule.FootSpot(var8, var57.immutable(), var66, var58);
                     }
                  } else {
                     float var77 = var51;
                     var52 -= var77 * 0.25F;
                     if (var77 < var25 - 0.25F || Math.abs(var77 - var25) <= 0.25F && var52 > var24) {
                        var25 = var77;
                        var24 = var52;
                        var23 = new CrystalAuraModule.FootSpot(var8, var57.immutable(), var66, var58);
                     }
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private boolean preferFootUndercut(RecoveredEoClass var1, List var2) {
      if (var1 == null) {
         return true;
      }

      Player var3 = this.nearestTarget(var2);
      if (var3 != null && Minecraft.getInstance().player != null) {
         if (this.lockedFootBase == null
            || !this.isFootLevelBase(this.lockedFootBase, var2)
            || this.forceDigPos == null
               && this.footDigUpper == null
               && this.footDigBase == null
               && !this.supportAwaitingConfirmation
               && this.footCrystalAfter == null) {
            int var4 = RecoveredEdClass.standingBlock(var3).getY() < RecoveredEdClass.standingBlock(Minecraft.getInstance().player).getY() ? 1 : 0;
            int var5 = var3.getXRot() > 65.0F && (var3.swinging || var3.getDeltaMovement().y < -0.05) ? 1 : 0;
            if (var5 == 0 || var4 == 0 && RecoveredEdClass.standingBlock(var3).getY() != RecoveredEdClass.standingBlock(Minecraft.getInstance().player).getY()) {
               if (var3.getPose() == Pose.SWIMMING && !var3.isInWater() && var4 != 0) {
                  return true;
               }

               if (var1.chain().isEmpty()) {
                  return false;
               }

               float var6 = 0.0F;

               for (BlockPos var8 : var1.chain()) {
                  var6 += RecoveredEdClass.digTicks(var8);
               }

               return var6 > (var4 != 0 ? 4.0F : 10.0F) || var1.chain().size() > 2 || var5 != 0 && var4 != 0;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private void primePlacementAfterAttack(EndCrystal var1) {
      if (var1 != null && Minecraft.getInstance().level != null) {
         BlockPos var2 = BlockPos.containing(var1.getX(), var1.getY() - 0.2, var1.getZ());
         if (RecoveredEdClass.isSupport(Minecraft.getInstance().level.getBlockState(var2))) {
            this.armCycleBase(var2);
            this.claimCrystalPlacementRotation(var2);
         }
      }
   }

   private void suppressFailedCrystalBase(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         BlockPos var2 = var1.immutable();
         this.failedCrystalBases.put(var2, Minecraft.getInstance().player.tickCount + 8);
         this.failedDig.put(var2, Minecraft.getInstance().player.tickCount + 8);
         this.crystalAttemptBase = null;
         this.crystalAttemptCount = 0;
         this.crystalAwaitingSpawn = false;
         this.ownCrystal = null;
         this.clearStickyIf(var2);
         if (var2.equals(this.crystalAfterSupport)) {
            this.crystalAfterSupport = null;
         }

         if (var2.equals(this.crystalAfterMovement)) {
            this.crystalAfterMovement = null;
         }

         if (var2.equals(this.lockedFootBase)) {
            this.clearFootLock();
         }

         if (var2.equals(this.lastPlacedSupport)) {
            this.lastPlacedSupport = null;
            this.supportAwaitingConfirmation = false;
            this.supportTick = -100;
         }

         if (var2.equals(this.focusSpot)) {
            this.focusSpot = null;
            this.focusFails = 0;
         }

         this.aimedCrystalId = -1;
         this.aimedCrystalTick = -100;
         RecoveredEbClass.release(this);
      }
   }

   private boolean waitingForCrystalRemoval(EndCrystal var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1 != null
         && var2.player != null
         && var1.getId() == this.lastAttackedCrystalId
         && var2.player.tickCount - this.lastAttackedCrystalTick < this.crystalSpawnWaitTicks();
   }

   private boolean rageFootMode() {
      return this.rage.get() && !this.test.get() && this.auraMode.is("ReallyWorld");
   }

   private boolean isFailedCrystalBase(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         Integer var2 = this.failedCrystalBases.get(var1);
         return var2 != null && Minecraft.getInstance().player.tickCount <= var2;
      } else {
         return false;
      }
   }

   private float supportDamage(BlockPos var1) {
      if (var1 != null && Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
         List<Player> var2 = this.combatTargets();
         float var3 = 0.0F;

         for (Object var5 : var2) {
            if (var5 instanceof Player var6) {
               var3 = Math.max(var3, RecoveredEdClass.damage(RecoveredEdClass.blast(var1), var6, var6.getBoundingBox()));
            }
         }

         return var3;
      } else {
         return 0.0F;
      }
   }

   @Native
   private boolean noteSpotFailure(BlockPos var1, int var2) {
      if (var1 != null && Minecraft.getInstance().player != null) {
         BlockPos var3 = var1.immutable();
         if (this.focusSpot != null && this.focusSpot.equals(var3)) {
            this.focusFails++;
         } else {
            this.focusSpot = var3;
            this.focusFails = 1;
         }

         if (this.focusFails >= Math.max(1, var2)) {
            this.abandonFocusSpot();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean preserveDig(BlockPos var1) {
      BlockPos var2 = this.miner.method10();
      if (var2 != null && !var2.equals(var1)) {
         this.miner.method8(this);
         RecoveredFaClass.finish();
      }

      return false;
   }

   public void renderWorld() {
      if (this.isVanillaModeActive()) {
         this.vanillaAura.renderWorld();
      } else if (!this.isEnabled() || mc.level == null) {
         this.pulses.clear();
         this.miningPulse = null;
         this.animations.clear();
      } else if (this.animationMode.is("Новая")) {
         this.animations.render();
         this.pulses.clear();
         this.miningPulse = null;
      } else {
         this.animations.clear();
         long var1 = System.currentTimeMillis();
         RecoveredQlClass.beginFrame();
         this.pulses.removeIf(var2 -> var1 - var2.at() >= 300L);

         for (CrystalAuraModule.PlacementPulse var4 : this.pulses) {
            float var5 = (float)(var1 - var4.at()) / 300.0F;
            int var6 = var4.crystal() ? 13148927 : 2981375;
            int var7 = (int)((1.0F - var5) * 200.0F) << 24 | var6;
            RecoveredQlClass.addFilledBox(this.pulseBox(var4.pos(), 0.4F + 0.6F * var5), var7);
         }

         if (this.miningPulse != null) {
            float var11 = Math.max(0.0F, 1.0F - (float)Math.max(0L, var1 - this.miningPulseTime - 140L) / 160.0F);
            if (var11 == 0.0F) {
               this.miningPulse = null;
            } else {
               RecoveredQlClass.addFilledBox(
                  this.pulseBox(this.miningPulse, 0.55F + 0.45F * this.miningProgress), miningAlpha(this.miningProgress, var11) << 24 | 16725815
               );
            }
         }

         RecoveredQlClass.endFrame();
      }
   }

   private void refreshFootSupport(List var1, Vec3 var2, float var3, List var4) {
      if (!this.miner.method9() && Minecraft.getInstance().level != null) {
         this.failedDig.keySet().removeIf(var0 -> {
            BlockState var1x = Minecraft.getInstance().level.getBlockState(var0);
            return RecoveredEdClass.isSupport(var1x);
         });
         this.brokenDig.keySet().removeIf(var0 -> Minecraft.getInstance().level.getBlockState(var0).canBeReplaced());
      }

      int var5 = this.forceDigPos != null && (this.footDigBase != null || this.footDigUpper != null) ? 1 : 0;
      CrystalAuraModule.FootSpot var6 = var5 != 0 ? this.footSpotForLockedBase(var1) : null;
      CrystalAuraModule.FootSpot var7 = var6 != null ? var6 : this.findFootSideSpot(var1, var2, var3, var4);
      this.refreshedFootSpot = var7;
      if (var5 != 0 && (var7 == null || this.lockedFootBase == null || !var7.pos().equals(this.lockedFootBase))) {
         BlockPos var8 = this.lockedFootBase;
         this.abortFootDig();
         if (var8 != null) {
            this.clearStickyIf(var8);
            if (var8.equals(this.cycleBase)) {
               this.cycleBase = null;
            }
         }

         if (var7 == null) {
            this.clearFootLock();
         } else {
            this.lockFootSpot(var7, var1);
         }
      }

      if (var7 != null
         && !this.miner.method9()
         && this.forceDigPos == null
         && this.pendingItem == null
         && !this.supportAwaitingConfirmation
         && this.crystalAfterSupport == null
         && !this.crystalAwaitingSpawn
         && this.ownCrystal == null) {
         BlockPos var13 = var7.pos().immutable();
         if (this.lockedFootBase != null && !this.lockedFootBase.equals(var13)) {
            BlockPos var9 = this.lockedFootBase;
            this.clearStickyIf(var9);
            if (var9.equals(this.cycleBase)) {
               this.cycleBase = null;
            }

            this.focusSpot = null;
            this.focusFails = 0;
         }

         this.lockFootSpot(var7, var1);
      }
   }

   public float configuredCrystalPlacementRange() {
      return this.placeRange.get().floatValue();
   }

   private float digActionRange() {
      return this.digRange.get().floatValue();
   }

   @Native
   private float actionRange() {
      return this.safeInteractionRange();
   }

   private void clearStickyIf(BlockPos var1) {
      if (var1 != null) {
         if (var1.equals(this.footCrystalAfter)) {
            this.footCrystalAfter = null;
         }

         if (var1.equals(this.stickyBase)) {
            this.stickyBase = null;
         }

         if (var1.equals(this.cycleBase)) {
            this.cycleBase = null;
         }
      }
   }

   private RecoveredEhClass digOptions(List var1) {
      this.digOptions.rejectedCrystalBases = this.failedCrystalBases.keySet();
      this.digOptions.enabled = this.autoDig.get();
      this.digOptions.currentBlock = this.miner.method10();
      this.digOptions.progress = this.miner.method11();
      this.digOptions.blacklist = this.failedDig.keySet();
      this.digOptions.stickyBase = this.stickyBase != null ? this.stickyBase : this.recentSupport();
      this.applyReplacementPreference();
      this.digOptions.preferMaximumDamage = this.rage.get() || this.obsidian.get();
      this.digOptions.useUndercutCycle();
      this.digOptions.supportRange = this.obsidianActionRange();
      this.digOptions.digRange = this.digActionRange();
      this.digOptions.fastExposure = true;
      this.digOptions.footY = Integer.MIN_VALUE;
      this.digOptions.standBlock = null;
      return this.digOptions;
   }

   private float obsidianActionRange() {
      return this.obsidianRange.get().floatValue();
   }

   public void onSourcePostTick() {
      if (this.isEnabled() && !this.isVanillaModeActive() && !this.yieldingToWebTrap) {
         if (this.pendingItem == null) {
            this.advanceMiningOncePerTick(this.miner.method10());
         }

         RecoveredEgClass.INSTANCE.tick();
      }
   }

   private boolean finishOwnCrystal(float var1) {
      if (this.ownCrystal == null) {
         this.crystalAwaitingSpawn = false;
         return false;
      }

      if (Minecraft.getInstance().player.tickCount - this.ownCrystalTick > 20) {
         this.crystalAwaitingSpawn = false;
         this.armCycleBase(this.ownCrystal.below());
         this.ownCrystal = null;
         return false;
      }

      EndCrystal var2 = this.findOwnCrystal(this.ownCrystal);
      if (var2 == null) {
         int var7 = Minecraft.getInstance().player.tickCount - this.ownCrystalTick;
         if (this.crystalAwaitingSpawn) {
            if (var7 < this.crystalSpawnWaitTicks()) {
               return true;
            }

            this.expireUnconfirmedCrystalSpawn(this.ownCrystal.below());
            return true;
         } else {
            this.armCycleBase(this.ownCrystal.below());
            this.ownCrystal = null;
            return false;
         }
      } else {
         this.confirmCrystalSpawn(this.ownCrystal.below());
         float var3 = this.breakActionRange();
         if (RecoveredEdClass.distanceSquared(Minecraft.getInstance().player.getEyePosition(), RecoveredEvClass.crystalBounds(var2.position())) > var3 * var3) {
            this.ownCrystal = null;
            return false;
         } else if (RecoveredEfClass.lethal(RecoveredEdClass.damage(var2.position(), Minecraft.getInstance().player), var1)) {
            this.ownCrystal = null;
            return false;
         } else {
            this.armCycleBase(this.ownCrystal.below());
            return this.attackCrystal(var2, var3);
         }
      }
   }

   public void beforeCombatTick() {
      if (this.isVanillaModeActive()) {
         this.clearPending();
      } else {
         if (!this.isEnabled()) {
            this.clearLegitSlot();
         }

         if (AutoWebTrapModule.INSTANCE.blocksReallyWorldAura()) {
            this.clearPending();
            this.breakAfterMovementId = -1;
            this.crystalAfterMovement = null;
         } else {
            BlockPos var1 = this.crystalAfterMovement;
            this.crystalAfterMovement = null;
            int var2 = this.breakAfterMovementId;
            float var3 = this.breakAfterMovementRange;
            this.breakAfterMovementId = -1;
            Minecraft var4 = Minecraft.getInstance();
            if (this.isEnabled() && this.isReallyWorldModeActive() && var4.player != null && var4.level != null && var4.gameMode != null) {
               if (this.pendingItem != null) {
                  BlockPos var5 = this.pendingBase;
                  Item var6 = this.pendingItem;
                  boolean var7 = this.pendingCrystal;
                  int var8 = this.pendingTick;
                  this.clearPending();
                  int var9 = var4.player.tickCount;
                  byte var10 = 0;
                  if (var5 != null && var9 >= var8 && var9 <= var8 + 2) {
                     int var11;
                     if (var7) {
                        var11 = RecoveredEjClass.strictCrystalPick(var5, this.crystalPlacementRange(var5)) != null ? 1 : 0;
                     } else {
                        RecoveredEnClass var12 = RecoveredEdClass.placementFace(var5, var4.player.getEyePosition(), this.obsidianActionRange());
                        var11 = var12 != null && RecoveredEjClass.strictSupportPick(var5, this.obsidianActionRange()) != null ? 1 : 0;
                     }

                     if (var11 != 0) {
                        boolean var18 = var7 ? this.commitCrystal(var5, false) : this.commitSupport(var5, var6);
                        if (var18) {
                           this.keepMiner();
                           return;
                        }
                     }
                  }

                  this.retainPlacementContinuation(var5, var6, var7);
               }

               if (var2 != -1 && var4.level.getEntity(var2) instanceof EndCrystal var13 && var13.isAlive()) {
                  Vec3 var16 = var4.player.getEyePosition();
                  double var17 = (double)var3 * var3;
                  if (this.canAttackCrystalRay(var13, var3)
                     && RecoveredEdClass.distanceSquared(var16, RecoveredEvClass.crystalBounds(var13.position())) <= var17
                     && this.hitCrystal(var13)) {
                     return;
                  }
               }

               if (var1 != null
                  && this.crystalCycleReady()
                  && RecoveredEjClass.strictCrystalPick(var1, this.crystalPlacementRange(var1)) != null
                  && RecoveredEdClass.isSupport(var4.level.getBlockState(var1))
                  && !RecoveredEdClass.occupied(var1.above())
                  && !this.awaitingSupport(var1)) {
                  float var14 = this.crystalPlacementRange(var1);
                  if (!(RecoveredEdClass.distanceSquared(var4.player.getEyePosition(), var1) > var14 * var14)) {
                     if (this.commitCrystal(var1, false)) {
                        if (var1.equals(this.lastPlacedSupport)) {
                           this.supportAwaitingConfirmation = false;
                           this.supportTick = -100;
                        }

                        if (var1.equals(this.crystalAfterSupport)) {
                           this.crystalAfterSupport = null;
                        }
                     } else if (!this.crystalAwaitingSpawn && !this.isFailedCrystalBase(var1)) {
                        this.retainPlacementContinuation(var1, Items.END_CRYSTAL, true);
                     }
                  }
               }
            } else {
               this.clearPending();
            }
         }
      }
   }

   private boolean queueSupport(BlockPos var1, Item var2) {
      if (this.pendingItem != null) {
         return false;
      }

      if (this.releasePlayerOccupiedSupport(var1)) {
         return false;
      }

      if (this.supportStackTarget != null && !var1.equals(this.supportStackTarget)) {
         this.supportStackTarget = null;
      }

      float var3 = this.obsidianActionRange();
      RecoveredEnClass var4 = RecoveredEdClass.placementFace(var1, Minecraft.getInstance().player.getEyePosition(), var3);
      if (var4 == null) {
         BlockPos var5 = this.findLowestVanillaStackCell(var1, var3);
         if (var5 == null || var5.equals(var1)) {
            return false;
         }

         this.supportStackTarget = var1.immutable();
         var1 = var5;
         var4 = RecoveredEdClass.placementFace(var1, Minecraft.getInstance().player.getEyePosition(), var3);
         if (var4 == null) {
            return false;
         }
      }

      int var12 = RecoveredEjClass.findItem(var2, true);
      if (var12 == -1) {
         String var13 = "обсидиан";
         return false;
      }

      Vector2f var6 = RecoveredEjClass.aim(Minecraft.getInstance().player.getEyePosition(), var4.aim());
      if (!this.claimCrystalRotation(var6)) {
         if (RecoveredEbClass.claimedRecently(this, 0)) {
            this.queuePlacement(var1, var2, false);
            return true;
         } else {
            return false;
         }
      } else {
         if (RecoveredEjClass.strictSupportPick(var1, var3) != null && RecoveredEaClass.canSelect(var12) && RecoveredEaClass.canInteract()) {
            return this.commitSupport(var1, var2);
         }

         this.queuePlacement(var1, var2, false);
         return true;
      }
   }

   private boolean tryBurrowFlatten(List var1, Vec3 var2) {
      Player var3 = this.nearestTarget(var1);
      if (var3 != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player != null) {
         double var4 = this.actionRange();
         if (RecoveredEdClass.distanceSquared(var2, var3.getBoundingBox()) > var4 * var4) {
            return false;
         }

         if (this.burrowFlattenActive && this.burrowLegsPos != null) {
            BlockState var11 = Minecraft.getInstance().level.getBlockState(this.burrowLegsPos);
            if (!var11.isAir() && !var11.canBeReplaced()) {
               BlockPos var12 = this.legsBlock(var3);
               if (!RecoveredEdClass.keepBurrowDig(this.burrowLegsPos, var12, this.isFullyInsideBlocks(var3))) {
                  this.miner.method8(this);
                  this.forceDigPos = null;
                  this.burrowFlattenActive = false;
                  this.burrowLegsPos = null;
                  this.burrowFollowupStand = null;
                  this.burrowFollowupTargetId = -1;
                  RecoveredEbClass.release(this);
                  RecoveredFaClass.abandon();
                  return false;
               } else if (RecoveredEeClass.State.BROKEN == this.miner.method13() && this.burrowLegsPos.equals(this.miner.method10())) {
                  BlockPos var13 = this.burrowLegsPos;
                  this.brokenDig.put(var13.immutable(), Minecraft.getInstance().player.tickCount);
                  this.blacklistDig(var13);
                  this.burrowFlattenActive = false;
                  this.burrowLegsPos = null;
                  this.forceDigPos = null;
                  this.burrowFollowupStand = null;
                  this.burrowFollowupTargetId = -1;
                  this.miner.method8(this);
                  return false;
               } else {
                  this.forceDigPos = this.burrowLegsPos;
                  this.requestDig(this.burrowLegsPos);
                  return true;
               }
            } else {
               if (this.forceDigPos != null && this.forceDigPos.equals(this.burrowLegsPos)) {
                  this.forceDigPos = null;
               }

               this.burrowFlattenActive = false;
               this.burrowLegsPos = null;
               return false;
            }
         } else {
            if (!this.isFullyInsideBlocks(var3)) {
               return false;
            }

            BlockPos var6 = this.legsBlock(var3);
            if (!this.isBlacklisted(var6) && !this.recentlyBroken(var6)) {
               BlockState var7 = Minecraft.getInstance().level.getBlockState(var6);
               if (var7.isAir() || var7.canBeReplaced()) {
                  return false;
               }

               if (!RecoveredEdClass.mineable(var7)) {
                  return false;
               }

               double var8 = this.actionRange();
               if (RecoveredEdClass.distanceSquared(var2, var6) > var8 * var8) {
                  return false;
               }

               this.burrowFlattenActive = true;
               this.burrowLegsPos = var6.immutable();
               this.burrowFollowupStand = RecoveredEdClass.standingBlock(var3).immutable();
               this.burrowFollowupTargetId = var3.getId();
               this.burrowFollowupTick = Minecraft.getInstance().player.tickCount;
               this.clearPending();
               this.clearFootLock();
               this.stickyBase = null;
               this.footCrystalAfter = null;
               this.cycleBase = null;
               this.forceDigPos = var6.immutable();
               this.footDigBase = null;
               this.footDigUpper = null;
               this.requestDig(var6);
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private AABB pulseBox(BlockPos var1, float var2) {
      double var3 = var1.getX() + 0.5;
      double var5 = var1.getY() + 0.5;
      double var7 = var1.getZ() + 0.5;
      double var9 = 0.5 * Mth.clamp(var2, 0.05F, 1.0F);
      return new AABB(var3 - var9, var5 - var9, var7 - var9, var3 + var9, var5 + var9, var7 + var9);
   }

   private boolean footDigInProgressAt(BlockPos var1) {
      return var1 != null && (var1.equals(this.footDigBase) || var1.equals(this.forceDigPos) && this.miner.method13() != RecoveredEeClass.State.BROKEN);
   }

   public void onUserHotbarSelection(int var1) {
      if (this.isReallyWorldModeActive() && var1 >= 0 && var1 <= 8) {
         this.legitSlot = var1;
         RecoveredRoClass.clear();
      }
   }

   private void retainPlacementContinuation(BlockPos var1, Item var2, boolean var3) {
      if (var1 != null && Minecraft.getInstance().level != null) {
         BlockState var4 = Minecraft.getInstance().level.getBlockState(var1);
         if (!var3 && var2 == Items.OBSIDIAN && this.supportStackTarget != null && !var1.equals(this.supportStackTarget)) {
            if (RecoveredEdClass.isSupport(var4)) {
               BlockPos var5 = this.supportStackTarget.immutable();
               this.forceDigPos = var5;
               this.footDigBase = var5;
               this.footDigUpper = null;
               this.stickyBase = var5;
               this.footCrystalAfter = var5;
            } else if (var4.canBeReplaced()) {
               this.queuePlacement(var1.immutable(), var2, false);
            }
         } else if (!var3 && !RecoveredEdClass.isSupport(var4)) {
            if (var2 == Items.OBSIDIAN && var4.canBeReplaced()) {
               this.forceDigPos = null;
               this.footDigBase = null;
               this.footDigUpper = null;
               this.stickyBase = var1.immutable();
               this.footCrystalAfter = var1.immutable();
            }
         } else if (RecoveredEdClass.isSupport(var4)) {
            this.armCycleBase(var1);
            this.stickyBase = var1.immutable();
            this.footCrystalAfter = var1.immutable();
            this.crystalAfterSupport = var1.immutable();
         }
      }
   }

   private void lockFootSpot(CrystalAuraModule.FootSpot var1, List var2) {
      Player var3 = this.nearestTarget(var2);
      this.lockedFootBase = var1.pos().immutable();
      this.lockedTargetId = var3 == null ? -1 : var3.getId();
      this.lockedTargetStand = var1.stand().immutable();
   }

   public void onMiningPerformed(BlockPos var1) {
      if (this.isReallyWorldModeActive()) {
         this.showMiningPulse(var1);
         if (this.animationMode.is("Новая")) {
            this.animations.mine(var1);
         }
      }
   }

   private static int __adl_guard_f565076a8ad065f8() {
      return 2032299723;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/combat/CrystalAuraModule", CrystalAuraModule.class);
   }

   public record DirectionalFootChoice(BlockPos pos, boolean digSupport) {
      public DirectionalFootChoice {
      }
   }

   public enum FootAction {
      CLEAR_UPPER,
      CRYSTAL,
      DIG_SUPPORT,
      DIG,
      PLACE;

      FootAction() {
      }
   }

   public record FootSpot(BlockPos stand, BlockPos pos, float damage, CrystalAuraModule.FootAction action) {
      public FootSpot {
      }
   }

   public record PlacementPulse(BlockPos pos, boolean crystal, long at) {
      public PlacementPulse {
      }
   }
}
