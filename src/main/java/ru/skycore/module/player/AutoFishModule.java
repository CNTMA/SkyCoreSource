package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import ru.skycore.mixin.FishingHookMixin_i;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class AutoFishModule extends Module {
   private int nextActionTick;
   private int rodSlotBefore = -1;
   private FishingHook reeledBobber;
   private static final int RECAST_DELAY_TICKS = 12;
   private int selectedRodSlot = -1;
   public static final AutoFishModule INSTANCE = new AutoFishModule();

   private void useRod(Minecraft var1, LocalPlayer var2) {
      InteractionHand var3 = var2.getMainHandItem().is(Items.FISHING_ROD) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      if (var2.getItemInHand(var3).is(Items.FISHING_ROD)) {
         var1.gameMode.useItem(var2, var3);
         var2.swing(var3);
      }
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && this.rodSlotBefore >= 0 && var1.player.getInventory().getSelectedSlot() == this.selectedRodSlot) {
         var1.player.getInventory().setSelectedSlot(this.rodSlotBefore);
      }

      this.resetCycle();
      this.rodSlotBefore = -1;
      this.selectedRodSlot = -1;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null || var1.level == null || var1.gameMode == null || var1.gui.screen() != null) {
         this.resetCycle();
      } else if (this.ensureRod(var2)) {
         FishingHook var3 = var2.fishing;
         if (var3 != null && !var3.isRemoved()) {
            if (var3 != this.reeledBobber && ((FishingHookMixin_i)var3).skycore$isBiting()) {
               this.useRod(var1, var2);
               this.reeledBobber = var3;
               this.nextActionTick = var2.tickCount + 12;
            }
         } else if (var2.tickCount >= this.nextActionTick) {
            this.useRod(var1, var2);
            this.reeledBobber = null;
            this.nextActionTick = var2.tickCount + 12;
         }
      }
   }

   @Override
   public void onEnable() {
      this.resetCycle();
      this.rodSlotBefore = -1;
      this.selectedRodSlot = -1;
   }

   private boolean ensureRod(LocalPlayer var1) {
      if (!var1.getMainHandItem().is(Items.FISHING_ROD) && !var1.getOffhandItem().is(Items.FISHING_ROD)) {
         if (this.rodSlotBefore >= 0) {
            return false;
         }

         for (int var2 = 0; var2 < 9; var2++) {
            if (var1.getInventory().getItem(var2).is(Items.FISHING_ROD)) {
               this.rodSlotBefore = var1.getInventory().getSelectedSlot();
               this.selectedRodSlot = var2;
               var1.getInventory().setSelectedSlot(var2);
               this.nextActionTick = var1.tickCount + 2;
               return false;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private AutoFishModule() {
      super("AutoFish", "Automatically casts, catches fish on a bite and recasts", Category.PLAYER);
   }

   private void resetCycle() {
      this.nextActionTick = 0;
      this.reeledBobber = null;
   }
}
