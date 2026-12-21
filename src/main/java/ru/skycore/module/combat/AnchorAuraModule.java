package ru.skycore.module.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.BlockStatePredictionHandlerMixin_c;
import ru.skycore.mixin.ClientLevelMixin_g;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredCxClass;
import ru.skycore.recovered.RecoveredCyClass;
import ru.skycore.recovered.RecoveredEaClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRaClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class AnchorAuraModule extends Module implements RecoveredRaClass {
   private BlockPos shieldPos;
   private final ModeSetting rotation;
   private final BooleanSetting render;
   private int shieldUntil;
   private final DoubleSetting delay;
   private BlockPos pending;
   private final BooleanSetting swing;
   private final List<AnchorAuraModule.Target> targets;
   private final BooleanSetting fast;
   private final BooleanSetting saveSelf;
   private final DoubleSetting targetRange = this.add(new DoubleSetting("Радиус цели", 6.0, 2.0, 8.0, 0.5));
   private volatile BlockPos renderPos;
   private static final int ROTATION_PRIORITY = 6;
   private BlockPos shieldFeet;
   private int lastAction;
   private final Map<BlockPos, Integer> rejectedUntil;
   private final RecoveredCyClass sequence;
   public static final AnchorAuraModule INSTANCE = new AnchorAuraModule();
   private final List<AnchorAuraModule.Occupant> occupants;
   private final DoubleSetting placeRange = this.add(new DoubleSetting("Дальность", 4.5, 2.0, 6.0, 0.5));
   private BlockPos shieldAnchor;
   private final DoubleSetting prediction;

   private void waitFor(BlockPos var1, int var2, int var3) {
      this.sequence.begin(var1, var2, var3, this.confirmationTimeout());
   }

   private void combatTick() {
      if (this.isEnabled()) {
         if (mc.player != null && mc.level != null && mc.gameMode != null) {
            if (!mc.player.isSpectator()
               && mc.level.dimension() != Level.NETHER
               && !BlockerModule.INSTANCE.isBuilding()
               && !mc.player.isUsingItem()
               && !mc.player.isSecondaryUseActive()) {
               int var1 = mc.player.tickCount;
               this.rejectedUntil.entrySet().removeIf(var1xx -> var1xx.getValue() <= var1);
               if (this.updateAwaiting(var1)
                  && var1 - this.lastAction >= this.delay.get().intValue()
                  && (!this.rotation.is("Сфокусированная") || RecoveredTeClass.canClaim(6))
                  && (!RecoveredEaClass.guardsCombatInteractions() || RecoveredEaClass.canInteract())) {
                  this.snapshotPlayers();
                  if (this.targets.isEmpty()) {
                     this.pending = this.renderPos = null;
                     RecoveredTeClass.INSTANCE.stopRotationIfPriority(6);
                  } else {
                     int var2 = RecoveredQxClass.findHotbarSlot(Items.RESPAWN_ANCHOR, -1);
                     int var3 = RecoveredQxClass.findHotbarSlot(Items.GLOWSTONE, -1);
                     int var4 = var3 < 0 && !mc.player.getOffhandItem().is(Items.GLOWSTONE) ? 0 : 1;
                     BlockPos var5 = this.pending;
                     if (var5 != null && (!this.withinReach(var5) || !this.enemyNearby(var5) || this.rejectedUntil.containsKey(var5))) {
                        var5 = null;
                     }

                     if (var5 == null) {
                        var5 = this.findFootPosition(var2 >= 0, var4 != 0);
                     }

                     this.pending = this.renderPos = var5;
                     if (var5 != null) {
                        int var6 = mc.player.getInventory().getSelectedSlot();
                        boolean var7 = RecoveredEaClass.guardsCombatInteractions();
                        int var8 = RecoveredCyClass.actionBudget(this.fast.get(), this.delay.get().intValue(), var7);
                        int var9 = 0;

                        try {
                           for (int var10 = 0; var10 < var8; var10++) {
                              BlockState var11 = mc.level.getBlockState(var5);
                              if (var11.is(Blocks.RESPAWN_ANCHOR)) {
                                 int var12 = (Integer)var11.getValue(RespawnAnchorBlock.CHARGE);
                                 boolean var13 = mc.player.getOffhandItem().is(Items.GLOWSTONE);
                                 int var14 = this.findNonGlowstoneSlot(var6);
                                 RecoveredCyClass.Action var15 = RecoveredCyClass.nextAction(var12, var3 >= 0, var13, var14 >= 0);
                                 if (var15 == RecoveredCyClass.Action.WAIT) {
                                    this.pending = null;
                                    break;
                                 }

                                 if (var15 == RecoveredCyClass.Action.DETONATE) {
                                    if (!this.saveSelf.get() || this.prepareShield(var5, var3, var1)) {
                                       int var26 = var12 == 4 ? mc.player.getInventory().getSelectedSlot() : var14;
                                       if (!this.interact(this.anchorHit(var5), var26, var15.hand())) {
                                          this.reject(var5, var1);
                                       } else {
                                          this.lastAction = var1;
                                          this.waitFor(var5, -2, var1);
                                          this.pending = null;
                                       }
                                    }
                                    break;
                                 }

                                 if (var9 >= 10) {
                                    break;
                                 }

                                 InteractionHand var16 = var15.hand();
                                 BlockPos var17 = var5;
                                 int var18 = !var13 && var14 >= 0 ? 1 : 4;
                                 int var19 = RecoveredCyClass.chargeBurst(
                                    10 - var9,
                                    var18,
                                    () -> {
                                       BlockState var1x = mc.level.getBlockState(var17);
                                       return var1x.is(Blocks.RESPAWN_ANCHOR) ? (Integer)var1x.getValue(RespawnAnchorBlock.CHARGE) : -1;
                                    },
                                    () -> {
                                       int var4x = var16 == InteractionHand.OFF_HAND
                                          ? (mc.player.getOffhandItem().is(Items.GLOWSTONE) ? 1 : 0)
                                          : (var3 >= 0 && mc.player.getInventory().getItem(var3).is(Items.GLOWSTONE) ? 1 : 0);
                                       return var4x != 0 && this.interact(this.anchorHit(var17), var3, var16);
                                    }
                                 );
                                 var9 += var19;
                                 if (var19 == 0) {
                                    this.reject(var5, var1);
                                    break;
                                 }

                                 this.lastAction = var1;
                                 this.waitFor(var5, var12, var1);
                                 BlockState var20 = mc.level.getBlockState(var5);
                                 if (!var20.is(Blocks.RESPAWN_ANCHOR) || (Integer)var20.getValue(RespawnAnchorBlock.CHARGE) <= var12) {
                                    break;
                                 }
                              } else {
                                 if (var2 < 0 || var4 == 0 || !this.canPlace(var5)) {
                                    this.pending = null;
                                    break;
                                 }

                                 BlockHitResult var25 = this.placementHit(var5);
                                 if (var25 == null || !this.interact(var25, var2, InteractionHand.MAIN_HAND)) {
                                    this.reject(var5, var1);
                                    break;
                                 }

                                 this.lastAction = var1;
                                 this.waitFor(var5, -1, var1);
                                 if (!mc.level.getBlockState(var5).is(Blocks.RESPAWN_ANCHOR)) {
                                    break;
                                 }
                              }
                           }
                        } finally {
                           int var22 = mc.player.getInventory().getSelectedSlot();
                           if (var7 && !RecoveredEaClass.select(var6)) {
                              RecoveredEaClass.restoreLater(var6, var22);
                           } else if (!var7) {
                              RecoveredQxClass.switchToHotbarSlot(var6);
                           }
                        }
                     }
                  }
               }
            } else {
               this.renderPos = null;
            }
         } else {
            this.reset();
         }
      }
   }

   private BlockHitResult anchorHit(BlockPos var1) {
      return RecoveredCxClass.interactionHit(var1, mc.player.getEyePosition());
   }

   private boolean withinReach(BlockPos var1) {
      return new AABB(var1).distanceToSqr(mc.player.getEyePosition()) <= this.reach() * this.reach();
   }

   public void renderWorld() {
      if (this.isEnabled() && this.render.get() && mc.level != null && mc.player != null) {
         BlockPos var1 = this.renderPos;
         if (var1 != null && this.withinReach(var1)) {
            RecoveredQlClass.beginFrame();
            AABB var2 = new AABB(var1).inflate(0.005);
            RecoveredQlClass.addFilledBox(var2, 1144117247);
            RecoveredQlClass.addBoxOutline(var2, -13510657, 1.6F);
            RecoveredQlClass.endFrame();
         }
      }
   }

   private BlockPos findFootPosition(boolean var1, boolean var2) {
      ArrayList var3 = new ArrayList();
      HashSet var4 = new HashSet();

      for (AnchorAuraModule.Target var6 : this.targets) {
         for (BlockPos var8 : RecoveredCxClass.candidates(var6.player.position(), var6.predicted.subtract(var6.player.position()))) {
            if (var4.add(var8) && !this.rejectedUntil.containsKey(var8) && this.withinReach(var8) && mc.level.getWorldBorder().isWithinBounds(var8)) {
               BlockState var9 = mc.level.getBlockState(var8);
               if (!var9.is(Blocks.RESPAWN_ANCHOR) || !this.predictedBlock(var8)) {
                  int var10 = var9.is(Blocks.RESPAWN_ANCHOR) ? (var9.getValue(RespawnAnchorBlock.CHARGE) > 0 ? 0 : 1) : 2;
                  if ((var10 <= 0 || var2) && (var10 != 2 || var1 && var9.canBeReplaced() && !this.blockedByPlayer(var8))) {
                     double var11 = var8.distToCenterSqr(var6.player.position());
                     double var13 = var8.distToCenterSqr(var6.predicted);
                     if (RecoveredCxClass.canAffectTarget(var8, var6.player.position(), var6.predicted)) {
                        double var15 = 0.35 * var11 + 0.65 * var13;
                        var15 += var10 * 2.0 + 0.04 * var8.distToCenterSqr(mc.player.position());
                        if (this.saveSelf.get()) {
                           var15 -= Math.min(16.0, var8.distToCenterSqr(mc.player.position())) * 0.15;
                        }

                        var3.add(new AnchorAuraModule.Candidate(var8, var15));
                     }
                  }
               }
            }
         }
      }

      var3.sort(Comparator.comparingDouble(AnchorAuraModule.Candidate::score));

      for (Object recoveredElement264 : var3) {
         AnchorAuraModule.Candidate var21 = (AnchorAuraModule.Candidate)recoveredElement264;
         BlockPos var22 = var21.pos;
         if ((mc.level.getBlockState(var22).is(Blocks.RESPAWN_ANCHOR) || this.canPlace(var22)) && this.enemyAtAnchor(var22)) {
            return var22;
         }
      }

      return null;
   }

   private boolean prepareShield(BlockPos var1, int var2, int var3) {
      if (mc.player.distanceToSqr(Vec3.atCenterOf(var1)) > 16.0) {
         return true;
      }

      BlockPos var4 = mc.player.blockPosition();
      if (!var1.equals(this.shieldAnchor) || !var4.equals(this.shieldFeet)) {
         this.shieldPos = null;
      }

      if (this.shieldPos != null) {
         if (!mc.level.getBlockState(this.shieldPos).is(Blocks.GLOWSTONE) || this.predictedBlock(this.shieldPos)) {
            if (var3 < this.shieldUntil) {
               return false;
            }

            this.rejectedUntil.put(this.shieldPos, var3 + 20);
         }

         this.shieldPos = null;
      }

      Vec3 var5 = Vec3.atCenterOf(var1).subtract(mc.player.position());
      Direction var6 = Math.abs(var5.x) >= Math.abs(var5.z)
         ? (var5.x >= 0.0 ? Direction.EAST : Direction.WEST)
         : (var5.z >= 0.0 ? Direction.SOUTH : Direction.NORTH);
      Direction var7 = Math.abs(var5.x) >= Math.abs(var5.z)
         ? (var5.z >= 0.0 ? Direction.SOUTH : Direction.NORTH)
         : (var5.x >= 0.0 ? Direction.EAST : Direction.WEST);

      for (BlockPos var11 : new BlockPos[]{var4.relative(var6), var4.relative(var7)}) {
         if (!var11.equals(var1)) {
            if (mc.level.getBlockState(var11).is(Blocks.GLOWSTONE) && !this.predictedBlock(var11)) {
               return true;
            }

            if (!this.rejectedUntil.containsKey(var11) && var2 >= 0 && this.canPlace(var11)) {
               if (this.interact(this.placementHit(var11), var2, InteractionHand.MAIN_HAND)) {
                  if (mc.level.getBlockState(var11).is(Blocks.GLOWSTONE)) {
                     this.shieldPos = var11.immutable();
                     this.shieldAnchor = var1.immutable();
                     this.shieldFeet = var4.immutable();
                     this.shieldUntil = var3 + this.confirmationTimeout();
                     this.lastAction = var3;
                     return false;
                  }

                  this.rejectedUntil.put(var11, var3 + 20);
               } else {
                  this.rejectedUntil.put(var11, var3 + 20);
               }
            }
         }
      }

      this.rejectedUntil.put(var1.immutable(), var3 + 20);
      this.pending = null;
      return false;
   }

   private int confirmationTimeout() {
      PlayerInfo var1 = mc.player.connection.getPlayerInfo(mc.player.getUUID());
      return RecoveredCxClass.confirmationTicks(var1 == null ? 0 : var1.getLatency());
   }

   private AnchorAuraModule() {
      super("AnchorAura", "Быстро ставит, заряжает и взрывает якоря даже при подбросе цели", Category.COMBAT);
      this.delay = this.add(new DoubleSetting("Задержка (тики)", 0.0, 0.0, 5.0, 1.0));
      this.rotation = this.add(new ModeSetting("Ротация", "Сфокусированная", "Сфокусированная", "Выкл"));
      this.fast = this.add(new BooleanSetting("Быстрая цепочка", true));
      this.prediction = this.add(new DoubleSetting("Предикт (тики)", 2.0, 0.0, 5.0, 1.0));
      this.swing = this.add(new BooleanSetting("Анимация руки", true));
      this.render = this.add(new BooleanSetting("Рендер", true));
      this.saveSelf = this.add(new BooleanSetting("Сейвить себя", false));
      this.sequence = new RecoveredCyClass();
      this.rejectedUntil = new HashMap<>();
      this.targets = new ArrayList<>();
      this.occupants = new ArrayList<>();
      this.lastAction = -100;
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.combatTick());
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.reset());
   }

   private void reject(BlockPos var1, int var2) {
      this.rejectedUntil.put(var1.immutable(), var2 + 8);
      this.pending = null;
   }

   private void reset() {
      RecoveredTeClass.INSTANCE.stopRotationIfPriority(6);
      this.pending = this.renderPos = this.shieldPos = this.shieldAnchor = this.shieldFeet = null;
      this.sequence.reset();
      this.rejectedUntil.clear();
      this.targets.clear();
      this.occupants.clear();
      this.lastAction = -100;
   }

   private double reach() {
      return Math.min(this.placeRange.get(), mc.player.blockInteractionRange());
   }

   private boolean enemyAtAnchor(BlockPos var1) {
      Vec3 var2 = Vec3.atCenterOf(var1);

      for (AnchorAuraModule.Target var4 : this.targets) {
         if (RecoveredCxClass.canAffectTarget(var1, var4.player.position(), var4.predicted)) {
            for (double var8 : new double[]{0.2, 0.9, 1.5}) {
               Vec3 var10 = var4.player.position().add(0.0, var8, 0.0);
               BlockHitResult var11 = mc.level.clip(new ClipContext(var10, var2, Block.COLLIDER, Fluid.NONE, var4.player));
               if (var11.getType() == Type.MISS || var11.getBlockPos().equals(var1)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private int findNonGlowstoneSlot(int var1) {
      if (!mc.player.getInventory().getItem(var1).is(Items.GLOWSTONE)) {
         return var1;
      }

      for (int var2 = 0; var2 < 9; var2++) {
         if (!mc.player.getInventory().getItem(var2).is(Items.GLOWSTONE)) {
            return var2;
         }
      }

      return -1;
   }

   private boolean updateAwaiting(int var1) {
      BlockPos var2 = this.sequence.position();
      if (var2 == null) {
         return true;
      }

      BlockState var3 = mc.level.getBlockState(var2);
      int var4 = var3.is(Blocks.RESPAWN_ANCHOR) ? (Integer)var3.getValue(RespawnAnchorBlock.CHARGE) : -1;
      RecoveredCyClass.Status var5 = this.sequence.poll(var4, this.predictedBlock(var2), var1);
      if (var5 == RecoveredCyClass.Status.WAITING) {
         return false;
      }

      if (var5 == RecoveredCyClass.Status.TIMED_OUT) {
         this.reject(var2, var1);
         this.sequence.reset();
      }

      return true;
   }

   private BlockHitResult placementHit(BlockPos var1) {
      return RecoveredCxClass.placementHit(mc.level, var1, mc.player.getEyePosition(), this.reach());
   }

   private boolean predictedBlock(BlockPos var1) {
      return mc.level instanceof ClientLevelMixin_g var3
         && var3.skycore$getBlockStatePredictionHandler() instanceof BlockStatePredictionHandlerMixin_c var2
         && var2.skycore$pendingBlockStates().containsKey(var1.asLong());
   }

   private boolean enemyNearby(BlockPos var1) {
      for (AnchorAuraModule.Target var3 : this.targets) {
         if (var1.distToCenterSqr(var3.player.position()) <= 16.0) {
            return true;
         }
      }

      return false;
   }

   private void snapshotPlayers() {
      this.targets.clear();
      this.occupants.clear();
      double var1 = this.targetRange.get();

      for (Player var4 : mc.level.players()) {
         if (var4.isAlive() && !var4.isSpectator()) {
            Vec3 var5 = var4 == mc.player ? var4.getDeltaMovement() : var4.position().subtract(var4.xo, var4.yo, var4.zo);
            Vec3 var6 = RecoveredCxClass.prediction(var5, this.prediction.get());
            this.occupants.add(new AnchorAuraModule.Occupant(var4.getBoundingBox(), var6));
            if (var4 != mc.player
               && !var4.isCreative()
               && !(mc.player.distanceToSqr(var4) > var1 * var1)
               && !RecoveredUeClass.INSTANCE.isFriend(var4.getGameProfile().name())) {
               this.targets.add(new AnchorAuraModule.Target(var4, var4.position().add(var6)));
            }
         }
      }
   }

   private boolean blockedByPlayer(BlockPos var1) {
      for (AnchorAuraModule.Occupant var3 : this.occupants) {
         if (RecoveredCxClass.occupied(var1, var3.bounds, var3.movement)) {
            return true;
         }
      }

      return false;
   }

   private boolean canPlace(BlockPos var1) {
      return mc.level.getBlockState(var1).canBeReplaced()
         && mc.level.getWorldBorder().isWithinBounds(var1)
         && !this.blockedByPlayer(var1)
         && this.placementHit(var1) != null
         && mc.level.getEntities((Entity)null, new AABB(var1), var0 -> var0.isAlive() && !var0.isSpectator()).isEmpty();
   }

   private boolean interact(BlockHitResult var1, int var2, InteractionHand var3) {
      if (var1 != null && !(mc.player.getEyePosition().distanceToSqr(var1.getLocation()) > this.reach() * this.reach())) {
         boolean var4 = RecoveredEaClass.guardsCombatInteractions();
         if (var4 && !RecoveredEaClass.canInteract()) {
            return false;
         }

         if (this.rotation.is("Сфокусированная")) {
            if (!RecoveredTeClass.canClaim(6)) {
               return false;
            }

            Vec3 var5 = var1.getLocation().subtract(mc.player.getEyePosition());
            float var6 = (float)(Math.toDegrees(Math.atan2(var5.z, var5.x)) - 90.0);
            float var7 = (float)(-Math.toDegrees(Math.atan2(var5.y, Math.hypot(var5.x, var5.z))));
            RecoveredTeClass.update(new RecoveredTdClass(var6, var7), 180.0F, 180.0F, 1, 6);
         }

         if (var3 == InteractionHand.MAIN_HAND) {
            if (var2 < 0 || var2 > 8) {
               return false;
            }

            if (var4) {
               if (!RecoveredEaClass.select(var2)) {
                  return false;
               }
            } else {
               RecoveredQxClass.switchToHotbarSlot(var2);
            }

            if (mc.player.getInventory().getSelectedSlot() != var2) {
               return false;
            }
         }

         InteractionResult var11 = mc.gameMode.useItemOn(mc.player, var3, var1);
         if (!var11.consumesAction()) {
            return false;
         }

         if (this.swing.get()) {
            mc.player.swing(var3);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   @Override
   public void onEnable() {
      this.reset();
   }

   public record Candidate(BlockPos pos, double score) {
      public Candidate {
      }
   }

   public record Occupant(AABB bounds, Vec3 movement) {
      public Occupant {
      }
   }

   public record Target(Player player, Vec3 predicted) {
      public Target {
      }
   }
}
