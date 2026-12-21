package ru.skycore.module.player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;

public final class ChestStealerModule extends Module {
   public static final ChestStealerModule INSTANCE = new ChestStealerModule();
   private final BooleanSetting random;
   private AbstractContainerScreen<?> manualScreen;
   private AbstractContainerMenu manualMenu;
   private long last;
   private boolean manualDrop;
   private final DoubleSetting delay = this.add(new DoubleSetting("Delay (ms)", 100.0, 0.0, 1000.0, 1.0));
   private final ArrayDeque<ChestStealerModule.PendingSlot> manualSlots;

   private boolean canProcessManual(Minecraft var1, AbstractContainerMenu var2, Slot var3, boolean var4) {
      if (var3.isActive() && var3.hasItem() && var3.mayPickup(var1.player)) {
         if (var2 instanceof ChestMenu var5) {
            int var6 = var5.getContainer().getContainerSize();
            if (var4 ? var3.index >= var6 : var3.index < var6) {
               return false;
            }
         }

         return !var4 || var3.container != var1.player.getInventory() || !LockSlotModule.INSTANCE.isHotbarDropLocked(var3.getContainerSlot());
      } else {
         return false;
      }
   }

   @Override
   public void onTick() {
      if (this.manualScreen == null) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.gameMode != null && !(System.currentTimeMillis() - this.last < this.delay.get())) {
            AbstractContainerMenu var2 = var1.player.containerMenu;
            int var3 = var2 instanceof ChestMenu var4 ? var4.getContainer().getContainerSize() : (var2 instanceof HopperMenu ? 5 : 0);
            if (var3 != 0) {
               ArrayList var9 = new ArrayList();

               for (int var5 = 0; var5 < var3; var5++) {
                  if (var2.getSlot(var5).hasItem()) {
                     var9.add(var2.getSlot(var5));
                  }
               }

               if (!var9.isEmpty()) {
                  Slot var10 = this.random.get() ? (Slot)var9.get(ThreadLocalRandom.current().nextInt(var9.size())) : (Slot)var9.getFirst();
                  var1.gameMode.handleContainerInput(var2.containerId, var10.index, 0, ContainerInput.QUICK_MOVE, var1.player);
                  this.last = System.currentTimeMillis();
               }
            }
         }
      }
   }

   public void tickManual(Minecraft var1) {
      if (this.manualScreen != null) {
         if (var1.player == null || var1.gameMode == null || var1.gui.screen() != this.manualScreen || var1.player.containerMenu != this.manualMenu) {
            this.clearManual();
         } else if (!this.manualMenu.getCarried().isEmpty()) {
            this.manualSlots.clear();
         } else if (!this.manualSlots.isEmpty() && !(System.currentTimeMillis() - this.last < this.delay.get())) {
            while (!this.manualSlots.isEmpty()) {
               ChestStealerModule.PendingSlot var2 = this.manualSlots.removeFirst();
               if (var2.index() >= 0 && var2.index() < this.manualMenu.slots.size()) {
                  Slot var3 = this.manualMenu.getSlot(var2.index());
                  if (this.canProcessManual(var1, this.manualMenu, var3, this.manualDrop) && ItemStack.matches(var3.getItem(), var2.stack())) {
                     var1.gameMode
                        .handleContainerInput(
                           this.manualMenu.containerId,
                           var3.index,
                           this.manualDrop ? 1 : 0,
                           this.manualDrop ? ContainerInput.THROW : ContainerInput.QUICK_MOVE,
                           var1.player
                        );
                     this.last = System.currentTimeMillis();
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.last = 0L;
   }

   private void clearManual() {
      this.manualSlots.clear();
      this.manualScreen = null;
      this.manualMenu = null;
   }

   private ChestStealerModule() {
      super("Chest Stealer", "Takes items from an open container", Category.PLAYER);
      this.random = this.add(new BooleanSetting("Random Order", false));
      this.manualSlots = new ArrayDeque<>();
   }

   public void startManual(AbstractContainerScreen<?> var1, boolean var2) {
      Minecraft var3 = Minecraft.getInstance();
      AbstractContainerMenu var4 = var1.getMenu();
      if (var3.player != null
         && var3.gameMode != null
         && var3.gui.screen() == var1
         && var3.player.containerMenu == var4
         && var4.getCarried().isEmpty()
         && (var4 instanceof ChestMenu || var1 instanceof InventoryScreen && var2)) {
         this.manualSlots.clear();
         this.manualScreen = var1;
         this.manualMenu = var4;
         this.manualDrop = var2;
         ArrayList var5 = new ArrayList();

         for (Slot var7 : var4.slots) {
            if (this.canProcessManual(var3, var4, var7, var2)) {
               var5.add(new ChestStealerModule.PendingSlot(var7.index, var7.getItem().copy()));
            }
         }

         if (this.random.get()) {
            Collections.shuffle(var5, ThreadLocalRandom.current());
         }

         this.manualSlots.addAll(var5);
      }
   }

   public record PendingSlot(int index, ItemStack stack) {
      public PendingSlot {
      }
   }
}
