package ru.skycore.recovered;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class RecoveredQyClass {
   private static int[] range(JsonElement var0) {
      if (var0 == null) {
         return null;
      }

      try {
         int var1;
         int var2;
         if (var0.isJsonPrimitive() && var0.getAsJsonPrimitive().isNumber()) {
            var1 = var2 = var0.getAsInt();
         } else if (var0.isJsonArray() && var0.getAsJsonArray().size() == 2) {
            var1 = var0.getAsJsonArray().get(0).getAsInt();
            var2 = var0.getAsJsonArray().get(1).getAsInt();
         } else {
            if (!var0.isJsonObject()) {
               return null;
            }

            var1 = var0.getAsJsonObject().get("min_inclusive").getAsInt();
            var2 = var0.getAsJsonObject().get("max_inclusive").getAsInt();
         }

         return var1 >= 0 && var1 <= var2 ? new int[]{var1, var2} : null;
      } catch (RuntimeException var6) {
         return null;
      }
   }

   public static void normalize(JsonObject var0) {
      if (var0.has("overlays") && var0.get("overlays").isJsonObject()) {
         JsonElement var1 = var0.getAsJsonObject("overlays").get("entries");
         if (var1 != null && var1.isJsonArray()) {
            JsonArray var2 = var1.getAsJsonArray();
            byte var3 = 0;

            for (JsonElement var5 : var2) {
               if (var5.isJsonObject()) {
                  JsonObject var6 = var5.getAsJsonObject();
                  int[] var7 = range(var6.get("formats"));
                  if (var7 != null && var7[0] <= 64) {
                     var3 = 1;
                  }
               }
            }

            for (JsonElement var12 : var2) {
               if (var12.isJsonObject()) {
                  JsonObject var13 = var12.getAsJsonObject();
                  if (!var13.has("min_format") && !var13.has("max_format")) {
                     int[] var14 = range(var13.get("formats"));
                     if (var14 != null && var14[1] > 64) {
                        var13.addProperty("min_format", var14[0]);
                        var13.addProperty("max_format", var14[1]);
                        if (var3 == 0) {
                           var13.remove("formats");
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private RecoveredQyClass() {
   }
}
