package ru.skycore.recovered;

import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import ru.skycore.mixin.KeyMappingMixin_o;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.movement.GuiMoveModule;

public final class RecoveredRqClass {
   private static final List<Item> CHESTPLATES = List.of(
      Items.NETHERITE_CHESTPLATE,
      Items.DIAMOND_CHESTPLATE,
      Items.IRON_CHESTPLATE,
      Items.CHAINMAIL_CHESTPLATE,
      Items.GOLDEN_CHESTPLATE,
      Items.LEATHER_CHESTPLATE
   );
   private boolean restoringElytra;
   private int chestplateSlot = -1;
   private LocalPlayer owner;
   private int waitTicks;
   private int elytraSlot = -1;
   private boolean movementPaused;
   private static final int ARMOR_CHEST_SLOT = 6;
   private static final int BRIDGE_HOTBAR_SLOT = 8;

   public void tick(Minecraft var1, boolean var2) {
      if (var1 == null) {
         this.clear(null);
      } else {
         LocalPlayer var3 = var1.player;
         if (var3 == null || var3 != this.owner || !var3.isAlive() || var1.level == null || var1.gameMode == null) {
            this.clear(var1);
         } else if (FreeCameraModule.INSTANCE.isEnabled()) {
            this.releaseKeys(var1);
         } else if (this.restoringElytra || var2 && this.chestplateSlot >= 0) {
            if (var1.gui.screen() == null && var3.containerMenu == var3.inventoryMenu) {
               GuiMoveModule var4 = GuiMoveModule.INSTANCE;
               if (this.movementPaused || !var4.hasPendingInventoryActions()) {
                  if (this.waitTicks < 0) {
                     if (this.restoringElytra && (wearingElytra(var3) || this.findElytraSlot(var3) < 0)) {
                        this.clear(var1);
                        return;
                     }

                     if (!this.restoringElytra && !wearingElytra(var3)) {
                        this.stopPause(var1);
                        return;
                     }
                  }

                  if (!this.movementPaused && this.waitTicks < 0 && !var4.usesLegitSwaps()) {
                     int var12 = this.restoringElytra ? this.findElytraSlot(var3) : findChestplateSlot(var3);
                     if (var12 >= 0 && swapChestItem(var3, var12)) {
                        if (this.restoringElytra) {
                           this.clear(var1);
                        } else {
                           this.elytraSlot = var12;
                           this.chestplateSlot = -1;
                        }
                     }
                  } else {
                     this.movementPaused = true;

                     for (KeyMapping var8 : movementKeys(var1)) {
                        var8.setDown(false);
                     }

                     if (!RecoveredSpClass.hasPlayerMovement()) {
                        if (this.waitTicks < 0) {
                           int var11 = this.restoringElytra ? this.findElytraSlot(var3) : findChestplateSlot(var3);
                           if (var11 < 0 || !swapChestItem(var3, var11)) {
                              this.stopPause(var1);
                              return;
                           }

                           if (!this.restoringElytra) {
                              this.elytraSlot = var11;
                           }

                           this.waitTicks = 0;
                        } else {
                           this.waitTicks++;
                        }

                        if (this.waitTicks >= var4.stopSwapTicks() - 1) {
                           RecoveredQxClass.closeInventoryQuietly();
                           if (this.restoringElytra) {
                              this.clear(var1);
                           } else {
                              this.stopPause(var1);
                              this.chestplateSlot = -1;
                           }
                        }
                     } else if (this.waitTicks >= 0) {
                        this.waitTicks = 0;
                     }
                  }
               }
            } else {
               this.stopPause(var1);
            }
         } else {
            this.stopPause(var1);
         }
      }
   }

   public boolean movementPaused() {
      return this.movementPaused;
   }

   public boolean restoring() {
      return this.restoringElytra;
   }

   public void prepare(LocalPlayer var1, Minecraft var2) {
      this.stopPause(var2);
      if (var1 != this.owner || var1 == null || wearingElytra(var1)) {
         this.elytraSlot = -1;
      }

      this.owner = var1;
      this.chestplateSlot = -1;
      this.restoringElytra = false;
   }

   private static int findChestplateSlot(LocalPlayer var0) {
      int var1 = -1;
      int var2 = CHESTPLATES.size();
      NonNullList var3 = var0.getInventory().getNonEquipmentItems();

      for (int var4 = 0; var4 < var3.size(); var4++) {
         ItemStack var5 = (ItemStack)var3.get(var4);
         int var6 = CHESTPLATES.indexOf(var5.getItem());
         Equippable var7 = (Equippable)var5.get(DataComponents.EQUIPPABLE);
         if (var6 >= 0 && var6 < var2 && var7 != null && var7.slot() == EquipmentSlot.CHEST) {
            var2 = var6;
            var1 = RecoveredQxClass.toMenuSlot(var4);
         }
      }

      return var1;
   }

   private static boolean swapChestItem(LocalPlayer var0, int var1) {
      Slot var2 = var0.inventoryMenu.getSlot(6);
      ItemStack var3 = var0.inventoryMenu.getSlot(var1).getItem();
      if (var0.inventoryMenu.getCarried().isEmpty() && var2.mayPickup(var0) && var2.mayPlace(var3)) {
         RecoveredQvClass.runPrioritySwap(() -> {
            if (var1 >= 36) {
               RecoveredQxClass.clickSlotId(6, var1 - 36, ContainerInput.SWAP, false);
            } else {
               RecoveredQxClass.clickSlotId(var1, 8, ContainerInput.SWAP, false);
               if (ItemStack.matches(var0.getInventory().getItem(8), var3)) {
                  RecoveredQxClass.clickSlotId(6, 8, ContainerInput.SWAP, false);
                  RecoveredQxClass.clickSlotId(var1, 8, ContainerInput.SWAP, false);
               }
            }
         });
         return ItemStack.matches(var2.getItem(), var3);
      } else {
         return false;
      }
   }

   public void startChestSwap(LocalPlayer var1, Minecraft var2) {
      if (var1 != null && wearingElytra(var1)) {
         this.chestplateSlot = findChestplateSlot(var1);
         this.tick(var2, true);
      }
   }

   public static boolean wearingElytra(LocalPlayer var0) {
      return var0 != null && var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
   }

   private int findElytraSlot(LocalPlayer var1) {
      return this.elytraSlot >= 0 && var1.inventoryMenu.getSlot(this.elytraSlot).getItem().is(Items.ELYTRA)
         ? this.elytraSlot
         : RecoveredQxClass.getItemSlot(Items.ELYTRA);
   }

   public RecoveredRqClass() {
      this.waitTicks = -1;
   }

   public void stopPause(Minecraft var1) {
      this.releaseKeys(var1);
      this.waitTicks = -1;
   }

   public void detachOwner() {
      this.owner = null;
   }

   private static KeyMapping[] movementKeys(Minecraft var0) {
      Options var1 = var0.options;
      return new KeyMapping[]{var1.keyUp, var1.keyDown, var1.keyLeft, var1.keyRight, var1.keyJump, var1.keySprint};
   }

   private void releaseKeys(Minecraft var1) {
      if (this.movementPaused && var1 != null && var1.gui.screen() == null) {
         for (KeyMapping var5 : movementKeys(var1)) {
            int var6 = ((KeyMappingMixin_o)var5).skycore$getKey().getValue();
            var5.setDown(RecoveredQwClass.isDown(var6));
         }
      }

      this.movementPaused = false;
   }

   public void restoreOrClear(Minecraft var1) {
      if (this.elytraSlot >= 0) {
         this.restoringElytra = true;
         this.tick(var1, false);
      } else {
         this.clear(var1);
      }
   }

   public void clear(Minecraft var1) {
      this.stopPause(var1);
      this.chestplateSlot = -1;
      this.elytraSlot = -1;
      this.restoringElytra = false;
   }
}
