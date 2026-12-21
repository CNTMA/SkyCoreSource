package ru.skycore.recovered;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class RecoveredUeClass {
   public static final RecoveredUeClass INSTANCE = new RecoveredUeClass();
   private final Map<String, String> friends;
   private long revision;
   private Path file;
   private boolean initialized;
   private final Map<String, LocalDateTime> addedTimes;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

   public synchronized boolean remove(String var1) {
      if (var1 == null) {
         return false;
      }

      int var2 = this.friends.remove(normalize(var1)) != null ? 1 : 0;
      if (var2 != 0) {
         this.addedTimes.remove(normalize(var1));
         this.revision++;
         this.save();
      }

      return var2 != 0;
   }

   public static boolean isValidName(String var0) {
      return var0 != null && var0.matches("[A-Za-z0-9_]{1,16}");
   }

   public synchronized List<String> getFriendDescriptions() {
      return this.friends.entrySet().stream().map(var1 -> var1.getValue() + " (" + this.addedTimes.get(var1.getKey()) + ")").toList();
   }

   public synchronized boolean add(String var1) {
      String var2 = sanitize(var1);
      if (!isValidName(var2)) {
         return false;
      }

      String var3 = normalize(var2);
      if (this.friends.containsKey(var3)) {
         return false;
      }

      this.friends.put(var3, var2);
      this.addedTimes.put(var3, LocalDateTime.now());
      this.revision++;
      this.save();
      return true;
   }

   public synchronized Collection<String> getFriends() {
      return List.copyOf(this.friends.values());
   }

   private static String normalize(String var0) {
      return var0.trim().toLowerCase(Locale.ROOT);
   }

   private RecoveredUeClass() {
      this.friends = new LinkedHashMap<>();
      this.addedTimes = new LinkedHashMap<>();
   }

   private void load() {
      if (this.file != null && Files.isRegularFile(this.file)) {
         try {
            JsonObject var1 = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            JsonElement var2 = var1.get("friends");
            if (var2 == null || !var2.isJsonArray()) {
               return;
            }

            for (JsonElement var4 : var2.getAsJsonArray()) {
               JsonElement var5 = var4.isJsonObject() ? var4.getAsJsonObject().get("name") : var4;
               if (var5 != null && var5.isJsonPrimitive() && var5.getAsJsonPrimitive().isString()) {
                  String var6 = sanitize(var5.getAsString());
                  if (isValidName(var6)) {
                     this.friends.putIfAbsent(normalize(var6), var6);
                     LocalDateTime var7 = LocalDateTime.now();
                     if (var4.isJsonObject() && var4.getAsJsonObject().has("addedTime")) {
                        try {
                           var7 = LocalDateTime.parse(var4.getAsJsonObject().get("addedTime").getAsString());
                        } catch (RuntimeException var9) {
                        }
                     }

                     this.addedTimes.putIfAbsent(normalize(var6), var7);
                  }
               }
            }

            this.revision++;
         } catch (Exception var10) {
         }
      }
   }

   private static String sanitize(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      return var1.isEmpty() ? null : var1;
   }

   public synchronized boolean clear() {
      if (this.friends.isEmpty()) {
         return false;
      }

      this.friends.clear();
      this.addedTimes.clear();
      this.revision++;
      this.save();
      return true;
   }

   public synchronized void initialize(Path var1) {
      if (!this.initialized) {
         this.file = var1;
         this.load();
         this.initialized = true;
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

            for (String var4 : this.friends.values()) {
               JsonObject var5 = new JsonObject();
               var5.addProperty("name", var4);
               var5.addProperty("addedTime", this.addedTimes.get(normalize(var4)).toString());
               var2.add(var5);
            }

            JsonObject var10 = new JsonObject();
            var10.add("friends", var2);
            Files.writeString(this.file, this.gson.toJson(var10));
         } catch (Exception var6) {
         }
      }
   }

   public synchronized long revision() {
      return this.revision;
   }

   public synchronized boolean isFriend(String var1) {
      return var1 != null && this.friends.containsKey(normalize(var1));
   }
}
