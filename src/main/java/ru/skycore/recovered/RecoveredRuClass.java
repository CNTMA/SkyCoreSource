package ru.skycore.recovered;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import ru.skycore.mixin.MinecraftMixin_s;

public final class RecoveredRuClass {
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private String selected;
   private Path file;
   private final Set<String> microsoftNames;
   public static final RecoveredRuClass INSTANCE = new RecoveredRuClass();
   private final Map<String, String> alts = new LinkedHashMap<>();
   private static final String[] NICK_FIRST_WORDS = new String[]{
      "Silver",
      "Shadow",
      "Frost",
      "Sunny",
      "Lucky",
      "Bright",
      "Silent",
      "Golden",
      "Swift",
      "Misty",
      "Wild",
      "Brave",
      "Crimson",
      "Cloud",
      "Winter",
      "Pixel",
      "Cosmic",
      "River",
      "Stone",
      "Storm",
      "Blue",
      "Night",
      "Green",
      "Retro",
      "Moon",
      "Amber",
      "Frozen",
      "Magic",
      "Quiet",
      "Rapid",
      "Forest",
      "Royal",
      "Little",
      "Noble"
   };
   private boolean initialized;
   private final Map<String, RecoveredRwClass.Account> microsoftSessions = new LinkedHashMap<>();
   private static final String[] NICK_SECOND_WORDS = new String[]{
      "Wolf",
      "Fox",
      "Eagle",
      "Tiger",
      "Panda",
      "Knight",
      "Raven",
      "Star",
      "Stone",
      "Bear",
      "Flame",
      "Cloud",
      "Falcon",
      "Storm",
      "Leaf",
      "Crown",
      "Moon",
      "Pixel",
      "Hawk",
      "Dragon",
      "Otter",
      "Comet",
      "Maple",
      "Dawn",
      "Moss",
      "Frost",
      "River",
      "Lion",
      "Robin",
      "Shark",
      "Owl",
      "Pine",
      "Sun",
      "Snow"
   };

   public synchronized void ensureSession() {
      if (this.selected != null) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null && var1.getUser() != null) {
            if (!this.selected.equalsIgnoreCase(var1.getUser().getName())) {
               this.applySelectedSession();
            }
         } else {
            this.applySelectedSession();
         }
      }
   }

   public synchronized void initialize(Path var1) {
      if (!this.initialized) {
         this.file = var1;
         this.load();
         this.initialized = true;
         if (this.selected != null) {
            this.applySelectedSession();
         } else {
            this.syncSelectedWithSession();
         }
      }
   }

   private void syncSelectedWithSession() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null && var1.getUser() != null) {
         String var2 = sanitize(var1.getUser().getName());
         if (isValidName(var2)) {
            String var3 = normalize(var2);
            if (this.alts.containsKey(var3)) {
               this.selected = this.alts.get(var3);
            } else if (this.selected == null && !this.alts.isEmpty()) {
               this.selected = this.alts.values().iterator().next();
            }
         }
      }
   }

   public synchronized List<String> alts() {
      return List.copyOf(this.alts.values());
   }

   public synchronized boolean isMicrosoft(String var1) {
      return var1 != null && this.microsoftNames.contains(normalize(var1));
   }

   public synchronized boolean remove(String var1) {
      if (var1 == null) {
         return false;
      }

      String var2 = normalize(var1);
      String var3 = this.alts.remove(var2);
      if (var3 == null) {
         return false;
      }

      if (this.selected != null && normalize(this.selected).equals(var2)) {
         this.selected = this.alts.isEmpty() ? null : this.alts.values().iterator().next();
         if (this.selected != null) {
            this.applySelectedSession();
         }
      }

      this.microsoftNames.remove(var2);
      this.microsoftSessions.remove(var2);
      this.save();
      return true;
   }

   public synchronized String selected() {
      return this.selected;
   }

   private void load() {
      if (this.file != null && Files.isRegularFile(this.file)) {
         try {
            JsonObject var1 = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            JsonElement var2 = var1.get("alts");
            if (var2 != null && var2.isJsonArray()) {
               for (JsonElement var4 : var2.getAsJsonArray()) {
                  if (var4.isJsonPrimitive() && var4.getAsJsonPrimitive().isString()) {
                     String var5 = sanitize(var4.getAsString());
                     if (isValidName(var5)) {
                        this.alts.putIfAbsent(normalize(var5), var5);
                     }
                  }
               }
            }

            if (var1.has("microsoft") && var1.get("microsoft").isJsonArray()) {
               for (JsonElement var13 : var1.getAsJsonArray("microsoft")) {
                  if (var13.isJsonPrimitive() && var13.getAsJsonPrimitive().isString()) {
                     String var15 = sanitize(var13.getAsString());
                     if (isValidName(var15) && this.alts.containsKey(normalize(var15))) {
                        this.microsoftNames.add(normalize(var15));
                     }
                  }
               }
            }

            if (var1.has("selected") && var1.get("selected").isJsonPrimitive()) {
               String var11 = sanitize(var1.get("selected").getAsString());
               if (isValidName(var11) && this.alts.containsKey(normalize(var11))) {
                  this.selected = this.alts.get(normalize(var11));
               }
            }

            for (String var14 : new ArrayList<>(this.alts.values())) {
               RecoveredRvClass.prefetch(var14);
            }
         } catch (Exception var6) {
         }
      }
   }

   public static void applySession(String var0) {
      String var1 = sanitize(var0);
      if (isValidName(var1)) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null) {
            User var3 = new User(var1, offlineUuid(var1), "", Optional.empty(), Optional.empty());
            ((MinecraftMixin_s)var2).skycore$setUser(var3);
         }
      }
   }

   private void save() {
      if (this.file != null) {
         try {
            Path var1 = this.file.getParent();
            if (var1 != null) {
               Files.createDirectories(var1);
            }

            JsonArray var2 = new JsonArray();

            for (String var4 : this.alts.values()) {
               var2.add(var4);
            }

            JsonObject var11 = new JsonObject();
            var11.add("alts", var2);
            JsonArray var12 = new JsonArray();

            for (String var6 : this.microsoftNames) {
               if (this.alts.containsKey(var6)) {
                  var12.add(this.alts.get(var6));
               }
            }

            var11.add("microsoft", var12);
            if (this.selected != null) {
               var11.addProperty("selected", this.selected);
            }

            Files.writeString(this.file, this.gson.toJson(var11));
         } catch (Exception var7) {
         }
      }
   }

   public synchronized boolean select(String var1) {
      String var2 = sanitize(var1);
      if (!isValidName(var2) || !this.alts.containsKey(normalize(var2))) {
         return false;
      }

      if (this.microsoftNames.contains(normalize(var2)) && !this.microsoftSessions.containsKey(normalize(var2))) {
         return false;
      }

      this.selected = this.alts.get(normalize(var2));
      this.save();
      this.applySelectedSession();
      return true;
   }

   public synchronized String randomNickname() {
      ThreadLocalRandom var1 = ThreadLocalRandom.current();

      for (int var2 = 0; var2 < 100; var2++) {
         String var3 = NICK_FIRST_WORDS[var1.nextInt(NICK_FIRST_WORDS.length)];
         String var4 = NICK_SECOND_WORDS[var1.nextInt(NICK_SECOND_WORDS.length)];
         if (!var3.equalsIgnoreCase(var4)) {
            String var5 = switch (var1.nextInt(10)) {
               case 0 -> "The";
               case 1 -> "Its";
               case 2 -> "Mr";
               case 3 -> "x";
               default -> "";
            };
            String var6 = Integer.toString(var1.nextInt(10, 1000));
            String var7 = var5 + var3 + var4;
            if (var7.length() + var6.length() > 14) {
               var7 = var5 + var4;
            }

            if (var7.length() + var6.length() > 14) {
               var7 = var4;
            }

            String var8 = var7 + var6;
            if (var8.length() <= 14 && isValidName(var8) && !this.alts.containsKey(normalize(var8))) {
               return var8;
            }
         }
      }

      String var12;
      do {
         var12 = "SilverFox" + var1.nextInt(10000, 100000);
      } while (this.alts.containsKey(normalize(var12)));

      return var12;
   }

   private void applySelectedSession() {
      if (this.selected != null) {
         RecoveredRwClass.Account var1 = this.microsoftSessions.get(normalize(this.selected));
         if (var1 != null) {
            Minecraft var2 = Minecraft.getInstance();
            if (var2 != null) {
               ((MinecraftMixin_s)var2).skycore$setUser(new User(var1.name(), var1.id(), var1.minecraftToken(), Optional.empty(), Optional.empty()));
            }
         } else if (!this.microsoftNames.contains(normalize(this.selected))) {
            applySession(this.selected);
         }
      }
   }

   private static String normalize(String var0) {
      return var0.trim().toLowerCase(Locale.ROOT);
   }

   private RecoveredRuClass() {
      this.microsoftNames = new HashSet<>();
   }

   private static String sanitize(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      return var1.isEmpty() ? null : var1;
   }

   public static UUID offlineUuid(String var0) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0).getBytes(StandardCharsets.UTF_8));
   }

   public synchronized boolean add(String var1) {
      String var2 = sanitize(var1);
      if (!isValidName(var2)) {
         return false;
      }

      String var3 = normalize(var2);
      if (this.alts.containsKey(var3)) {
         return false;
      }

      this.alts.put(var3, var2);
      this.save();
      RecoveredRvClass.prefetch(var2);
      return true;
   }

   public static boolean isValidName(String var0) {
      return var0 != null && var0.matches("[A-Za-z0-9_]{1,16}");
   }

   public synchronized void addMicrosoft(RecoveredRwClass.Account var1) {
      if (isValidName(var1.name())) {
         String var2 = normalize(var1.name());
         this.alts.put(var2, var1.name());
         this.microsoftNames.add(var2);
         this.microsoftSessions.put(var2, var1);
         this.selected = var1.name();
         this.save();
         this.applySelectedSession();
         RecoveredRvClass.prefetch(var1.name());
      }
   }
}
