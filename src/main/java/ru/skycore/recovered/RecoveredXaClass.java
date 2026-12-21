package ru.skycore.recovered;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.channel.ChannelHandler;
import io.netty.handler.proxy.Socks4ProxyHandler;
import io.netty.handler.proxy.Socks5ProxyHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;

public final class RecoveredXaClass {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Map<String, RecoveredXaClass.Profile> ACCOUNTS = new HashMap<>();
   private static boolean loaded;

   public static synchronized RecoveredXaClass.Profile current() {
      if (!loaded) {
         load();
      }

      return ACCOUNTS.getOrDefault(account(), ACCOUNTS.getOrDefault("", empty()));
   }

   private RecoveredXaClass() {
   }

   public static synchronized void apply(RecoveredXaClass.Profile var0) throws IOException {
      if (var0.enabled() && !var0.host().isBlank()) {
         validate(var0.address());
      } else if (var0.enabled()) {
         throw new IllegalArgumentException("Укажи IP:PORT прокси");
      }

      if (!"SOCKS4".equals(var0.type()) && !"SOCKS5".equals(var0.type())) {
         throw new IllegalArgumentException("Неверный тип прокси");
      }

      if (!loaded) {
         load();
      }

      ACCOUNTS.put(account(), var0);
      save();
   }

   private static Path configPath() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("skycore-proxy.json");
   }

   public static RecoveredXaClass.Profile empty() {
      return new RecoveredXaClass.Profile(false, "SOCKS5", "", 1080, "", "");
   }

   private static String account() {
      try {
         String var0 = Minecraft.getInstance().getUser().getName();
         return var0 == null ? "" : var0;
      } catch (RuntimeException var4) {
         return "";
      }
   }

   public static ChannelHandler newHandler(RecoveredXaClass.Profile var0) {
      if (var0 != null && var0.enabled()) {
         InetSocketAddress var1 = new InetSocketAddress(var0.host(), var0.port());
         if (var1.isUnresolved()) {
            throw new IllegalArgumentException("Не удалось разрешить адрес прокси");
         } else {
            String var2 = var0.username() == null ? "" : var0.username();
            String var3 = var0.password() == null ? "" : var0.password();
            if ("SOCKS4".equals(var0.type())) {
               return var2.isEmpty() ? new Socks4ProxyHandler(var1) : new Socks4ProxyHandler(var1, var2);
            } else if (!"SOCKS5".equals(var0.type())) {
               throw new IllegalArgumentException("Invalid proxy type");
            } else {
               return var2.isEmpty() && var3.isEmpty() ? new Socks5ProxyHandler(var1) : new Socks5ProxyHandler(var1, var2, var3);
            }
         }
      } else {
         return null;
      }
   }

   public static synchronized void load() {
      loaded = true;
      ACCOUNTS.clear();
      Path var0 = configPath();
      if (!Files.isRegularFile(var0)) {
         var0 = var0.getParent().resolve("ProxyServerConfig.json");
      }

      if (Files.isRegularFile(var0)) {
         try (BufferedReader var1 = Files.newBufferedReader(var0, StandardCharsets.UTF_8)) {
            JsonObject var2 = JsonParser.parseReader(var1).getAsJsonObject();
            int var3 = var2.has("enabled")
               ? (var2.get("enabled").getAsBoolean() ? 1 : 0)
               : (var2.has("proxy-enabled") && var2.get("proxy-enabled").getAsBoolean() ? 1 : 0);
            if (var2.has("accounts") && var2.get("accounts").isJsonObject()) {
               for (Entry var5 : var2.getAsJsonObject("accounts").entrySet()) {
                  if (((JsonElement)var5.getValue()).isJsonObject()) {
                     JsonObject var6 = ((JsonElement)var5.getValue()).getAsJsonObject();
                     String var7 = getString(var6, "ipPort", "");
                     if (!var7.isBlank()) {
                        try {
                           RecoveredXaClass.Address var8 = validate(var7);
                           String var9 = getString(var6, "type", "SOCKS5");
                           if (var9.equals("SOCKS4") || var9.equals("SOCKS5")) {
                              int var10 = var6.has("enabled") ? (var6.get("enabled").getAsBoolean() ? 1 : 0) : var3;
                              ACCOUNTS.put(
                                 (String)var5.getKey(),
                                 new RecoveredXaClass.Profile(
                                    var10 != 0, var9, var8.host(), var8.port(), getString(var6, "username", ""), getString(var6, "password", "")
                                 )
                              );
                           }
                        } catch (IllegalArgumentException var12) {
                        }
                     }
                  }
               }
            }
         } catch (Exception var14) {
         }
      }
   }

   public static RecoveredXaClass.Address validate(String var0) {
      if (var0 == null) {
         throw new IllegalArgumentException("Укажи IP:PORT");
      }

      String var1 = var0.trim();
      String var2;
      String var3;
      if (var1.startsWith("[")) {
         int var4 = var1.indexOf(93);
         if (var4 < 2 || var4 + 1 >= var1.length() || var1.charAt(var4 + 1) != ':') {
            throw new IllegalArgumentException("Ожидается [IPv6]:PORT");
         }

         var2 = var1.substring(1, var4);
         var3 = var1.substring(var4 + 2);
      } else {
         int var9 = var1.lastIndexOf(58);
         if (var9 < 1 || var9 == var1.length() - 1) {
            throw new IllegalArgumentException("Ожидается IP:PORT");
         }

         var2 = var1.substring(0, var9);
         var3 = var1.substring(var9 + 1);
         if (var2.indexOf(58) >= 0) {
            throw new IllegalArgumentException("IPv6 укажи в скобках");
         }
      }

      if (!var2.isBlank() && var2.length() <= 255 && !var2.chars().anyMatch(Character::isWhitespace) && !var2.contains("/") && !var2.contains("@")) {
         try {
            int var10 = Integer.parseInt(var3);
            if (var10 >= 1 && var10 <= 65535) {
               return new RecoveredXaClass.Address(var2, var10);
            } else {
               throw new NumberFormatException();
            }
         } catch (NumberFormatException var8) {
            throw new IllegalArgumentException("Порт должен быть от 1 до 65535");
         }
      } else {
         throw new IllegalArgumentException("Неверный адрес прокси");
      }
   }

   private static void save() throws IOException {
      JsonObject var0 = new JsonObject();
      JsonObject var1 = new JsonObject();

      for (Entry var3 : ACCOUNTS.entrySet()) {
         RecoveredXaClass.Profile var4 = (RecoveredXaClass.Profile)var3.getValue();
         JsonObject var5 = new JsonObject();
         var5.addProperty("ipPort", var4.address());
         var5.addProperty("type", var4.type());
         var5.addProperty("username", var4.username());
         var5.addProperty("password", var4.password());
         var5.addProperty("enabled", var4.enabled());
         var1.add((String)var3.getKey(), var5);
      }

      RecoveredXaClass.Profile var9 = current();
      var0.addProperty("enabled", var9.enabled());
      var0.add("accounts", var1);
      Path var10 = configPath();
      Files.createDirectories(var10.getParent());
      Files.writeString(var10, GSON.toJson(var0), StandardCharsets.UTF_8);
   }

   private static String getString(JsonObject var0, String var1, String var2) {
      JsonElement var3 = var0.get(var1);
      return var3 != null && !var3.isJsonNull() ? var3.getAsString() : var2;
   }

   public record Address(String host, int port) {
      public Address {
      }
   }

   public record Profile(boolean enabled, String type, String host, int port, String username, String password) {
      public Profile {
      }

      public String address() {
         if (this.host != null && !this.host.isBlank()) {
            return this.host.contains(":") ? "[" + this.host + "]:" + this.port : this.host + ":" + this.port;
         } else {
            return "";
         }
      }
   }
}
