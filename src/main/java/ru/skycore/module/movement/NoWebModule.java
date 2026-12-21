package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredGwClass;
import ru.skycore.recovered.RecoveredHbClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredSnClass;
import ru.skycore.recovered.RecoveredXtClass;
import ru.skycore.recovered.RecoveredXuClass;
import ru.skycore.recovered.RecoveredXxClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class NoWebModule extends Module {
   private static final String SCISSORS = "Scissors";
   private boolean jump;
   public static final NoWebModule INSTANCE = new NoWebModule();
   private boolean sneak;
   private final RecoveredXxClass visualSneak;
   private Input motionKeys;
   private static final String MOTION = "Motion";
   private final BooleanSetting bypass;
   private static final int SPRINT_RESET_INTERVAL_TICKS = 2;
   private static final String PREDICTIVE = "Predictive";
   private final RecoveredHbClass scissorsMiner;
   private static final String RW = "Rw";
   private final RecoveredXtClass skyCoreWeb;
   private static final String NORMAL = "Обычный";
   private final RecoveredGwClass normalMiner;
   private final RecoveredXuClass swapSneak;
   private final DoubleSetting speedY;
   private int lastSprintResetTick;
   private String lastMode;
   private final DoubleSetting speedXZ;
   private LocalPlayer sprintResetOwner;
   private final ModeSetting mode = this.add(new ModeSetting("Режим", "Обычный", "Обычный", "Motion", "Rw", "Scissors", "Predictive"));

   public static void beforeMove(LocalPlayer var0, Vec3 var1) {
   }

   private void applySprintPulse(MovementInputEvent var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null
         && var2.level != null
         && var2.options != null
         && var3.isAlive()
         && !var3.isSpectator()
         && !var3.isUsingItem()
         && var2.gui.screen() == null
         && !var2.options.keyAttack.isDown()
         && !RecoveredSnClass.isStop()) {
         if (this.sprintResetOwner != var3) {
            this.resetSprintPulse();
            this.sprintResetOwner = var3;
         }

         Input var4 = var1.keyPresses();
         int var5 = !this.normalMiner.hasPredictedWeb() && !this.inWeb() ? 0 : 1;
         if (var5 == 0) {
            this.lastSprintResetTick = Integer.MIN_VALUE;
         } else {
            int var6 = !var4.forward() && !var4.backward() && !var4.left() && !var4.right() ? 0 : 1;
            int var7 = !var4.sprint() && !var3.isSprinting() && !var2.options.keySprint.isDown() ? 0 : 1;
            if (var6 != 0
               && !var4.shift()
               && (var7 != 0 || this.lastSprintResetTick != Integer.MIN_VALUE)
               && (this.lastSprintResetTick == Integer.MIN_VALUE || var3.tickCount - this.lastSprintResetTick >= 2)) {
               var1.setKeyPresses(new Input(var4.forward(), var4.backward(), var4.left(), var4.right(), var4.jump(), true, false));
               var3.setSprinting(false);
               this.visualSneak.mark(var3, var2.level, var3.tickCount);
               this.lastSprintResetTick = var3.tickCount;
            }
         }
      } else {
         this.resetSprintPulse();
      }
   }

   public boolean isMiningWeb(MultiPlayerGameMode var1) {
      return this.normalMiner.ownsBreaking() || this.scissorsMiner.ownsBreaking();
   }

   public static boolean onCobwebCollision(BlockPos var0) {
      return INSTANCE.isRwMode() && INSTANCE.skyCoreWeb.touch(var0);
   }

   public static boolean isMiningAction() {
      return INSTANCE.isEnabled() && (INSTANCE.normalMiner.isMiningAction() || INSTANCE.scissorsMiner.isMiningAction());
   }

   public static void accelerateNormalBreaking() {
      if (INSTANCE.isEnabled() && INSTANCE.mode.is("Обычный")) {
         INSTANCE.normalMiner.accelerateBreaking();
      }
   }

   public static float normalizedWebMovementSpeed(LocalPlayer var0, float var1) {
      if (INSTANCE.isRwMode() && var0 != null && var0 == Minecraft.getInstance().player && INSTANCE.inWeb()) {
         MobEffectInstance var2 = var0.getEffect(MobEffects.SPEED);
         return var2 == null ? var1 : var1 / (1.0F + 0.2F * (var2.getAmplifier() + 1));
      } else {
         return var1;
      }
   }

   private void clearMiners() {
      this.visualSneak.clear();
      this.swapSneak.clear();
      this.skyCoreWeb.clear();
      this.normalMiner.clear();
      this.scissorsMiner.clear();
   }

   private void applyRwSneak(MovementInputEvent var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && !var3.isUsingItem() && this.skyCoreWeb.shouldSneak()) {
         Input var4 = var1.keyPresses();
         if (!var4.shift()) {
            var1.setKeyPresses(new Input(var4.forward(), var4.backward(), var4.left(), var4.right(), var4.jump(), true, var4.sprint()));
            this.visualSneak.mark(var3, var2.level, var3.tickCount);
         }
      }
   }

   public static String normalizeLegacyLabel(String var0) {
      return switch (var0) {
         case "Р С›Р В±РЎвЂ№РЎвЂЎР Р…РЎвЂ№Р в„–" -> "Обычный";
         case "Р В Р ВµР В¶Р С‘Р С\u0098" -> "Режим";
         case "Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ XZ" -> "Скорость XZ";
         case "Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ Y" -> "Скорость Y";
         case "ReallyWorld", "Reallyworld" -> "Rw";
         case "Normal" -> "Обычный";
         case "Mode" -> "Режим";
         default -> var0;
      };
   }

   public static void markWebTouch() {
   }

   public static void afterInventoryPacket(Connection var0, Packet<?> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.getConnection() != null && var2.getConnection().getConnection() == var0) {
         INSTANCE.swapSneak.end(var0, var1, var0x -> RecoveredRcClass.sendSilentPacket(new ServerboundPlayerInputPacket(var0x)));
      }
   }

   public static void observeSent(Connection var0, Packet<?> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.getConnection() != null && var2.getConnection().getConnection() == var0) {
         if (var1 instanceof ServerboundPlayerInputPacket var3) {
            INSTANCE.swapSneak.sent(var0, var3.input());
         }

         if (INSTANCE.isRwMode()) {
            INSTANCE.skyCoreWeb.sent(var1);
         }
      }
   }

   private boolean isRwMode() {
      return this.isEnabled() && this.mode.is("Rw");
   }

   public static float visualHeight(Entity var0) {
      return shouldHideVisualSneak(var0) ? var0.getDimensions(Pose.STANDING).height() : var0.getBbHeight();
   }

   @Override
   public void onEnable() {
      this.visualSneak.clear();
      this.motionKeys = null;
      this.jump = false;
      this.sneak = false;
      this.lastMode = this.mode.get();
      this.resetSprintPulse();
   }

   private boolean inWeb() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null) {
         AABB var3 = var2.getBoundingBox();

         for (int var4 = (int)Math.floor(var3.minX); var4 <= (int)Math.floor(var3.maxX); var4++) {
            for (int var5 = (int)Math.floor(var3.minY); var5 <= (int)Math.floor(var3.maxY); var5++) {
               for (int var6 = (int)Math.floor(var3.minZ); var6 <= (int)Math.floor(var3.maxZ); var6++) {
                  if (var1.level.getBlockState(new BlockPos(var4, var5, var6)).is(Blocks.COBWEB)) {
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

   public static boolean shouldClearWebSlowdown() {
      return INSTANCE.isRwMode() && INSTANCE.skyCoreWeb.clearSlowdown();
   }

   public static void observeIncoming(Packet<?> var0) {
      if (INSTANCE.isRwMode()) {
         INSTANCE.skyCoreWeb.incoming(var0);
      }
   }

   public boolean ownsAutomatedBreaking() {
      return this.isEnabled() && (this.normalMiner.ownsBreaking() || this.scissorsMiner.ownsBreaking());
   }

   public static boolean isVisuallyCrouching(Entity var0) {
      return var0.isCrouching() && !shouldHideVisualSneak(var0);
   }

   private NoWebModule() {
      super("NoWeb", "Убирает замедление в паутине", Category.MOVEMENT);
      this.speedXZ = this.add(new DoubleSetting("Скорость XZ", 0.1, 0.01, 0.5, 0.01));
      this.speedY = this.add(new DoubleSetting("Скорость Y", 0.04, 0.01, 0.5, 0.01));
      this.bypass = this.add(new BooleanSetting("Bypass", true));
      this.skyCoreWeb = new RecoveredXtClass();
      this.normalMiner = new RecoveredGwClass();
      this.scissorsMiner = new RecoveredHbClass();
      this.visualSneak = new RecoveredXxClass();
      this.swapSneak = new RecoveredXuClass();
      this.lastMode = "Обычный";
      this.lastSprintResetTick = Integer.MIN_VALUE;
      this.bypass.visibleWhen(() -> this.mode.is("Rw"));
      this.speedXZ.visibleWhen(() -> this.mode.is("Motion"));
      this.speedY.visibleWhen(() -> this.mode.is("Motion"));
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onTick);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::applyInput);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.clearMiners();
         this.resetSprintPulse();
         this.motionKeys = null;
      });
   }

   private void applyInput(MovementInputEvent var1) {
      this.motionKeys = null;
      if (var1.keyPresses().shift()) {
         this.visualSneak.clear();
      }

      if (this.isEnabled()) {
         if (this.mode.is("Rw")) {
            if (this.bypass.get()) {
               this.applyRwSneak(var1);
            }
         } else if (this.mode.is("Predictive")) {
            this.applySprintPulse(var1);
         } else if (this.mode.is("Motion") && this.inWeb()) {
            Input var2 = var1.keyPresses();
            this.jump = var2.jump();
            this.sneak = var2.shift();
            Input var3 = new Input(var2.forward(), var2.backward(), var2.left(), var2.right(), this.jump, false, var2.sprint());
            var1.setKeyPresses(var3);
            this.motionKeys = var3;
         }
      }
   }

   public static void beforeInventoryPacket(Connection var0, Packet<?> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (INSTANCE.isRwMode()
         && INSTANCE.bypass.get()
         && var2.isSameThread()
         && var2.player != null
         && var2.getConnection() != null
         && var2.getConnection().getConnection() == var0
         && !var2.options.keyShift.isDown()) {
         int var3 = var1 instanceof ServerboundContainerClickPacket
               || var1 instanceof ServerboundSetCarriedItemPacket
               || var1 instanceof ServerboundPlayerActionPacket var4 && var4.getAction() == Action.SWAP_ITEM_WITH_OFFHAND
            ? 1
            : 0;
         if (var3 != 0) {
            INSTANCE.swapSneak
               .begin(var0, var1, var2.player.getLastSentInput(), var0x -> RecoveredRcClass.sendSilentPacket(new ServerboundPlayerInputPacket(var0x)));
         }
      }
   }

   public static boolean shouldIgnoreCobwebSlowdown() {
      return INSTANCE.isEnabled() && INSTANCE.mode.is("Motion");
   }

   public static boolean shouldResetSprint(LocalPlayer var0) {
      return false;
   }

   @Override
   public void onDisable() {
      this.clearMiners();
      this.motionKeys = null;
      this.jump = false;
      this.sneak = false;
      this.resetSprintPulse();
   }

   public static boolean shouldHideVisualSneak(Entity var0) {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (INSTANCE.isEnabled() && var2 != null && var0 == var2) {
         if ((!INSTANCE.mode.is("Rw") || !INSTANCE.bypass.get()) && !INSTANCE.mode.is("Predictive")) {
            return false;
         }

         Pose var3 = var2.getPose();
         return var3 != Pose.STANDING && var3 != Pose.CROUCHING
            ? false
            : INSTANCE.visualSneak.shouldHide(var2, var1.level, var2.tickCount, var1.options.keyShift.isDown());
      } else {
         return false;
      }
   }

   private void resetSprintPulse() {
      this.sprintResetOwner = null;
      this.lastSprintResetTick = Integer.MIN_VALUE;
   }

   private void onTick(PlayerEventBj var1) {
      if (this.isEnabled()) {
         if (!this.lastMode.equals(this.mode.get())) {
            this.clearMiners();
            this.motionKeys = null;
            this.resetSprintPulse();
            this.lastMode = this.mode.get();
         }

         if (this.mode.is("Rw")) {
            this.skyCoreWeb.tick();
         } else {
            this.skyCoreWeb.clear();
         }

         if (!this.mode.is("Обычный") && !this.mode.is("Predictive")) {
            this.normalMiner.clear();
         } else {
            this.normalMiner.tick(this.mode.is("Predictive"));
         }

         if (this.mode.is("Scissors")) {
            this.scissorsMiner.tick();
         } else {
            this.scissorsMiner.clear();
         }

         if (this.mode.is("Motion")) {
            Minecraft var2 = Minecraft.getInstance();
            if (var2.player != null) {
               var2.player.setDeltaMovement(this.movement(var2.player.getDeltaMovement()));
            }
         }
      }
   }

   private Vec3 movement(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.mode.is("Motion")
         && var2.player != null
         && var2.level != null
         && this.motionKeys != null
         && this.motionKeys == var2.player.input.keyPresses
         && !RecoveredSnClass.isStop()
         && this.inWeb()) {
         double var3 = (this.motionKeys.forward() ? 1.0 : 0.0) - (this.motionKeys.backward() ? 1.0 : 0.0);
         double var5 = (this.motionKeys.left() ? 1.0 : 0.0) - (this.motionKeys.right() ? 1.0 : 0.0);
         double var7 = Math.toRadians(var2.player.getYRot() + 90.0);
         double var9 = Math.sin(var7);
         double var11 = Math.cos(var7);
         double var13 = this.speedXZ.get();
         double var15 = this.jump ? this.speedY.get() : (this.sneak ? -this.speedY.get() : 0.0);
         return new Vec3(var3 * var13 * var11 + var5 * var13 * var9, var15, var3 * var13 * var9 - var5 * var13 * var11);
      } else {
         return var1;
      }
   }
}
