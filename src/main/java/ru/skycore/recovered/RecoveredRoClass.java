package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.skycore.mixin.HudMixin_k;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.module.player.AutoToolModule;

public final class RecoveredRoClass {
   private static int visualSlot = -1;
   private static ItemStack frozenStack = ItemStack.EMPTY;
   private static ItemStack spoofChestplate = ItemStack.EMPTY;
   private static ItemStack spoofElytra = ItemStack.EMPTY;
   private static int spoofElytraInvSlot = -1;
   private static boolean armorSpoof;
   private static boolean hudFreeze;
   private static int frozenArmorPoints = -1;
   private static float frozenHealth = -1.0F;
   private static int ticksLeft;
   private static int freezeHotbar0Ticks;
   private static boolean freezeHotbar0;
   private static float frozenMaxHealth = -1.0F;
   private static ItemStack frozenHotbar0 = ItemStack.EMPTY;
   private static final ItemStack[] hiddenHotbar = new ItemStack[9];
   private static int hiddenHotbarTicks;
   private static int hiddenSelectedSlot = -1;

   public static int getSpoofElytraInvSlot() {
      return spoofElytraInvSlot;
   }

   public static boolean hasArmorSpoof() {
      return armorSpoof;
   }

   public static void spoofElytraAsChestplate(ItemStack var0, ItemStack var1, int var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         armorSpoof = true;
         spoofChestplate = var0 != null && !var0.isEmpty() ? var0.copy() : ItemStack.EMPTY;
         spoofElytra = var1 != null && !var1.isEmpty() ? var1.copy() : new ItemStack(Items.ELYTRA);
         spoofElytraInvSlot = var2 >= 0 && var2 < 36 ? var2 : -1;
         suppressTooltip();
      }
   }

   public static void clearSwapBufferFreeze() {
      freezeHotbar0 = false;
      freezeHotbar0Ticks = 0;
      frozenHotbar0 = ItemStack.EMPTY;
   }

   public static int getVisualSlot() {
      if (CrystalAuraModule.INSTANCE.isVisualHidingEnabled()) {
         int var0 = CrystalAuraModule.INSTANCE.visualActionSlot();
         if (var0 >= 0) {
            return var0;
         }

         int var1 = RecoveredEgClass.INSTANCE.visualSlot();
         if (var1 >= 0) {
            return var1;
         }
      }

      int var5 = AutoToolModule.getVisualSlot();
      return var5 >= 0 ? var5 : -1;
   }

   public static void refresh(int var0) {
   }

   public static boolean hasSwapBufferFreeze() {
      return freezeHotbar0;
   }

   private RecoveredRoClass() {
   }

   public static ItemStack getSpoofElytra() {
      return spoofElytra;
   }

   public static ItemStack spoofEquippedVisual(EquipmentSlot var0, ItemStack var1) {
      if (armorSpoof && var0 == EquipmentSlot.CHEST) {
         return spoofChestplate.isEmpty() ? ItemStack.EMPTY : spoofChestplate;
      } else {
         return var1;
      }
   }

   public static void clearHudFreeze() {
      hudFreeze = false;
      frozenArmorPoints = -1;
      frozenHealth = -1.0F;
      frozenMaxHealth = -1.0F;
   }

   public static ItemStack getVisualStack(ItemStack var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null) {
         return var0;
      } else if (hiddenHotbarTicks > 0 && hiddenSelectedSlot >= 0 && hiddenSelectedSlot < hiddenHotbar.length) {
         return hiddenHotbar[hiddenSelectedSlot];
      } else if (freezeHotbar0 && var1.player.getInventory().getSelectedSlot() == 0) {
         return frozenHotbar0;
      } else if (armorSpoof
         && spoofElytraInvSlot >= 0
         && spoofElytraInvSlot <= 8
         && var1.player.getInventory().getSelectedSlot() == spoofElytraInvSlot
         && !spoofElytra.isEmpty()) {
         return spoofElytra;
      } else {
         int var2 = getVisualSlot();
         if (var2 >= 0 && var2 <= 8) {
            return -1 == var2 && ticksLeft > 0 ? frozenStack : var1.player.getInventory().getItem(var2);
         } else {
            return var0;
         }
      }
   }

   public static void hold(int var0, int var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var0 >= 0 && var0 <= 8 && var2.player != null) {
         visualSlot = var0;
         ticksLeft = Math.max(var1, 1);
         frozenStack = var2.player.getInventory().getItem(var0).copy();
         suppressTooltip();
      }
   }

   public static int getVisualArmorPoints(int var0) {
      return hudFreeze && frozenArmorPoints >= 0 ? Math.clamp(frozenArmorPoints, 0, 20) : var0;
   }

   public static ItemStack getSpoofChestplate() {
      return spoofChestplate;
   }

   public static boolean shouldSuppressTooltip() {
      return hiddenHotbarTicks > 0
         || ticksLeft > 0
         || CrystalAuraModule.INSTANCE.visualActionSlot() >= 0
         || RecoveredEgClass.INSTANCE.visualSlot() >= 0
         || freezeHotbar0
         || armorSpoof
         || AutoToolModule.shouldSuppressHeldItemTooltip();
   }

   public static boolean hasHudFreeze() {
      return hudFreeze;
   }

   public static void freezeSwapBufferSlot() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player != null) {
         frozenHotbar0 = var0.player.getInventory().getItem(0).copy();
         freezeHotbar0 = true;
         freezeHotbar0Ticks = Math.max(freezeHotbar0Ticks, 8);
         suppressTooltip();
      }
   }

   public static void clear() {
      visualSlot = -1;
      ticksLeft = 0;
      frozenStack = ItemStack.EMPTY;
   }

   public static float getVisualMaxHealth(float var0) {
      return hudFreeze && frozenMaxHealth > 0.0F ? frozenMaxHealth : var0;
   }

   public static void captureHudBaseline() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player != null) {
         frozenArmorPoints = var0.player.getArmorValue();
         frozenHealth = var0.player.getHealth();
         frozenMaxHealth = var0.player.getMaxHealth();
         hudFreeze = true;
      }
   }

   public static boolean shouldSuppressEquipAnimation() {
      return hiddenHotbarTicks > 0
         || ticksLeft > 0
         || CrystalAuraModule.INSTANCE.visualActionSlot() >= 0
         || RecoveredEgClass.INSTANCE.visualSlot() >= 0
         || freezeHotbar0
         || armorSpoof
         || AutoToolModule.shouldSuppressHeldItemTooltip();
   }

   public static ItemStack getMainInvSpoofStack(int var0, ItemStack var1) {
      if (freezeHotbar0 && var0 == 0) {
         return frozenHotbar0;
      } else {
         return armorSpoof && !spoofElytra.isEmpty() && var0 == spoofElytraInvSlot ? spoofElytra : var1;
      }
   }

   public static void ensureHold(int var0, int var1) {
      if (-1 == var0 && ticksLeft > 0) {
         refresh(var1);
      } else {
         hold(var0, var1);
      }
   }

   public static void hideHotbar(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         if (hiddenHotbarTicks <= 0) {
            for (int var2 = 0; var2 < hiddenHotbar.length; var2++) {
               hiddenHotbar[var2] = var1.player.getInventory().getItem(var2).copy();
            }

            hiddenSelectedSlot = var1.player.getInventory().getSelectedSlot();
         }

         hiddenHotbarTicks = Math.max(hiddenHotbarTicks, Math.max(1, var0));
         suppressTooltip();
      }
   }

   public static float getVisualHealth(float var0, float var1) {
      return hudFreeze && frozenHealth >= 0.0F ? frozenHealth : var0;
   }

   public static void tick() {
      int var0 = CrystalAuraModule.INSTANCE.visualActionSlot();
      if (var0 >= 0 && var0 == -1) {
         refresh(8);
      }

      if (hiddenHotbarTicks > 0) {
         hiddenHotbarTicks--;
         suppressTooltip();
         if (hiddenHotbarTicks <= 0) {
            clearHiddenHotbar();
         }
      }

      if (freezeHotbar0Ticks > 0) {
         freezeHotbar0Ticks--;
         suppressTooltip();
         if (freezeHotbar0Ticks <= 0) {
            clearSwapBufferFreeze();
         }
      }

      if (ticksLeft > 0) {
         ticksLeft--;
         suppressTooltip();
         if (ticksLeft <= 0) {
            clear();
         }
      }
   }

   public static ItemStack getPlayerScreenSlotSpoof(int var0, ItemStack var1) {
      if (freezeHotbar0 && var0 == 36) {
         return frozenHotbar0;
      } else if (!armorSpoof) {
         return null;
      } else if (var0 == 6) {
         return spoofChestplate.isEmpty() ? ItemStack.EMPTY : spoofChestplate;
      } else if (spoofElytraInvSlot < 0 || spoofElytra.isEmpty()) {
         return null;
      } else if (spoofElytraInvSlot <= 8) {
         return var0 == 36 + spoofElytraInvSlot ? spoofElytra : null;
      } else {
         return var0 == spoofElytraInvSlot ? spoofElytra : null;
      }
   }

   public static void clearArmorSpoof() {
      armorSpoof = false;
      spoofChestplate = ItemStack.EMPTY;
      spoofElytra = ItemStack.EMPTY;
      spoofElytraInvSlot = -1;
   }

   public static ItemStack getHotbarSpoofStack(int var0, ItemStack var1) {
      return freezeHotbar0 && var0 == 0 ? frozenHotbar0 : getMainInvSpoofStack(var0, var1);
   }

   public static void clearHiddenHotbar() {
      hiddenHotbarTicks = 0;
      hiddenSelectedSlot = -1;

      for (int var0 = 0; var0 < hiddenHotbar.length; var0++) {
         hiddenHotbar[var0] = ItemStack.EMPTY;
      }
   }

   private static void suppressTooltip() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.gui != null) {
         HudMixin_k var1 = (HudMixin_k)var0.gui.hud;
         var1.skycore$setOverlayMessageTime(0);
         var1.skycore$setToolHighlightTimer(0);
      }
   }
}
