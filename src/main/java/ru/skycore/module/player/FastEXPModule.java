package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec2;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.HudMixin_k;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQtClass;
import ru.skycore.recovered.RecoveredQwClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.recovered.RecoveredSnClass;
import ru.skycore.recovered.RecoveredSpClass;
import ru.skycore.recovered.RecoveredSsClass;
import ru.skycore.recovered.RecoveredTbClass;
import ru.skycore.recovered.RecoveredTdClass;
import ru.skycore.recovered.RecoveredTeClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.recovered.RecoveredXsClass;
import ru.skycore.setting.KeybindSetting;

public final class FastEXPModule extends Module {
   private boolean swapPending;
   private boolean active;
   private boolean restockPending;
   private static final int ROTATION_PRIORITY = 48;
   private int selectedSlot;
   private int movementStopTicks;
   public static final FastEXPModule INSTANCE = new FastEXPModule();
   private int sourceSlot;
   private int pendingExpSlot;
   private final KeybindSetting throwKey = this.add(new KeybindSetting("Throw Key", -1));
   private boolean noExpNotified;
   private static final int STOP_TICKS = 2;
   private boolean restorePending;

   private void forceCleanup(Minecraft var1) {
      if (this.active || this.swapPending || this.restorePending || this.restockPending || this.sourceSlot >= 0 || this.movementStopTicks > 0) {
         LocalPlayer var2 = var1.player;
         if (var2 != null && this.sourceSlot >= 0) {
            this.restoreSwap(var2);
         }

         this.finishSession(var1);
      }
   }

   private void throwBottle(LocalPlayer var1) {
      if (var1.connection != null && var1.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)) {
         RecoveredQtClass.defer(var1, InteractionHand.MAIN_HAND);
      }
   }

   private void finishSession(Minecraft var1) {
      if (this.active || this.swapPending || this.restorePending || this.restockPending) {
         RecoveredRoClass.refresh(8);
         suppressTooltip(var1);
         RecoveredTeClass.INSTANCE.stopRotationIfPriority(48);
      }

      this.active = false;
      this.selectedSlot = -1;
      this.sourceSlot = -1;
      this.pendingExpSlot = -1;
      this.swapPending = false;
      this.restorePending = false;
      this.restockPending = false;
      this.movementStopTicks = 0;
   }

   private static void suppressTooltip(Minecraft var0) {
      if (var0.gui != null) {
         HudMixin_k var1 = (HudMixin_k)var0.gui.hud;
         var1.skycore$setOverlayMessageTime(0);
         var1.skycore$setToolHighlightTimer(0);
      }
   }

   private void restoreSwap(LocalPlayer var1) {
      if (this.sourceSlot >= 0 && this.selectedSlot >= 0) {
         RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(this.sourceSlot), this.selectedSlot, ContainerInput.SWAP, false);
         RecoveredQxClass.syncCurrentPlayItem();
         this.sourceSlot = -1;
         this.restorePending = false;
      } else {
         this.sourceSlot = -1;
         this.restorePending = false;
      }
   }

   private boolean canSwapNow() {
      return !RecoveredXsClass.needsSkycoreActionStop() || this.movementStopTicks <= 0 && !RecoveredSpClass.hasPlayerMovement();
   }

   private void onPreTick(PlayerEventBj var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (this.isEnabled() && var3 != null && var2.level != null && var2.gui.screen() == null) {
         if (this.movementStopTicks > 0) {
            this.movementStopTicks--;
            this.keepStopped();
         }

         int var4 = this.throwKey.get() != -1 && RecoveredQwClass.isDown(this.throwKey) ? 1 : 0;
         if (this.restorePending) {
            if (this.canSwapNow()) {
               this.restoreSwap(var3);
               if (this.restockPending) {
                  this.restockPending = false;
                  this.swapPending = true;
                  this.beginStop();
               } else {
                  this.finishSession(var2);
               }
            }
         } else if (var4 == 0) {
            this.requestStop(var2);
            this.noExpNotified = false;
         } else {
            int var5 = var3.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)
                  || var3.getOffhandItem().is(Items.EXPERIENCE_BOTTLE)
                  || RecoveredQxClass.getSlot(Items.EXPERIENCE_BOTTLE) != -1
                  || this.active && this.selectedSlot >= 0 && var3.getInventory().getItem(this.selectedSlot).is(Items.EXPERIENCE_BOTTLE)
               ? 1
               : 0;
            if (var5 == 0 && !this.swapPending && !this.restorePending && !this.restockPending) {
               if (!this.noExpNotified) {
                  RecoveredQqClass.displayWarning(this.active ? "Закончился опыт" : "Нет опыта");
                  this.noExpNotified = true;
               }

               if (this.active) {
                  this.requestStop(var2);
               }
            } else {
               this.aimDown(var3);
               if (!this.ensureExpInSelected(var2, var3)) {
                  if (!this.noExpNotified) {
                     RecoveredQqClass.displayWarning(this.active ? "Закончился опыт" : "Нет опыта");
                     this.noExpNotified = true;
                  }

                  this.requestStop(var2);
               } else if (!this.swapPending && !this.restorePending && !this.restockPending) {
                  RecoveredRoClass.refresh(12);
                  suppressTooltip(var2);
                  if (this.lookingDown()) {
                     this.throwBottle(var3);
                  }
               }
            }
         }
      } else {
         this.forceCleanup(var2);
      }
   }

   private FastEXPModule() {
      super("Fast EXP", "Быстро кидает пузырьки опыта по зажатому бинду, скрывая свап", Category.PLAYER);
      this.selectedSlot = -1;
      this.sourceSlot = -1;
      this.pendingExpSlot = -1;
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onMoveInput);
   }

   private void requestRestore(boolean var1) {
      if (this.sourceSlot >= 0 && !this.restorePending) {
         this.restockPending = var1;
         this.beginStop();
         this.restorePending = true;
         RecoveredWoClass.cancel();
      }
   }

   private boolean lookingDown() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 == null) {
         return false;
      }

      float var2 = RecoveredSsClass.isActive() ? RecoveredSsClass.getServerPitch() : var1.getXRot();
      return var2 >= 85.0F;
   }

   private void requestStop(Minecraft var1) {
      if (this.active || this.swapPending || this.restorePending || this.restockPending) {
         this.swapPending = false;
         this.restockPending = false;
         this.pendingExpSlot = -1;
         if (this.sourceSlot >= 0) {
            this.requestRestore(false);
         } else {
            this.finishSession(var1);
         }
      }
   }

   private boolean ensureExpInSelected(Minecraft var1, LocalPlayer var2) {
      int var3 = var2.getInventory().getSelectedSlot();
      if (this.swapPending) {
         return !this.canSwapNow() ? true : this.performPendingSwap(var1, var2);
      }

      if (var2.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)) {
         if (!this.active) {
            this.selectedSlot = var3;
            this.sourceSlot = -1;
            RecoveredRoClass.hold(var3, 20);
            suppressTooltip(var1);
            this.active = true;
         }

         return true;
      } else if (this.active && this.sourceSlot >= 0) {
         if (var2.getInventory().getItem(var3).is(Items.EXPERIENCE_BOTTLE)) {
            return true;
         }

         int var8 = RecoveredQxClass.getSlot(Items.EXPERIENCE_BOTTLE);
         if (var8 == -1) {
            if (!this.noExpNotified) {
               RecoveredQqClass.displayWarning("Закончился опыт");
               this.noExpNotified = true;
            }

            this.requestRestore(false);
            return true;
         } else {
            this.pendingExpSlot = var8;
            this.requestRestore(true);
            return true;
         }
      } else {
         int var4 = RecoveredQxClass.getSlot(Items.EXPERIENCE_BOTTLE);
         if (var4 == -1) {
            return false;
         }

         if (var4 == var3) {
            if (!this.active) {
               this.selectedSlot = var3;
               this.sourceSlot = -1;
               RecoveredRoClass.hold(var3, 20);
               suppressTooltip(var1);
               this.active = true;
            }

            return true;
         } else {
            this.selectedSlot = var3;
            this.pendingExpSlot = var4;
            RecoveredRoClass.hold(var3, 20);
            suppressTooltip(var1);
            this.active = true;
            this.beginStop();
            this.swapPending = true;
            RecoveredWoClass.cancel();
            return true;
         }
      }
   }

   private void beginStop() {
      if (!RecoveredXsClass.needsSkycoreActionStop()) {
         this.movementStopTicks = 0;
      } else {
         this.movementStopTicks = 2;
         RecoveredSnClass.stop = true;
         RecoveredSnClass.stopTicks = Math.max(RecoveredSnClass.stopTicks, 2);
      }
   }

   private void keepStopped() {
      if (RecoveredXsClass.needsSkycoreActionStop()) {
         RecoveredSnClass.stop = true;
         RecoveredSnClass.stopTicks = Math.max(RecoveredSnClass.stopTicks, 1);
      }
   }

   private void onMoveInput(MovementInputEvent var1) {
      if (this.isEnabled()
         && RecoveredXsClass.needsSkycoreActionStop()
         && (this.movementStopTicks > 0 || this.swapPending || this.restorePending || this.restockPending)) {
         var1.setMoveVector(Vec2.ZERO);
         var1.setKeyPresses(Input.EMPTY);
         this.keepStopped();
      }
   }

   @Override
   public void onDisable() {
      this.forceCleanup(Minecraft.getInstance());
      super.onDisable();
   }

   private boolean performPendingSwap(Minecraft var1, LocalPlayer var2) {
      int var3 = this.selectedSlot >= 0 ? this.selectedSlot : var2.getInventory().getSelectedSlot();
      int var4 = this.pendingExpSlot;
      this.swapPending = false;
      this.pendingExpSlot = -1;
      if (var4 < 0) {
         return false;
      }

      RecoveredRoClass.hold(var3, 20);
      suppressTooltip(var1);
      RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(var4), var3, ContainerInput.SWAP, false);
      RecoveredQxClass.syncCurrentPlayItem();
      this.sourceSlot = var4;
      return var2.getInventory().getItem(var3).is(Items.EXPERIENCE_BOTTLE);
   }

   private void aimDown(LocalPlayer var1) {
      float var2 = RecoveredTbClass.isActive() ? RecoveredTbClass.getFreeYaw() : var1.getYRot();
      RecoveredTeClass.update(new RecoveredTdClass(var2, 90.0F), 360.0F, 360.0F, 360.0F, 360.0F, 4, 48, false);
   }
}
