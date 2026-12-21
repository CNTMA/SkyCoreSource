package ru.skycore.module.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQvClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredSrClass;

public final class AntiTotemModule extends Module {
   private int stopTicks;
   private int restoreAttempts;
   private AntiTotemModule.TemporarySwap temporarySwap;
   private boolean shiftWasDown;
   private static final String BLOOD_BALL_NAME = "Шар крови";
   private static final int STOP_TICKS = 1;
   private AntiTotemModule.Phase phase = AntiTotemModule.Phase.IDLE;
   private static final int MAX_RESTORE_ATTEMPTS = 10;

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null || var1.level == null) {
         this.cancelAction(true);
      }
   }

   @Override
   public void onEnable() {
      this.temporarySwap = null;
      this.stopTicks = 0;
      this.restoreAttempts = 0;
      this.phase = AntiTotemModule.Phase.IDLE;
   }

   public AntiTotemModule() {
      super("AntiTotem", "Sneak with Blood Ball after your opponent pops a totem", Category.COMBAT);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMovementInput);
   }

   public void onAttack(Entity var1) {
   }

   public boolean isExecuting() {
      return this.isEnabled() && this.phase != AntiTotemModule.Phase.IDLE;
   }

   private static boolean isBloodBall(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.getHoverName().getString().trim().equalsIgnoreCase("Шар крови");
   }

   private boolean swapToBloodBall(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (RecoveredSrClass.isServerScreen() || var2.gameMode == null || !var1.containerMenu.getCarried().isEmpty()) {
         return false;
      }

      if (isBloodBall(var1.getOffhandItem())) {
         ItemStack var9 = var1.getOffhandItem().copy();
         this.temporarySwap = new AntiTotemModule.TemporarySwap(-1, var9, var9);
         return true;
      }

      RecoveredQvClass.prepareEmergencySwap();
      int var3 = this.findBloodBall(var1);
      if (var3 < 0) {
         return false;
      }

      ItemStack var4 = var1.getOffhandItem().copy();
      ItemStack var5 = var1.getInventory().getItem(var3).copy();
      this.temporarySwap = new AntiTotemModule.TemporarySwap(var3, var4, var5);
      this.swapOffhandWithInventory(var1, var3);
      return ItemStack.isSameItemSameComponents(var1.getOffhandItem(), var5);
   }

   private void swapOffhandWithInventory(LocalPlayer var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      RecoveredQvClass.runPrioritySwap(
         () -> var3.gameMode.handleContainerInput(var1.containerMenu.containerId, RecoveredQxClass.toMenuSlot(var2), 40, ContainerInput.SWAP, var1)
      );
   }

   @Override
   public void onDisable() {
      this.cancelAction(true);
   }

   private boolean restorePrevious(LocalPlayer var1) {
      AntiTotemModule.TemporarySwap var2 = this.temporarySwap;
      if (var2 != null && var2.itemSlot() >= 0) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.gameMode != null && !RecoveredSrClass.isServerScreen() && var1.containerMenu.getCarried().isEmpty()) {
            if (ItemStack.isSameItemSameComponents(var1.getOffhandItem(), var2.previousOffhand())) {
               return true;
            }

            if (!ItemStack.isSameItemSameComponents(var1.getOffhandItem(), var2.bloodBall())) {
               return false;
            }

            RecoveredQvClass.prepareEmergencySwap();
            int var4 = this.findPreviousOffhandSlot(var1, var2);
            if (var4 < 0) {
               return false;
            }

            this.swapOffhandWithInventory(var1, var4);
            return ItemStack.isSameItemSameComponents(var1.getOffhandItem(), var2.previousOffhand());
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private void haltMovement(MovementInputEvent var1, LocalPlayer var2) {
      var1.setMoveVector(Vec2.ZERO);
      var1.setKeyPresses(Input.EMPTY);
      Vec3 var3 = var2.getDeltaMovement();
      if (var3.x != 0.0 || var3.z != 0.0) {
         var2.setDeltaMovement(new Vec3(0.0, var3.y, 0.0));
      }
   }

   private void onMovementInput(MovementInputEvent var1) {
      if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 == null || var2.level == null) {
            this.cancelAction(true);
         } else if (this.phase != AntiTotemModule.Phase.IDLE) {
            this.haltMovement(var1, var3);
            if (var2.gameMode != null && !RecoveredSrClass.isServerScreen()) {
               switch (this.phase) {
                  case STOP_BEFORE_SWAP:
                     if (--this.stopTicks > 0) {
                        return;
                     }

                     this.phase = AntiTotemModule.Phase.SWAP_BLOOD_BALL;
                     break;
                  case PRESS_SHIFT:
                     if (!this.swapToBloodBall(var3)) {
                        this.cancelAction(true);
                        return;
                     }

                     this.phase = AntiTotemModule.Phase.PRESS_SHIFT;
                     break;
                  case STOP_BEFORE_RESTORE:
                     var2.options.keyShift.setDown(true);
                     var1.setShift(true);
                     this.phase = AntiTotemModule.Phase.STOP_BEFORE_RESTORE;
                     this.stopTicks = 1;
                     break;
                  case SWAP_BLOOD_BALL:
                     var2.options.keyShift.setDown(this.shiftWasDown);
                     var1.setShift(this.shiftWasDown);
                     if (--this.stopTicks > 0) {
                        return;
                     }

                     this.phase = AntiTotemModule.Phase.RESTORE;
                     break;
                  case RESTORE:
                     if (this.restorePrevious(var3)) {
                        this.cancelAction(false);
                        return;
                     }

                     if (++this.restoreAttempts >= 10) {
                        this.cancelAction(false);
                     }
               }
            }
         }
      }
   }

   private void cancelAction(boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 && var2.player != null) {
         this.restorePrevious(var2.player);
      }

      this.temporarySwap = null;
      this.phase = AntiTotemModule.Phase.IDLE;
      this.stopTicks = 0;
      this.restoreAttempts = 0;
      if (var2.options != null) {
         var2.options.keyShift.setDown(this.shiftWasDown);
      }
   }

   public void onEntityEvent(ClientboundEntityEventPacket var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.player != null && var2.level != null && var1.getEventId() == 35) {
         Entity var3 = var1.getEntity(var2.level);
         if (var3 instanceof Player
            && var3 != var2.player
            && !(var3.distanceToSqr(var2.player) > 16.0)
            && this.phase == AntiTotemModule.Phase.IDLE
            && (this.findBloodBall(var2.player) >= 0 || isBloodBall(var2.player.getOffhandItem()))
            && !RecoveredSrClass.isServerScreen()
            && var2.gameMode != null
            && var2.player.containerMenu.getCarried().isEmpty()) {
            AutoSwapModule.INSTANCE.cancelPendingAction();
            RecoveredQvClass.prepareEmergencySwap();
            this.shiftWasDown = var2.options.keyShift.isDown();
            this.phase = AntiTotemModule.Phase.STOP_BEFORE_SWAP;
            this.stopTicks = 1;
            this.restoreAttempts = 0;
         }
      }
   }

   private int findBloodBall(LocalPlayer var1) {
      for (int var2 = 0; var2 < 36; var2++) {
         ItemStack var3 = var1.getInventory().getItem(var2);
         if (isBloodBall(var3)) {
            return var2;
         }
      }

      return -1;
   }

   private int findPreviousOffhandSlot(LocalPlayer var1, AntiTotemModule.TemporarySwap var2) {
      ItemStack var3 = var2.previousOffhand();
      if (ItemStack.isSameItemSameComponents(var1.getInventory().getItem(var2.itemSlot()), var3)) {
         return var2.itemSlot();
      }

      for (int var4 = 0; var4 < 36; var4++) {
         if (var4 != var2.itemSlot() && ItemStack.isSameItemSameComponents(var1.getInventory().getItem(var4), var3)) {
            return var4;
         }
      }

      return -1;
   }

   public enum Phase {
      IDLE,
      STOP_BEFORE_SWAP,
      PRESS_SHIFT,
      STOP_BEFORE_RESTORE,
      SWAP_BLOOD_BALL,
      RESTORE;

      Phase() {
      }
   }

   public record TemporarySwap(int itemSlot, ItemStack previousOffhand, ItemStack bloodBall) {
      public TemporarySwap {
      }
   }
}
