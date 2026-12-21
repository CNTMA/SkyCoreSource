package ru.skycore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class NamedEntryStore {
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private final Map<String, String> entries = new LinkedHashMap<>();
   private long revision;
   private Path file;

   public NamedEntryStore() {
   }

   public synchronized boolean add(String var1) {
      String var2 = var1 == null ? "" : var1.trim();
      if (var2.isEmpty()) {
         return false;
      }

      String var3 = var2.toLowerCase(Locale.ROOT);
      if (this.entries.containsKey(var3)) {
         return false;
      }

      this.entries.put(var3, var2);
      this.revision++;
      this.save();
      return true;
   }

   public synchronized void set(String var1, String var2) {
      if (var1 != null && !var1.isBlank()) {
         this.entries.put(var1.trim().toLowerCase(Locale.ROOT), var2 == null ? var1.trim() : var2.trim());
         this.revision++;
         this.save();
      }
   }

   public synchronized boolean contains(String var1) {
      return var1 != null && this.entries.containsKey(var1.toLowerCase(Locale.ROOT));
   }

   public synchronized boolean remove(String var1) {
      if (var1 == null) {
         return false;
      }

      int var2 = this.entries.remove(var1.toLowerCase(Locale.ROOT)) != null ? 1 : 0;
      if (var2 != 0) {
         this.revision++;
         this.save();
      }

      return var2 != 0;
   }

   public synchronized long revision() {
      return this.revision;
   }

   public synchronized String getDisplay(String var1) {
      return var1 == null ? null : this.entries.get(var1.toLowerCase(Locale.ROOT));
   }

   private void save() {
      if (this.file != null) {
         try {
            Files.createDirectories(this.file.getParent());
            JsonArray var1 = new JsonArray();

            for (Entry var3 : this.entries.entrySet()) {
               if (((String)var3.getKey()).equalsIgnoreCase((String)var3.getValue())) {
                  var1.add((String)var3.getValue());
               } else {
                  JsonObject var4 = new JsonObject();
                  var4.addProperty("name", ((String)var3.getValue()).contains(" ") ? (String)var3.getKey() : (String)var3.getValue());
                  var4.addProperty("name", (String)var3.getKey());
                  var4.addProperty("display", (String)var3.getValue());
                  var1.add(var4);
               }
            }

            var1 = new JsonArray();

            for (Entry var11 : this.entries.entrySet()) {
               JsonObject var12 = new JsonObject();
               var12.addProperty("name", (String)var11.getKey());
               var12.addProperty("display", (String)var11.getValue());
               var1.add(var12);
            }

            Files.writeString(this.file, this.gson.toJson(var1));
         } catch (Exception var5) {
         }
      }
   }

   public synchronized Collection<String> getItems() {
      return List.copyOf(this.entries.values());
   }

   public synchronized Map<String, String> getEntries() {
      return Map.copyOf(this.entries);
   }

   private void load() {
      if (this.file != null && Files.isRegularFile(this.file)) {
         try {
            JsonArray var1 = JsonParser.parseString(Files.readString(this.file)).getAsJsonArray();
            this.entries.clear();
            this.revision++;

            for (JsonElement var3 : var1) {
               if (var3.isJsonPrimitive()) {
                  this.add(var3.getAsString());
               } else if (var3.isJsonObject()) {
                  String var4 = var3.getAsJsonObject().has("name") ? var3.getAsJsonObject().get("name").getAsString() : null;
                  String var5 = var3.getAsJsonObject().has("display") ? var3.getAsJsonObject().get("display").getAsString() : var4;
                  if (var4 != null) {
                     this.set(var4, var5);
                  }
               }
            }
         } catch (Exception var6) {
         }
      }
   }

   public void initialize(Path var1) {
      this.file = var1;
      this.load();
   }

   public synchronized void clear() {
      this.entries.clear();
      this.revision++;
      this.save();
   }
}
