package ru.skycore.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LyricsClient {
   private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).followRedirects(Redirect.NORMAL).build();
   private static final Pattern WORD_TIME = Pattern.compile("<(\\d{1,3}):(\\d{2})(?:[.,](\\d{1,3}))?>");
   private static final Pattern TIMESTAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.,](\\d{1,3}))?\\]");

   public LyricsClient() {
   }

   private static JsonElement request(String var0) throws Exception {
      HttpRequest var1 = HttpRequest.newBuilder(URI.create(var0))
         .timeout(Duration.ofSeconds(5L))
         .header("User-Agent", "Skycore-MediaPlayer/1.0 (lyrics UI)")
         .header("Accept", "application/json")
         .GET()
         .build();
      HttpResponse var2 = CLIENT.send(var1, BodyHandlers.ofString());
      return var2.statusCode() == 200 && ((String)var2.body()).length() <= 600000 ? JsonParser.parseString((String)var2.body()) : null;
   }

   private static String field(JsonObject var0, String var1) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : "";
   }

   private static String encode(String var0) {
      return URLEncoder.encode(var0, StandardCharsets.UTF_8);
   }

   private static List<LyricsClient.Line> parse(JsonObject var0) {
      String var1 = field(var0, "syncedLyrics");
      if (var1.isBlank()) {
         return List.of();
      }

      ArrayList var2 = new ArrayList();

      for (String var6 : var1.split("\\R")) {
         Matcher var7 = TIMESTAMP.matcher(var6);
         if (var7.find()) {
            String var8 = var7.group(3);
            double var9 = Integer.parseInt(var7.group(1)) * 60.0 + Integer.parseInt(var7.group(2)) + (var8 == null ? 0.0 : Double.parseDouble("0." + var8));
            String var11 = var6.substring(var7.end()).trim();
            ArrayList var12 = new ArrayList();
            Matcher var13 = WORD_TIME.matcher(var11);
            int var14 = 0;
            double var15 = var9;

            while (var13.find()) {
               if (var13.start() > var14) {
                  String var17 = var11.substring(var14, var13.start());
                  if (!var17.isBlank()) {
                     var12.add(new LyricsClient.Word(var15, var17));
                  }
               }

               var15 = Integer.parseInt(var13.group(1)) * 60.0
                  + Integer.parseInt(var13.group(2))
                  + (var13.group(3) == null ? 0.0 : Double.parseDouble("0." + var13.group(3)));
               var14 = var13.end();
            }

            if (var14 > 0 && var14 < var11.length()) {
               String var21 = var11.substring(var14);
               if (!var21.isBlank()) {
                  var12.add(new LyricsClient.Word(var15, var21));
               }
            }

            String var22 = WORD_TIME.matcher(var11).replaceAll("").trim();
            if (!var22.isEmpty()) {
               var2.add(new LyricsClient.Line(var9, var22, List.copyOf(var12)));
            }
         }
      }

      var2.sort(Comparator.comparingDouble(LyricsClient.Line::seconds));
      return List.copyOf(var2);
   }

   public static List<LyricsClient.Line> fetch(String var0, String var1, long var2) {
      if (var0 != null && !var0.isBlank() && var1 != null && !var1.isBlank()) {
         try {
            String var4 = var1.replaceFirst("(?i)\\s*[-–]\\s*topic$", "").trim();
            String var5 = "track_name=" + encode(var0) + "&artist_name=" + encode(var4);
            JsonElement var6 = request("https://lrclib.net/api/get?" + var5);
            if (var6 != null && var6.isJsonObject()) {
               List<LyricsClient.Line> var7 = parse(var6.getAsJsonObject());
               if (!var7.isEmpty()) {
                  return var7;
               }
            }

            JsonElement var17 = request("https://lrclib.net/api/search?" + var5);
            if (var17 == null || !var17.isJsonArray() || var17.getAsJsonArray().isEmpty()) {
               var17 = request("https://lrclib.net/api/search?q=" + encode(var0 + " " + var4));
            }

            if (var17 == null || !var17.isJsonArray()) {
               return List.of();
            }

            JsonArray var8 = var17.getAsJsonArray();
            ArrayList var9 = new ArrayList();

            for (JsonElement var11 : var8) {
               if (var11.isJsonObject()) {
                  var9.add(var11.getAsJsonObject());
               }
            }

            var9.sort(Comparator.<JsonObject>comparingInt(var4xx -> score(var4xx, var0, var4, var2)).reversed());

            for (Object recoveredElement131 : var9) {
               JsonObject var19 = (JsonObject)recoveredElement131;
               if (score(var19, var0, var4, var2) >= 30) {
                  List<LyricsClient.Line> var12 = parse(var19);
                  if (!var12.isEmpty()) {
                     return var12;
                  }
               }
            }
         } catch (Exception var14) {
         }

         return List.of();
      } else {
         return List.of();
      }
   }

   private static int score(JsonObject var0, String var1, String var2, long var3) {
      String var5 = field(var0, "trackName").toLowerCase(Locale.ROOT);
      String var6 = field(var0, "artistName").toLowerCase(Locale.ROOT);
      String var7 = var1.toLowerCase(Locale.ROOT);
      String var8 = var2.toLowerCase(Locale.ROOT);
      if (!var5.equals(var7) && !var5.contains(var7) && !var7.contains(var5)) {
         return 0;
      }

      int var9 = var5.equals(var7) ? 80 : 40;
      if (var6.equals(var8)) {
         var9 += 40;
      } else if (!var6.contains(var8) && !var8.contains(var6)) {
         var9 -= 35;
      } else {
         var9 += 20;
      }

      if (var3 > 0L && var0.has("duration") && var0.get("duration").isJsonPrimitive()) {
         try {
            double var10 = Math.abs(var0.get("duration").getAsDouble() - var3);
            if (var10 < 4.0) {
               var9 += 15;
            } else if (var10 > 25.0) {
               var9 -= 25;
            }
         } catch (NumberFormatException var12) {
         }
      }

      return var9;
   }

   public record Line(double seconds, String text, List<LyricsClient.Word> words) {
      public Line {
      }
   }

   public record Word(double seconds, String text) {
      public Word {
      }
   }
}
