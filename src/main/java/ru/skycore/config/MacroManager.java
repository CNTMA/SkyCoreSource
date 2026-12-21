package ru.skycore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class MacroManager {
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private boolean initialized;
   private final List<MacroManager.Macro> macros = new ArrayList<>();
   private Path file;

   public MacroManager() {
   }

   public synchronized boolean removeMacro(String var1) {
      if (var1 == null) {
         return false;
      }

      boolean var2 = this.macros.removeIf(var1xx -> var1xx.name().equalsIgnoreCase(var1.trim()));
      if (var2) {
         this.save();
      }

      return var2;
   }

   public synchronized List<MacroManager.Macro> getMacros() {
      return List.copyOf(this.macros);
   }

   public synchronized void clear() {
      if (!this.macros.isEmpty()) {
         this.macros.clear();
         this.save();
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

            for (MacroManager.Macro var4 : this.macros) {
               JsonObject var5 = new JsonObject();
               var5.addProperty("name", var4.name());
               var5.addProperty("key", var4.keyCode());
               var5.addProperty("cmd", var4.text());
               var2.add(var5);
            }

            JsonObject var10 = new JsonObject();
            var10.add("macros", var2);
            Files.writeString(this.file, this.gson.toJson(var10));
         } catch (Exception var6) {
         }
      }
   }

   public synchronized void initialize(Path var1) {
      if (!this.initialized) {
         this.file = var1;
         this.load();
         this.initialized = true;
      }
   }

   private void load() {
      if (this.file != null && Files.isRegularFile(this.file)) {
         try {
            JsonObject var1 = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            JsonElement var2 = var1.get("macros");
            if (var2 == null || !var2.isJsonArray()) {
               return;
            }

            this.macros.clear();

            for (JsonElement var4 : var2.getAsJsonArray()) {
               if (var4.isJsonObject()) {
                  JsonObject var5 = var4.getAsJsonObject();
                  if (var5.has("name") && var5.has("key") && var5.has("cmd")) {
                     try {
                        this.macros.add(new MacroManager.Macro(var5.get("name").getAsString(), var5.get("key").getAsInt(), var5.get("cmd").getAsString()));
                     } catch (Exception var7) {
                     }
                  }
               }
            }
         } catch (Exception var8) {
         }
      }
   }

   public synchronized void addMacro(String var1, int var2, String var3) {
      if (var1 != null && var3 != null) {
         String var4 = var1.trim();
         this.macros.removeIf(var1x -> var1x.name().equalsIgnoreCase(var4));
         this.macros.add(new MacroManager.Macro(var4, var2, var3));
         this.save();
      }
   }

   public record Macro(String name, int keyCode, String text) {
      public Macro {
      }
   }
}
