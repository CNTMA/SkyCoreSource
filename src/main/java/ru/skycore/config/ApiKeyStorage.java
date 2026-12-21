package ru.skycore.config;

import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import ru.skycore.client.SkycoreClient;
import ru.skycore.recovered.RecoveredWgClass;
import ru.skycore.recovered.RecoveredWzClass;

public final class ApiKeyStorage {
   private static final Pattern KEY_PATTERN = Pattern.compile("[A-F0-9]{32}");

   public static void loadKeyAsync(String var0, Runnable var1, Consumer<String> var2) {
      String var3 = normalizeKey(var0);
      if (var3 == null) {
         var2.accept("Неверный ключ конфига");
      } else {
         CompletableFuture.runAsync(() -> {
            try {
               JsonObject var3x = RecoveredWgClass.get("/share_config", Map.of("key", var3));
               String var4 = var3x.get("content").getAsString();
               ConfigManager.validateSharedContent(var4);
               Minecraft.getInstance().execute(() -> {
                  try {
                     SkycoreClient.config().applySharedContent(var4);
                     var1.run();
                  } catch (Exception var7) {
                     var2.accept("Не удалось применить конфиг: " + var7.getMessage());
                  }
               });
            } catch (Exception var8) {
               reportFailure(var8, var2);
            }
         });
      }
   }

   private static void reportFailure(Exception var0, Consumer<String> var1) {
      if (var0 instanceof InterruptedException) {
         Thread.currentThread().interrupt();
      }

      String var2 = var0.getMessage();
      Minecraft.getInstance().execute(() -> var1.accept(var2 != null && !var2.isBlank() ? var2 : "Не удалось связаться с сервером конфигов"));
   }

   public static void saveKeyAsync(Consumer<String> var0, Consumer<String> var1) {
      JsonObject var2 = new JsonObject();
      var2.addProperty("username", RecoveredWzClass.resolveUsername());
      var2.addProperty("content", SkycoreClient.config().exportSharedContent());
      CompletableFuture.runAsync(() -> {
         try {
            JsonObject var3 = RecoveredWgClass.post("/share_config", var2);
            String var4 = normalizeKey(var3.get("key").getAsString());
            if (var4 == null) {
               throw new IllegalStateException("Сервер вернул некорректный ключ");
            }

            Minecraft.getInstance().execute(() -> var0.accept("SKY-CFG-" + var4));
         } catch (Exception var8) {
            reportFailure(var8, var1);
         }
      });
   }

   private ApiKeyStorage() {
   }

   public static String normalizeKey(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim().toUpperCase(Locale.ROOT);
      if (var1.startsWith("SKY-CFG-")) {
         var1 = var1.substring(8);
      }

      return KEY_PATTERN.matcher(var1).matches() ? var1 : null;
   }
}
