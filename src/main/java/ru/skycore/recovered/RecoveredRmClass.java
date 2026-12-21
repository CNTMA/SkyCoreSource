package ru.skycore.recovered;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.SignatureState;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.properties.Property;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map.Entry;

public final class RecoveredRmClass {
   private static final Gson GSON = new Gson();

   private RecoveredRmClass() {
   }

   private static boolean isTextureHash(String var0) {
      if (var0 != null && var0.length() >= 32 && var0.length() <= 128) {
         for (int var1 = 0; var1 < var0.length(); var1++) {
            char var2 = var0.charAt(var1);
            int var3 = var2 >= '0' && var2 <= '9' || var2 >= 'a' && var2 <= 'f' || var2 >= 'A' && var2 <= 'F' ? 1 : 0;
            if (var3 == 0) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static MinecraftProfileTextures fromRawJson(String var0) {
      try {
         JsonObject var1 = (JsonObject)GSON.fromJson(var0, JsonObject.class);
         if (var1 == null) {
            return MinecraftProfileTextures.EMPTY;
         }

         JsonObject var2 = null;
         if (var1.has("textures") && var1.get("textures").isJsonObject()) {
            var2 = var1.getAsJsonObject("textures");
         }

         if (var2 == null) {
            return MinecraftProfileTextures.EMPTY;
         }

         MinecraftProfileTexture var3 = readTexture(var2, "SKIN", "skin");
         return var3 == null
            ? MinecraftProfileTextures.EMPTY
            : new MinecraftProfileTextures(var3, readTexture(var2, "CAPE", "cape"), readTexture(var2, "ELYTRA", "elytra"), SignatureState.UNSIGNED);
      } catch (Exception var7) {
         return MinecraftProfileTextures.EMPTY;
      }
   }

   public static MinecraftProfileTextures unpack(Property var0) {
      if (var0 == null) {
         return MinecraftProfileTextures.EMPTY;
      }

      Property var1 = RecoveredRlClass.fixPropertyKeepSignature(var0);
      String var2 = var1 != null ? var1.value() : var0.value();
      if (var2 != null && !var2.isBlank()) {
         try {
            byte[] var3 = RecoveredRlClass.decodeBase64(var2);
            return var3 == null ? fromRawJson(var2.trim()) : fromRawJson(new String(var3, StandardCharsets.UTF_8));
         } catch (Exception var7) {
            return MinecraftProfileTextures.EMPTY;
         }
      } else {
         return MinecraftProfileTextures.EMPTY;
      }
   }

   private static MinecraftProfileTexture readTexture(JsonObject var0, String... var1) {
      JsonObject var2 = null;

      for (String var6 : var1) {
         if (var0.has(var6) && var0.get(var6).isJsonObject()) {
            var2 = var0.getAsJsonObject(var6);
            break;
         }
      }

      if (var2 == null) {
         return null;
      }

      String var12 = null;
      if (var2.has("url") && var2.get("url").isJsonPrimitive()) {
         var12 = var2.get("url").getAsString();
      } else if (var2.has("URL") && var2.get("URL").isJsonPrimitive()) {
         var12 = var2.get("URL").getAsString();
      }

      if (var12 != null && !var12.isBlank()) {
         var12 = var12.trim().replace("\\/", "/");
         String var14 = var12.toLowerCase(Locale.ROOT);
         if (!var14.startsWith("http://") && !var14.startsWith("https://")) {
            if (!isTextureHash(var12)) {
               return null;
            }

            var12 = "https://textures.minecraft.net/texture/" + var12;
         }

         HashMap var15 = null;
         if (var2.has("metadata") && var2.get("metadata").isJsonObject()) {
            var15 = new HashMap();
            JsonObject var16 = var2.getAsJsonObject("metadata");

            for (Entry var8 : var16.entrySet()) {
               if (((JsonElement)var8.getValue()).isJsonPrimitive()) {
                  var15.put((String)var8.getKey(), ((JsonElement)var8.getValue()).getAsString());
               }
            }
         }

         return new MinecraftProfileTexture(var12, var15);
      } else {
         return null;
      }
   }
}
