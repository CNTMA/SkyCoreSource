package ru.skycore.recovered;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class RecoveredWkClass {
   private static CompletableFuture<List<String>> players;
   private static long fetchedAt;
   private static final ExecutorService WORKERS = Executors.newFixedThreadPool(2, var0 -> {
      Thread var1 = new Thread(var0, "skycore-irc-tp");
      var1.setDaemon(true);
      return var1;
   });

   public static String normalizeServer(String var0) {
      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      return var1.endsWith(":25565") ? var1.substring(0, var1.length() - 6) : var1;
   }

   public static synchronized CompletableFuture<List<String>> players(boolean var0) {
      long var1 = System.currentTimeMillis();
      if (players == null || players.isDone() && (var0 || var1 - fetchedAt >= 5000L)) {
         fetchedAt = var1;
         players = CompletableFuture.supplyAsync(() -> {
            try {
               JsonObject var0x = RecoveredWgClass.get("/tp_players", Map.of());
               return StreamSupport.<JsonElement>stream(var0x.getAsJsonArray("players").spliterator(), false).flatMap(var0xx -> {
                  JsonObject var1x = var0xx.getAsJsonObject();
                  return Stream.of(var1x.get("login").getAsString(), var1x.get("game_nick").getAsString());
               }).filter(var0xx -> !var0xx.isBlank()).distinct().sorted(String.CASE_INSENSITIVE_ORDER).toList();
            } catch (Exception var4) {
               throw new CompletionException(var4);
            }
         }, WORKERS);
      }

      return players;
   }

   public static RecoveredWkClass.Scope currentScope() {
      Minecraft var0 = Minecraft.getInstance();
      return var0.player != null && var0.level != null && var0.getConnection() != null && var0.getCurrentServer() != null
         ? new RecoveredWkClass.Scope(normalizeServer(var0.getCurrentServer().ip), var0.level.dimension().identifier().toString())
         : null;
   }

   public static CompletableFuture<RecoveredWkClass.Target> position(String var0, RecoveredWkClass.Scope var1) {
      return CompletableFuture.supplyAsync(() -> {
         try {
            JsonObject var2 = RecoveredWgClass.get("/tp_players", Map.of("target", var0, "server", var1.server(), "dimension", var1.dimension()));
            JsonObject var3 = var2.getAsJsonObject("player");
            if (var1.server().equals(var3.get("server").getAsString()) && var1.dimension().equals(var3.get("dimension").getAsString())) {
               Vec3 var4 = new Vec3(var3.get("x").getAsDouble(), var3.get("y").getAsDouble(), var3.get("z").getAsDouble());
               if (!validPosition(var4)) {
                  throw new IllegalStateException("IRC вернул некорректные координаты");
               } else {
                  return new RecoveredWkClass.Target(var3.get("game_nick").getAsString(), var4);
               }
            } else {
               throw new IllegalStateException("Игрок находится на другом сервере или в другом измерении");
            }
         } catch (Exception var8) {
            throw new CompletionException(var8);
         }
      }, WORKERS);
   }

   private RecoveredWkClass() {
   }

   public static boolean validPosition(Vec3 var0) {
      return var0 != null
         && Double.isFinite(var0.x)
         && Double.isFinite(var0.y)
         && Double.isFinite(var0.z)
         && Math.abs(var0.x) <= 2.9999984E7
         && Math.abs(var0.z) <= 2.9999984E7
         && Math.abs(var0.y) <= 2.0E7;
   }

   public record Scope(String server, String dimension) {
      public Scope {
      }
   }

   public record Target(String gameNick, Vec3 position) {
      public Target {
      }
   }
}
