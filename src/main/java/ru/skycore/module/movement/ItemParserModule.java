package ru.skycore.module.movement;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.phys.AABB;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQxClass;
import ru.skycore.setting.DoubleSetting;

public final class ItemParserModule extends Module {
   public static final ItemParserModule INSTANCE = new ItemParserModule();
   private static final Set<Item> ALWAYS_TRASH = Set.of(Items.EXPERIENCE_BOTTLE, Items.DIRT, Items.COARSE_DIRT, Items.ROOTED_DIRT);
   private static final Set<Item> SAFE_TRASH = Set.of(
      Items.ROTTEN_FLESH,
      Items.SPIDER_EYE,
      Items.POISONOUS_POTATO,
      Items.COBBLESTONE,
      Items.COBBLED_DEEPSLATE,
      Items.NETHERRACK,
      Items.GRAVEL,
      Items.SAND,
      Items.RED_SAND,
      Items.ANDESITE,
      Items.DIORITE,
      Items.GRANITE,
      Items.TUFF,
      Items.DEAD_BUSH,
      Items.WHEAT_SEEDS,
      Items.BEETROOT_SEEDS,
      Items.PUMPKIN_SEEDS,
      Items.MELON_SEEDS,
      Items.BOWL,
      Items.GLASS_BOTTLE
   );
   private long lastDrop;
   private final DoubleSetting dropDelay = this.add(new DoubleSetting("Drop delay (ms)", 150.0, 50.0, 1000.0, 10.0));

   private static Integer serverItemNameColor(ItemStack var0) {
      Component var1 = (Component)var0.get(DataComponents.CUSTOM_NAME);
      if (var1 == null) {
         return null;
      }

      int[] var2 = new int[]{-1};
      var1.getVisualOrderText().accept((var1x, var2xx, var3x) -> {
         TextColor var4x = var2xx.getColor();
         if (var2[0] == -1 && var4x != null && !Character.isWhitespace(var3x)) {
            var2[0] = var4x.getValue();
         }

         return var2[0] == -1;
      });
      if (var2[0] >= 0) {
         return var2[0];
      }

      String var3 = var1.getString();

      for (int var4 = 0; var4 + 1 < var3.length(); var4++) {
         char var5 = var3.charAt(var4);
         if (var5 == '&' || var5 == 167) {
            char var6 = Character.toLowerCase(var3.charAt(var4 + 1));
            if (var6 == '#' && var4 + 8 <= var3.length()) {
               try {
                  return Integer.parseInt(var3.substring(var4 + 2, var4 + 8), 16);
               } catch (NumberFormatException var10) {
               }
            }

            if (var6 == 'x' && var4 + 13 < var3.length()) {
               StringBuilder var7 = new StringBuilder(6);

               for (int var8 = var4 + 2; var8 + 1 < var3.length() && var7.length() < 6 && var3.charAt(var8) == var5; var8 += 2) {
                  char var9 = var3.charAt(var8 + 1);
                  if (Character.digit(var9, 16) < 0) {
                     break;
                  }

                  var7.append(var9);
               }

               if (var7.length() == 6) {
                  return Integer.parseInt(var7.toString(), 16);
               }
            }

            int var14 = "0123456789abcdef".indexOf(var6);
            if (var14 >= 0) {
               int[] var15 = new int[]{
                  0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215
               };
               return var15[var14];
            }
         }
      }

      return null;
   }

   private static int requiredSlots(Minecraft var0, List<ItemStack> var1) {
      ArrayList var2 = new ArrayList();
      ArrayList var3 = new ArrayList();

      for (ItemStack var5 : var1) {
         int var6 = -1;

         for (int var7 = 0; var7 < var2.size(); var7++) {
            if (ItemStack.isSameItemSameComponents((ItemStack)var2.get(var7), var5)) {
               var6 = var7;
               break;
            }
         }

         if (var6 == -1) {
            var2.add(var5.copy());
            var3.add(var5.getCount());
         } else {
            var3.set(var6, (Integer)var3.get(var6) + var5.getCount());
         }
      }

      int var13 = 0;

      for (int var14 = 0; var14 < var2.size(); var14++) {
         ItemStack var15 = (ItemStack)var2.get(var14);
         int var16 = (Integer)var3.get(var14);

         for (int var8 = 0; var8 < 36; var8++) {
            ItemStack var9 = var0.player.getInventory().getItem(var8);
            if (ItemStack.isSameItemSameComponents(var9, var15)) {
               var16 -= Math.max(0, var9.getMaxStackSize() - var9.getCount());
            }
         }

         if (var16 > 0) {
            var13 += (var16 + var15.getMaxStackSize() - 1) / var15.getMaxStackSize();
         }
      }

      return var13;
   }

   private List<ItemStack> findNearbyLoot(Minecraft var1) {
      ArrayList var2 = new ArrayList();
      Entity var3 = var1.player.getVehicle();
      AABB var4 = var3 != null && !var3.isRemoved()
         ? var1.player.getBoundingBox().minmax(var3.getBoundingBox()).inflate(1.0, 0.0, 1.0)
         : var1.player.getBoundingBox().inflate(1.0, 0.5, 1.0);

      for (Entity var6 : var1.level.entitiesForRendering()) {
         if (var6 instanceof ItemEntity var7
            && !var7.isRemoved()
            && !var7.getItem().isEmpty()
            && var4.intersects(var7.getBoundingBox())
            && (isServerShard(var7.getItem()) || isServerPlayerHead(var7.getItem()) || var7.getItem().is(Items.ELYTRA))) {
            var2.add(var7.getItem());
         }
      }

      return var2;
   }

   private ItemParserModule() {
      super("Item Parser", "Очищает инвентарь от блоков и мусора, сохраняет обсидиан и головы", Category.MOVEMENT);
   }

   @Override
   public void onEnable() {
      this.lastDrop = 0L;
   }

   private static int countEmptySlots(Minecraft var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < 36; var2++) {
         if (var0.player.getInventory().getItem(var2).isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   private static boolean isSafeTrash(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (var0.getItem() instanceof BlockItem) {
         return isBlockTrash(var0.getItem());
      } else if (ALWAYS_TRASH.contains(var0.getItem())) {
         return true;
      } else {
         return !var0.isEnchanted() && var0.get(DataComponents.CUSTOM_NAME) == null && var0.get(DataComponents.LORE) == null
            ? SAFE_TRASH.contains(var0.getItem())
            : false;
      }
   }

   private static boolean isServerPlayerHead(ItemStack var0) {
      return var0.is(Items.PLAYER_HEAD) && serverItemNameColor(var0) != null;
   }

   private void freeSlotsForNearbyLoot(Minecraft var1, int var2) {
      if (var2 > countEmptySlots(var1) && var1.player.containerMenu == var1.player.inventoryMenu) {
         long var3 = System.currentTimeMillis();
         if (!(var3 - this.lastDrop < this.dropDelay.get())) {
            for (int var5 = 0; var5 < 36; var5++) {
               ItemStack var6 = var1.player.getInventory().getItem(var5);
               if (isSafeTrash(var6)) {
                  RecoveredQxClass.clickSlotId(RecoveredQxClass.toMenuSlot(var5), 1, ContainerInput.THROW, false);
                  this.lastDrop = var3;
                  return;
               }
            }
         }
      }
   }

   private static boolean isServerShard(ItemStack var0) {
      return var0.is(Items.GHAST_TEAR) && serverItemNameColor(var0) != null;
   }

   private static boolean isBlockTrash(Item var0) {
      return var0 instanceof BlockItem var1 && var0 != Items.OBSIDIAN && var0 != Items.CRYING_OBSIDIAN && !(var1.getBlock() instanceof AbstractSkullBlock);
   }

   @Override
   public void onDisable() {
      this.lastDrop = 0L;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && !var1.player.isSpectator()) {
         List<ItemStack> var2 = this.findNearbyLoot(var1);
         if (!var2.isEmpty()) {
            this.freeSlotsForNearbyLoot(var1, requiredSlots(var1, var2));
         }
      }
   }
}
