package ru.skycore.recovered;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;

public final class RecoveredKtClass {
   public RecoveredKtClass() {
   }

   public static boolean charged(ItemStack var0) {
      return CrossbowItem.isCharged(var0);
   }

   public static boolean 西(ItemStack var0, Item var1) {
      return var0.is(var1);
   }

   public static String id(ItemStack var0) {
      return BuiltInRegistries.ITEM.getKey(var0.getItem()).toString();
   }

   public static String kind(ItemStack var0) {
      return var0.getUseAnimation().getSerializedName();
   }

   public static boolean 西(ItemStack var0, TagKey<Item> var1) {
      return var0.is(var1);
   }

   public static boolean л(ItemStack var0) {
      int var1 = !(var0.getItem() instanceof FishingRodItem)
            && !var0.is(ConventionalItemTags.RODS)
            && !var0.is(ConventionalItemTags.TOOLS)
            && !var0.is(ItemTags.SWORDS)
            && !var0.is(ConventionalItemTags.MACE_TOOLS)
            && var0.getUseAnimation() != ItemUseAnimation.BLOCK
         ? 0
         : 1;
      return var1 == 0 && damage(var0) <= 0.0F
         || var0.getUseAnimation() == ItemUseAnimation.EAT
         || var0.getUseAnimation() == ItemUseAnimation.DRINK
         || var0.getUseAnimation() == ItemUseAnimation.SPYGLASS;
   }

   public static boolean й(ItemStack var0) {
      return RecoveredKmClass.I.Ф.getOrDefault(id(var0), false);
   }

   public static boolean empty(ItemStack var0) {
      return var0.isEmpty();
   }

   public static RecoveredKwClass spear(ItemStack var0) {
      return new RecoveredKwClass(true, false, false, false);
   }

   public static float damage(ItemStack var0) {
      ItemAttributeModifiers var1 = (ItemAttributeModifiers)var0.get(DataComponents.ATTRIBUTE_MODIFIERS);
      if (var1 == null) {
         return 0.0F;
      }

      float var2 = 0.0F;

      for (Entry var4 : var1.modifiers()) {
         if (var4.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
            var2 += (float)var4.modifier().amount();
         }
      }

      return var2;
   }

   public static boolean И(ItemStack var0) {
      return Block.byItem(var0.getItem()) instanceof LanternBlock;
   }

   public static boolean б(ItemStack var0) {
      return ь(var0);
   }

   public static boolean ь(ItemStack var0) {
      return Block.byItem(var0.getItem()) != Blocks.AIR;
   }

   public static boolean projectile(ItemStack var0) {
      return var0.getItem() instanceof SplashPotionItem || var0.getItem() instanceof ProjectileItem;
   }
}
