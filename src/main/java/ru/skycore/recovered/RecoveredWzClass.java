package ru.skycore.recovered;

import com.adl.nativeprotect.User;
import com.google.gson.JsonObject;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class RecoveredWzClass {
   private static volatile boolean started;
   private static final String CLIENT_ID = UUID.randomUUID().toString().replace("-", "");
   private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(var0 -> {
      Thread var1 = new Thread(var0, "skycore-presence");
      var1.setDaemon(true);
      return var1;
   });
   private static volatile boolean stopping;
   private static volatile String lastUsername = "";

   private static JsonObject capturePosition() {
      RecoveredWkClass.Scope var0 = RecoveredWkClass.currentScope();
      Minecraft var1 = Minecraft.getInstance();
      if (var0 != null && RecoveredWkClass.validPosition(var1.player.position())) {
         JsonObject var2 = new JsonObject();
         var2.addProperty("server", var0.server());
         var2.addProperty("dimension", var0.dimension());
         var2.addProperty("x", var1.player.getX());
         var2.addProperty("y", var1.player.getY());
         var2.addProperty("z", var1.player.getZ());
         return var2;
      } else {
         return null;
      }
   }

   public static String appendTitleUserQuery(String var0) {
      String var1 = resolveTitleUsername();
      return var1 != null && !var1.isBlank() ? var0 + "&title_user=" + URLEncoder.encode(var1, StandardCharsets.UTF_8) : var0;
   }

   public static String getLastUsername() {
      return lastUsername;
   }

   public static String readBody(HttpURLConnection var0) {
      return "";
   }

   private static void sendPresence(String var0, String var1, int var2, int var3, boolean var4) {
   }

   public static void goOffline() {
   }

   public static String appendGameNickQuery(String var0) {
      String var1 = resolveGameNick();
      return var1 != null && !var1.isBlank() ? var0 + "&game_nick=" + URLEncoder.encode(var1, StandardCharsets.UTF_8) : var0;
   }

   public static String resolveUsername() {
      try {
         String var0 = User.getInstance().profile("username");
         if (var0 != null && !var0.isBlank()) {
            return var0.trim();
         }
      } catch (Throwable var1) {
      }

      Minecraft var5 = Minecraft.getInstance();
      if (var5.player != null) {
         return var5.player.getGameProfile().name();
      } else {
         return var5.getUser() != null ? var5.getUser().getName() : "";
      }
   }

   private static void sendPresence(String var0, String var1) {
   }

   private static void syncLiveState() {
   }

   public static void rememberUsername(String var0) {
   }

   public static void goOnline() {
   }

   public static String resolveGameNick() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 == null) {
         return "";
      }

      if (var0.player != null) {
         ClientPacketListener var1 = var0.getConnection();
         if (var1 != null) {
            PlayerInfo var2 = var1.getPlayerInfo(var0.player.getUUID());
            if (var2 != null && var2.getProfile() != null && var2.getProfile().name() != null) {
               String var3 = var2.getProfile().name().trim();
               if (!var3.isEmpty()) {
                  return var3;
               }
            }
         }

         String var8 = var0.player.getGameProfile().name();
         if (var8 != null && !var8.isBlank()) {
            return var8.trim();
         }
      }

      if (var0.getUser() != null) {
         String var7 = var0.getUser().getName();
         if (var7 != null && !var7.isBlank()) {
            return var7.trim();
         }
      }

      return "";
   }

   public static String resolveTitleUsername() {
      return "";
   }

   public static void init() {
   }

   public static String appendPresenceQuery(String var0) {
      var0 = appendGameNickQuery(var0);
      var0 = appendTitleUserQuery(var0);
      return var0 + "&client_id=" + URLEncoder.encode(CLIENT_ID, StandardCharsets.UTF_8);
   }

   private RecoveredWzClass() {
   }

   public static String getClientId() {
      return CLIENT_ID;
   }
}
