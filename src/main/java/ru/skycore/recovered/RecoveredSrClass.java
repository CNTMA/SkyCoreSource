package ru.skycore.recovered;

import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredSrClass {
   private static final int PLAYER_MENU_SLOT_COUNT = 46;

   public static void selectHotbarSlot(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var0 >= 0 && var0 <= 8) {
         if (var2.getInventory().getSelectedSlot() != var0) {
            var2.getInventory().setSelectedSlot(var0);
            if (var2.connection != null) {
               var2.connection.send(new ServerboundSetCarriedItemPacket(var0));
            }
         }

         if (var1.gameMode instanceof MultiPlayerGameModeMixin_u var3) {
            var3.skycore$ensureHasSentCarriedItem();
         }
      }
   }

   private RecoveredSrClass() {
   }

   public static Slot getSlot(ItemStack var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var0 != null && !var0.isEmpty()) {
         for (Slot var3 : var1.containerMenu.slots) {
            ItemStack var4 = var3.getItem();
            if (!var4.isEmpty() && var4.getItem() == var0.getItem() && var4.getHoverName().equals(var0.getHoverName())) {
               return var3;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static Slot getSlot(Item var0, Predicate<Slot> var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return null;
      }

      for (Slot var4 : var2.containerMenu.slots) {
         if (var4.getItem().getItem() == var0 && var1.test(var4)) {
            return var4;
         }
      }

      return null;
   }

   public static boolean isServerScreen() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      return var0 == null || var0.containerMenu.slots.size() != 46;
   }

   public static void swapHand(Slot var0, InteractionHand var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      LocalPlayer var4 = var3.player;
      if (var0 != null && var4 != null && var3.gameMode != null && var0.index >= 0) {
         int var5 = var1 == InteractionHand.MAIN_HAND ? var4.getInventory().getSelectedSlot() : 40;
         var3.gameMode.handleContainerInput(var4.containerMenu.containerId, var0.index, var5, ContainerInput.SWAP, var4);
         if (var2) {
            var4.containerMenu.broadcastChanges();
         }
      }
   }

   public static void closeScreen(boolean var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         if (var0) {
            var1.connection.send(new ServerboundContainerClosePacket(var1.containerMenu.containerId));
         } else {
            var1.closeContainer();
         }
      }
   }
}
