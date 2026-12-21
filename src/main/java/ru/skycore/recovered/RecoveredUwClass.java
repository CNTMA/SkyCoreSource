package ru.skycore.recovered;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.render.CosmeticsModule;

public final class RecoveredUwClass {
   public static final String BACKPACKS = "backpacks";
   private volatile List<RecoveredUwClass.SwordEntry> swords;
   public static final String ARMS = "arms";
   public static final String PETS = "pets";
   public static final String LEGS = "legs";
   public static final String SWORDS = "swords";
   public static final String HEAD = "head";
   private volatile List<RecoveredUwClass.Entry> entries;
   public static final String WINGS = "wings";
   public static final String ACCESSORIES = "accessories";
   private final ModuleRegistry modules;

   private static List<RecoveredUwClass.SwordEntry> loadSwords() {
      ArrayList var0 = new ArrayList();
      Minecraft var1 = Minecraft.getInstance();
      Identifier var2 = Identifier.parse("skycore:item_replacer/sword/catalog.json");

      try {
         Resource var3 = (Resource)var1.getResourceManager().getResource(var2).orElseThrow();

         try (InputStreamReader var4 = new InputStreamReader(var3.open(), StandardCharsets.UTF_8)) {
            JsonObject var5 = JsonParser.parseReader(var4).getAsJsonObject();

            for (JsonElement var7 : var5.getAsJsonArray("items")) {
               JsonObject var8 = var7.getAsJsonObject();
               String var9 = str(var8, "name", "");
               String var10 = str(var8, "model", "");
               String var11 = str(var8, "texture", "");
               if (var11.startsWith("item/")) {
                  var11 = var11.substring(5);
               }

               if (!var9.isBlank() && !var11.isBlank()) {
                  var0.add(new RecoveredUwClass.SwordEntry(var9, var10, Identifier.parse("skycore:textures/item_replacer/sword/" + var11 + ".png")));
               }
            }
         }
      } catch (Exception var14) {
      }

      return List.copyOf(var0);
   }

   private static String str(JsonObject var0, String var1, String var2) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : var2;
   }

   public boolean enabled() {
      CosmeticsModule var1 = this.module();
      return var1 != null && var1.isEnabled();
   }

   private synchronized void ensureLoaded() {
      if (this.entries == null || this.swords == null) {
         this.entries = loadCosmetics();
         this.swords = loadSwords();
      }
   }

   private static String clean(String var0, String var1) {
      return var0 != null && !var0.isBlank() && var0.indexOf(65533) < 0 ? var0 : humanize(var1);
   }

   private static boolean matchesNav(String var0, String var1) {
      if ("accessories".equals(var1)) {
         return true;
      } else if ("head".equals(var1)) {
         return "hats".equals(var0) || "masks".equals(var0);
      } else if ("arms".equals(var1)) {
         return "left_arm".equals(var0) || "right_arm".equals(var0);
      } else {
         return "legs".equals(var1) ? "left_leg".equals(var0) || "right_leg".equals(var0) : var1 != null && var1.equals(var0);
      }
   }

   private static String humanize(String var0) {
      String var1 = var0.replace('_', ' ').replace('-', ' ').trim();
      return var1.isEmpty() ? var0 : Character.toUpperCase(var1.charAt(0)) + var1.substring(1);
   }

   private static int categoryOrder(String var0) {
      return switch (var0) {
         case "hats" -> 0;
         case "wings" -> 1;
         case "backpacks" -> 2;
         case "masks" -> 3;
         case "left_arm", "right_arm" -> 4;
         case "left_leg", "right_leg" -> 5;
         case "pets" -> 6;
         default -> 7;
      };
   }

   public RecoveredUwClass(ModuleRegistry var1) {
      this.modules = var1;
   }

   public void selectSword(RecoveredUwClass.SwordEntry var1) {
      CosmeticsModule var2 = this.module();
      if (var2 != null && var1 != null) {
         var2.selectSword(this.isSwordSelected(var1) ? "" : var1.name(), this.isSwordSelected(var1) ? "" : var1.model());
         if (!var2.isEnabled()) {
            var2.setEnabled(true);
         }
      }
   }

   public void select(RecoveredUwClass.Entry var1) {
      CosmeticsModule var2 = this.module();
      if (var2 != null && var1 != null) {
         if (this.isSelected(var1)) {
            var2.select(var1.category(), "");
         } else {
            var2.select(var1.category(), var1.id());
            if (!var2.isEnabled()) {
               var2.setEnabled(true);
            }
         }
      }
   }

   private CosmeticsModule module() {
      return this.modules.get(CosmeticsModule.class).orElse(null);
   }

   public List<RecoveredUwClass.SwordEntry> swords(String var1) {
      this.ensureLoaded();
      String var2 = var1 == null ? "" : var1.trim().toLowerCase(Locale.ROOT);
      return this.swords
         .stream()
         .filter(var1x -> var2.isEmpty() || var1x.name().toLowerCase(Locale.ROOT).contains(var2) || var1x.displayName().toLowerCase(Locale.ROOT).contains(var2))
         .toList();
   }

   private static List<RecoveredUwClass.Entry> loadCosmetics() {
      ArrayList var0 = new ArrayList();
      Minecraft.getInstance();
      loadCosmeticsCatalog(var0, Identifier.parse("skycore:cosmetics_port/catalog.json"));
      loadCosmeticsCatalog(var0, Identifier.parse("skycore:cosmetica_api/catalog.json"));
      var0.sort(
         Comparator.<RecoveredUwClass.Entry>comparingInt(var0x -> categoryOrder(var0x.category()))
            .thenComparing(RecoveredUwClass.Entry::name, String.CASE_INSENSITIVE_ORDER)
      );
      HashMap<String, Integer> var2 = new HashMap<>();
      HashMap<String, Integer> var3 = new HashMap<>();

      for (Object recoveredElement166 : var0) {
         RecoveredUwClass.Entry var5 = (RecoveredUwClass.Entry)recoveredElement166;
         var2.merge(var5.category() + ":" + var5.name().toLowerCase(Locale.ROOT), 1, Integer::sum);
      }

      ArrayList var13 = new ArrayList(var0.size());

      for (Object recoveredElement172 : var0) {
         RecoveredUwClass.Entry var6 = (RecoveredUwClass.Entry)recoveredElement172;
         String var7 = var6.category() + ":" + var6.name().toLowerCase(Locale.ROOT);
         int var8 = var3.merge(var7, 1, Integer::sum);
         String var9 = var2.get(var7) > 1 ? var6.name() + " (" + var8 + ")" : var6.name();
         var13.add(new RecoveredUwClass.Entry(var6.id(), var6.category(), var6.path(), var9, var6.texture(), var6.geometry(), var6.meta()));
      }

      return List.copyOf(var13);
   }

   public RecoveredUwClass.Entry selectedForNav(String var1) {
      this.ensureLoaded();
      CosmeticsModule var2 = this.module();
      if (var2 == null) {
         return null;
      }

      for (RecoveredUwClass.Entry var4 : this.entries) {
         if (matchesNav(var4.category(), var1) && var4.id().equalsIgnoreCase(var2.selected(var4.category()))) {
            return var4;
         }
      }

      return null;
   }

   public boolean isSwordSelected(RecoveredUwClass.SwordEntry var1) {
      CosmeticsModule var2 = this.module();
      return var2 != null && var1 != null && var1.name().equalsIgnoreCase(var2.selectedSword());
   }

   public List<RecoveredUwClass.Entry> entries(String var1, String var2) {
      this.ensureLoaded();
      String var3 = var2 == null ? "" : var2.trim().toLowerCase(Locale.ROOT);
      return this.entries
         .stream()
         .filter(var1xx -> matchesNav(var1xx.category(), var1))
         .filter(
            var1x -> var3.isEmpty()
               || var1x.name().toLowerCase(Locale.ROOT).contains(var3)
               || var1x.displayName().toLowerCase(Locale.ROOT).contains(var3)
               || var1x.id().toLowerCase(Locale.ROOT).contains(var3)
         )
         .toList();
   }

   public boolean hasSwordCosmetics() {
      this.ensureLoaded();
      return !this.swords.isEmpty();
   }

   private static void loadCosmeticsCatalog(List<RecoveredUwClass.Entry> var0, Identifier var1) {
      Minecraft var2 = Minecraft.getInstance();

      try {
         Resource var3 = (Resource)var2.getResourceManager().getResource(var1).orElseThrow();

         try (InputStreamReader var4 = new InputStreamReader(var3.open(), StandardCharsets.UTF_8)) {
            JsonObject var5 = JsonParser.parseReader(var4).getAsJsonObject();

            for (JsonElement var7 : var5.getAsJsonArray("items")) {
               JsonObject var8 = var7.getAsJsonObject();
               String var9 = str(var8, "id", "");
               String var10 = str(var8, "category", "");
               String var11 = str(var8, "path", var10 + "/" + var9);
               String var12 = str(var8, "display_name_en", str(var8, "display_name", var9));
               if (!var9.isBlank() && !var11.isBlank()) {
                  String var13 = var11.startsWith("cosmetica_api/") ? var11 : "cosmetics_port/" + var11;
                  Identifier var14 = Identifier.parse("skycore:" + var13 + "/texture.png");
                  Identifier var15 = Identifier.parse("skycore:" + var13 + "/geometry.json");
                  Identifier var16 = Identifier.parse("skycore:" + var13 + "/meta.json");
                  var0.add(
                     new RecoveredUwClass.Entry(
                        var9, var10.toLowerCase(Locale.ROOT), var11, RecoveredUvClass.accessory(var9, var10, var12), var14, var15, var16
                     )
                  );
               }
            }
         }
      } catch (Exception var22) {
         if (!var1.getPath().startsWith("cosmetica_api/")) {
         }
      }
   }

   public boolean isSelected(RecoveredUwClass.Entry var1) {
      CosmeticsModule var2 = this.module();
      return var2 != null && var1 != null && var1.id().equalsIgnoreCase(var2.selected(var1.category()));
   }

   public List<RecoveredUwClass.Entry> accessories(String var1) {
      this.ensureLoaded();
      String var2 = var1 == null ? "" : var1.trim().toLowerCase(Locale.ROOT);
      return this.entries
         .stream()
         .filter(
            var1x -> var2.isEmpty()
               || var1x.name().toLowerCase(Locale.ROOT).contains(var2)
               || var1x.displayName().toLowerCase(Locale.ROOT).contains(var2)
               || var1x.id().toLowerCase(Locale.ROOT).contains(var2)
         )
         .toList();
   }

   public record Entry(String id, String category, String path, String name, Identifier texture, Identifier geometry, Identifier meta) {
      public Entry {
      }

      public String displayName() {
         return RecoveredUuClass.text(this.name);
      }
   }

   public record SwordEntry(String name, String model, Identifier texture) {
      public SwordEntry {
      }

      public String displayName() {
         return RecoveredUuClass.text(RecoveredUvClass.title(this.name));
      }
   }
}
