package ru.skycore.module.combat;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBi;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.ElytraMotionModule;
import ru.skycore.module.render.TargetESPModule;
import ru.skycore.recovered.RecoveredBzClass;
import ru.skycore.recovered.RecoveredCoClass;
import ru.skycore.recovered.RecoveredQsClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredSkClass;
import ru.skycore.recovered.RecoveredSlClass;
import ru.skycore.recovered.RecoveredSnClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredStClass;
import ru.skycore.recovered.RecoveredSvClass;
import ru.skycore.recovered.RecoveredTbClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredThClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.ui.hud.CooldownsHud;

public final class AttackAuraModule extends Module {
   private final BooleanSetting throughWalls;
   private final BooleanSetting bypassWalls;
   private int lastOwnShieldUseTick;
   private final BooleanSetting clientLook;
   private final BooleanSetting smartCriticals;
   private final ModeSetting movementCorrection;
   private final NumberSetting pursuitRange;
   private final ModeSetting rotationBehavior;
   private final BooleanSetting useMace;
   private boolean ownShieldAttackPending;
   private int skycoreNextAttackTick;
   private final RecoveredSvClass slowFallingAttack;
   private LivingEntity target;
   private boolean canCrit;
   private final BooleanSetting onlyCriticals;
   private int pendingMaceRestoreSlot;
   private int ownShieldReleaseTick;
   private int ownShieldReblockResumeTick;
   private boolean postAttackInProgress;
   private boolean hitImminent;
   private static final long ATTACK_DELAY_MS = 473L;
   private final NumberSetting attackRange;
   private final BooleanSetting tpsSync;
   private final ModeSetting sortMode;
   private int skycoreTick;
   private final BooleanSetting releaseShield;
   private final BooleanSetting breakShield;
   private final BooleanSetting disableOnDeath;
   private final ModeSetSetting targets;
   private final BooleanSetting rayTrace;
   private int lastEatingTick;
   private final ModeSetting rotationMode = this.add(new ModeSetting("Rotation mode", "ReallyWorld", "ReallyWorld", "HvH", "Funtime", "Legit"));
   private final BooleanSetting hitThroughDoors;
   private final BooleanSetting ignoreEating;
   private long lastAttackTime;
   private final RecoveredBzClass rotations;
   private int lastRotateTick;
   private long attackCounter;

   public AttackAuraModule() {
      super("Attack Aura", "Attacks nearby targets with silent aim", Category.COMBAT);
      this.rotationBehavior = this.add(new ModeSetting("Rotation behavior", "Smooth", "Smooth", "Snaps"));
      this.targets = this.add(new ModeSetSetting("Targets", List.of("Players", "Friends", "Naked", "Animals", "Mobs"), Set.of("Players", "Naked")));
      this.movementCorrection = this.add(new ModeSetting("Movement correction", "Free", "Free", "Focused", "Target"));
      this.attackRange = this.add(new NumberSetting("Attack range", "", 3.0, 2.5, 6.0, 0.1, " blocks"));
      this.pursuitRange = this.add(new NumberSetting("Pursuit range", "", 1.5, 0.0, 3.0, 0.1, " blocks"));
      this.sortMode = this.add(new ModeSetting("Sort Mode", "Distance", "Distance", "Health", "Armor", "All"));
      this.disableOnDeath = this.add(new BooleanSetting("Disable on death", true));
      this.ignoreEating = this.add(new BooleanSetting("Don't attack while eating", true));
      this.tpsSync = this.add(new BooleanSetting("TPS Sync", false));
      this.onlyCriticals = this.add(new BooleanSetting("Only crits", true));
      this.smartCriticals = this.add(new BooleanSetting("Smart crits", false));
      this.releaseShield = this.add(new BooleanSetting("Release shield", true));
      this.breakShield = this.add(new BooleanSetting("Break Shield", true));
      this.bypassWalls = this.add(new BooleanSetting("RW wall bypass", false));
      this.rayTrace = this.add(new BooleanSetting("Ray trace", true));
      this.throughWalls = this.add(new BooleanSetting("Through walls", true));
      this.hitThroughDoors = this.add(new BooleanSetting("Hit through doors", false));
      this.clientLook = this.add(new BooleanSetting("Client Look", false));
      this.useMace = this.add(new BooleanSetting("Use mace", false));
      this.rotations = new RecoveredBzClass();
      this.canCrit = true;
      this.pendingMaceRestoreSlot = -1;
      this.lastOwnShieldUseTick = -1000;
      this.lastEatingTick = -1000;
      this.ownShieldReleaseTick = -1000;
      this.ownShieldReblockResumeTick = -1000;
      this.slowFallingAttack = new RecoveredSvClass();
      this.lastRotateTick = -1;
      this.rotationBehavior.visibleWhen(() -> this.rotationMode.is("ReallyWorld") || this.rotationMode.is("flexing") || this.rotationMode.is("Funtime"));
      this.bypassWalls.visibleWhen(() -> this.rotationMode.is("ReallyWorld") || this.rotationMode.is("flexing"));
      this.hitThroughDoors.visibleWhen(() -> this.rayTrace.get() && !this.throughWalls.get());
      this.smartCriticals.visibleWhen(this.onlyCriticals::get);
      this.clientLook.visibleWhen(() -> !this.rotationMode.is("Legit"));
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onPlayerInput);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
      SkycoreClient.events().subscribe(PlayerEventBi.class, this::onPostTick);
   }

   private boolean packetCriticalsEnabled() {
      return SkycoreClient.modules().get(CriticalsModule.class).map(Module::isEnabled).orElse(false);
   }

   private boolean shouldPauseEating(LocalPlayer var1) {
      if (this.ignoreEating.get() && var1 != null) {
         Minecraft var2 = Minecraft.getInstance();
         int var3 = var1.isUsingItem() && isFoodOrDrink(var1.getUseItem()) ? 1 : 0;
         int var4 = var2.options != null
               && var2.options.keyUse.isDown()
               && var2.gui.screen() == null
               && (isFoodOrDrink(var1.getMainHandItem()) || isFoodOrDrink(var1.getOffhandItem()))
            ? 1
            : 0;
         if (var3 == 0 && var4 == 0) {
            return this.skycoreTick - this.lastEatingTick <= 1;
         }

         this.lastEatingTick = this.skycoreTick;
         return true;
      } else {
         return false;
      }
   }

   private LivingEntity findTarget() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         ArrayList<LivingEntity> var3 = new ArrayList<>();

         for (Entity var5 : var1.level.entitiesForRendering()) {
            if (var5 instanceof LivingEntity var6 && this.isValidTarget(var6)) {
               var3.add(var6);
            }
         }

         if (var3.isEmpty()) {
            return null;
         }

         LivingEntity var10 = var3.stream().filter(RecoveredCoClass::matches).findFirst().orElse(null);
         if (var10 != null) {
            return var10;
         }

         if (var3.size() > 1) {
            if (this.sortMode.is("All")) {
               var3.sort(
                  Comparator.<LivingEntity>comparingDouble(var1x -> var1x instanceof Player var2x ? -this.getEntityArmor(var2x) : -var1x.getArmorValue())
                     .thenComparingDouble(this::getEntityHealth)
                     .thenComparingDouble(RecoveredSlClass::getStrictDistance)
               );
            } else if (this.sortMode.is("Distance")) {
               var3.sort(Comparator.comparingDouble(RecoveredSlClass::getStrictDistance));
            } else if (this.sortMode.is("Armor")) {
               var3.sort(Comparator.comparingDouble(var1x -> var1x instanceof Player var2x ? this.getEntityArmor(var2x) : var1x.getArmorValue()));
            } else if (this.sortMode.is("Health")) {
               var3.sort(Comparator.comparingDouble(this::getEntityHealth));
            }
         }

         return var3.get(0);
      } else {
         return null;
      }
   }

   private void releaseRotationControl() {
      this.rotations.reset();
      RecoveredThClass.INSTANCE.stopRotation();
      if (!AimbotModule.INSTANCE.ownsRotation()) {
         RecoveredTeClass.INSTANCE.stopRotation();
         RecoveredSsClass.releaseToFreeLook();
      }
   }

   public ModeSetting rotationMode() {
      return this.rotationMode;
   }

   private boolean isLookMatchedMoveCorrection(LocalPlayer var1) {
      return this.rotationMode.is("Holy World") || this.rotationMode.is("Legit") || var1.isFallFlying();
   }

   private static double direction(float var0, double var1, double var3) {
      if (var1 < 0.0) {
         var0 += 180.0F;
      }

      float var5 = 1.0F;
      if (var1 < 0.0) {
         var5 = -0.5F;
      } else if (var1 > 0.0) {
         var5 = 0.5F;
      }

      if (var3 > 0.0) {
         var0 -= 90.0F * var5;
      }

      if (var3 < 0.0) {
         var0 += 90.0F * var5;
      }

      return Math.toRadians(var0);
   }

   private boolean isWithinAttackRange(LivingEntity var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null || var1 == null) {
         return false;
      } else if (AirStuckModule.INSTANCE.usesExtraAttackDistance()) {
         return RecoveredSlClass.getStrictDistance(var1) <= this.attackDistance();
      } else {
         return ElytraTargetModule.INSTANCE.isEnabled() && var2.isFallFlying()
            ? RecoveredSlClass.getStrictDistance(var1) <= ElytraTargetModule.INSTANCE.attackRange.get()
            : RecoveredSlClass.getStrictDistance(var1) < this.attackDistance();
      }
   }

   public boolean canPlayerCritical() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return var1 == null
         ? false
         : !var1.hasEffect(MobEffects.LEVITATION)
            && !var1.hasEffect(MobEffects.BLINDNESS)
            && !var1.isInWater()
            && !var1.isEyeInFluid(FluidTags.WATER)
            && !var1.isEyeInFluid(FluidTags.LAVA)
            && !var1.getAbilities().flying
            && !var1.isFallFlying()
            && !var1.onClimbable()
            && !var1.isPassenger()
            && !var1.isSprinting()
            && !var1.onGround()
            && var1.getDeltaMovement().y < 0.0
            && var1.fallDistance > 0.0;
   }

   public LivingEntity currentTarget() {
      return this.isEnabled() ? this.target : null;
   }

   public ModeSetting rotationBehavior() {
      return this.rotationBehavior;
   }

   public boolean onlyCriticalsEnabled() {
      return this.onlyCriticals.get();
   }

   private boolean funtimeCameraHitsTarget(LocalPlayer var1) {
      if (this.target == null) {
         return false;
      } else if (!var1.getInBlockState().is(Blocks.COBWEB) && !this.target.getInBlockState().is(Blocks.COBWEB)) {
         float var2 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreeYaw() : var1.getYRot();
         float var3 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreePitch() : var1.getXRot();
         int var4 = !this.throughWalls.get() ? 1 : 0;
         int var5 = var4 != 0 && this.hitThroughDoors.get() ? 1 : 0;
         return RecoveredSkClass.rayTraceEntity(var1, this.target, var2, var3, this.attackDistance() + 1.0, var4 != 0, var5 != 0);
      } else {
         return true;
      }
   }

   public boolean rwWallBypassEnabled() {
      return this.bypassWalls.get();
   }

   public void releaseAutoSpearRotation() {
      if (!this.isEnabled()) {
         this.releaseRotationControl();
      }
   }

   private boolean breakShieldPlayer(LocalPlayer var1, Player var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.gameMode != null && var2.isBlocking()) {
         int var4 = this.findAxeSlot(var1);
         if (var4 < 0) {
            return false;
         }

         int var5 = var1.getInventory().getSelectedSlot();
         if (var4 < 9) {
            var1.getInventory().setSelectedSlot(var4);

            try {
               var3.gameMode.attack(var1, var2);
            } finally {
               var1.getInventory().setSelectedSlot(var5);
            }

            return true;
         } else {
            var3.gameMode.handleContainerInput(var1.inventoryMenu.containerId, var4, var5, ContainerInput.SWAP, var1);

            try {
               var3.gameMode.attack(var1, var2);
            } finally {
               var3.gameMode.handleContainerInput(var1.inventoryMenu.containerId, var4, var5, ContainerInput.SWAP, var1);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private double getEntityArmor(Player var1) {
      return var1.getArmorValue();
   }

   public boolean suppressSlowFallingSprint() {
      if (!this.isEnabled()) {
         return false;
      }

      LocalPlayer var1 = Minecraft.getInstance().player;
      return CriticalsModule.INSTANCE.usesSlowFallingMode(var1) && this.slowFallingAttack.suppressSprint()
         || CriticalsModule.INSTANCE.shouldSuppressLavaSprint(var1);
   }

   @Override
   public void onEnable() {
      this.slowFallingAttack.reset();
      this.lastAttackTime = 0L;
      this.canCrit = true;
      this.lastRotateTick = -1;
      this.pendingMaceRestoreSlot = -1;
      this.lastOwnShieldUseTick = -1000;
      this.lastEatingTick = -1000;
      this.ownShieldAttackPending = false;
      this.postAttackInProgress = false;
      this.ownShieldReleaseTick = -1000;
      this.ownShieldReblockResumeTick = -1000;
      this.rotations.reset();
      if (!AimbotModule.INSTANCE.ownsRotation()) {
         RecoveredTeClass.INSTANCE.stopRotation();
      }
   }

   private int findAxeSlot(LocalPlayer var1) {
      for (int var2 = 0; var2 < 36; var2++) {
         ItemStack var3 = var1.getInventory().getItem(var2);
         if (!var3.isEmpty() && var3.is(ItemTags.AXES)) {
            return var2;
         }
      }

      return -1;
   }

   @Native
   private void onPreTick(PlayerEventBj var1) {
      if (!CriticalsModule.INSTANCE.usesSlowFallingMode(var1.player())) {
         this.slowFallingAttack.reset();
         this.updateBeforePhysics(var1);
      }
   }

   public boolean isHitImminent() {
      return this.isEnabled() && this.hitImminent;
   }

   private void moveToPosition(MovementInputEvent var1, Vec3 var2, float var3) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var4 != null && !this.shouldPauseEating(var4) && !this.ownShieldBlocksAttack(var4)) {
         double var5 = var2.x - var4.getX();
         double var7 = var2.z - var4.getZ();
         double var9 = Mth.wrapDegrees((float)(Math.toDegrees(Math.atan2(var7, var5)) - 90.0));
         float var11 = 0.0F;
         float var12 = 0.0F;
         double var13 = Double.MAX_VALUE;

         for (float var15 = -1.0F; var15 <= 1.0F; var15++) {
            for (float var16 = -1.0F; var16 <= 1.0F; var16++) {
               if (var15 != 0.0F || var16 != 0.0F) {
                  double var17 = Math.toDegrees(direction(var3, var15, var16));
                  double var19 = Math.abs(Mth.wrapDegrees((float)(var9 - var17)));
                  if (var19 < var13) {
                     var13 = var19;
                     var11 = var15;
                     var12 = var16;
                  }
               }
            }
         }

         var1.setMoveVector(new Vec2(var12, var11));
         Input var24 = var1.keyPresses();
         var1.setKeyPresses(new Input(var11 > 0.0F, var11 < 0.0F, var12 > 0.0F, var12 < 0.0F, var24.jump(), var24.shift(), var24.sprint()));
      }
   }

   private void onPostTick(PlayerEventBi var1) {
      if (!CrystalAuraModule.INSTANCE.isRotating() && !AimbotModule.INSTANCE.ownsRotation()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var1.player();
         if (this.ownShieldAttackPending) {
            if (this.skycoreTick > this.ownShieldReleaseTick) {
               try {
                  if (!this.isEnabled()
                     || var2.player != var3
                     || var2.level == null
                     || var2.gameMode == null
                     || !this.releaseShield.get()
                     || this.shouldPauseEating(var3)
                     || var3.isUsingItem()
                     || var3.isBlocking()
                     || this.target == null
                     || !this.isValidTarget(this.target)) {
                     return;
                  }

                  if (this.updateAttack()) {
                     this.lastAttackTime = System.currentTimeMillis();
                     this.ownShieldReblockResumeTick = this.skycoreTick + 1;
                  }
               } finally {
                  this.ownShieldAttackPending = false;
               }

               return;
            }
         } else if (this.isEnabled()
            && var2.player == var3
            && var2.level != null
            && var2.gameMode != null
            && (
               CriticalsModule.INSTANCE.cobwebModeActive(var3)
                  ? this.hitImminent
                  : CriticalsModule.INSTANCE.usesSlowFallingMode(var3) && !CrystalAuraModule.INSTANCE.isRotating() && !this.isManualBlockPlacement(var3, var2)
            )
            && this.target != null
            && this.isValidTarget(this.target)) {
            this.postAttackInProgress = true;

            try {
               if (this.updateAttack()) {
                  this.lastAttackTime = System.currentTimeMillis();
               }
            } finally {
               this.postAttackInProgress = false;
            }
         }
      } else {
         this.hitImminent = false;
         this.ownShieldAttackPending = false;
      }
   }

   @Native
   private boolean updateAttack() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null || this.target == null || var1.gameMode == null) {
         return false;
      }

      if (this.canAttack() && !this.shouldBlockAttack(var2) && this.isWithinAttackRange(this.target)) {
         if (this.rotationMode.is("Funtime") && !var2.isFallFlying()) {
            this.rotations.pinCameraForFuntime(var2);
            if (this.rotationBehavior.is("Snaps") && !this.funtimeCameraHitsTarget(var2)) {
               return false;
            }

            if (!this.ownShieldAttackPending && !this.postAttackInProgress) {
               this.rotations.applyFuntimeSnapBeforeAttack(this, var2, this.target, this.clientLookEnabled());
            }
         }

         if (this.shouldApplyRayCheck(var2) && !this.passesRayCheck(var2)) {
            return false;
         }

         if (this.bypassWalls.get() && !this.isBypassWallsBlockedByFluid(var2)) {
            this.bypassBlocks(var2, this.target);
         }

         if (this.breakShield.get() && this.target instanceof Player var3 && this.breakShieldPlayer(var2, var3)) {
            return this.finishAttack(var2);
         }

         int var8 = this.prepareMaceSmash(var2);

         try {
            var1.gameMode.attack(var2, this.target);
         } finally {
            if (var8 >= 0) {
               this.pendingMaceRestoreSlot = var8;
            }
         }

         return this.finishAttack(var2);
      } else {
         return false;
      }
   }

   private void resetState() {
      this.slowFallingAttack.reset();
      this.lastOwnShieldUseTick = -1000;
      this.lastEatingTick = -1000;
      this.ownShieldAttackPending = false;
      this.postAttackInProgress = false;
      this.ownShieldReleaseTick = -1000;
      this.ownShieldReblockResumeTick = -1000;
      this.target = null;
      this.hitImminent = false;
      this.canCrit = false;
      this.lastRotateTick = -1;
      this.releaseRotationControl();
   }

   @Native
   public void onGameUpdate() {
      if (!this.rotationMode.is("ReallyWorld")
         && !this.rotationMode.is("flexing")
         && !CrystalAuraModule.INSTANCE.isRotating()
         && !AimbotModule.INSTANCE.ownsRotation()) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (this.isEnabled() && var1 != null && this.target != null && this.isValidTarget(this.target)) {
            if (this.ownShieldBlocksAttack(var1)) {
               this.releaseRotationControl();
            } else if (!TargetPearlModule.isRotationActive()) {
               if (ElytraTargetModule.INSTANCE.isEnabled() && var1.isFallFlying()) {
                  this.updateRotation(this.canAttack());
               } else {
                  boolean var2 = this.rotationBehavior.is("Snaps");
                  this.rotationMode.is("Funtime");
                  boolean var4 = this.rotationMode.is("Holy World");
                  if (this.rotationMode.is("Legit")) {
                     boolean var6 = this.canAttack() && !this.shouldBlockAttack(var1);
                     RecoveredSsClass.setClientLook(this.clientLookEnabled());
                     if (var1.tickCount != this.lastRotateTick) {
                        this.lastRotateTick = var1.tickCount;
                        this.updateRotation(var6);
                     }
                  } else if (!var2 || var4 || this.shouldPauseEating(var1) || !(var1.getAttackStrengthScale(1.0F) < 0.95F)) {
                     boolean var5 = this.canAttack() && !this.shouldBlockAttack(var1);
                     RecoveredSsClass.setClientLook(this.clientLookEnabled());
                     if (var4) {
                        this.updateRotation(var2 ? false : var5);
                     } else if (var1.tickCount != this.lastRotateTick) {
                        this.lastRotateTick = var1.tickCount;
                        this.updateRotation(var5);
                     }
                  }
               }
            }
         }
      }
   }

   private double skycoreHealth(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 instanceof Player && var2.getCurrentServer() != null && RecoveredQsClass.scoreboardMode()) {
         Scoreboard var3 = var2.level.getScoreboard();
         Objective var4 = var3.getDisplayObjective(DisplaySlot.BELOW_NAME);
         if (var4 != null) {
            return var3.getOrCreatePlayerScore(ScoreHolder.forNameOnly(var1.getScoreboardName()), var4).get();
         }
      }

      return var1.getHealth();
   }

   public boolean clientLookEnabled() {
      return !AirStuckModule.INSTANCE.isFrozen() && !ElytraMotionModule.INSTANCE.isBypassFrozen() && (this.rotationMode.is("Legit") || this.clientLook.get());
   }

   private boolean isValidTarget(LivingEntity var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null || var1 == var2) {
         return false;
      }

      if (ElytraTargetModule.INSTANCE.isEnabled() && var2.isFallFlying()) {
         if (!var1.isAlive() || var1.distanceTo(var2) > 106.0F) {
            return false;
         }

         if (var1 instanceof Player var8) {
            if (AntiBotModule.isBot(var8)) {
               return false;
            } else if (RecoveredUeClass.INSTANCE.isFriend(var8.getGameProfile().name())) {
               return this.targets.isSelected("Friends");
            } else {
               return var1.getArmorValue() == 0 ? this.targets.isSelected("Naked") : this.targets.isSelected("Players");
            }
         } else {
            return var1 instanceof Mob && (this.targets.isSelected("Mobs") || this.targets.isSelected("Animals"));
         }
      } else if (var1.tickCount >= 3 && !(RecoveredSlClass.getStrictDistance(var1) >= this.getMaxAimRange())) {
         if (var1 instanceof Player var3) {
            if (AntiBotModule.isBot(var3)) {
               return false;
            }

            if (!this.targets.isSelected("Friends") && RecoveredUeClass.INSTANCE.isFriend(var3.getGameProfile().name())) {
               return false;
            }

            if (var3.getGameProfile().name().equalsIgnoreCase(var2.getGameProfile().name())) {
               return false;
            }

            if (var3.getArmorValue() == 0 && !this.targets.isSelected("Naked")) {
               return false;
            }

            if (!this.targets.isSelected("Players") && !this.targets.isSelected("Naked") && !this.targets.isSelected("Friends")) {
               return false;
            }
         }

         if (!(var1 instanceof Player)) {
            int var7 = !(var1 instanceof Animal) && !(var1 instanceof AmbientCreature) ? 0 : 1;
            if (var7 != 0) {
               if (!this.targets.isSelected("Animals")) {
                  return false;
               }
            } else {
               if (!(var1 instanceof Mob)) {
                  return false;
               }

               if (!this.targets.isSelected("Mobs")) {
                  return false;
               }
            }
         }

         return !var1.isInvulnerable() && var1.isAlive() && !(var1 instanceof ArmorStand);
      } else {
         return false;
      }
   }

   public boolean canAttack() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null) {
         return false;
      }

      if (!CriticalsModule.INSTANCE.usesSlowFallingMode(var2) && ElytraTargetModule.INSTANCE.isEnabled() && var2.isFallFlying() && this.target != null) {
         return this.isWithinAttackRange(this.target) && var2.getAttackStrengthScale(1.5F) > 0.92F && this.skycoreTick >= this.skycoreNextAttackTick;
      }

      float var3 = this.tpsSync.get() ? 1.0F : 1.5F;
      long var4 = 473L;
      int var6 = this.millisSinceAttack() >= var4 && var2.getAttackStrengthScale(var3) > this.getAICooldown() ? 1 : 0;
      if (!AirStuckModule.INSTANCE.isFrozen() && !ElytraMotionModule.INSTANCE.isBypassFrozen()) {
         if (CriticalsModule.INSTANCE.usesSlowFallingMode(var2)) {
            var6 = this.slowFallingAttack.canAttack() && var2.getAttackStrengthScale(0.5F) > 0.9F ? 1 : 0;
            if (var2.isInWater() || AirStuckModule.INSTANCE.isFrozen()) {
               return var2.getAttackStrengthScale(0.5F) > 0.9F && !this.slowFallingAttack.attackedThisTick();
            }

            if (this.onlyCriticals.get() && !CriticalsModule.INSTANCE.cobwebModeActive(var2) && !CriticalsModule.INSTANCE.lavaModeActive(var2)) {
               return var6 != 0 && CriticalsModule.INSTANCE.allowsAuraCritical(var2);
            }
         }

         if (this.onlyCriticals.get() && CriticalsModule.INSTANCE.lavaModeActive(var2)) {
            return var6 != 0 && CriticalsModule.INSTANCE.allowsAuraCritical(var2);
         } else if (this.onlyCriticals.get() && CriticalsModule.INSTANCE.cobwebModeActive(var2)) {
            return var6 != 0;
         } else {
            int var7 = !var1.options.keyJump.isDown() && var2.onGround() ? 0 : 1;
            if (var2.isInWater() || var2.isEyeInFluid(FluidTags.WATER)) {
               int var8 = !var2.isEyeInFluid(FluidTags.WATER) && !(var2.getFluidHeight(FluidTags.WATER) > var2.getFluidJumpThreshold()) ? 0 : 1;
               return (Boolean)(this.onlyCriticals.get() && var8 == 0 && (var1.options.keyJump.isDown() || var2.getDeltaMovement().y > 0.0) ? false : var6);
            } else if (RecoveredSlClass.isJumpBlockedByCeiling()) {
               return var6 != 0;
            } else {
               return this.packetCriticalsEnabled()
                  ? var6 != 0
                     && (
                        !this.onlyCriticals.get()
                           || !this.isValidAttackCondition()
                           || this.smartCriticals.get() && var7 == 0
                           || this.canPlayerCritical()
                           || CriticalsModule.INSTANCE.allowsAuraCritical(var2)
                     )
                  : var6 != 0
                     && (
                        !this.onlyCriticals.get()
                           || !this.isValidAttackCondition()
                           || this.smartCriticals.get() && var7 == 0
                           || this.canPlayerCritical() && this.canCrit
                     );
            }
         }
      } else {
         return var6 != 0 && this.target != null && this.isWithinAttackRange(this.target);
      }
   }

   public float getAICooldown() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return 0.93F;
      } else {
         ItemStack var2 = var1.getMainHandItem();
         if (!var2.isEmpty() && var2.getItem() != Items.AIR) {
            return !var2.is(ItemTags.AXES) && !var2.is(Items.WOODEN_SHOVEL) ? 0.93F : 0.95F;
         } else {
            return 0.9F;
         }
      }
   }

   private void fixMovement(MovementInputEvent var1, float var2) {
      LocalPlayer var3 = Minecraft.getInstance().player;
      if (var3 != null && !this.shouldPauseEating(var3) && !this.ownShieldBlocksAttack(var3)) {
         Vec2 var4 = var1.moveVector();
         float var5 = var4.y;
         float var6 = var4.x;
         if (var5 != 0.0F || var6 != 0.0F) {
            double var7 = Mth.wrapDegrees((float)Math.toDegrees(direction(var2, var5, var6)));
            float var9 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var3.getYRot();
            float var10 = 0.0F;
            float var11 = 0.0F;
            double var12 = Double.MAX_VALUE;

            for (float var14 = -1.0F; var14 <= 1.0F; var14++) {
               for (float var15 = -1.0F; var15 <= 1.0F; var15++) {
                  if (var15 != 0.0F || var14 != 0.0F) {
                     double var16 = Mth.wrapDegrees((float)Math.toDegrees(direction(var9, var14, var15)));
                     double var18 = Math.abs(Mth.wrapDegrees((float)(var7 - var16)));
                     if (var18 < var12) {
                        var12 = var18;
                        var10 = var14;
                        var11 = var15;
                     }
                  }
               }
            }

            var1.setMoveVector(new Vec2(var11, var10));
            Input var23 = var1.keyPresses();
            var1.setKeyPresses(new Input(var10 > 0.0F, var10 < 0.0F, var11 > 0.0F, var11 < 0.0F, var23.jump(), var23.shift(), var23.sprint()));
         }
      }
   }

   private void bypassBlocks(LocalPlayer var1, LivingEntity var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.level != null && var1.connection != null) {
         Vec3 var4 = var1.getEyePosition();
         Vec3 var5 = var2.getEyePosition();
         Vec3 var6 = var5.subtract(var4);
         double var7 = var6.length();
         if (!(var7 < 0.001)) {
            Vec3 var9 = var6.normalize();

            for (double var10 = 0.0; var10 < var7; var10 += 0.5) {
               BlockPos var12 = BlockPos.containing(var4.add(var9.scale(var10)));
               if (!var3.level.getBlockState(var12).isAir()) {
                  var1.connection.send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, var12, Direction.UP));
                  var1.connection.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, var12, Direction.UP));
               }
            }
         }
      }
   }

   private boolean ownShieldBlocksAttack(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      int var3 = !var1.getOffhandItem().is(Items.SHIELD) && !var1.getMainHandItem().is(Items.SHIELD) ? 0 : 1;
      int var4 = var2.options != null && var2.options.keyUse.isDown() ? 1 : 0;
      int var5 = var1.isUsingItem() && var1.getUseItem().is(Items.SHIELD) ? 1 : 0;
      if (this.ownShieldAttackPending && var5 == 0 && !var1.isBlocking()) {
         return false;
      }

      if (var3 == 0 || var4 == 0 && var5 == 0 && !var1.isBlocking()) {
         return this.skycoreTick - this.lastOwnShieldUseTick <= 1;
      }

      this.lastOwnShieldUseTick = this.skycoreTick;
      return true;
   }

   public void onSlowFallingClientTick() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (CriticalsModule.INSTANCE.usesSlowFallingMode(var1)) {
         this.slowFallingAttack.tick();
         this.updateBeforePhysics(new PlayerEventBj(var1));
      } else {
         this.slowFallingAttack.reset();
      }
   }

   private static boolean isFoodOrDrink(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         ItemUseAnimation var1 = var0.getUseAnimation();
         return var1 == ItemUseAnimation.EAT || var1 == ItemUseAnimation.DRINK;
      } else {
         return false;
      }
   }

   public long millisSinceAttack() {
      return System.currentTimeMillis() - this.lastAttackTime;
   }

   private void updateBeforePhysics(PlayerEventBj var1) {
      this.skycoreTick++;
      this.restorePendingMaceSlot(var1.player());
      if (this.isEnabled() && !CrystalAuraModule.INSTANCE.isRotating() && !AimbotModule.INSTANCE.ownsRotation()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var1.player();
         if (var3 == null || var2.level == null) {
            this.resetState();
         } else if (this.disableOnDeath.get() && !var3.isAlive()) {
            this.setEnabled(false);
         } else {
            if (this.ownShieldAttackPending && this.skycoreTick - this.ownShieldReleaseTick > 3) {
               this.ownShieldAttackPending = false;
            }

            if (this.target == null || !this.isValidTarget(this.target)) {
               this.target = ElytraTargetModule.INSTANCE.isEnabled() && var3.isFallFlying() ? this.findSkycoreTarget() : this.findTarget();
            }

            boolean var4 = this.shouldPauseEating(var3);
            if (this.ownShieldBlocksAttack(var3)) {
               if (!this.ownShieldAttackPending
                  && this.releaseShield.get()
                  && var2.gameMode != null
                  && var2.options != null
                  && var2.options.keyUse.isDown()
                  && var3.isUsingItem()
                  && var3.getUseItem().is(Items.SHIELD)
                  && var3.getOffhandItem().is(Items.SHIELD)
                  && this.target != null
                  && this.isValidTarget(this.target)
                  && this.isWithinAttackRange(this.target)
                  && this.canAttack()) {
                  var2.gameMode.releaseUsingItem(var3);
                  if (!var3.isUsingItem() && !var3.isBlocking()) {
                     this.ownShieldAttackPending = true;
                     this.ownShieldReleaseTick = this.skycoreTick;
                  }
               }

               this.hitImminent = false;
               this.releaseRotationControl();
            } else if (this.isManualBlockPlacement(var3, var2)) {
               this.hitImminent = false;
               if (this.target != null && this.isValidTarget(this.target)) {
                  RecoveredSsClass.setClientLook(this.clientLookEnabled());
                  this.updateRotation(false);
               }
            } else {
               if (ElytraTargetModule.INSTANCE.isEnabled() && var3.isFallFlying()) {
                  this.target = this.findSkycoreTarget();
               } else if (this.target == null || !this.isValidTarget(this.target)) {
                  this.target = this.findTarget();
               }

               this.refreshCanCrit(var3);
               CriticalsModule.INSTANCE.prepareLavaSprint(var3);
               if (this.target == null) {
                  this.hitImminent = false;
                  RecoveredSsClass.setClientLook(false);
                  this.releaseRotationControl();
               } else if (!var3.isFallFlying()
                  && (!ElytraTargetModule.INSTANCE.isEnabled() || !var3.isFallFlying())
                  && !this.throughWalls.get()
                  && !this.hitThroughDoors.get()
                  && !var3.hasLineOfSight(this.target)) {
                  this.target = null;
                  this.hitImminent = false;
                  this.releaseRotationControl();
               } else {
                  if (!var4 && CriticalsModule.INSTANCE.usesSlowFallingMode(var3)) {
                     int var5 = (var3.onGround() || !(var3.getDeltaMovement().y < 0.0) || !(var3.fallDistance > 0.0))
                           && !(RecoveredStClass.simulateLocalPlayer(1).fallDistance() > 0.0F)
                        ? 0
                        : 1;
                     if (this.slowFallingAttack.prepareSprintReset(var3.getAttackStrengthScale(1.5F) > 0.9F, var5 != 0, var3.isSprinting())) {
                        var3.setSprinting(false);
                     }
                  }

                  int var6 = !var4 && this.canAttack() && !this.shouldBlockAttack(var3) ? 1 : 0;
                  RecoveredSsClass.setClientLook(this.clientLookEnabled());
                  if (!this.rotationMode.is("ReallyWorld") && !this.rotationMode.is("flexing")) {
                     this.onGameUpdate();
                  } else {
                     this.updateRotation(var6 != 0);
                  }

                  this.hitImminent = var6 != 0 && this.isWithinAttackRange(this.target);
                  if (this.hitImminent
                     && !this.ownShieldAttackPending
                     && !CriticalsModule.INSTANCE.usesSlowFallingMode(var3)
                     && !CriticalsModule.INSTANCE.cobwebModeActive(var3)
                     && this.updateAttack()) {
                     this.lastAttackTime = System.currentTimeMillis();
                  }
               }
            }
         }
      }
   }

   private boolean shouldBlockAttack(LocalPlayer var1) {
      return this.shouldPauseEating(var1) || this.ownShieldBlocksAttack(var1);
   }

   private void refreshCanCrit(LocalPlayer var1) {
      if (this.target == null) {
         this.canCrit = false;
      } else {
         if (var1.fallDistance > 0.1F) {
            RecoveredStClass var2 = RecoveredStClass.simulateLocalPlayer(1);
            if (var2.onGround()) {
               this.canCrit = false;
               return;
            }
         }

         this.canCrit = true;
      }
   }

   public void onSprintSynchronized() {
      this.slowFallingAttack.sprintSynchronized();
      CriticalsModule.INSTANCE.onLavaSprintSynchronized();
   }

   private boolean isEatingOrDrinking(LocalPlayer var1) {
      return var1 != null && var1.isUsingItem() && isFoodOrDrink(var1.getUseItem());
   }

   private boolean isBypassWallsBlockedByFluid(LocalPlayer var1) {
      if (var1.isInWater() || var1.isInLava() || var1.isEyeInFluid(FluidTags.WATER) || var1.isEyeInFluid(FluidTags.LAVA)) {
         return true;
      }

      if (this.target == null) {
         return false;
      }

      if (!this.target.isInWater() && !this.target.isInLava() && !this.target.isEyeInFluid(FluidTags.WATER) && !this.target.isEyeInFluid(FluidTags.LAVA)) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level == null) {
            return false;
         }

         Vec3 var3 = var1.getEyePosition();
         Vec3 var4 = this.target.getEyePosition();
         Vec3 var5 = var4.subtract(var3);
         double var6 = var5.length();
         if (var6 < 0.001) {
            return false;
         }

         Vec3 var8 = var5.normalize();

         for (double var9 = 0.0; var9 < var6; var9 += 0.5) {
            BlockPos var11 = BlockPos.containing(var3.add(var8.scale(var9)));
            FluidState var12 = var2.level.getFluidState(var11);
            if (var12.is(FluidTags.WATER) || var12.is(FluidTags.LAVA)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private void restorePendingMaceSlot(LocalPlayer var1) {
      if (this.pendingMaceRestoreSlot >= 0) {
         var1.getInventory().setSelectedSlot(this.pendingMaceRestoreSlot);
         this.pendingMaceRestoreSlot = -1;
      }
   }

   private boolean shouldUseMace(LocalPlayer var1) {
      if (CooldownsHud.hasActiveCooldown(var1)) {
         return false;
      } else if (this.useMace.get()
         && this.target != null
         && !var1.onGround()
         && !(var1.getDeltaMovement().y > -0.35)
         && !(var1.fallDistance < 1.5)
         && !(RecoveredSlClass.getStrictDistance(this.target) > Math.min(3.5, this.attackDistance()))) {
         float var2 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var1.getYRot();
         float var3 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var1.getXRot();
         return RecoveredSkClass.rayTraceEntity(
            var1, this.target, var2, var3, this.attackDistance() + 0.5, !this.throughWalls.get(), this.hitThroughDoors.get()
         );
      } else {
         return false;
      }
   }

   @Native
   private double getMaxAimRange() {
      double var1 = this.attackDistance();
      double var3 = this.pursuitRange.get();
      LocalPlayer var5 = Minecraft.getInstance().player;
      var1 += var3;
      return var5 != null && var5.isFallFlying() && ElytraTargetModule.INSTANCE.isEnabled() ? 106.0 : var1;
   }

   private int prepareMaceSmash(LocalPlayer var1) {
      if (!this.shouldUseMace(var1)) {
         return -1;
      }

      if (var1.getCooldowns().isOnCooldown(Items.MACE.getDefaultInstance())) {
         return -1;
      }

      if (var1.getMainHandItem().is(Items.MACE)) {
         return -1;
      }

      int var2 = RecoveredQxClass.findHotbarSlot(Items.MACE, -1);
      if (var2 < 0) {
         return -1;
      }

      int var3 = var1.getInventory().getSelectedSlot();
      var1.getInventory().setSelectedSlot(var2);
      return var3;
   }

   public void refreshPriorityTarget() {
      this.target = null;
   }

   public boolean isValidAttackCondition() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      return var1 == null
         ? false
         : !var1.hasEffect(MobEffects.LEVITATION)
            && !var1.hasEffect(MobEffects.BLINDNESS)
            && !var1.isInWater()
            && !var1.isEyeInFluid(FluidTags.WATER)
            && !var1.isEyeInFluid(FluidTags.LAVA)
            && !var1.getInBlockState().is(Blocks.COBWEB)
            && !var1.getAbilities().flying
            && !var1.isFallFlying()
            && !var1.onClimbable()
            && !var1.isPassenger();
   }

   private void onPlayerInput(MovementInputEvent var1) {
      if (this.isEnabled() && !AimbotModule.INSTANCE.ownsRotation()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null && var2.level != null) {
            if (this.shouldPauseEating(var3)) {
               this.hitImminent = false;
            } else if (this.ownShieldBlocksAttack(var3)) {
               this.hitImminent = false;
               this.releaseRotationControl();
            } else {
               if (this.target == null || !this.isValidTarget(this.target)) {
                  this.target = this.findTarget();
               }

               if (this.target != null && !TargetPearlModule.isRotationActive()) {
                  int var4 = !this.isEatingOrDrinking(var3) && !var3.isBlocking() ? 0 : 1;
                  int var5 = RecoveredSsClass.isActive()
                        || RecoveredTeClass.INSTANCE.isRotating()
                        || this.rotationMode.is("Funtime") && this.movementCorrection.is("Focused")
                     ? 1
                     : 0;
                  if (!CrystalAuraModule.INSTANCE.isRotating() && (var5 != 0 || var4 != 0)) {
                     if (this.movementCorrection.is("Free")) {
                        if (!this.clientLookEnabled()) {
                           float var6 = this.isLookMatchedMoveCorrection(var3) ? var3.getYRot() : RecoveredTbClass.getFreeYaw();
                           this.fixMovement(var1, var6);
                        }
                     } else if (this.movementCorrection.is("Focused")) {
                        Vec3 var11 = RecoveredSlClass.getClosestVec(this.target);
                        float var7 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var11.z, var11.x)) - 90.0);
                        this.fixMovement(var1, var7);
                     } else if (this.movementCorrection.is("Target")) {
                        if (!RecoveredTeClass.INSTANCE.isRotating()) {
                           this.updateRotation(this.canAttack() && !this.shouldBlockAttack(var3));
                        }

                        if (!RecoveredSnClass.isStop()) {
                           float var12 = var3.getYRot();
                           this.moveToPosition(var1, this.target.position(), var12);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onTick() {
   }

   public void markAutoSpearAttack() {
      this.rotations.onAttack();
   }

   @Native
   private void updateRotation(boolean var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && this.target != null) {
         if (this.ownShieldBlocksAttack(var2)) {
            this.hitImminent = false;
            this.releaseRotationControl();
         } else if (!TargetPearlModule.isRotationActive()) {
            RecoveredBzClass var3 = this.rotations;
            LivingEntity var4 = this.target;
            String var5 = this.rotationMode.get();
            String var6 = this.rotationBehavior.get();
            boolean var7 = this.bypassWalls.get();
            boolean var8 = var1 && !this.shouldPauseEating(var2);
            var3.tick(this, var2, var4, var5, var6, var7, var8, this.shouldPauseEating(var2), this.clientLookEnabled(), this.attackDistance());
         }
      }
   }

   public boolean deferShieldUseUntilAttack() {
      Minecraft var1 = Minecraft.getInstance();
      return this.isEnabled()
         && this.releaseShield.get()
         && (this.ownShieldAttackPending || this.skycoreTick < this.ownShieldReblockResumeTick)
         && var1.player != null
         && var1.options != null
         && var1.options.keyUse.isDown()
         && var1.player.getOffhandItem().is(Items.SHIELD);
   }

   private boolean shouldApplyRayCheck(LocalPlayer var1) {
      return this.rayTrace.get() && var1 != null && !var1.isFallFlying();
   }

   @Override
   public void onDisable() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         this.restorePendingMaceSlot(var1);
      }

      this.resetState();
   }

   private boolean isManualBlockPlacement(LocalPlayer var1, Minecraft var2) {
      if (var2.gui.screen() != null || var2.options == null || !var2.options.keyUse.isDown()) {
         return false;
      } else if (var1.isFallFlying()) {
         return false;
      } else {
         return !(var1.getMainHandItem().getItem() instanceof BlockItem) ? false : var2.hitResult != null && var2.hitResult.getType() == Type.BLOCK;
      }
   }

   public void onProfileLoaded() {
      if (this.isEnabled()) {
         this.resetState();
      }
   }

   private boolean isWallBypassAllowed(LocalPlayer var1) {
      if (this.target != null && !this.throughWalls.get()) {
         return var1.hasLineOfSight(this.target) ? false : this.rotationMode.is("ReallyWorld") && this.bypassWalls.get();
      } else {
         return false;
      }
   }

   private double getEntityHealth(LivingEntity var1) {
      float var2 = RecoveredQsClass.getLabelHealth(var1);
      if (var1 instanceof Player var3) {
         double var4 = this.getEntityArmor(var3) / 20.0;
         return var2 * var4;
      } else {
         return var2;
      }
   }

   private boolean finishAttack(LocalPlayer var1) {
      if (ElytraTargetModule.INSTANCE.isEnabled() && var1.isFallFlying()) {
         this.skycoreNextAttackTick = this.skycoreTick + 10;
      }

      var1.swing(InteractionHand.MAIN_HAND);
      if (CriticalsModule.INSTANCE.usesSlowFallingMode(var1)) {
         this.slowFallingAttack.attacked();
      }

      this.rotations.onAttack();
      this.attackCounter++;
      this.canCrit = false;
      SkycoreClient.modules().get(TargetESPModule.class).ifPresent(TargetESPModule::onAttack);
      return true;
   }

   private LivingEntity findSkycoreTarget() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         float var3 = 106.0F;
         ArrayList<LivingEntity> var4 = new ArrayList<>();

         for (Entity var6 : var1.level.entitiesForRendering()) {
            if (var6 instanceof LivingEntity var7 && var7 != var2 && var7.isAlive() && !(var7.distanceTo(var2) > var3)) {
               if (var7 instanceof Player var8) {
                  if (AntiBotModule.isBot(var8)) {
                     continue;
                  }

                  boolean var9 = RecoveredUeClass.INSTANCE.isFriend(var8.getGameProfile().name());
                  if (var9
                     ? !this.targets.isSelected("Friends")
                     : (var7.getArmorValue() == 0 ? !this.targets.isSelected("Naked") : !this.targets.isSelected("Players"))) {
                     continue;
                  }
               } else if (!(var7 instanceof Mob) || !this.targets.isSelected("Mobs") && !this.targets.isSelected("Animals")) {
                  continue;
               }

               var4.add(var7);
            }
         }

         LivingEntity var13 = var4.stream().filter(RecoveredCoClass::matches).findFirst().orElse(null);
         if (var13 != null) {
            return var13;
         }

         Comparator<LivingEntity> var14 = Comparator.comparing(var1x -> var1x != this.target);
         if (this.sortMode.is("All")) {
            var14 = var14.thenComparingDouble(LivingEntity::getArmorValue)
               .thenComparingDouble(this::skycoreHealth)
               .thenComparingDouble(var1x -> var1x.distanceTo(var2));
         } else if (this.sortMode.is("Distance")) {
            var14 = var14.thenComparingDouble(var1x -> var1x.distanceTo(var2));
         } else if (this.sortMode.is("Armor")) {
            var14 = var14.thenComparingDouble(LivingEntity::getArmorValue);
         } else {
            var14 = var14.thenComparingDouble(this::skycoreHealth);
         }

         return var4.stream().min(var14.thenComparingInt(Entity::getId)).orElse(null);
      } else {
         return null;
      }
   }

   private boolean passesRayCheck(LocalPlayer var1) {
      int var2 = var1.getInBlockState().is(Blocks.COBWEB) || this.target != null && this.target.getInBlockState().is(Blocks.COBWEB) ? 1 : 0;
      if (var2 != 0) {
         return true;
      }

      float var3 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerYaw() : var1.getYRot();
      float var4 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var1.getXRot();
      int var5 = !this.throughWalls.get() ? 1 : 0;
      int var6 = var5 != 0 && this.hitThroughDoors.get() ? 1 : 0;
      boolean var7 = RecoveredSkClass.rayTraceEntity(var1, this.target, var3, var4, this.attackDistance() + 1.0, var5 != 0, var6 != 0);
      return var7 || this.isWallBypassAllowed(var1);
   }

   public void rotateForAutoSpear(LivingEntity var1, boolean var2) {
      LocalPlayer var3 = Minecraft.getInstance().player;
      if (var3 != null && var1 != null && !TargetPearlModule.isRotationActive()) {
         if (this.ownShieldBlocksAttack(var3)) {
            this.hitImminent = false;
            this.releaseRotationControl();
         } else {
            RecoveredSsClass.setClientLook(this.clientLookEnabled());
            this.rotations
               .tick(
                  this,
                  var3,
                  var1,
                  this.rotationMode.get(),
                  this.rotationBehavior.get(),
                  this.bypassWalls.get(),
                  var2 && !this.shouldPauseEating(var3),
                  this.shouldPauseEating(var3),
                  this.clientLookEnabled(),
                  3.25
               );
         }
      }
   }

   public long attackCounter() {
      return this.attackCounter;
   }

   public double attackDistance() {
      if (AirStuckModule.INSTANCE.usesExtraAttackDistance()) {
         return AirStuckModule.INSTANCE.extraAttackDistance();
      }

      LocalPlayer var1 = Minecraft.getInstance().player;
      return var1 != null && var1.isFallFlying() && ElytraTargetModule.INSTANCE.isEnabled()
         ? ElytraTargetModule.INSTANCE.attackRange.get()
         : this.attackRange.get();
   }

   private static int __adl_guard_9d0d076a99eb55f8() {
      return 958648171;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/combat/AttackAuraModule", AttackAuraModule.class);
   }
}
