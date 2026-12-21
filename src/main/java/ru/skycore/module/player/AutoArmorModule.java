package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AutoTotemModule;
import ru.skycore.recovered.RecoveredQvClass;
import ru.skycore.recovered.RecoveredSrClass;

public final class AutoArmorModule extends Module {
   public static final AutoArmorModule INSTANCE = new AutoArmorModule();
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final int SWAP_DELAY_TICKS = 3;
   private static final int[] MENU_SLOTS = new int[]{5, 6, 7, 8};
   private int nextSwapTick;

   private static boolean isRealArmor(ItemStack var0, EquipmentSlot var1) {
      if (var0 != null && !var0.isEmpty() && !var0.is(Items.ELYTRA)) {
         Equippable var2 = (Equippable)var0.get(DataComponents.EQUIPPABLE);
         if (var2 != null && var2.slot() == var1) {
            boolean var3 = switch (var1) {
               case HEAD -> var0.is(ItemTags.HEAD_ARMOR);
               case CHEST -> var0.is(ItemTags.CHEST_ARMOR);
               case LEGS -> var0.is(ItemTags.LEG_ARMOR);
               case FEET -> var0.is(ItemTags.FOOT_ARMOR);
               default -> false;
            };
            return var3 && baseArmor(var0) > 0.0;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static double baseArmor(ItemStack var0) {
      ItemAttributeModifiers var1 = (ItemAttributeModifiers)var0.get(DataComponents.ATTRIBUTE_MODIFIERS);
      if (var1 == null) {
         return 0.0;
      }

      double var2 = 0.0;

      for (Entry var5 : var1.modifiers()) {
         if (var5.attribute().value() == Attributes.ARMOR.value()) {
            var2 += var5.modifier().amount();
         }
      }

      return var2;
   }

   private static double protectionScore(ItemStack var0, EquipmentSlot var1) {
      if (!isRealArmor(var0, var1)) {
         return -1.0;
      }

      double var2 = baseArmor(var0);
      double var4 = 0.0;
      double var6 = 0.0;
      ItemAttributeModifiers var8 = (ItemAttributeModifiers)var0.get(DataComponents.ATTRIBUTE_MODIFIERS);
      if (var8 != null) {
         for (Entry var10 : var8.modifiers()) {
            if (var10.attribute().value() == Attributes.ARMOR_TOUGHNESS.value()) {
               var4 += var10.modifier().amount();
            } else if (var10.attribute().value() == Attributes.KNOCKBACK_RESISTANCE.value()) {
               var6 += var10.modifier().amount();
            }
         }
      }

      double var16 = enchantment(var0, Enchantments.PROTECTION) * 3.5
         + enchantment(var0, Enchantments.BLAST_PROTECTION) * 1.9
         + enchantment(var0, Enchantments.FIRE_PROTECTION) * 1.4
         + enchantment(var0, Enchantments.PROJECTILE_PROTECTION) * 1.3;
      double var11 = enchantment(var0, Enchantments.UNBREAKING) * 0.65
         + enchantment(var0, Enchantments.MENDING) * 1.5
         + enchantment(var0, Enchantments.FEATHER_FALLING) * (var1 == EquipmentSlot.FEET ? 1.1 : 0.0)
         + enchantment(var0, Enchantments.RESPIRATION) * (var1 == EquipmentSlot.HEAD ? 0.6 : 0.0)
         + enchantment(var0, Enchantments.AQUA_AFFINITY) * (var1 == EquipmentSlot.HEAD ? 0.6 : 0.0)
         + enchantment(var0, Enchantments.DEPTH_STRIDER) * (var1 == EquipmentSlot.FEET ? 0.6 : 0.0);
      return var2 * 12.0 + var4 * 2.5 + var6 * 10.0 + var16 + var11;
   }

   private static int enchantment(ItemStack var0, ResourceKey<Enchantment> var1) {
      if (var0 != null && !var0.isEmpty()) {
         for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry var3 : var0.getEnchantments().entrySet()) {
            if (((Holder)var3.getKey()).is(var1)) {
               return var3.getIntValue();
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   private AutoArmorModule() {
      super("AutoArmor", "Equips the best armor by protection and enchantments, ignoring wear", Category.PLAYER);
   }

   @Override
   public void onEnable() {
      this.nextSwapTick = 0;
   }

   @Override
   public void onDisable() {
      this.nextSwapTick = 0;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (!SkycoreClient.modules().get(AutoTotemModule.class).map(AutoTotemModule::isBusy).orElse(false)
         && var2 != null
         && var1.level != null
         && var1.gameMode != null
         && !var2.isCreative()
         && !var2.isSpectator()
         && !RecoveredSrClass.isServerScreen()
         && var2.containerMenu.getCarried().isEmpty()
         && (var1.gui.screen() == null || var1.gui.screen() instanceof InventoryScreen)
         && var2.tickCount >= this.nextSwapTick) {
         for (int var3 = 0; var3 < ARMOR_SLOTS.length; var3++) {
            int var4 = MENU_SLOTS[var3];
            ItemStack var5 = var2.containerMenu.getSlot(var4).getItem();
            if (var5.isEmpty() || enchantment(var5, Enchantments.BINDING_CURSE) <= 0) {
               int var6 = -1;
               double var7 = protectionScore(var5, ARMOR_SLOTS[var3]);

               for (int var9 = 9; var9 <= 44; var9++) {
                  ItemStack var10 = var2.containerMenu.getSlot(var9).getItem();
                  if (isRealArmor(var10, ARMOR_SLOTS[var3]) && enchantment(var10, Enchantments.BINDING_CURSE) <= 0) {
                     double var11 = protectionScore(var10, ARMOR_SLOTS[var3]);
                     if (var11 > var7 + 0.01) {
                        var7 = var11;
                        var6 = var9;
                     }
                  }
               }

               if (var6 >= 0) {
                  int var16 = var6;
                  int var17 = var4;
                  int var18 = !var5.isEmpty() ? 1 : 0;
                  RecoveredQvClass.runPrioritySwap(() -> {
                     if (var2.containerMenu.getCarried().isEmpty()) {
                        int var5x = var2.containerMenu.containerId;
                        var1.gameMode.handleContainerInput(var5x, var16, 0, ContainerInput.PICKUP, var2);
                        var1.gameMode.handleContainerInput(var5x, var17, 0, ContainerInput.PICKUP, var2);
                        if (var18 != 0 || !var2.containerMenu.getCarried().isEmpty()) {
                           var1.gameMode.handleContainerInput(var5x, var16, 0, ContainerInput.PICKUP, var2);
                        }
                     }
                  });
                  this.nextSwapTick = var2.tickCount + 3;
                  return;
               }
            }
         }
      }
   }
}
