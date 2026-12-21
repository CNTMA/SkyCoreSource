package ru.skycore.recovered;

import java.util.Locale;
import java.util.Map;

public final class RecoveredUvClass {
   private static final Map<String, String> LABELS = Map.ofEntries(
      Map.entry("009_adidas", "Adidas Backpack"),
      Map.entry("013_bape", "BAPE Backpack"),
      Map.entry("019_bear", "Bear Hat"),
      Map.entry("035_bear", "Bear Hood"),
      Map.entry("021_frog", "Frog Hat"),
      Map.entry("022_pilot", "Pilot Helmet"),
      Map.entry("023_armadillo", "Armadillo Hat"),
      Map.entry("024_camel", "Camel Hat"),
      Map.entry("028_armour", "Armour Helmet"),
      Map.entry("029_capybara", "Capybara Hat"),
      Map.entry("030_chicken", "Chicken Hat"),
      Map.entry("031_pepe", "Pepe Hat"),
      Map.entry("036_pepe", "Pepe Hood"),
      Map.entry("032_sheep", "Sheep Hat"),
      Map.entry("034_penguin", "Penguin Hat"),
      Map.entry("037_happy", "Happy Face"),
      Map.entry("039_angry", "Angry Mask"),
      Map.entry("040_clown", "Clown Mask"),
      Map.entry("042_wink", "Winking Mask"),
      Map.entry("061_black_hole", "Black Hole Wings"),
      Map.entry("062_butterfly", "Butterfly Wings"),
      Map.entry("063_draco", "Draco Wings"),
      Map.entry("064_frost", "Frost Wings"),
      Map.entry("070_ghoul", "Ghoul Wings"),
      Map.entry("071_jaguar", "Jaguar Wings"),
      Map.entry("074_diamond", "Diamond Wings"),
      Map.entry("076_fluger", "Fluger Wings"),
      Map.entry("078_dark", "Dark Wings"),
      Map.entry("081_steampunk", "Steampunk Wings"),
      Map.entry("082_techno", "Techno Wings"),
      Map.entry("cosmetica_zsczm", "Purple Hand Flames"),
      Map.entry("cosmetica_ss4yc", "Hand Flames"),
      Map.entry("cosmetica_ql83s", "Blue Hand Flames"),
      Map.entry("cosmetica_gq5um", "Green Hand Flames"),
      Map.entry("cosmetica_kitwe", "Slim Hand Flames"),
      Map.entry("cosmetica_xt9r7", "Slim Blue Hand Flames"),
      Map.entry("cosmetica_x3nzj", "Slim Green Hand Flames"),
      Map.entry("cosmetica_qnifj", "Animated Purple Hand Flames (Slim)"),
      Map.entry("cosmetica_rm2xe", "Purple Hand Flames (Slim)"),
      Map.entry("cosmetica_t4ygv", "Animated Purple Flaming Hand (Slim)"),
      Map.entry("cosmetica_4lfsn", "Black Cat Ears"),
      Map.entry("cosmetica_od07r", "Empress Arm Guard"),
      Map.entry("cosmetica_iewxy", "Sir Shrimp the Cat"),
      Map.entry("cosmetica_oz3c2", "Red Demonic Wings"),
      Map.entry("cosmetica_fkkdk", "Black and White Demonic Wings"),
      Map.entry("cosmetica_b423h", "Demon Crystal"),
      Map.entry("cosmetica_ummps", "Lampp Katana"),
      Map.entry("cosmetica_xruer", "NXY Dragon Wings"),
      Map.entry("cosmetica_jryvu", "Dragon Claws (Wide)"),
      Map.entry("cosmetica_xrnik", "32x Rat"),
      Map.entry("cosmetica_z1dfm", "Despair Side"),
      Map.entry("cosmetica_rk15m", "IkeSmash Cat"),
      Map.entry("cosmetica_vi9vl", "Bruh Backpack"),
      Map.entry("cosmetica_6uvzq", "Rat With Pats"),
      Map.entry("cosmetica_ezmvn", "Crimson Knife"),
      Map.entry("cosmetica_s7u6r", "High-Resolution Wings"),
      Map.entry("cosmetica_ldqfx", "Raider Gang Spy"),
      Map.entry("cosmetica_bn4bv", "Horned Pauldron"),
      Map.entry("cosmetica_jg8wl", "Modular SC"),
      Map.entry("cosmetica_kakfw", "Ravens"),
      Map.entry("cosmetica_qnqxw", "Held Pistol"),
      Map.entry("cosmetica_t9est", "Goose"),
      Map.entry("cosmetica_uosdg", "Side Cape with Pauldron"),
      Map.entry("cosmetica_i72t6", "Ninja Deegan Cat"),
      Map.entry("cosmetica_eagqm", "Memorial Cat"),
      Map.entry("cosmetica_7nqwb", "Swag Glasses"),
      Map.entry("cosmetica_hnmbf", "Companion Cat"),
      Map.entry("cosmetica_5pkcc", "Black and White Demon Crystal"),
      Map.entry("cosmetica_violb", "Red Devil Horns"),
      Map.entry("cosmetica_i61m2", "RPG Armband"),
      Map.entry("cosmetica_a2rgs", "Ushanka"),
      Map.entry("cosmetica_zsjag", "Red Pauldron (Slim)"),
      Map.entry("cosmetica_wqhua", "Pink Cat Ears"),
      Map.entry("cosmetica_i7vgw", "Adaptation"),
      Map.entry("cosmetica_6hunc", "Cat Hat V2"),
      Map.entry("cosmetica_vlpfj", "Cat Tail"),
      Map.entry("cosmetica_ggo8l", "Grey Wings"),
      Map.entry("cosmetica_fmv7o", "Naruto Truth-Seeking Orbs"),
      Map.entry("cosmetica_72bma", "Skeleton Friend"),
      Map.entry("cosmetica_wj5ak", "Dragon Wings (Recolored)"),
      Map.entry("cosmetica_2er7g", "Redstone Axolotl"),
      Map.entry("cosmetica_b9wuk", "Blood Dragon Wings"),
      Map.entry("cosmetica_6qyoe", "Bee Buddy"),
      Map.entry("cosmetica_m9xa4", "Medium Sculk Shoulder"),
      Map.entry("cosmetica_6joga", "Duk"),
      Map.entry("cosmetica_rjsz3", "Draco Wings and Tail"),
      Map.entry("cosmetica_ygenc", "Nalio Demon Horns"),
      Map.entry("cosmetica_hq50b", "Soul Cannon"),
      Map.entry("cosmetica_cgvdv", "Kirby Companion"),
      Map.entry("cosmetica_jzv8k", "Ender Dragon Tail"),
      Map.entry("cosmetica_u0clt", "Among Us Crewmouse"),
      Map.entry("cosmetica_4txyz", "Leg Chain"),
      Map.entry("cosmetica_jqa4q", "AK-47"),
      Map.entry("cosmetica_ha0xj", "Jellie Cat (Alternate)"),
      Map.entry("cosmetica_ynimg", "Tattered Wings"),
      Map.entry("cosmetica_aca1a", "ULTRAKILL V1 Wings"),
      Map.entry("cosmetica_y49be", "Arime Wings"),
      Map.entry("cosmetica_qz2rw", "Volcan Dragon Wings"),
      Map.entry("cosmetica_pkyz2", "Rat Hat"),
      Map.entry("cosmetica_wlvoo", "Command Block"),
      Map.entry("cosmetica_0srnh", "Black Wings"),
      Map.entry("cosmetica_fvzhj", "Black Hair Bow"),
      Map.entry("cosmetica_mknhp", "Blue Scythe"),
      Map.entry("cosmetica_xvwrd", "Baby Dragon"),
      Map.entry("cosmetica_ji1wc", "Yohji Yamamoto Dog"),
      Map.entry("cosmetica_k6k9i", "Amethyst Axolotl"),
      Map.entry("cosmetica_cp4xi", "Blue Axolotl"),
      Map.entry("cosmetica_esb9y", "Pink Axolotl"),
      Map.entry("cosmetica_nhmgy", "Held Katana"),
      Map.entry("cosmetica_1zr0g", "Pet Cat"),
      Map.entry("cosmetica_axclt", "Red Pauldron V2"),
      Map.entry("cosmetica_mtma3", "Fire Arm"),
      Map.entry("cosmetica_vpg2l", "Giant Pickaxe"),
      Map.entry("cosmetica_mbycr", "Food Barbarian Wings"),
      Map.entry("cosmetica_kmvsk", "Fire Dragon Wings"),
      Map.entry("cosmetica_apqmc", "Wizard Hat"),
      Map.entry("cosmetica_fa5xo", "Sans Buddy"),
      Map.entry("cosmetica_vemfw", "Hamon (JoJo)"),
      Map.entry("cosmetica_rhw9b", "Dragon Shoulder Buddy"),
      Map.entry("cosmetica_ufa6p", "Pointed Spellblade Hat"),
      Map.entry("cosmetica_kw6eq", "End Crystal Staff"),
      Map.entry("cosmetica_ndkw9", "Adviser999world Hat"),
      Map.entry("cosmetica_hpj59", "Optimus Gang Beanie"),
      Map.entry("cosmetica_kvyjy", "Blue and Gold Samurai Pauldron"),
      Map.entry("cosmetica_cvypl", "Straw Hat"),
      Map.entry("cosmetica_j65yg", "Mimic Book"),
      Map.entry("cosmetica_ptmyl", "BastiGHG Backpack"),
      Map.entry("cosmetica_lmqtb", "Crimson Dragon"),
      Map.entry("cosmetica_yscff", "Mini Human Lunar")
   );

   public static String title(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.strip()
         .replace('_', ' ')
         .replaceAll("\\s*\\(\\s*", " (")
         .replaceAll("\\s*\\)", ")")
         .replaceAll("\\s*\\[\\s*", " (")
         .replaceAll("\\s*\\]", ")")
         .replaceAll("\\s+", " ")
         .strip();
      if (var1.equals(var1.toUpperCase(Locale.ROOT)) && var1.indexOf(32) >= 0) {
         var1 = var1.toLowerCase(Locale.ROOT);
      }

      StringBuilder var2 = new StringBuilder(var1.length());
      byte var3 = 1;

      for (int var4 = 0; var4 < var1.length(); var4++) {
         char var5 = var1.charAt(var4);
         var2.append(var3 != 0 ? Character.toUpperCase(var5) : var5);
         var3 = (byte)(!Character.isWhitespace(var5) && var5 != '(' && var5 != '-' && var5 != '/' ? 0 : 1);
      }

      return var2.toString();
   }

   public static String accessory(String var0, String var1, String var2) {
      String var3 = LABELS.get(var0);
      if (var3 != null) {
         return var3;
      }

      if (var2 != null && !var2.isBlank() && var2.indexOf(65533) < 0 && !var2.equalsIgnoreCase(var0)) {
         return title(var2);
      }

      String var4 = var0.replaceFirst("^\\d+[_-]+", "");
      return var4.startsWith("cosmetica_") ? title(var1) + " (" + var4.substring("cosmetica_".length()) + ")" : title(var4);
   }

   private RecoveredUvClass() {
   }
}
