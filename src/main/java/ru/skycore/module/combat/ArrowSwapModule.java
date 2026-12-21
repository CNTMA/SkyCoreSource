package ru.skycore.module.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ContainerClickEvent;
import ru.skycore.event.KeyInputEvent;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWoClass;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.KeybindSetting;

public final class ArrowSwapModule extends Module {
   public static final ArrowSwapModule INSTANCE = new ArrowSwapModule();
   public final ActionSetting firstArrow;
   private boolean swapRequested;
   public final ActionSetting secondArrow;
   private boolean pickInventoryOpened;
   public final KeybindSetting swapKey = this.add(new KeybindSetting("Swap Key", -1));
   private ItemStack second;
   private ItemStack first;
   private int picking;

   public void cancelPendingAction() {
      this.swapRequested = false;
   }

   private static boolean isArrow(ItemStack var0) {
      return !var0.isEmpty() && (var0.is(Items.ARROW) || var0.is(Items.SPECTRAL_ARROW) || var0.is(Items.TIPPED_ARROW));
   }

   private static int pickTempHotbar(int var0, int var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (var2 != var0 && var2 != var1) {
            return var2;
         }
      }

      return 0;
   }

   private void onKey(KeyInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null && this.swapKey.get() != -1 && var1.key().key() == this.swapKey.get()) {
         this.requestSwap();
      }
   }

   private void returnToClickGui() {
      Minecraft var1 = Minecraft.getInstance();
      var1.execute(() -> SkycoreClient.modules().get(ClickGUIModule.class).ifPresent(var0 -> {
         if (!var0.isEnabled()) {
            var0.setEnabled(true);
         }
      }));
   }

   public boolean isBusy() {
      return this.isEnabled() && this.swapRequested;
   }

   @Override
   public void onTick() {
      if (this.picking != 0 && this.pickInventoryOpened && !(Minecraft.getInstance().gui.screen() instanceof InventoryScreen)) {
         this.picking = 0;
         this.pickInventoryOpened = false;
      }
   }

   private void performSwap() {
      int var1 = findMatchingSlot(this.first, -1);
      int var2 = findMatchingSlot(this.second, var1);
      if (var1 == -1 || var2 == -1) {
         RecoveredQqClass.displayWarning(RecoveredUuClass.text("Arrow not found in inventory"));
      } else if (var1 != var2) {
         int var3 = toMenuSlot(var1);
         int var4 = toMenuSlot(var2);
         int var5 = pickTempHotbar(var1, var2);
         RecoveredQxClass.clickSlotId(var3, var5, ContainerInput.SWAP, false);
         RecoveredQxClass.clickSlotId(var4, var5, ContainerInput.SWAP, false);
         RecoveredQxClass.clickSlotId(var3, var5, ContainerInput.SWAP, false);
         RecoveredQxClass.syncCurrentPlayItem();
      }
   }

   @Override
   public void onDisable() {
      this.picking = 0;
      this.pickInventoryOpened = false;
      this.swapRequested = false;
   }

   private static int findMatchingSlot(ItemStack var0, int var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null && var0 != null && !var0.isEmpty()) {
         for (int var3 = 0; var3 < 36; var3++) {
            if (var3 != var1) {
               ItemStack var4 = var2.getInventory().getItem(var3);
               if (!var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var0)) {
                  return var3;
               }
            }
         }

         return var1 != 40 && !var2.getOffhandItem().isEmpty() && ItemStack.isSameItemSameComponents(var2.getOffhandItem(), var0) ? 40 : -1;
      } else {
         return -1;
      }
   }

   private void onMouse(MouseInputEvent var1) {
      if (this.isEnabled() && var1.pressed() && var1.client().gui.screen() == null) {
         int var2 = 1000 + var1.button().button();
         if (this.swapKey.get() != -1 && var2 == this.swapKey.get()) {
            this.requestSwap();
         }
      }
   }

   private void openInventoryForPick(int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.level != null) {
         this.picking = var1;
         this.pickInventoryOpened = false;
         var2.execute(() -> {
            if (var2.player != null) {
               var2.setScreenAndShow(new InventoryScreen(var2.player));
               this.pickInventoryOpened = true;
            }
         });
      } else {
         RecoveredQqClass.displayWarning(RecoveredUuClass.text("Join a world to preview inventory"));
      }
   }

   private void requestSwap() {
      if (!this.swapRequested) {
         if (this.first.isEmpty() || this.second.isEmpty()) {
            RecoveredQqClass.displayWarning(RecoveredUuClass.text("Select both arrows with Preview"));
         } else if (Minecraft.getInstance().player != null) {
            if (findMatchingSlot(this.first, -1) != -1 && findMatchingSlot(this.second, -1) != -1) {
               this.swapRequested = true;
               RecoveredWoClass.schedule(() -> {
                  if (this.isEnabled() && this.swapRequested) {
                     this.performSwap();
                     this.swapRequested = false;
                  }
               });
            } else {
               RecoveredQqClass.displayWarning(RecoveredUuClass.text("Arrow not found in inventory"));
            }
         }
      }
   }

   private static int toMenuSlot(int var0) {
      return var0 == 40 ? 45 : RecoveredQxClass.toMenuSlot(var0);
   }

   private ArrowSwapModule() {
      super("Arrow Swap", "Swaps two selected arrows in inventory on keybind", Category.COMBAT);
      this.firstArrow = this.add(new ActionSetting("First Arrow").actionLabel("Preview").action(() -> this.openInventoryForPick(1)));
      this.secondArrow = this.add(new ActionSetting("Second Arrow").actionLabel("Preview").action(() -> this.openInventoryForPick(2)));
      this.first = ItemStack.EMPTY;
      this.second = ItemStack.EMPTY;
      SkycoreClient.events().subscribe(KeyInputEvent.class, this::onKey);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
      SkycoreClient.events().subscribe(ContainerClickEvent.class, this::onClickSlot);
   }

   private void onClickSlot(ContainerClickEvent var1) {
      if (this.picking != 0) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null && var2.gui.screen() instanceof InventoryScreen) {
            if (var1.getSlotId() >= 0 && var1.getSlotId() < var3.containerMenu.slots.size()) {
               ItemStack var4 = var3.containerMenu.getSlot(var1.getSlotId()).getItem();
               if (!isArrow(var4)) {
                  RecoveredQqClass.displayWarning(RecoveredUuClass.text("Select an arrow"));
                  var1.cancel();
               } else {
                  ItemStack var5 = var4.copy();
                  var5.setCount(1);
                  if (this.picking == 1) {
                     this.first = var5;
                     this.firstArrow.actionLabel(var5.getHoverName().getString());
                  } else {
                     this.second = var5;
                     this.secondArrow.actionLabel(var5.getHoverName().getString());
                  }

                  this.picking = 0;
                  this.pickInventoryOpened = false;
                  var1.cancel();
                  this.returnToClickGui();
               }
            } else {
               var1.cancel();
            }
         }
      }
   }
}
