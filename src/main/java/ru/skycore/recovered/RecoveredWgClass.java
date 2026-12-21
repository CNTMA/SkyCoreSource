package ru.skycore.recovered;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

public final class RecoveredWgClass {
   private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8L)).build();

   private static String encode(String var0) {
      return URLEncoder.encode(var0, StandardCharsets.UTF_8);
   }

   private RecoveredWgClass() {
   }

   public static JsonObject post(String var0, JsonObject var1) throws IOException, InterruptedException {
      JsonObject var10000 = new JsonObject();
      var10000.addProperty("success", Boolean.FALSE);
      var10000.addProperty("error", "SkyCore services are disabled");
      return var10000;
   }

   private static URI endpoint(String var0) {
      return URI.create("about:blank");
   }

   private static JsonObject send(HttpRequest var0) throws IOException, InterruptedException {
      JsonObject var10000 = new JsonObject();
      var10000.addProperty("success", Boolean.FALSE);
      var10000.addProperty("error", "SkyCore services are disabled");
      return var10000;
   }

   public static JsonObject get(String var0, Map<String, String> var1) throws IOException, InterruptedException {
      JsonObject var10000 = new JsonObject();
      var10000.addProperty("success", Boolean.FALSE);
      var10000.addProperty("error", "SkyCore services are disabled");
      return var10000;
   }
}
