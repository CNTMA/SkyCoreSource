package ru.skycore.module.player;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.util.EngineAccess;

public final class AutoTPKeyFinderModule extends Module {
   private static final double SMART_DRIFT_CHUNKS = 4.0;
   private int wantedBeforeLoot;
   private Vec3 position;
   private AutoTPKeyFinderModule.State state;
   public static final AutoTPKeyFinderModule INSTANCE = new AutoTPKeyFinderModule();
   private int enderMenuContainerId;
   private int interactAttempts;
   private static final Path LOOTED_FILE = Path.of("skycore", "temp", "tpkeyfinder.file");
   private Vec3 exploreDestination;
   private int clipRollbacks;
   private double voidY;
   private double driftAccumZ;
   private static final int MAX_CLIP_ROLLBACKS = 3;
   private int stopCooldown;
   private int rollbackPauseTicks;
   private BlockPos targetBlockPos;
   private double driftDirZ;
   private static final int SMART_STRIDE_CHUNKS = 6;
   private double clipStep;
   private int ecSlotWaitTicks;
   public final ModeSetSetting targetTypes;
   private int legLength;
   private static final double STEP = 9.5;
   public final BooleanSetting notifyChat;
   public final BooleanSetting autoDepositEc;
   public final DoubleSetting pauseOnRollback;
   private double driftDirX;
   private int lootingWaitTicks;
   public final DoubleSetting maxChestY;
   private Vec3 targetStandPosition;
   private double driftAccumX;
   private Vec3 targetPosition;
   private int completedLegs;
   private int clipArrivalTicks;
   private int legProgress;
   private final Set<String> handledTargets;
   private int originChunkZ;
   private int originChunkX;
   public final DoubleSetting ticks = this.add(new DoubleSetting("Тики", 1.0, 1.0, 2.0, 1.0));
   public final ModeSetSetting whatToLoot;
   private AutoTPKeyFinderModule.TargetType targetType;
   private static final double CLIP_MIN_STEP = 0.1;
   private static final int CLIP_STABLE_TICKS = 3;
   private MinecartChest targetMinecart;
   public final BooleanSetting returnOnDisable;
   private int settleTicks;
   private int spiralX;
   private int chargeTicks;
   private int directionX;
   private final Set<Long> visitedChunks;
   private static final double CLIP_MAX_STEP = 0.4;
   private long ecActionTime;
   private long openAttemptTime;
   private int directionZ;
   private int interactCooldown;
   private static final Path ALT_LOOTED_FILE = Path.of("skycore", "temp", "teleportkeycard.txt");
   private int spiralZ;
   private Vec3 startPos;
   private int unloadedChunkWaitTicks;
   private static final double CLIP_ARRIVAL_EPS = 0.02;

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      ClientLevel var3 = var1.level;
      if (var2 == null || var3 == null) {
         this.setEnabled(false);
      } else if (!var2.getAbilities().mayfly && !var2.isCreative()) {
         RecoveredQqClass.displayError(this.isRu() ? "Нужен /fly для работы TeleportKeyCard." : "/fly is required for TeleportKeyCard.");
         this.setEnabled(false);
      } else {
         if (!var2.getAbilities().flying) {
            var2.getAbilities().flying = true;
            var2.onUpdateAbilities();
         }

         this.loadHandledTargets();
         this.visitedChunks.clear();
         this.startPos = var2.position();
         this.position = var2.position();
         this.voidY = var3.getMinY() - var2.getDimensions(Pose.STANDING).height() - 0.05;
         this.stopCooldown = 0;
         this.rollbackPauseTicks = 0;
         this.clipStep = 0.4;
         this.clipRollbacks = 0;
         this.clipArrivalTicks = 0;
         this.clearTarget();
         this.originChunkX = SectionPos.blockToSectionCoord(var2.getBlockX());
         this.originChunkZ = SectionPos.blockToSectionCoord(var2.getBlockZ());
         this.driftAccumX = 0.0;
         this.driftAccumZ = 0.0;
         this.computeDriftDirection(var2);
         this.spiralX = 0;
         this.spiralZ = 0;
         this.directionX = 1;
         this.directionZ = 0;
         this.legLength = 1;
         this.legProgress = 0;
         this.completedLegs = 0;
         this.unloadedChunkWaitTicks = 0;
         this.exploreDestination = null;
         this.chargeTicks = 2;
         this.state = AutoTPKeyFinderModule.State.STARTING_CLIP;
         if (this.notifyChat.get()) {
            RecoveredQqClass.displayInfo(this.isRu() ? "Начинаю поиск" : "Starting search");
         }
      }
   }

   public static void aimAt(LocalPlayer var0, Vec3 var1) {
      Vec3 var2 = var0.getEyePosition();
      double var3 = var1.x - var2.x;
      double var5 = var1.y - var2.y;
      double var7 = var1.z - var2.z;
      double var9 = Math.hypot(var3, var7);
      if (var9 > 1.0E-6) {
         float var11 = (float)Math.toDegrees(Math.atan2(-var3, var7));
         var0.setYRot(var0.getYRot() + Mth.wrapDegrees(var11 - var0.getYRot()));
      }

      var0.setXRot((float)Mth.clamp(-Math.toDegrees(Math.atan2(var5, var9)), -90.0, 90.0));
   }

   private void onPacketReceive(PacketEventBe var1) {
      if (this.state != AutoTPKeyFinderModule.State.IDLE) {
         if (var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
            LocalPlayer var2 = Minecraft.getInstance().player;
            if (var2 != null) {
               this.position = var2.position();
            }

            this.rollbackPauseTicks = Math.max(1, (int)(this.pauseOnRollback.get() * 20.0));
            this.clipArrivalTicks = 0;
            this.clipStep = Math.max(0.1, this.clipStep * 0.5);
            if (var2 != null
               && this.position.y > this.voidY + 1.0
               && (
                  this.state == AutoTPKeyFinderModule.State.EXPLORING
                     || this.state == AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET
                     || this.state == AutoTPKeyFinderModule.State.DESCENDING_TO_VOID
               )) {
               this.state = AutoTPKeyFinderModule.State.STARTING_CLIP;
               this.clearTarget();
            }

            if (++this.clipRollbacks >= 3) {
               RecoveredQqClass.displayError(
                  this.isRu()
                     ? "AutoTPKeyFinder: сервер отклоняет клип. Остановка после 3 коррекций."
                     : "AutoTPKeyFinder: server rejected the clip. Stopped after 3 corrections."
               );
               this.state = AutoTPKeyFinderModule.State.IDLE;
               this.setEnabled(false);
            }
         }

         if (this.state == AutoTPKeyFinderModule.State.OPENING_TARGET
            || this.state == AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET
            || this.state == AutoTPKeyFinderModule.State.ASCENDING_TO_TARGET) {
            String var7 = extractChatMessage(var1.getPacket());
            if (var7 != null) {
               String var3 = var7.toLowerCase(Locale.ROOT);
               if (isPrivatDenialMessage(var3)) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
               }
            }
         }
      }
   }

   private int countWantedItemsInInventory() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < var1.player.getInventory().getContainerSize(); var3++) {
         ItemStack var4 = var1.player.getInventory().getItem(var3);
         if (this.isWantedItem(var4)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private void updateWaitingEnderChest(LocalPlayer var1) {
      if (var1.containerMenu instanceof ChestMenu var2 && var2.containerId != this.enderMenuContainerId) {
         this.state = AutoTPKeyFinderModule.State.DEPOSITING_TO_EC;
         this.ecActionTime = System.currentTimeMillis();
         this.ecSlotWaitTicks = 2;
      } else if (System.currentTimeMillis() - this.ecActionTime > 4000L) {
         if (var1.containerMenu != var1.inventoryMenu) {
            var1.closeContainer();
         }

         this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
         this.chargeTicks = 2;
      }
   }

   private BlockHitResult getChestHitResult(LocalPlayer var1) {
      Vec3 var2 = new Vec3(this.targetBlockPos.getX() + 0.5, this.targetBlockPos.getY() + 0.875, this.targetBlockPos.getZ() + 0.5);
      Direction var3 = Direction.UP;
      if (var1.getY() - (this.targetBlockPos.getY() + 0.5) < -0.1) {
         double var4 = var1.getX() - (this.targetBlockPos.getX() + 0.5);
         double var6 = var1.getZ() - (this.targetBlockPos.getZ() + 0.5);
         var3 = Math.abs(var4) > Math.abs(var6) ? (var4 > 0.0 ? Direction.EAST : Direction.WEST) : (var6 > 0.0 ? Direction.SOUTH : Direction.NORTH);
         var2 = Vec3.atCenterOf(this.targetBlockPos).add(var3.getStepX() * 0.5, 0.0, var3.getStepZ() * 0.5);
      }

      return new BlockHitResult(var2, var3, this.targetBlockPos, false);
   }

   private void loadTargetsFromFile(Path var1) {
      try {
         if (Files.exists(var1)) {
            for (String var3 : Files.readAllLines(var1, StandardCharsets.UTF_8)) {
               String var4 = var3.trim();
               if (!var4.isEmpty()) {
                  this.handledTargets.add(var4);
               }
            }
         }
      } catch (Exception var5) {
      }
   }

   private void updateTravelingToTarget(ClientLevel var1) {
      if (this.targetPosition == null) {
         this.state = AutoTPKeyFinderModule.State.EXPLORING;
      } else {
         double var2 = this.targetPosition.x - this.position.x;
         double var4 = this.targetPosition.z - this.position.z;
         double var6 = Math.hypot(var2, var4);
         if (var6 < 1.0) {
            Minecraft var16 = Minecraft.getInstance();
            LocalPlayer var9 = var16.player;
            if (var9 != null && this.targetType == AutoTPKeyFinderModule.TargetType.CHEST && this.targetBlockPos != null) {
               this.targetStandPosition = this.calculateChestStandPosition(var9, var1, this.targetBlockPos);
            }

            this.state = AutoTPKeyFinderModule.State.ASCENDING_TO_TARGET;
            this.chargeTicks = -1;
         } else if (this.stopCooldown > 0) {
            this.stopCooldown--;
         } else {
            double var8 = Math.min(9.5, var6);
            double var10 = var8 / var6;
            Vec3 var12 = new Vec3(this.position.x + var2 * var10, this.voidY, this.position.z + var4 * var10);
            if (var1.hasChunk(SectionPos.blockToSectionCoord(var12.x), SectionPos.blockToSectionCoord(var12.z))) {
               send(var12);
               this.position = var12;
               this.stopCooldown = Math.max(0, this.ticks.get().intValue() - 1);
            }
         }
      }
   }

   private String minecartKey(BlockPos var1) {
      return "minecart:" + var1.getX() + ":" + var1.getY() + ":" + var1.getZ();
   }

   private void updateOpeningEnderMenu(LocalPlayer var1) {
      if (var1.containerMenu instanceof ChestMenu var2) {
         int var11 = var2.getRowCount() * 9;
         int var4 = -1;

         for (int var5 = 0; var5 < var11; var5++) {
            ItemStack var6 = var2.getSlot(var5).getItem();
            if (!var6.isEmpty()) {
               String var7 = var6.getHoverName().getString().toLowerCase(Locale.ROOT);
               if (var7.contains("открыть") || var7.contains("open")) {
                  var4 = var5;
                  break;
               }
            }
         }

         if (var4 != -1) {
            this.enderMenuContainerId = var2.containerId;
            this.leftClickSlot(var1, var4);
            this.state = AutoTPKeyFinderModule.State.WAITING_ENDER_CHEST;
            this.ecActionTime = System.currentTimeMillis();
            return;
         }

         if (System.currentTimeMillis() - this.ecActionTime >= 700L) {
            this.state = AutoTPKeyFinderModule.State.DEPOSITING_TO_EC;
            this.ecActionTime = System.currentTimeMillis();
            this.ecSlotWaitTicks = 2;
         }
      } else if (System.currentTimeMillis() - this.ecActionTime > 4000L) {
         this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
         this.chargeTicks = 2;
      }
   }

   private void saveHandledTargets() {
      try {
         Files.createDirectories(ALT_LOOTED_FILE.getParent());
         Files.write(ALT_LOOTED_FILE, this.handledTargets.stream().sorted().toList(), StandardCharsets.UTF_8);
      } catch (Exception var2) {
      }
   }

   private double horizontalDistanceSq(Vec3 var1, Vec3 var2) {
      double var3 = var2.x - var1.x;
      double var5 = var2.z - var1.z;
      return var3 * var3 + var5 * var5;
   }

   private void updateExploring(ClientLevel var1) {
      MinecartChest var2 = this.targetTypes.isSelected("Вагонетки") ? this.findNearestUnhandledMinecart(var1) : null;
      BlockPos var3 = this.targetTypes.isSelected("Данжи") ? this.findNearestUnhandledDungeonChest(var1) : null;
      if (var2 != null && var3 != null) {
         double var18 = this.horizontalDistanceSq(this.position, var2.position());
         double var19 = this.horizontalDistanceSq(this.position, Vec3.atCenterOf(var3));
         if (var18 <= var19) {
            this.beginTargetMinecart(var1, var2);
         } else {
            this.beginTargetChest(var1, var3);
         }
      } else if (var2 != null) {
         this.beginTargetMinecart(var1, var2);
      } else if (var3 != null) {
         this.beginTargetChest(var1, var3);
      } else {
         if (this.exploreDestination == null || this.horizontalDistance(this.position, this.exploreDestination) < 2.0) {
            this.exploreDestination = this.nextSpiralChunkDestination();
         }

         if (this.exploreDestination != null) {
            if (this.stopCooldown > 0) {
               this.stopCooldown--;
            } else {
               double var4 = this.exploreDestination.x - this.position.x;
               double var6 = this.exploreDestination.z - this.position.z;
               double var8 = Math.hypot(var4, var6);
               if (var8 < 0.001) {
                  this.exploreDestination = null;
               } else {
                  double var10 = Math.min(9.5, var8);
                  double var12 = var10 / var8;
                  Vec3 var14 = new Vec3(this.position.x + var4 * var12, this.voidY, this.position.z + var6 * var12);
                  if (!var1.hasChunk(SectionPos.blockToSectionCoord(var14.x), SectionPos.blockToSectionCoord(var14.z))) {
                     this.unloadedChunkWaitTicks++;
                     if (this.unloadedChunkWaitTicks > 60) {
                        this.unloadedChunkWaitTicks = 0;
                        this.exploreDestination = null;
                     }
                  } else {
                     this.unloadedChunkWaitTicks = 0;
                     send(var14);
                     this.position = var14;
                     this.stopCooldown = Math.max(0, this.ticks.get().intValue() - 1);
                  }
               }
            }
         }
      }
   }

   public static boolean isWantedItem(ModeSetSetting var0, ItemStack var1) {
      if (var1 == null || var1.isEmpty()) {
         return false;
      }

      if (var0.isSelected("Зачарованное золотое яблоко") && var1.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         return true;
      }

      if (var0.isSelected("Золотое яблоко") && var1.is(Items.GOLDEN_APPLE)) {
         return true;
      }

      if (var0.isSelected("Ключ карты")) {
         String var2 = var1.getHoverName().getString().toLowerCase(Locale.ROOT);
         if ((var1.is(Items.NAME_TAG) || var1.is(Items.TRIPWIRE_HOOK) || var1.is(Items.PAPER))
            && (var2.contains("ключ") || var2.contains("key") || var2.contains("карта"))) {
            return true;
         }
      }

      return false;
   }

   private void markCurrentTargetHandled() {
      if (this.targetBlockPos != null) {
         String var1 = this.targetType == AutoTPKeyFinderModule.TargetType.CHEST ? this.chestKey(this.targetBlockPos) : this.minecartKey(this.targetBlockPos);
         if (this.handledTargets.add(var1)) {
            Minecraft var2 = Minecraft.getInstance();
            if (this.targetType == AutoTPKeyFinderModule.TargetType.CHEST && var2.level != null) {
               this.markOtherDoubleChestHalf(var2.level, this.targetBlockPos);
            }

            this.saveHandledTargets();
         }
      }
   }

   private static boolean isPrivatText(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT);
         return var1.contains("приват")
            || var1.contains("запривач")
            || var1.contains("private")
            || var1.contains("замок")
            || var1.contains("lock")
            || var1.contains("регион")
            || var1.contains("rg")
            || var1.contains("владелец")
            || var1.contains("участник")
            || var1.contains("holyworld")
            || var1.contains("reallyworld")
            || var1.contains("до конца")
            || var1.contains("сетка");
      } else {
         return false;
      }
   }

   private boolean isWantedItem(ItemStack var1) {
      return isWantedItem(this.whatToLoot, var1);
   }

   private void updateDepositingToEc(LocalPlayer var1) {
      if (var1.containerMenu instanceof ChestMenu var2) {
         if (this.ecSlotWaitTicks > 0) {
            this.ecSlotWaitTicks--;
         } else {
            int var10 = var2.getRowCount() * 9;
            int var4 = -1;

            for (int var5 = var10; var5 < var2.slots.size(); var5++) {
               ItemStack var6 = var2.getSlot(var5).getItem();
               if (this.isWantedItem(var6)) {
                  var4 = var5;
                  break;
               }
            }

            if (var4 != -1) {
               this.quickMoveSlot(var1, var4);
               this.ecSlotWaitTicks = 3;
            } else {
               var1.closeContainer();
               this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
               this.chargeTicks = 2;
            }
         }
      } else {
         this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
         this.chargeTicks = 2;
      }
   }

   private void beginTargetChest(ClientLevel var1, BlockPos var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var4 != null) {
         this.targetType = AutoTPKeyFinderModule.TargetType.CHEST;
         this.targetBlockPos = var2.immutable();
         this.targetStandPosition = this.calculateChestStandPosition(var4, var1, var2);
         this.targetPosition = new Vec3(this.targetStandPosition.x, this.voidY, this.targetStandPosition.z);
         this.state = AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET;
         this.stopCooldown = 0;
         this.interactAttempts = 0;
      }
   }

   private static boolean isPrivatSign(SignBlockEntity var0) {
      for (SignText var2 : List.of(var0.getFrontText(), var0.getBackText())) {
         for (Component var6 : var2.getMessages(false)) {
            if (isPrivatText(var6.getString())) {
               return true;
            }
         }
      }

      return false;
   }

   private void onPlayerTick(PlayerEventBj var1) {
      if (this.state != AutoTPKeyFinderModule.State.IDLE) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         ClientLevel var4 = var2.level;
         if (var3 == null || var4 == null || var3.isDeadOrDying()) {
            this.setEnabled(false);
         } else if (this.rollbackPauseTicks > 0) {
            this.rollbackPauseTicks--;
            this.position = var3.position();
            var3.setDeltaMovement(Vec3.ZERO);
            var3.fallDistance = 0.0;
         } else {
            switch (this.state) {
               case REQUESTING_ENDER_CHEST:
                  this.clip(new Vec3(this.position.x, this.voidY, this.position.z), AutoTPKeyFinderModule.State.EXPLORING);
                  break;
               case WAITING_ENDER_CHEST:
                  this.updateExploring(var4);
                  break;
               case EXPLORING:
                  this.updateTravelingToTarget(var4);
                  break;
               case DESCENDING_TO_VOID:
                  this.updateAscendingToTarget(var3);
                  break;
               case LOOTING_TARGET:
                  this.updateOpeningTarget(var3);
                  break;
               case ASCENDING_TO_TARGET:
                  this.updateLootingTarget(var3);
                  break;
               case TRAVELING_TO_TARGET:
                  this.updateRequestingEnderChest(var3);
                  break;
               case OPENING_ENDER_MENU:
                  this.updateOpeningEnderMenu(var3);
                  break;
               case IDLE:
                  this.updateWaitingEnderChest(var3);
                  break;
               case OPENING_TARGET:
                  this.updateDepositingToEc(var3);
                  break;
               case DEPOSITING_TO_EC:
                  this.clip(new Vec3(this.position.x, this.voidY, this.position.z), AutoTPKeyFinderModule.State.EXPLORING);
                  if (this.state == AutoTPKeyFinderModule.State.EXPLORING) {
                     this.clearTarget();
                  }
            }

            if (this.position != null) {
               var3.setPos(this.position);
               var3.setDeltaMovement(Vec3.ZERO);
               var3.fallDistance = 0.0;
            }

            if (this.state == AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET
               || this.state == AutoTPKeyFinderModule.State.ASCENDING_TO_TARGET
               || this.state == AutoTPKeyFinderModule.State.OPENING_TARGET) {
               if (this.targetType == AutoTPKeyFinderModule.TargetType.MINECART) {
                  MinecartChest var5 = this.getValidTargetMinecart();
                  if (var5 != null) {
                     aimAt(var3, var5.getBoundingBox().getCenter());
                  }
               } else if (this.targetType == AutoTPKeyFinderModule.TargetType.CHEST && this.targetBlockPos != null) {
                  aimAt(var3, this.getChestHitResult(var3).getLocation());
               }
            }
         }
      }
   }

   private String chestKey(BlockPos var1) {
      return "chest:" + var1.getX() + ":" + var1.getY() + ":" + var1.getZ();
   }

   private void leftClickSlot(LocalPlayer var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.gameMode != null && var2 >= 0 && var2 < var1.containerMenu.slots.size()) {
         var3.gameMode.handleContainerInput(var1.containerMenu.containerId, var2, 0, ContainerInput.PICKUP, var1);
      }
   }

   private double horizontalDistance(Vec3 var1, Vec3 var2) {
      return Math.hypot(var2.x - var1.x, var2.z - var1.z);
   }

   public static boolean isPrivatDenialMessage(String var0) {
      return var0.contains("приват")
         || var0.contains("запривач")
         || var0.contains("регион")
         || var0.contains("чужой")
         || var0.contains("запрещен")
         || var0.contains("нельзя")
         || var0.contains("не можете")
         || var0.contains("нет прав")
         || var0.contains("нет доступа")
         || var0.contains("private")
         || var0.contains("region")
         || var0.contains("protected")
         || var0.contains("denied")
         || var0.contains("cannot open")
         || var0.contains("locked")
         || var0.contains("no permission")
         || var0.contains("not allowed");
   }

   private boolean isRu() {
      return RecoveredUuClass.isRussian();
   }

   private static void send(Vec3 var0) {
      RecoveredRcClass.sendSilentPacket(new Pos(var0.x, var0.y, var0.z, false, false));
   }

   private Vec3 nextSpiralChunkDestination() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null) {
         return null;
      }

      WorldBorder var2 = var1.level.getWorldBorder();

      for (int var3 = 0; var3 < 50000; var3++) {
         this.advanceSpiral();
         int var4 = this.originChunkX + (int)Math.round(this.driftAccumX) + this.spiralX;
         int var5 = this.originChunkZ + (int)Math.round(this.driftAccumZ) + this.spiralZ;
         double var6 = (var4 << 4) + 8.5;
         double var8 = (var5 << 4) + 8.5;
         if (var2 == null
            || !(var6 <= var2.getMinX() + 32.0) && !(var6 >= var2.getMaxX() - 32.0) && !(var8 <= var2.getMinZ() + 32.0) && !(var8 >= var2.getMaxZ() - 32.0)) {
            long var10 = SectionPos.asLong(var4, 0, var5);
            if (this.visitedChunks.add(var10)) {
               return new Vec3(var6, this.voidY, var8);
            }
         }
      }

      return null;
   }

   private void updateLootingTarget(LocalPlayer var1) {
      if (var1.containerMenu instanceof ChestMenu var2) {
         if (this.lootingWaitTicks > 0) {
            this.lootingWaitTicks--;
         } else {
            int var10 = var2.getRowCount() * 9;
            int var4 = -1;

            for (int var5 = 0; var5 < var10; var5++) {
               ItemStack var6 = var2.getSlot(var5).getItem();
               if (this.isWantedItem(var6)) {
                  var4 = var5;
                  break;
               }
            }

            if (var4 != -1) {
               this.quickMoveSlot(var1, var4);
               this.lootingWaitTicks = 3;
            } else {
               this.finishTargetLoot(var1);
            }
         }
      } else {
         this.finishTargetLoot(var1);
      }
   }

   public static String extractChatMessage(Object var0) {
      if (var0 instanceof ClientboundSystemChatPacket var7) {
         return var7.content().getString();
      } else if (var0 instanceof ClientboundDisguisedChatPacket var6) {
         return var6.message().getString();
      } else if (var0 instanceof ClientboundPlayerChatPacket var1) {
         Component var2 = var1.unsignedContent();
         return var2 != null ? var2.getString() : var1.body().content();
      } else {
         return null;
      }
   }

   private void markOtherDoubleChestHalf(ClientLevel var1, BlockPos var2) {
      try {
         BlockState var3 = var1.getBlockState(var2);
         if (var3.hasProperty(ChestBlock.TYPE)) {
            ChestType var4 = (ChestType)var3.getValue(ChestBlock.TYPE);
            if (var4 != ChestType.SINGLE && var3.hasProperty(ChestBlock.FACING)) {
               Direction var5 = (Direction)var3.getValue(ChestBlock.FACING);
               Direction var6 = var4 == ChestType.LEFT ? var5.getClockWise() : var5.getCounterClockWise();
               BlockPos var7 = var2.relative(var6);
               this.handledTargets.add(this.chestKey(var7));
            }
         }
      } catch (Exception var8) {
      }
   }

   private MinecartChest findNearestUnhandledMinecart(ClientLevel var1) {
      MinecartChest var2 = null;
      double var3 = Double.MAX_VALUE;

      for (Entity var6 : var1.entitiesForRendering()) {
         if (var6 instanceof MinecartChest var7 && var7.isAlive()) {
            BlockPos var8 = var7.blockPosition();
            String var9 = this.minecartKey(var8);
            if (!this.handledTargets.contains(var9)) {
               if (isClaimedOrProtected(var1, var8)) {
                  this.handledTargets.add(var9);
                  this.saveHandledTargets();
               } else {
                  double var10 = this.horizontalDistanceSq(this.position, var7.position());
                  if (var10 < var3) {
                     var3 = var10;
                     var2 = var7;
                  }
               }
            }
         }
      }

      return var2;
   }

   private void updateOpeningTarget(LocalPlayer var1) {
      if (var1.containerMenu instanceof ChestMenu) {
         this.state = AutoTPKeyFinderModule.State.LOOTING_TARGET;
         this.lootingWaitTicks = 2;
      } else {
         long var2 = System.currentTimeMillis() - this.openAttemptTime;
         if (var2 > 2800L) {
            this.markCurrentTargetHandled();
            this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
            this.chargeTicks = 2;
         } else if (this.settleTicks > 0) {
            this.settleTicks--;
         } else if (this.interactCooldown > 0) {
            this.interactCooldown--;
         } else {
            Minecraft var4 = Minecraft.getInstance();
            if (this.targetType == AutoTPKeyFinderModule.TargetType.MINECART) {
               MinecartChest var5 = this.getValidTargetMinecart();
               if (var5 == null) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
                  return;
               }

               if (isClaimedOrProtected((ClientLevel)var1.level(), var5.blockPosition())) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
                  return;
               }

               Vec3 var6 = var5.getBoundingBox().getCenter();
               this.aimAndExecute(var1, var6, () -> {
                  if (var4.gameMode != null) {
                     var4.gameMode.interact(var1, var5, new EntityHitResult(var5, var6), InteractionHand.MAIN_HAND);
                     var1.swing(InteractionHand.MAIN_HAND, false);
                  }
               });
               this.interactAttempts++;
               this.interactCooldown = 8;
            } else if (this.targetType == AutoTPKeyFinderModule.TargetType.CHEST) {
               if (this.targetBlockPos == null || var4.level == null) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
                  return;
               }

               if (isClaimedOrProtected((ClientLevel)var1.level(), this.targetBlockPos)) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
                  return;
               }

               if (this.interactAttempts >= 2) {
                  this.markCurrentTargetHandled();
                  this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
                  this.chargeTicks = 2;
                  return;
               }

               BlockHitResult var10 = this.getChestHitResult(var1);
               this.aimAndExecute(var1, var10.getLocation(), () -> {
                  if (var4.gameMode != null) {
                     var1.setShiftKeyDown(false);
                     var4.gameMode.useItemOn(var1, InteractionHand.MAIN_HAND, var10);
                     var1.swing(InteractionHand.MAIN_HAND, false);
                  }
               });
               this.interactAttempts++;
               this.interactCooldown = 10;
            }
         }
      }
   }

   private BlockPos findNearestUnhandledDungeonChest(ClientLevel var1) {
      int var2 = SectionPos.blockToSectionCoord(this.position.x);
      int var3 = SectionPos.blockToSectionCoord(this.position.z);
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (int var7 = -2; var7 <= 2; var7++) {
         for (int var8 = -2; var8 <= 2; var8++) {
            int var9 = var2 + var7;
            int var10 = var3 + var8;
            if (var1.hasChunk(var9, var10)) {
               LevelChunk var11 = var1.getChunk(var9, var10);
               if (var11 != null) {
                  for (Entry var13 : var11.getBlockEntities().entrySet()) {
                     BlockPos var14 = (BlockPos)var13.getKey();
                     BlockEntity var15 = (BlockEntity)var13.getValue();
                     if (var15 instanceof ChestBlockEntity) {
                        String var16 = this.chestKey(var14);
                        if (!this.handledTargets.contains(var16)) {
                           BlockState var17 = var11.getBlockState(var14);
                           if ((var17.is(Blocks.CHEST) || var17.is(Blocks.TRAPPED_CHEST)) && this.isDungeonChest(var1, var14)) {
                              if (isClaimedOrProtected(var1, var14)) {
                                 this.handledTargets.add(var16);
                                 this.saveHandledTargets();
                              } else {
                                 double var18 = this.horizontalDistanceSq(this.position, Vec3.atCenterOf(var14));
                                 if (var18 < var5) {
                                    var5 = var18;
                                    var4 = var14.immutable();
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

      return var4;
   }

   private void clearTarget() {
      this.targetType = null;
      this.targetMinecart = null;
      this.targetBlockPos = null;
      this.targetPosition = null;
      this.targetStandPosition = null;
      this.enderMenuContainerId = -1;
      this.interactAttempts = 0;
      this.settleTicks = 0;
      this.interactCooldown = 0;
   }

   private void updateAscendingToTarget(LocalPlayer var1) {
      if (this.targetStandPosition == null) {
         this.state = AutoTPKeyFinderModule.State.EXPLORING;
      } else {
         if (this.chargeTicks < 0) {
            this.chargeTicks = 2;
         }

         this.clip(this.targetStandPosition, AutoTPKeyFinderModule.State.OPENING_TARGET);
         if (this.state == AutoTPKeyFinderModule.State.OPENING_TARGET) {
            this.openAttemptTime = System.currentTimeMillis();
            this.settleTicks = 2;
            this.interactCooldown = 0;
            this.interactAttempts = 0;
            this.wantedBeforeLoot = this.countWantedItemsInInventory();
         }
      }
   }

   private void aimAndExecute(LocalPlayer var1, Vec3 var2, Runnable var3) {
      aimAt(var1, var2);
      if (var1.connection != null) {
         var1.connection.send(new Rot(var1.getYRot(), var1.getXRot(), var1.onGround(), var1.horizontalCollision));
      }

      var3.run();
   }

   private static boolean hasBaseBlocksNear(ClientLevel var0, BlockPos var1, int var2) {
      for (int var3 = -var2; var3 <= var2; var3++) {
         for (int var4 = -var2; var4 <= var2; var4++) {
            for (int var5 = -var2; var5 <= var2; var5++) {
               BlockState var6 = var0.getBlockState(var1.offset(var3, var4, var5));
               if (var6.is(Blocks.CRAFTING_TABLE)
                  || var6.is(Blocks.FURNACE)
                  || var6.is(Blocks.BLAST_FURNACE)
                  || var6.is(Blocks.SMOKER)
                  || var6.is(Blocks.BARREL)
                  || var6.is(Blocks.HOPPER)
                  || var6.is(Blocks.ANVIL)
                  || var6.is(Blocks.CHIPPED_ANVIL)
                  || var6.is(Blocks.DAMAGED_ANVIL)
                  || var6.is(Blocks.BREWING_STAND)
                  || var6.is(Blocks.ENCHANTING_TABLE)
                  || var6.getBlock() instanceof DoorBlock
                  || var6.getBlock() instanceof BedBlock) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private MinecartChest getValidTargetMinecart() {
      if (this.targetMinecart != null && this.targetMinecart.isAlive()) {
         return this.targetMinecart;
      }

      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null && this.targetBlockPos != null) {
         for (Entity var3 : var1.level.entitiesForRendering()) {
            if (var3 instanceof MinecartChest var4 && var4.isAlive() && var4.blockPosition().distSqr(this.targetBlockPos) <= 9.0) {
               this.targetMinecart = var4;
               return var4;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void computeDriftDirection(LocalPlayer var1) {
      double var2;
      double var4;
      if (Math.hypot(var1.getX(), var1.getZ()) > 150.0) {
         var2 = var1.getX();
         var4 = var1.getZ();
      } else {
         float var6 = (float)Math.toRadians(var1.getYRot());
         var2 = -Math.sin(var6);
         var4 = Math.cos(var6);
      }

      double var11 = Math.hypot(var2, var4);
      if (var11 < 0.001) {
         var2 = 1.0;
         var4 = 1.0;
         var11 = Math.hypot(var2, var4);
      }

      this.driftDirX = var2 / var11;
      this.driftDirZ = var4 / var11;
   }

   private Vec3 calculateChestStandPosition(LocalPlayer var1, ClientLevel var2, BlockPos var3) {
      EntityDimensions var4 = var1.getDimensions(Pose.STANDING);
      Vec3 var5 = Vec3.atCenterOf(var3);
      Vec3 var6 = new Vec3(var5.x, var3.getY() + 1.0, var5.z);
      if (var2.noCollision(var1, var4.makeBoundingBox(var6))) {
         return var6;
      }

      for (Direction var8 : Plane.HORIZONTAL) {
         double var9 = var5.x + var8.getStepX() * 1.25;
         double var11 = var5.z + var8.getStepZ() * 1.25;

         for (double var16 : new double[]{0.0, 0.4, 0.8, -0.4}) {
            Vec3 var18 = new Vec3(var9, var3.getY() + var16, var11);
            if (var2.noCollision(var1, var4.makeBoundingBox(var18))) {
               return var18;
            }
         }
      }

      for (int var10 : new int[]{-1, 1}) {
         for (int var33 : new int[]{-1, 1}) {
            double var34 = var5.x + var10 * 1.15;
            double var17 = var5.z + var33 * 1.15;

            for (double var22 : new double[]{0.0, 0.4, 0.8}) {
               Vec3 var24 = new Vec3(var34, var3.getY() + var22, var17);
               if (var2.noCollision(var1, var4.makeBoundingBox(var24))) {
                  return var24;
               }
            }
         }
      }

      return var6;
   }

   private boolean isDungeonChest(ClientLevel var1, BlockPos var2) {
      BlockState var3 = var1.getBlockState(var2);
      if (!var3.is(Blocks.CHEST) && !var3.is(Blocks.TRAPPED_CHEST)) {
         return false;
      }

      if (var2.getY() > this.maxChestY.get().intValue()) {
         return false;
      }

      BlockPos var4 = var2.above();
      BlockState var5 = var1.getBlockState(var4);
      if (!var5.getCollisionShape(var1, var4).isEmpty()) {
         return false;
      }

      byte var6 = 0;

      for (int var7 = -8; var7 <= 8; var7++) {
         for (int var8 = -4; var8 <= 4; var8++) {
            for (int var9 = -8; var9 <= 8; var9++) {
               if (var1.getBlockState(var2.offset(var7, var8, var9)).is(Blocks.SPAWNER)) {
                  var6 = 1;
                  break;
               }
            }

            if (var6 != 0) {
               break;
            }
         }

         if (var6 != 0) {
            break;
         }
      }

      if (var6 != 0) {
         return true;
      }

      int var14 = 0;

      for (int var15 = -4; var15 <= 4; var15++) {
         for (int var17 = -2; var17 <= 2; var17++) {
            for (int var10 = -4; var10 <= 4; var10++) {
               BlockState var11 = var1.getBlockState(var2.offset(var15, var17, var10));
               if (var11.is(Blocks.MOSSY_COBBLESTONE) || var11.is(Blocks.COBBLESTONE)) {
                  var14++;
               }
            }
         }
      }

      if (var14 >= 6) {
         return true;
      }

      int var16 = 0;

      for (int var18 = -4; var18 <= 4; var18++) {
         for (int var20 = -2; var20 <= 2; var20++) {
            for (int var22 = -4; var22 <= 4; var22++) {
               BlockState var12 = var1.getBlockState(var2.offset(var18, var20, var22));
               if (var12.is(Blocks.COBWEB)
                  || var12.is(Blocks.RAIL)
                  || var12.is(Blocks.OAK_PLANKS)
                  || var12.is(Blocks.DARK_OAK_PLANKS)
                  || var12.is(Blocks.OAK_FENCE)
                  || var12.is(Blocks.DARK_OAK_FENCE)) {
                  var16++;
               }
            }
         }
      }

      if (var16 >= 3) {
         return true;
      }

      int var19 = 0;

      for (int var21 = -4; var21 <= 4; var21++) {
         for (int var23 = -2; var23 <= 2; var23++) {
            for (int var24 = -4; var24 <= 4; var24++) {
               BlockState var13 = var1.getBlockState(var2.offset(var21, var23, var24));
               if (var13.is(Blocks.STONE_BRICKS)
                  || var13.is(Blocks.MOSSY_STONE_BRICKS)
                  || var13.is(Blocks.CRACKED_STONE_BRICKS)
                  || var13.is(Blocks.CHISELED_STONE_BRICKS)
                  || var13.is(Blocks.TUFF_BRICKS)
                  || var13.is(Blocks.DEEPSLATE_BRICKS)) {
                  var19++;
               }
            }
         }
      }

      return var19 >= 6;
   }

   public static boolean isClaimedOrProtected(ClientLevel var0, BlockPos var1) {
      for (int var2 = -2; var2 <= 2; var2++) {
         for (int var3 = -2; var3 <= 2; var3++) {
            for (int var4 = -2; var4 <= 2; var4++) {
               BlockPos var5 = var1.offset(var2, var3, var4);
               if (var0.getBlockEntity(var5) instanceof SignBlockEntity var6 && isPrivatSign(var6)) {
                  return true;
               }
            }
         }
      }

      byte var12 = 0;

      for (int var13 = -12; var13 <= 12; var13++) {
         for (int var15 = -6; var15 <= 6; var15++) {
            for (int var17 = -12; var17 <= 12; var17++) {
               BlockPos var19 = var1.offset(var13, var15, var17);
               BlockState var21 = var0.getBlockState(var19);
               if (var21.is(Blocks.ANCIENT_DEBRIS)
                  || var21.is(Blocks.CRYING_OBSIDIAN)
                  || var21.is(Blocks.RESPAWN_ANCHOR)
                  || var21.is(Blocks.BEACON)
                  || var21.is(Blocks.EMERALD_ORE)
                  || var21.is(Blocks.DEEPSLATE_EMERALD_ORE)
                  || var21.is(Blocks.EMERALD_BLOCK)
                  || var21.is(Blocks.NETHERITE_BLOCK)) {
                  var12 = 1;
                  break;
               }
            }

            if (var12 != 0) {
               break;
            }
         }

         if (var12 != 0) {
            break;
         }
      }

      if (var12 != 0 && hasBaseBlocksNear(var0, var1, 10)) {
         return true;
      }

      AABB var14 = new AABB(var1).inflate(16.0);

      for (Entity var18 : var0.getEntities((Entity)null, var14, var0x -> var0x instanceof ArmorStand || var0x instanceof TextDisplay)) {
         String var20 = "";
         if (var18 instanceof ArmorStand var22 && var22.hasCustomName() && var22.getCustomName() != null) {
            var20 = var22.getCustomName().getString().toLowerCase(Locale.ROOT);
         } else if (var18 instanceof TextDisplay var8 && EngineAccess.text(var8) != null) {
            var20 = EngineAccess.text(var8).getString().toLowerCase(Locale.ROOT);
         }

         if (isPrivatText(var20)) {
            return true;
         }
      }

      return false;
   }

   private void clip(Vec3 var1, AutoTPKeyFinderModule.State var2) {
      if (this.position != null && var1 != null) {
         if (this.chargeTicks > 0) {
            this.chargeTicks--;
         } else {
            Vec3 var3 = var1.subtract(this.position);
            double var4 = var3.length();
            if (var4 <= 0.02) {
               if (++this.clipArrivalTicks >= 3) {
                  this.position = var1;
                  this.clipArrivalTicks = 0;
                  this.clipRollbacks = 0;
                  this.state = var2;
               }
            } else {
               this.clipArrivalTicks = 0;
               double var6 = Math.min(this.clipStep, var4);
               Vec3 var8 = this.position.add(var3.scale(var6 / var4));
               send(var8);
               this.position = var8;
            }
         }
      }
   }

   private void clipImmediate(Vec3 var1) {
      if (var1 != null) {
         send(var1);
         this.position = var1;
      }
   }

   private void onPacketSend(PacketEventBf var1) {
      if (this.state != AutoTPKeyFinderModule.State.IDLE) {
         int var2 = this.state != AutoTPKeyFinderModule.State.STARTING_CLIP
               && this.state != AutoTPKeyFinderModule.State.EXPLORING
               && this.state != AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET
               && this.state != AutoTPKeyFinderModule.State.ASCENDING_TO_TARGET
               && this.state != AutoTPKeyFinderModule.State.DESCENDING_TO_VOID
            ? 0
            : 1;
         if (this.rollbackPauseTicks == 0 && var2 != 0 && var1.getPacket() instanceof ServerboundMovePlayerPacket) {
            var1.cancel();
         }
      }
   }

   public static ModeSetSetting lootSetting() {
      return new ModeSetSetting(
         "Что лутать",
         List.of("Зачарованное золотое яблоко", "Золотое яблоко", "Ключ карты"),
         Set.of("Зачарованное золотое яблоко", "Золотое яблоко", "Ключ карты")
      );
   }

   private Vec3 calculateMinecartStandPosition(LocalPlayer var1, ClientLevel var2, MinecartChest var3) {
      if (var1 == null) {
         return var3.position().add(1.25, 0.0, 0.0);
      }

      EntityDimensions var4 = var1.getDimensions(Pose.STANDING);
      Vec3 var5 = var3.position();

      for (Direction var7 : Plane.HORIZONTAL) {
         double var8 = var5.x + var7.getStepX() * 1.25;
         double var10 = var5.z + var7.getStepZ() * 1.25;
         Vec3 var12 = new Vec3(var8, var5.y, var10);
         if (var2.noCollision(var1, var4.makeBoundingBox(var12))) {
            return var12;
         }
      }

      return new Vec3(var5.x + 1.25, var5.y, var5.z);
   }

   private void onWorldChange(RecoveredBmClass var1) {
      if (this.isEnabled()) {
         this.setEnabled(false);
      }
   }

   private void beginTargetMinecart(ClientLevel var1, MinecartChest var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      this.targetType = AutoTPKeyFinderModule.TargetType.MINECART;
      this.targetMinecart = var2;
      this.targetBlockPos = var2.blockPosition().immutable();
      this.targetStandPosition = this.calculateMinecartStandPosition(var4, var1, var2);
      this.targetPosition = new Vec3(this.targetStandPosition.x, this.voidY, this.targetStandPosition.z);
      this.state = AutoTPKeyFinderModule.State.TRAVELING_TO_TARGET;
      this.stopCooldown = 0;
      this.interactAttempts = 0;
   }

   private void finishTargetLoot(LocalPlayer var1) {
      this.markCurrentTargetHandled();
      if (var1.containerMenu != var1.inventoryMenu) {
         var1.closeContainer();
      }

      if (this.autoDepositEc.get() && this.countWantedItemsInInventory() > this.wantedBeforeLoot) {
         this.state = AutoTPKeyFinderModule.State.REQUESTING_ENDER_CHEST;
         this.ecActionTime = System.currentTimeMillis();
         this.ecSlotWaitTicks = 4;
      } else {
         this.state = AutoTPKeyFinderModule.State.DESCENDING_TO_VOID;
         this.chargeTicks = 2;
      }
   }

   private void loadHandledTargets() {
      this.handledTargets.clear();
      this.loadTargetsFromFile(LOOTED_FILE);
      this.loadTargetsFromFile(ALT_LOOTED_FILE);
   }

   private void advanceSpiral() {
      this.spiralX = this.spiralX + this.directionX * 6;
      this.spiralZ = this.spiralZ + this.directionZ * 6;
      this.legProgress++;
      if (this.legProgress >= this.legLength) {
         this.legProgress = 0;
         int var1 = this.directionX;
         this.directionX = -this.directionZ;
         this.directionZ = var1;
         this.completedLegs++;
         if ((this.completedLegs & 1) == 0) {
            this.legLength++;
         }

         if (this.completedLegs % 4 == 0) {
            this.driftAccumX = this.driftAccumX + this.driftDirX * 4.0;
            this.driftAccumZ = this.driftAccumZ + this.driftDirZ * 4.0;
         }
      }
   }

   private AutoTPKeyFinderModule() {
      super("AutoTPKeyFinder", "Ищет вагонетки и сундуки в данжах под картой, проверяет приваты и складывает ключи в /ec", Category.PLAYER);
      this.pauseOnRollback = this.add(new DoubleSetting("Rollback Pause", 1.5, 0.5, 4.0, 0.1));
      this.maxChestY = this.add(new DoubleSetting("Макс. Y данжей", 35.0, -40.0, 64.0, 1.0));
      this.targetTypes = this.add(new ModeSetSetting("Цели", List.of("Вагонетки", "Данжи"), Set.of("Вагонетки", "Данжи")));
      this.whatToLoot = this.add(lootSetting());
      this.autoDepositEc = this.add(new BooleanSetting("Deposit To /ec", true));
      this.returnOnDisable = this.add(new BooleanSetting("Return On Disable", true));
      this.notifyChat = this.add(new BooleanSetting("Chat Notify", true));
      this.handledTargets = new HashSet<>();
      this.visitedChunks = new HashSet<>();
      this.state = AutoTPKeyFinderModule.State.IDLE;
      this.clipStep = 0.4;
      this.driftDirX = 1.0;
      this.driftDirZ = 1.0;
      this.directionX = 1;
      this.directionZ = 0;
      this.legLength = 1;
      this.legProgress = 0;
      this.completedLegs = 0;
      this.unloadedChunkWaitTicks = 0;
      this.enderMenuContainerId = -1;
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPlayerTick);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacketReceive);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacketSend);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, this::onWorldChange);
   }

   private void quickMoveSlot(LocalPlayer var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.gameMode != null && var2 >= 0 && var2 < var1.containerMenu.slots.size()) {
         var3.gameMode.handleContainerInput(var1.containerMenu.containerId, var2, 0, ContainerInput.QUICK_MOVE, var1);
      }
   }

   private void updateRequestingEnderChest(LocalPlayer var1) {
      if (System.currentTimeMillis() - this.ecActionTime >= 300L) {
         if (var1.connection != null) {
            var1.connection.sendCommand("ec");
         }

         this.state = AutoTPKeyFinderModule.State.OPENING_ENDER_MENU;
         this.ecActionTime = System.currentTimeMillis();
         this.enderMenuContainerId = -1;
      }
   }

   @Override
   public void onDisable() {
      int var1 = this.state != AutoTPKeyFinderModule.State.IDLE ? 1 : 0;
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var3.containerMenu != var3.inventoryMenu) {
         var3.closeContainer();
      }

      if (this.returnOnDisable.get() && this.startPos != null && var3 != null && this.position != null && this.position.y < var3.level().getMinY()) {
         this.clipImmediate(this.startPos);
         var3.setPos(this.startPos);
      }

      this.state = AutoTPKeyFinderModule.State.IDLE;
      this.clearTarget();
      this.visitedChunks.clear();
      this.rollbackPauseTicks = 0;
      this.clipRollbacks = 0;
      this.clipArrivalTicks = 0;
      this.clipStep = 0.4;
      this.exploreDestination = null;
      this.driftAccumX = 0.0;
      this.driftAccumZ = 0.0;
      this.unloadedChunkWaitTicks = 0;
      if (var1 != 0 && this.notifyChat.get()) {
         RecoveredQqClass.displayInfo(this.isRu() ? "Закончил поиск" : "Search finished");
      }
   }

   public enum State {
      STARTING_CLIP,
      REQUESTING_ENDER_CHEST,
      WAITING_ENDER_CHEST,
      EXPLORING,
      DESCENDING_TO_VOID,
      LOOTING_TARGET,
      ASCENDING_TO_TARGET,
      TRAVELING_TO_TARGET,
      OPENING_ENDER_MENU,
      IDLE,
      OPENING_TARGET,
      DEPOSITING_TO_EC;

      State() {
      }
   }

   public enum TargetType {
      CHEST,
      MINECART;

      TargetType() {
      }
   }
}
