package ru.skycore.module.player;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.mixin.BlockStatePredictionHandlerMixin_c;
import ru.skycore.mixin.ClientLevelMixin_g;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.AirStuckModule;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.movement.TeleportExploitModule;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQvClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.ModeSetSetting;

public final class AutoKeyfinderModule extends Module {
   private final Set<UUID> handled;
   private static final double CENTER_TOLERANCE_SQ = 0.005;
   private int corrections;
   private BlockPos shaft;
   private int directionZ;
   private AutoKeyfinderModule.Stage stage;
   private int routeX;
   private BlockPos pendingBreak;
   private static final double SURFACE_CLEARANCE = 6.0;
   private int legs;
   private int openDeadline;
   private int legProgress;
   private Vec3 previousPosition;
   private int routeZ;
   private int legLength;
   private int directionX;
   private int breakDeadline;
   private int stalledTicks;
   private ChestMenu lootMenu;
   private boolean requestedOpen;
   private int nextLoot;
   private int correctionPause;
   private ClientLevel level;
   private static final double SPRINT_DISTANCE_SQ = 144.0;
   private int previousToolSlot;
   public static final AutoKeyfinderModule INSTANCE = new AutoKeyfinderModule();
   private int lastCorrection;
   private ItemStack attemptedLootStack;
   private final Set<Integer> blockedLootSlots;
   private Vec3 flightTarget;
   private boolean requestedMovement;
   private int selectedToolSlot;
   private static final int SEARCH_STEP = 96;
   private BlockPos origin;
   private int nextInteraction;
   private Vec3 waypoint;
   private int tick;
   private LocalPlayer player;
   private final ModeSetSetting loot = this.add(AutoTPKeyFinderModule.lootSetting());
   private int attemptedLootSlot;
   private MinecartChest cart;

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 == null) {
         this.setEnabled(false);
      } else if (var1.player == null || var1.level == null || var1.gameMode == null || var1.player.isSpectator() || !var1.player.getAbilities().mayfly) {
         this.stop("Нужен разрешённый сервером /fly.", "Server-granted /fly is required.");
      } else if (conflictingMovement()) {
         this.stop("Отключи другой модуль управления полётом.", "Disable the other flight controller.");
      } else {
         this.player = var1.player;
         this.level = var1.level;
         this.origin = this.player.blockPosition().immutable();
         this.routeX = this.routeZ = this.directionZ = this.legProgress = this.legs = 0;
         this.directionX = this.legLength = 1;
         this.tick = this.corrections = this.correctionPause = this.stalledTicks = 0;
         this.lastCorrection = -200;
         this.stage = AutoKeyfinderModule.Stage.ASCEND;
         if (!this.player.getAbilities().flying) {
            this.player.getAbilities().flying = true;
            this.player.onUpdateAbilities();
         }
      }
   }

   public boolean controlsFlight(LocalPlayer var1) {
      return var1 != null && var1 == this.player && this.isEnabled();
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null
         && this.player != null
         && this.player == var1.player
         && this.level == var1.level
         && var1.gameMode != null
         && this.player.isAlive()
         && this.player.getAbilities().flying
         && this.player.getAbilities().mayfly
         && !conflictingMovement()) {
         this.tick++;
         if (this.tick >= this.correctionPause
            && (var1.gui.screen() == null || this.stage == AutoKeyfinderModule.Stage.OPEN || this.stage == AutoKeyfinderModule.Stage.LOOT)) {
            if (this.detectStall()) {
               this.onStall(var1);
            } else if (this.cart != null && !this.cart.isAlive() && this.stage != AutoKeyfinderModule.Stage.LOOT) {
               this.finishTarget(var1, true);
            } else {
               switch (this.stage) {
                  case LOOT:
                     this.ascend();
                     break;
                  case DIG:
                     this.search();
                     break;
                  case APPROACH:
                     this.approach();
                     break;
                  case ASCEND:
                     this.descendAndDig(var1);
                     break;
                  case OPEN:
                     this.openCart(var1);
                     break;
                  case SEARCH:
                     this.lootCart(var1);
               }
            }
         } else {
            this.hover();
         }
      } else {
         this.setEnabled(false);
      }
   }

   private static double horizontalDistanceSq(Vec3 var0, Vec3 var1) {
      double var2 = var0.x - var1.x;
      double var4 = var0.z - var1.z;
      return var2 * var2 + var4 * var4;
   }

   private void cruiseTo(Vec3 var1) {
      Vec3 var2 = this.player.position();
      Vec3 var3 = new Vec3(var1.x - var2.x, 0.0, var1.z - var2.z);
      Vec3 var4 = var3.normalize();
      double var5 = Math.min(6.0, var3.length());
      double var7 = this.surfaceY(var2.x, var2.z);

      for (double var9 = 1.0; var9 <= var5; var9++) {
         Vec3 var11 = var2.add(var4.scale(var9));
         if (!this.level.hasChunkAt(BlockPos.containing(var11))) {
            break;
         }

         var7 = Math.max(var7, this.surfaceY(var11.x, var11.z));
      }

      if (var2.y < var7 - 0.1) {
         this.flyTo(new Vec3(var2.x, var7, var2.z));
      } else if (!this.level.hasChunkAt(BlockPos.containing(var2.add(var4.scale(Math.min(2.0, var5)))))) {
         this.hover();
         this.requestedMovement = true;
      } else {
         this.flyTo(new Vec3(var1.x, var2.y, var1.z));
      }
   }

   private void search() {
      if (this.waypoint == null || this.tick % 8 == 0) {
         MinecartChest var1 = this.nearestCart();
         if (var1 != null) {
            this.cart = var1;
            this.stage = AutoKeyfinderModule.Stage.APPROACH;
            this.hover();
            return;
         }
      }

      if (this.waypoint == null || horizontalDistanceSq(this.player.position(), this.waypoint) < 2.25) {
         this.waypoint = this.nextWaypoint();
      }

      if (this.waypoint == null) {
         this.stop("Маршрут упёрся в границу мира.", "The route reached the world border.");
      } else {
         this.cruiseTo(this.waypoint);
      }
   }

   private void descendAndDig(Minecraft var1) {
      if (this.pendingBreak != null) {
         this.waitForBreak(var1);
      } else {
         BlockPos var2 = this.cart.blockPosition();
         if (var2.getX() == this.shaft.getX() && var2.getZ() == this.shaft.getZ()) {
            Vec3 var3 = Vec3.atCenterOf(this.shaft);
            if (horizontalDistanceSq(this.player.position(), var3) > 0.005) {
               this.flyTo(new Vec3(var3.x, this.player.getY(), var3.z));
            } else {
               Vec3 var4 = this.player.getEyePosition();
               Vec3 var5 = this.cart.getBoundingBox().getCenter();
               if (this.player.isWithinEntityInteractionRange(this.cart, 0.0) && this.clip(var4, var5, Fluid.NONE).getType() == Type.MISS) {
                  this.hover();
                  AutoTPKeyFinderModule.aimAt(this.player, var5);
                  this.stage = AutoKeyfinderModule.Stage.OPEN;
                  this.openDeadline = this.tick + 60;
                  this.nextInteraction = this.tick + 1;
               } else {
                  double var6 = this.cart.getBoundingBox().maxY + 0.05;
                  if (this.player.getY() <= var6 + 0.05) {
                     this.finishTarget(var1, true);
                  } else {
                     Vec3 var8 = new Vec3(var4.x, var6 - 0.1, var4.z);
                     BlockHitResult var9 = this.clip(var4, var8, Fluid.ANY);
                     if (var9.getType() != Type.BLOCK) {
                        this.flyTo(new Vec3(var3.x, var6, var3.z));
                     } else {
                        double var10 = Math.max(var6, var9.getLocation().y + 0.06);
                        if (this.player.getY() > var10 + 0.5) {
                           this.flyTo(new Vec3(var3.x, var10, var3.z));
                        } else {
                           this.hover();
                           if (this.player.getXRot() < 89.0F) {
                              this.player.setXRot(90.0F);
                           } else {
                              BlockPos var12 = var9.getBlockPos();
                              if (this.player.isWithinBlockInteractionRange(var12, 0.0)
                                 && this.level.getFluidState(var12).isEmpty()
                                 && this.level.getWorldBorder().isWithinBounds(var12)) {
                                 this.mineBlock(var1, var12, var9);
                              } else {
                                 this.finishTarget(var1, true);
                              }
                           }
                        }
                     }
                  }
               }
            }
         } else {
            this.finishTarget(var1, false);
         }
      }
   }

   private boolean detectStall() {
      Vec3 var1 = this.player.position();
      int var2 = this.requestedMovement && this.previousPosition != null && this.previousPosition.distanceToSqr(var1) < 4.0E-4 ? 1 : 0;
      this.previousPosition = var1;
      this.stalledTicks = var2 != 0 ? this.stalledTicks + 1 : 0;
      return this.stalledTicks >= 80;
   }

   private void flyTo(Vec3 var1) {
      this.flightTarget = var1;
      this.requestedMovement = this.player.position().distanceToSqr(var1) > 0.0025;
   }

   private static boolean conflictingMovement() {
      return AutoTPKeyFinderModule.INSTANCE.isEnabled()
         || TeleportExploitModule.INSTANCE.isEnabled()
         || AirStuckModule.INSTANCE.isEnabled()
         || FreeCameraModule.INSTANCE.isEnabled();
   }

   private void onFlightInput(MovementInputEvent var1) {
      if (this.controlsFlight(this.player) && var1.keyboardInput() == this.player.input) {
         if (this.flightTarget != null && this.player.getAbilities().flying) {
            Vec3 var2 = this.flightTarget.subtract(this.player.position());
            Vec3 var3 = this.player.getDeltaMovement();
            double var4 = (var2.x - var3.x * 4.0) * 2.0;
            double var6 = (var2.z - var3.z * 4.0) * 2.0;
            int var8 = (this.stage == AutoKeyfinderModule.Stage.SEARCH || this.stage == AutoKeyfinderModule.Stage.APPROACH)
                  && var2.horizontalDistanceSqr() > 144.0
                  && Math.abs(var2.y) <= 0.05
               ? 1
               : 0;
            if (var8 != 0) {
               float var9 = (float)Math.toDegrees(Math.atan2(-var4, var6));
               float var10 = Mth.wrapDegrees(var9 - this.player.getYRot());
               this.player.setYRot(this.player.getYRot() + Mth.clamp(var10, -25.0F, 25.0F));
            } else {
               this.stopSprint();
            }

            double var26 = Math.toRadians(this.player.getYRot());
            double var11 = Math.cos(var26);
            double var13 = Math.sin(var26);
            double var15 = Math.max(1.0, Math.hypot(var4, var6));
            float var17 = (float)((var4 * var11 + var6 * var13) / var15);
            float var18 = (float)((var6 * var11 - var4 * var13) / var15);
            double var19 = var2.y - var3.y * 2.5;
            int var21 = var2.y > 0.05 && var19 > 0.05 ? 1 : 0;
            int var22 = var2.y < -0.05 && var19 < -0.05 ? 1 : 0;
            var1.setMoveVector(new Vec2(var17, var18));
            var1.setKeyPresses(new Input(var18 > 0.01F, var18 < -0.01F, var17 > 0.01F, var17 < -0.01F, var21 != 0, var22 != 0, var8 != 0));
         } else {
            var1.clearMovement(false, false);
         }
      }
   }

   private void onPacket(PacketEventBe var1) {
      if (this.controlsFlight(this.player) && Minecraft.getInstance().isSameThread()) {
         if (var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
            if (this.tick - this.lastCorrection > 100) {
               this.corrections = 0;
            }

            this.lastCorrection = this.tick;
            if (++this.corrections >= 3) {
               this.stop("Сервер трижды скорректировал полёт.", "The server corrected flight three times.");
               return;
            }

            this.correctionPause = this.tick + 24;
            this.hover();
         } else if (this.stage == AutoKeyfinderModule.Stage.DIG || this.stage == AutoKeyfinderModule.Stage.OPEN) {
            String var2 = AutoTPKeyFinderModule.extractChatMessage(var1.getPacket());
            if (var2 != null && AutoTPKeyFinderModule.isPrivatDenialMessage(var2.toLowerCase(Locale.ROOT))) {
               this.finishTarget(Minecraft.getInstance(), true);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.player != null && var1 != null && this.player == var1.player && this.level == var1.level) {
         this.clearTarget(var1);
         this.stopSprint();
         if (this.player.getAbilities().flying) {
            this.player.setDeltaMovement(Vec3.ZERO);
         }
      } else {
         this.clearTargetState();
      }

      this.player = null;
      this.level = null;
      this.waypoint = null;
      this.flightTarget = null;
      this.previousPosition = null;
      this.requestedMovement = false;
      this.handled.clear();
   }

   private void approach() {
      this.shaft = this.cart.blockPosition().immutable();
      Vec3 var1 = Vec3.atCenterOf(this.shaft);
      if (horizontalDistanceSq(this.player.position(), var1) <= 0.005 && this.player.getY() >= this.surfaceY(var1.x, var1.z) - 0.1) {
         this.hover();
         this.stage = AutoKeyfinderModule.Stage.DIG;
      } else {
         this.cruiseTo(var1);
      }
   }

   private void hover() {
      this.stopSprint();
      this.flightTarget = null;
      this.requestedMovement = false;
      this.player.setDeltaMovement(Vec3.ZERO);
   }

   private void clearTargetState() {
      this.cart = null;
      this.shaft = null;
      this.pendingBreak = null;
      this.previousToolSlot = -1;
      this.selectedToolSlot = -1;
      this.requestedOpen = false;
      this.lootMenu = null;
      this.attemptedLootSlot = -1;
      this.attemptedLootStack = ItemStack.EMPTY;
      this.blockedLootSlots.clear();
   }

   private void openCart(Minecraft var1) {
      this.hover();
      if (this.requestedOpen && this.player.containerMenu instanceof ChestMenu var7) {
         this.lootMenu = var7;
         this.stage = AutoKeyfinderModule.Stage.LOOT;
         this.nextLoot = this.tick + 3;
      } else {
         Vec3 var2 = this.cart.getBoundingBox().getCenter();
         if (this.tick < this.openDeadline
            && this.player.isWithinEntityInteractionRange(this.cart, 0.0)
            && this.clip(this.player.getEyePosition(), var2, Fluid.NONE).getType() == Type.MISS) {
            AutoTPKeyFinderModule.aimAt(this.player, var2);
            if (this.tick >= this.nextInteraction && this.player.containerMenu == this.player.inventoryMenu && var1.gui.screen() == null) {
               this.requestedOpen = true;
               this.nextInteraction = this.tick + 8;
               var1.gameMode.interact(this.player, this.cart, new EntityHitResult(this.cart, var2), InteractionHand.MAIN_HAND);
            }
         } else {
            this.finishTarget(var1, true);
         }
      }
   }

   private void waitForBreak(Minecraft var1) {
      this.hover();
      BlockStatePredictionHandler var2 = ((ClientLevelMixin_g)this.level).skycore$getBlockStatePredictionHandler();
      if (this.level.getBlockState(this.pendingBreak).isAir()
         && !((BlockStatePredictionHandlerMixin_c)var2).skycore$pendingBlockStates().containsKey(this.pendingBreak.asLong())) {
         this.pendingBreak = null;
      } else if (this.tick >= this.breakDeadline) {
         this.finishTarget(var1, true);
      }
   }

   private void mineBlock(Minecraft var1, BlockPos var2, BlockHitResult var3) {
      BlockState var4 = this.level.getBlockState(var2);
      int var5 = AutoToolModule.INSTANCE.findBestSlot(var4);
      if (var5 >= 0 && var5 != this.player.getInventory().getSelectedSlot()) {
         if (this.previousToolSlot < 0) {
            this.previousToolSlot = this.player.getInventory().getSelectedSlot();
         }

         RecoveredQxClass.switchToHotbarSlot(var5);
         this.selectedToolSlot = var5;
      }

      float var6 = var4.getDestroyProgress(this.player, this.level, var2);
      this.pendingBreak = var2.immutable();
      if (!(var6 <= 0.0F) && FastBreakModule.INSTANCE.mineAtMaxSpeed(var1, var2, var3.getDirection())) {
         this.breakDeadline = this.tick + (int)Math.min(260.0, Math.max(30.0, Math.ceil(1.0 / var6) + 15.0));
         this.player.swing(InteractionHand.MAIN_HAND);
      } else {
         this.finishTarget(var1, true);
      }
   }

   private void onStall(Minecraft var1) {
      this.stalledTicks = 0;
      if (this.stage == AutoKeyfinderModule.Stage.ASCEND) {
         this.stop("Подъём заблокирован. Начни поиск над поверхностью.", "Ascent blocked. Start above the surface.");
      } else if (this.stage == AutoKeyfinderModule.Stage.SEARCH) {
         this.waypoint = null;
         this.hover();
      } else {
         this.finishTarget(var1, true);
      }
   }

   private void ascend() {
      Vec3 var1 = this.player.position();
      double var2 = this.surfaceY(var1.x, var1.z);
      if (var1.y >= var2 - 0.1) {
         this.hover();
         this.shaft = null;
         this.stage = AutoKeyfinderModule.Stage.SEARCH;
      } else {
         this.flyTo(new Vec3(var1.x, var2, var1.z));
      }
   }

   private void clearTarget(Minecraft var1) {
      if (var1.gameMode instanceof MultiPlayerGameModeMixin_u var2
         && this.pendingBreak != null
         && var2.skycore$isDestroying()
         && this.pendingBreak.equals(var2.skycore$getDestroyBlockPos())) {
         var1.gameMode.stopDestroyBlock();
      }

      if (this.lootMenu != null && this.player.containerMenu == this.lootMenu) {
         this.player.closeContainer();
      }

      if (this.previousToolSlot >= 0 && this.player.getInventory().getSelectedSlot() == this.selectedToolSlot) {
         RecoveredQxClass.switchToHotbarSlot(this.previousToolSlot);
      }

      this.clearTargetState();
   }

   private double surfaceY(double var1, double var3) {
      BlockPos var5 = BlockPos.containing(var1, 0.0, var3);
      return this.level.getHeight(Types.MOTION_BLOCKING, var5.getX(), var5.getZ()) + 6.0;
   }

   private AutoKeyfinderModule() {
      super("AutoKeyfinder", "Облетает мир на обычном /fly, копает к вагонеткам и забирает ключи", Category.PLAYER);
      this.handled = new HashSet<>();
      this.blockedLootSlots = new HashSet<>();
      this.previousToolSlot = -1;
      this.selectedToolSlot = -1;
      this.attemptedLootSlot = -1;
      this.attemptedLootStack = ItemStack.EMPTY;
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.setEnabled(false));
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onFlightInput);
   }

   private BlockHitResult clip(Vec3 var1, Vec3 var2, Fluid var3) {
      return this.level.clip(new ClipContext(var1, var2, Block.OUTLINE, var3, this.player));
   }

   private void stopSprint() {
      if (this.player.isSprinting()) {
         this.player.setSprinting(false);
      }
   }

   private MinecartChest nearestCart() {
      MinecartChest var1 = null;
      double var2 = Double.POSITIVE_INFINITY;

      for (Entity var5 : this.level.entitiesForRendering()) {
         if (var5 instanceof MinecartChest var6
            && var6.isAlive()
            && !this.handled.contains(var6.getUUID())
            && this.level.getWorldBorder().isWithinBounds(var6.blockPosition())) {
            double var7 = horizontalDistanceSq(this.player.position(), var6.position());
            if (!(var7 >= var2)) {
               if (AutoTPKeyFinderModule.isClaimedOrProtected(this.level, var6.blockPosition())) {
                  this.handled.add(var6.getUUID());
               } else {
                  var1 = var6;
                  var2 = var7;
               }
            }
         }
      }

      return var1;
   }

   private Vec3 nextWaypoint() {
      for (int var1 = 0; var1 < 64; var1++) {
         this.routeX = this.routeX + this.directionX * 96;
         this.routeZ = this.routeZ + this.directionZ * 96;
         if (++this.legProgress == this.legLength) {
            this.legProgress = 0;
            int var2 = this.directionX;
            this.directionX = -this.directionZ;
            this.directionZ = var2;
            if (++this.legs % 2 == 0) {
               this.legLength++;
            }
         }

         double var9 = this.origin.getX() + this.routeX + 0.5;
         double var4 = this.origin.getZ() + this.routeZ + 0.5;
         if (this.level.getWorldBorder().isWithinBounds(var9, var4, -4.0)) {
            return new Vec3(var9, 0.0, var4);
         }
      }

      return null;
   }

   private void stop(String var1, String var2) {
      RecoveredQqClass.displayError("AutoKeyfinder. " + (RecoveredUuClass.isRussian() ? var1 : var2));
      this.setEnabled(false);
   }

   private void lootCart(Minecraft var1) {
      this.hover();
      if (this.player.containerMenu != this.lootMenu) {
         this.finishTarget(var1, true);
      } else if (this.tick >= this.nextLoot) {
         if (this.attemptedLootSlot >= 0 && ItemStack.matches(this.attemptedLootStack, this.lootMenu.getSlot(this.attemptedLootSlot).getItem())) {
            this.blockedLootSlots.add(this.attemptedLootSlot);
         }

         for (int var2 = 0; var2 < this.lootMenu.getRowCount() * 9; var2++) {
            ItemStack var3 = this.lootMenu.getSlot(var2).getItem();
            if (!this.blockedLootSlots.contains(var2) && AutoTPKeyFinderModule.isWantedItem(this.loot, var3)) {
               this.attemptedLootSlot = var2;
               this.attemptedLootStack = var3.copy();
               this.nextLoot = this.tick + 4;
               int var4 = var2;
               RecoveredQvClass.runPrioritySwap(
                  () -> var1.gameMode.handleContainerInput(this.lootMenu.containerId, var4, 0, ContainerInput.QUICK_MOVE, this.player)
               );
               return;
            }
         }

         this.finishTarget(var1, true);
      }
   }

   private void finishTarget(Minecraft var1, boolean var2) {
      if (var2 && this.cart != null) {
         this.handled.add(this.cart.getUUID());
      }

      this.clearTarget(var1);
      this.hover();
      this.stalledTicks = 0;
      this.stage = AutoKeyfinderModule.Stage.ASCEND;
   }

   public enum Stage {
      LOOT,
      DIG,
      APPROACH,
      ASCEND,
      OPEN,
      SEARCH;

      Stage() {
      }
   }
}
