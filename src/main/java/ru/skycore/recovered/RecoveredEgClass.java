package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.player.AutoToolModule;

public final class RecoveredEgClass {
   private int field587;
   private double field595;
   private boolean field597;
   private int field588;
   private long field594;
   private int field586;
   private int field589;
   private int field584 = -1;
   private Item field590;
   private int field592;
   private int field585 = -1;
   private int field591;
   private boolean field596;
   public static final RecoveredEgClass INSTANCE = new RecoveredEgClass();
   private Item field593;

   public void method432() {
      this.method428();
      this.method407();
      this.method426();
      this.method429();
   }

   private void method414() {
      long var1 = System.currentTimeMillis();
      long var3 = this.field594 == 0L ? 1000L : var1 - this.field594;
      this.field595 = method430(this.field595, var3, 275L);
      this.field596 = method411(this.field595, 250.0, 600.0);
   }

   private static boolean method427(ItemStack var0) {
      return !var0.isEmpty() && var0.getItem() == Items.SHEARS && method437(var0) <= 0.0F;
   }

   private static boolean silent() {
      return CrystalAuraModule.INSTANCE.isVisualHidingEnabled();
   }

   public static int method410(BlockState var0) {
      RecoveredEgClass var1 = INSTANCE;
      return var1 != null && enabled() ? method434(var0) : -1;
   }

   private boolean method415(int var1) {
      if (!RecoveredEaClass.select(var1)) {
         return false;
      }

      this.field585 = var1;
      return true;
   }

   private static ItemStack method408(BlockState var0) {
      int var1 = method434(var0);
      return var1 == -1 ? Minecraft.getInstance().player.getMainHandItem() : Minecraft.getInstance().player.getInventory().getItem(var1);
   }

   private void method436(int var1, int var2) {
      int var3 = Minecraft.getInstance().player.containerMenu.containerId;
      RecoveredElClass.submit(
         () -> Minecraft.getInstance().gameMode.handleContainerInput(var3, var1, var2, ContainerInput.SWAP, Minecraft.getInstance().player)
      );
   }

   public RecoveredEgClass() {
      this.field587 = -1;
      this.field588 = -1;
      this.field589 = -1;
      this.field591 = -1;
      this.field592 = -1;
      this.field596 = true;
   }

   private static int emptyHotbar(int var0) {
      Inventory var1 = Minecraft.getInstance().player.getInventory();

      for (int var2 = 0; var2 < 9; var2++) {
         if (var2 != var0 && var2 != var1.getSelectedSlot() && var1.getItem(var2).isEmpty()) {
            return var2;
         }
      }

      return -1;
   }

   public void method418() {
      this.field587 = -1;
   }

   private void method421() {
      if (this.field588 != -1 && !RecoveredElClass.busy()) {
         int var1 = this.field588;
         int var2 = this.field589;
         Item var3 = this.field590;
         this.field588 = -1;
         this.field589 = -1;
         this.field590 = null;
         if (Minecraft.getInstance().player.getInventory().getItem(var1).getItem() == var3) {
            this.field591 = var1;
            this.field592 = var2;
            this.field593 = var3;
            if (Minecraft.getInstance().gameMode.isDestroying()) {
               Inventory var4 = Minecraft.getInstance().player.getInventory();
               if (var1 != var4.getSelectedSlot()) {
                  BlockPos var5 = ((MultiPlayerGameModeMixin_u)Minecraft.getInstance().gameMode).skycore$getDestroyBlockPos();
                  BlockState var6 = Minecraft.getInstance().level.getBlockState(var5);
                  float var7 = method423(var4.getItem(var1), var6);
                  float var8 = method423(var4.getItem(var4.getSelectedSlot()), var6);
                  if (var7 <= var8 + 1.0E-4F) {
                     return;
                  }

                  if (this.field584 == -1) {
                     this.field584 = var4.getSelectedSlot();
                  }

                  if (!this.method415(var1)) {
                     return;
                  }
               }

               this.method422();
            }
         }
      }
   }

   private static double method430(double var0, long var2, long var4) {
      return var2 >= var4 ? var0 * 0.9 : var0 + (300.0 - var2);
   }

   public void tick() {
      if (!RecoveredEeClass.INSTANCE.method9()) {
         if (Minecraft.getInstance().player != null
            && Minecraft.getInstance().level != null
            && Minecraft.getInstance().gameMode != null
            && !Minecraft.getInstance().player.isCreative()) {
            this.method421();
            if (this.field584 != -1 || this.field591 != -1) {
               if (Minecraft.getInstance().gameMode.isDestroying() || Minecraft.getInstance().options.keyAttack.isDown()) {
                  this.method422();
               } else if (this.field586 > 0) {
                  this.field586--;
               } else {
                  this.method428();
                  this.method407();
                  this.method426();
               }
            }
         } else {
            this.method426();
            this.method429();
         }
      }
   }

   private static boolean protectedItem(ItemStack var0) {
      Item var1 = var0.getItem();
      return var1 == Items.NETHERITE_SWORD
         || var1 == Items.DIAMOND_SWORD
         || var1 == Items.IRON_SWORD
         || var1 == Items.MACE
         || var1 == Items.ELYTRA
         || var1 == Items.TOTEM_OF_UNDYING
         || var1 == Items.END_CRYSTAL
         || var1 == Items.OBSIDIAN
         || var1 == Items.CRYING_OBSIDIAN;
   }

   private void method407() {
      if (this.field591 != -1
         && Minecraft.getInstance().player != null
         && Minecraft.getInstance().gameMode != null
         && Minecraft.getInstance().player.containerMenu == Minecraft.getInstance().player.inventoryMenu) {
         Inventory var1 = Minecraft.getInstance().player.getInventory();
         int var2 = this.field591;
         int var3 = this.field592;
         Item var4 = this.field593;
         this.method429();
         if (var1.getItem(var2).getItem() == var4) {
            this.method436(var3, var2);
         }
      }
   }

   private static boolean noDelay() {
      return false;
   }

   private void method436Now(int var1, int var2) {
      int var3 = Minecraft.getInstance().player.containerMenu.containerId;
      Minecraft.getInstance().gameMode.handleContainerInput(var3, var1, var2, ContainerInput.SWAP, Minecraft.getInstance().player);
   }

   public int visualSlot() {
      return silent() ? (this.field587 >= 0 ? this.field587 : this.field584) : -1;
   }

   private static float method437(ItemStack var0) {
      return RecoveredEmClass.efficiency(var0);
   }

   private static boolean fromInventory() {
      return false;
   }

   public static int method434(BlockState var0) {
      if (Minecraft.getInstance().player == null) {
         return -1;
      }

      int var1 = -1;
      ItemStack var2 = ItemStack.EMPTY;
      float var3 = method423(ItemStack.EMPTY, var0);

      for (int var4 = 0; var4 < 9; var4++) {
         ItemStack var5 = Minecraft.getInstance().player.getInventory().getItem(var4);
         float var6 = method423(var5, var0);
         if (method424(var5, var2, var6, var3, var0)) {
            var3 = var6;
            var1 = var4;
            var2 = var5;
         }
      }

      return var1;
   }

   public void method409(int var1) {
      this.field587 = var1;
   }

   private int equipBestTool(BlockState var1) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().gameMode != null) {
         Inventory var2 = Minecraft.getInstance().player.getInventory();
         int var3 = findBestSlotAny(var1);
         if (var3 == -1) {
            return -1;
         }

         int var4 = var2.getSelectedSlot();
         ItemStack var5 = var2.getItem(var4);
         ItemStack var6 = var2.getItem(var3);
         if (method424(var6, var5, method423(var6, var1), method423(var5, var1), var1)) {
            if (this.field584 == -1) {
               this.field584 = var4;
            }

            int var7 = var3 < 9 ? var3 : this.swapInventoryNow(var3, var1);
            if (var7 < 0) {
               return -1;
            }

            if (var7 != var2.getSelectedSlot() && !this.method415(var7)) {
               return -1;
            }

            MultiPlayerGameModeMixin_u var8 = (MultiPlayerGameModeMixin_u)Minecraft.getInstance().gameMode;
            var8.skycore$ensureHasSentCarriedItem();
            return var7;
         } else {
            return var4 != var3 && !this.alreadyHoldingSwapped(var3, var4) ? -1 : var4;
         }
      } else {
         return -1;
      }
   }

   private static boolean method411(double var0, double var2, double var4) {
      return var0 + var2 <= var4;
   }

   public boolean clearDelay(int var1) {
      if (var1 <= 0) {
         this.field597 = false;
      } else {
         this.method422();
         if (!this.field597) {
            this.field597 = true;
            this.field594 = System.currentTimeMillis();
            if (noDelay() && this.field596) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean enabled() {
      return AutoToolModule.INSTANCE.isEnabled() || CrystalAuraModule.INSTANCE.isEnabled();
   }

   private void method422() {
      this.field586 = this.field591 == -1 ? 2 : 3;
   }

   private int method425(BlockState var1) {
      int var2 = emptyHotbar(this.field584);
      if (var2 != -1) {
         return var2;
      }

      int var3 = method434(var1);
      return var3 != -1 && var3 != this.field584 ? var3 : replaceableHotbar(this.field584);
   }

   public static ItemStack method406(BlockState var0) {
      if (Minecraft.getInstance().player == null) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var1 = method408(var0);
         RecoveredEgClass var2 = INSTANCE;
         if (var2 != null && enabled() && fromInventory()) {
            int var3 = method433(var0, var1);
            return var3 == -1 ? var1 : Minecraft.getInstance().player.getInventory().getItem(var3);
         } else {
            return var1;
         }
      }
   }

   private static float method423(ItemStack var0, BlockState var1) {
      return RecoveredEmClass.rate(var0, var1);
   }

   private void method420(BlockState var1) {
      if (fromInventory()
         && this.field588 == -1
         && !RecoveredElClass.busy()
         && Minecraft.getInstance().player.containerMenu == Minecraft.getInstance().player.inventoryMenu) {
         int var2 = method433(var1, method408(var1));
         if (var2 == -1) {
            if (this.field591 != -1 && Minecraft.getInstance().player.getInventory().getSelectedSlot() != this.field591) {
               this.method407();
            }
         } else {
            int var3 = this.field591;
            if (var3 != -1) {
               int var4 = var2 == this.field592 ? 1 : 0;
               this.method407();
               if (var4 != 0) {
                  return;
               }
            } else {
               var3 = this.method425(var1);
            }

            if (var3 != -1) {
               this.method436(var2, var3);
               this.field588 = var3;
               this.field589 = var2;
               this.field590 = Minecraft.getInstance().player.getInventory().getItem(var2).getItem();
            }
         }
      }
   }

   private static boolean method424(ItemStack var0, ItemStack var1, float var2, float var3, BlockState var4) {
      if (var4 != null && var4.is(Blocks.COBWEB)) {
         int var5 = !var0.isEmpty() && var0.is(Items.SHEARS) ? 1 : 0;
         int var6 = !var1.isEmpty() && var1.is(Items.SHEARS) ? 1 : 0;
         if (var5 != var6) {
            return var5 != 0;
         }
      }

      if (var2 > var3 + 1.0E-4F) {
         return true;
      }

      if (var2 + 1.0E-4F < var3) {
         return false;
      }

      byte var14 = (byte)(var0.isCorrectToolForDrops(var4) ? 1 : 0);
      int var15 = !var1.isEmpty() && var1.isCorrectToolForDrops(var4) ? 1 : 0;
      if (var14 != var15) {
         return var14 != 0;
      }

      float var7 = method437(var0);
      float var8 = method437(var1);
      if (var7 != var8) {
         return var7 > var8;
      }

      boolean var9 = method427(var0);
      boolean var10 = method427(var1);
      return var9 != var10 ? !var9 : false;
   }

   private static int replaceableHotbar(int var0) {
      Inventory var1 = Minecraft.getInstance().player.getInventory();

      for (int var2 = 0; var2 < 9; var2++) {
         ItemStack var3 = var1.getItem(var2);
         var3.getItem();
         if (var2 != var0 && var2 != var1.getSelectedSlot() && !protectedItem(var3)) {
            return var2;
         }
      }

      return -1;
   }

   public boolean method435() {
      return enabled() && silent();
   }

   private void method429() {
      this.field591 = -1;
      this.field592 = -1;
      this.field593 = null;
   }

   private static int findBestSlotAny(BlockState var0) {
      if (Minecraft.getInstance().player == null) {
         return -1;
      }

      int var1 = -1;
      ItemStack var2 = ItemStack.EMPTY;
      float var3 = method423(ItemStack.EMPTY, var0);

      for (int var4 = 0; var4 < 36; var4++) {
         ItemStack var5 = Minecraft.getInstance().player.getInventory().getItem(var4);
         float var6 = method423(var5, var0);
         if (method424(var5, var2, var6, var3, var0)) {
            var3 = var6;
            var1 = var4;
            var2 = var5;
         }
      }

      return var1;
   }

   private void method426() {
      this.field584 = -1;
      this.field585 = -1;
      this.field586 = 0;
      this.field588 = -1;
      this.field589 = -1;
      this.field590 = null;
   }

   private boolean alreadyHoldingSwapped(int var1, int var2) {
      return this.field591 == var2 && this.field592 == var1;
   }

   private int swapInventoryNow(int var1, BlockState var2) {
      if (Minecraft.getInstance().player != null && Minecraft.getInstance().gameMode != null) {
         if (Minecraft.getInstance().player.containerMenu != Minecraft.getInstance().player.inventoryMenu) {
            return -1;
         }

         if (this.field591 != -1) {
            if (this.field592 == var1) {
               return this.field591;
            }

            this.method407();
         }

         int var3 = this.method425(var2);
         if (var3 == -1) {
            var3 = Minecraft.getInstance().player.getInventory().getSelectedSlot();
         }

         this.method436Now(var1, var3);
         this.field591 = var3;
         this.field592 = var1;
         this.field593 = Minecraft.getInstance().player.getInventory().getItem(var3).getItem();
         return var3;
      } else {
         return -1;
      }
   }

   public void beforeStart(BlockPos var1) {
      if (Minecraft.getInstance().player != null
         && Minecraft.getInstance().level != null
         && Minecraft.getInstance().gameMode != null
         && !Minecraft.getInstance().player.isCreative()) {
         BlockState var2 = Minecraft.getInstance().level.getBlockState(var1);
         if (!var2.isAir()) {
            this.method414();
            int var3 = this.equipBestTool(var2);
            if (var3 != -1) {
               if (this.field584 != -1) {
                  this.method422();
               }
            } else {
               this.method420(var2);
            }
         }
      }
   }

   private static int method433(BlockState var0, ItemStack var1) {
      float var2 = method423(var1, var0);
      int var3 = -1;

      for (int var4 = 9; var4 < 36; var4++) {
         ItemStack var5 = Minecraft.getInstance().player.getInventory().getItem(var4);
         float var6 = method423(var5, var0);
         if (method424(var5, var1, var6, var2, var0)) {
            var2 = var6;
            var3 = var4;
            var1 = var5;
         }
      }

      return var3;
   }

   private void method428() {
      if (this.field584 != -1
         && Minecraft.getInstance().player != null
         && (this.field585 == -1 || Minecraft.getInstance().player.getInventory().getSelectedSlot() == this.field585)) {
         int var1 = Minecraft.getInstance().player.getInventory().getSelectedSlot();
         if (!RecoveredEaClass.select(this.field584)) {
            RecoveredEaClass.restoreLater(this.field584, var1);
         }
      }
   }

   private int method416(BlockState var1, BlockPos var2) {
      return this.equipBestTool(var1);
   }
}
