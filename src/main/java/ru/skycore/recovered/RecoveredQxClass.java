package ru.skycore.recovered;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredQxClass {
   public static void inventorySwapClick(Item var0, boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var2.gameMode != null && var0 != null) {
         if (var3.getMainHandItem().is(var0)) {
            useItem(InteractionHand.MAIN_HAND, var1);
         } else if (var3.getOffhandItem().is(var0)) {
            useItem(InteractionHand.OFF_HAND, var1);
         } else {
            int var4 = getSlot(var0);
            if (var4 != -1) {
               inventorySwapClickSlot(var4, var1);
            }
         }
      }
   }

   public static void closeInventoryQuietly() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null && var0.connection != null && Minecraft.getInstance().gui.screen() == null) {
         var0.connection.send(new ServerboundContainerClosePacket(var0.containerMenu.containerId));
      }
   }

   private static void useItem(InteractionHand var0, boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var2.gameMode != null && var0 != null) {
         var2.gameMode.useItem(var3, var0);
         if (var1) {
            var3.swing(var0);
         }
      }
   }

   public static int findEmptyInventorySlot() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         return -1;
      }

      for (int var1 = 9; var1 < 36; var1++) {
         if (var0.getInventory().getItem(var1).isEmpty()) {
            return var1;
         }
      }

      for (int var5 = 0; var5 < 9; var5++) {
         if (var0.getInventory().getItem(var5).isEmpty()) {
            return toMenuSlot(var5);
         }
      }

      return -1;
   }

   public static int antipoletToOffhand(Item var0) {
      int var1 = getSlot(var0);
      if (var1 == -1) {
         return -1;
      }

      int var2 = toMenuSlot(var1);
      moveItem(var2, 45);
      return var2;
   }

   public static int toMenuSlot(int var0) {
      return var0 < 9 ? var0 + 36 : var0;
   }

   public static int findHotbarSlot(Item var0, int var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return -1;
      }

      if (var1 >= 0 && var1 <= 8 && var2.getInventory().getItem(var1).is(var0)) {
         return var1;
      }

      for (int var3 = 0; var3 < 9; var3++) {
         if (var2.getInventory().getItem(var3).is(var0)) {
            return var3;
         }
      }

      return -1;
   }

   public static int getSlot(Item var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var0 != null) {
         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = var1.getInventory().getItem(var2);
            if (!var3.isEmpty() && var3.is(var0)) {
               return var2;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static void inventorySwapClickSlot(int var0, boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      LocalPlayer var3 = var2.player;
      if (var3 != null && var2.gameMode != null && var0 >= 0) {
         int var4 = var3.getInventory().getSelectedSlot();
         if (var0 < 9) {
            if (var0 != var4) {
               switchToHotbarSlot(var0);
            }

            useItem(InteractionHand.MAIN_HAND, var1);
            if (var0 != var4) {
               switchToHotbarSlot(var4);
            }
         } else {
            int var5 = toMenuSlot(var0);
            clickSlotId(var5, var4, ContainerInput.SWAP, false);
            syncCurrentPlayItem();
            useItem(InteractionHand.MAIN_HAND, var1);
            clickSlotId(var5, var4, ContainerInput.SWAP, false);
            syncCurrentPlayItem();
         }
      }
   }

   public static void pickupItem(int var0, int var1) {
      clickSlotId(var0, var1, ContainerInput.PICKUP, false);
   }

   public static void inventorySwapClickSlot(int var0) {
      inventorySwapClickSlot(var0, false);
   }

   public static int getItemSlot(Item var0) {
      int var1 = getSlot(var0);
      if (var1 >= 0 && var1 < 9) {
         var1 += 36;
      }

      return var1;
   }

   public static void clickSlotId(int var0, int var1, ContainerInput var2, boolean var3) {
      Minecraft var4 = Minecraft.getInstance();
      LocalPlayer var5 = var4.player;
      if (var5 != null && var4.gameMode != null) {
         RecoveredQvClass.runWithBypass(() -> var4.gameMode.handleContainerInput(var5.containerMenu.containerId, var0, var1, var2, var5));
      }
   }

   public static void moveToArmor(int var0, int var1) {
      if (var0 != -1) {
         int var2 = toMenuSlot(var0);
         clickSlotId(var2, 40, ContainerInput.SWAP, false);
         clickSlotId(var1, 40, ContainerInput.SWAP, false);
         clickSlotId(var2, 40, ContainerInput.SWAP, false);
      }
   }

   public static void useItem(InteractionHand var0) {
      useItem(var0, false);
   }

   public static void inventorySwapClick(Item var0) {
      inventorySwapClick(var0, false);
   }

   public static int getChestPlateSlot() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 == null) {
         return -1;
      }

      for (int var1 = 0; var1 < 36; var1++) {
         ItemStack var2 = var0.getInventory().getItem(var1);
         if (!var2.isEmpty() && !var2.is(Items.ELYTRA)) {
            Equippable var3 = (Equippable)var2.get(DataComponents.EQUIPPABLE);
            if (var3 != null && var3.slot() == EquipmentSlot.CHEST) {
               return var1;
            }
         }
      }

      return -1;
   }

   public static void switchToHotbarSlot(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var0 >= 0 && var0 <= 8 && var2.getInventory().getSelectedSlot() != var0) {
         var2.getInventory().setSelectedSlot(var0);
         syncCurrentPlayItem();
      }
   }

   public static void syncCurrentPlayItem() {
      Minecraft var0 = Minecraft.getInstance();
      LocalPlayer var1 = var0.player;
      if (var1 != null && var0.gameMode != null && var0.gameMode instanceof MultiPlayerGameModeMixin_u var2) {
         var2.skycore$ensureHasSentCarriedItem();
      }
   }

   public static void moveItem(int var0, int var1) {
      if (var0 != -1 && var0 != var1) {
         int var2 = toMenuSlot(var0);
         if (var1 == 45) {
            clickSlotId(var2, 40, ContainerInput.SWAP, false);
         } else {
            clickSlotId(var2, 0, ContainerInput.SWAP, false);
            clickSlotId(var1, 0, ContainerInput.SWAP, false);
            clickSlotId(var2, 0, ContainerInput.SWAP, false);
         }
      }
   }

   public static int findSlotByNameContains(String... var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var0 != null && var0.length != 0) {
         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = var1.getInventory().getItem(var2);
            if (!var3.isEmpty()) {
               String var4 = var3.getHoverName().getString().toLowerCase(Locale.ROOT);

               for (String var8 : var0) {
                  if (var8 != null && !var8.isEmpty() && var4.contains(var8.toLowerCase(Locale.ROOT))) {
                     return var2;
                  }
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static void moveItemSwap(int var0, int var1) {
      if (var0 != -1) {
         int var2 = toMenuSlot(var0);
         if (var2 != var1) {
            clickSlotId(var2, 0, ContainerInput.SWAP, false);
            clickSlotId(var1, 0, ContainerInput.SWAP, false);
            clickSlotId(var2, 0, ContainerInput.SWAP, false);
         }
      }
   }

   private RecoveredQxClass() {
   }
}
