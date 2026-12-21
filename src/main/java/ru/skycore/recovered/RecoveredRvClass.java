package ru.skycore.recovered;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public final class RecoveredRvClass {
   private static final Identifier FALLBACK = Identifier.parse("minecraft:textures/entity/player/wide/steve.png");
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).followRedirects(Redirect.NORMAL).build();
   private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, var0 -> {
      Thread var1 = new Thread(var0, "skycore-alt-skin");
      var1.setDaemon(true);
      return var1;
   });
   private static final Map<String, Identifier> SKINS = new ConcurrentHashMap<>();
   private static final Set<String> PENDING = ConcurrentHashMap.newKeySet();
   private static final Map<String, Long> RETRY_AT = new ConcurrentHashMap<>();

   private static void scheduleRetry(String var0) {
      RETRY_AT.put(var0, System.currentTimeMillis() + 12000L);
      PENDING.remove(var0);
   }

   private static byte[] download(URI var0) throws Exception {
      HttpRequest var1 = HttpRequest.newBuilder(var0)
         .timeout(Duration.ofSeconds(12L))
         .header("User-Agent", "Mozilla/5.0 Skycore")
         .header("Accept", "image/png,application/json,*/*")
         .GET()
         .build();
      HttpResponse var2 = HTTP.send(var1, BodyHandlers.ofByteArray());
      return var2.statusCode() >= 200 && var2.statusCode() < 300 ? (byte[])var2.body() : null;
   }

   public static Identifier skin(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().toLowerCase(Locale.ROOT);
         Identifier var2 = SKINS.get(var1);
         if (var2 != null) {
            return var2;
         }

         prefetch(var0);
         return FALLBACK;
      } else {
         return FALLBACK;
      }
   }

   public static void prefetch(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().toLowerCase(Locale.ROOT);
         if (!SKINS.containsKey(var1) && PENDING.add(var1)) {
            Long var2 = RETRY_AT.get(var1);
            if (var2 != null && System.currentTimeMillis() < var2) {
               PENDING.remove(var1);
            } else {
               String var3 = var0.trim();
               WORKER.execute(() -> loadAsync(var3, var1));
            }
         }
      }
   }

   private RecoveredRvClass() {
   }

   private static void loadAsync(String var0, String var1) {
      try {
         UUID var2 = resolveUuid(var0);
         byte[] var3 = null;
         if (var2 != null) {
            String var4 = var2.toString().replace("-", "");
            var3 = download(URI.create("https://crafatar.com/skins/" + var4));
            if (var3 == null || var3.length < 100) {
               var3 = download(URI.create("https://crafatar.com/skins/" + var4 + "?overlay=true"));
            }
         }

         if (var3 == null || var3.length < 100) {
            scheduleRetry(var1);
            return;
         }

         byte[] var10 = var3;
         Minecraft var5 = Minecraft.getInstance();
         if (var5 == null) {
            scheduleRetry(var1);
            return;
         }

         var5.execute(() -> register(var1, var10));
      } catch (Exception var9) {
         scheduleRetry(var1);
      }
   }

   private static void register(String var0, byte[] var1) {
      try {
         NativeImage var2 = NativeImage.read(new ByteArrayInputStream(var1));
         Identifier var3 = Identifier.fromNamespaceAndPath("skycore", "alt_skin/" + var0);
         DynamicTexture var4 = new DynamicTexture(() -> var3.toString(), var2);
         Minecraft.getInstance().getTextureManager().register(var3, var4);
         SKINS.put(var0, var3);
         RETRY_AT.remove(var0);
      } catch (Exception var11) {
         scheduleRetry(var0);
      } finally {
         PENDING.remove(var0);
      }
   }

   private static UUID resolveUuid(String var0) throws Exception {
      String var1 = URLEncoder.encode(var0, StandardCharsets.UTF_8);
      byte[] var2 = download(URI.create("https://api.mojang.com/users/profiles/minecraft/" + var1));
      if (var2 != null && var2.length != 0) {
         JsonObject var3 = JsonParser.parseString(new String(var2, StandardCharsets.UTF_8)).getAsJsonObject();
         if (!var3.has("id")) {
            return null;
         }

         String var4 = var3.get("id").getAsString();
         if (var4.length() != 32) {
            return null;
         }

         String var5 = var4.substring(0, 8)
            + "-"
            + var4.substring(8, 12)
            + "-"
            + var4.substring(12, 16)
            + "-"
            + var4.substring(16, 20)
            + "-"
            + var4.substring(20);
         return UUID.fromString(var5);
      } else {
         return null;
      }
   }
}
