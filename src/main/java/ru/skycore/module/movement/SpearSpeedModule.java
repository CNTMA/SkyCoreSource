package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AutoSpearModule;
import ru.skycore.module.combat.AutoSpearModule_cp;
import ru.skycore.module.combat.AutoTotemModule;
import ru.skycore.recovered.RecoveredQvClass;
import ru.skycore.setting.NumberSetting;

public final class SpearSpeedModule extends Module {
   public static final SpearSpeedModule INSTANCE = new SpearSpeedModule();
   private ItemStack borrowedSpear;
   private int originalSlot;
   private LocalPlayer owningPlayer;
   private final NumberSetting delay = this.add(new NumberSetting("Задержка выпадов", "", 1.0, 1.0, 10.0, 1.0, " тиков"));
   private int inventorySwapCooldown;
   private ItemStack originalHotbarItem;
   private int borrowedInventorySlot;
   private int ticksUntilAttack;

   private static boolean isLungeSpear(ItemStack var0, Holder<Enchantment> var1) {
      return var0 != null
         && !var0.isEmpty()
         && var0.is(ItemTags.SPEARS)
         && var0.has(DataComponents.PIERCING_WEAPON)
         && EnchantmentHelper.getItemEnchantmentLevel(var1, var0) > 0;
   }

   @Override
   public void onDisable() {
      this.clearTracking(true);
   }

   @Override
   public void onEnable() {
      this.clearTracking(false);
   }

   private void clearTracking(boolean var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var1 && this.owningPlayer != null && var2.player == this.owningPlayer) {
         LocalPlayer var3 = this.owningPlayer;
         if (this.borrowedInventorySlot >= 9
            && this.borrowedInventorySlot <= 35
            && this.originalSlot >= 0
            && this.originalSlot < 9
            && var2.gameMode != null
            && var2.gui.screen() == null
            && var3.containerMenu.getCarried().isEmpty()
            && ItemStack.isSameItemSameComponents(var3.getInventory().getItem(this.originalSlot), this.borrowedSpear)
            && ItemStack.isSameItemSameComponents(var3.getInventory().getItem(this.borrowedInventorySlot), this.originalHotbarItem)) {
            int var4 = this.borrowedInventorySlot;
            RecoveredQvClass.runPrioritySwap(
               () -> var2.gameMode.handleContainerInput(var3.containerMenu.containerId, var4, this.originalSlot, ContainerInput.SWAP, var3)
            );
         }

         if (this.originalSlot >= 0 && this.originalSlot < 9) {
            var3.getInventory().setSelectedSlot(this.originalSlot);
         }
      }

      this.owningPlayer = null;
      this.originalSlot = -1;
      this.borrowedInventorySlot = -1;
      this.borrowedSpear = ItemStack.EMPTY;
      this.originalHotbarItem = ItemStack.EMPTY;
      this.ticksUntilAttack = 0;
      this.inventorySwapCooldown = 0;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var1.gameMode != null) {
         if (var2 != this.owningPlayer) {
            this.clearTracking(false);
            this.owningPlayer = var2;
            this.originalSlot = var2.getInventory().getSelectedSlot();
         }

         if (!var2.isSpectator()
            && var1.gui.screen() == null
            && var2.containerMenu.getCarried().isEmpty()
            && !AutoSpearModule.INSTANCE.isEnabled()
            && !AutoSpearModule_cp.INSTANCE.isBoosting()
            && !SkycoreClient.modules().get(AutoTotemModule.class).map(AutoTotemModule::isBusy).orElse(false)) {
            Reference var3 = var1.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LUNGE);
            int var4 = findHotbarSpear(var2, var3);
            if (var4 < 0) {
               if (this.inventorySwapCooldown > 0) {
                  this.inventorySwapCooldown--;
                  return;
               }

               int var5 = findInventorySpear(var2, var3);
               if (var5 < 0) {
                  return;
               }

               if (this.borrowedInventorySlot < 0) {
                  this.borrowedInventorySlot = var5;
                  this.borrowedSpear = var2.getInventory().getItem(var5).copy();
                  this.originalHotbarItem = var2.getInventory().getItem(this.originalSlot).copy();
               }

               RecoveredQvClass.runPrioritySwap(
                  () -> var1.gameMode.handleContainerInput(var2.containerMenu.containerId, var5, this.originalSlot, ContainerInput.SWAP, var2)
               );
               this.inventorySwapCooldown = 4;
               var4 = findHotbarSpear(var2, var3);
               if (var4 < 0) {
                  return;
               }
            }

            if (var2.getInventory().getSelectedSlot() != var4) {
               var2.getInventory().setSelectedSlot(var4);
            }

            if (this.ticksUntilAttack > 0) {
               this.ticksUntilAttack--;
            } else {
               ItemStack var10 = var2.getMainHandItem();
               PiercingWeapon var6 = (PiercingWeapon)var10.get(DataComponents.PIERCING_WEAPON);
               if (canStab(
                  var6 != null,
                  isLungeSpear(var10, var3),
                  var2.isHandsBusy(),
                  !var2.cannotAttackWithItem(var10, 0),
                  !var2.isPassenger() && !var2.isFallFlying() && !var2.isInWater()
               )) {
                  var1.gameMode.piercingAttack(var6);
                  var2.swing(InteractionHand.MAIN_HAND);
                  this.ticksUntilAttack = Math.max(0, this.delay.get().intValue() - 1);
               }
            }
         }
      } else {
         this.clearTracking(false);
      }
   }

   public static boolean canStab(boolean var0, boolean var1, boolean var2, boolean var3, boolean var4) {
      return var0 && var1 && !var2 && var3 && var4;
   }

   private static int findHotbarSpear(LocalPlayer var0, Holder<Enchantment> var1) {
      int var2 = var0.getInventory().getSelectedSlot();
      if (isLungeSpear(var0.getInventory().getItem(var2), var1)) {
         return var2;
      }

      for (int var3 = 0; var3 < 9; var3++) {
         if (isLungeSpear(var0.getInventory().getItem(var3), var1)) {
            return var3;
         }
      }

      return -1;
   }

   private SpearSpeedModule() {
      super("SpearSpeed", "Автоматический разгон копьём с зачарованием Тягун", Category.MOVEMENT);
      this.originalSlot = -1;
      this.borrowedInventorySlot = -1;
      this.borrowedSpear = ItemStack.EMPTY;
      this.originalHotbarItem = ItemStack.EMPTY;
   }

   private static int findInventorySpear(LocalPlayer var0, Holder<Enchantment> var1) {
      for (int var2 = 9; var2 <= 35; var2++) {
         if (isLungeSpear(var0.getInventory().getItem(var2), var1)) {
            return var2;
         }
      }

      return -1;
   }
}
