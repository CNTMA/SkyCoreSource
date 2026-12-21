package ru.skycore.recovered;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class RecoveredKrClass {
   public static final TagKey<Item> I = tag("minecraft", "pickaxes");
   public static final TagKey<Item> т = tag("minecraft", "swords");
   public static final TagKey<Item> Ч = tag("minecraft", "axes");
   public static final TagKey<Item> ц = tag("minecraft", "shovels");
   public static final TagKey<Item> э = tag("minecraft", "hanging_signs");
   public static final TagKey<Item> Ф = tag("minecraft", "signs");
   public static final TagKey<Item> doors = tag("minecraft", "doors");
   public static final TagKey<Item> б = tag("minecraft", "skulls");
   public static final TagKey<Item> л = tag("minecraft", "bundles");
   public static final TagKey<Item> Ь = tag("minecraft", "beds");
   public static final TagKey<Item> О = tag("minecraft", "copper_golem_statues");
   public static final TagKey<Item> П = tag("c", "music_discs");
   public static final TagKey<Item> А = tag("c", "nuggets");

   public RecoveredKrClass() {
   }

   private static TagKey<Item> tag(String var0, String var1) {
      return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(var0, var1));
   }
}
