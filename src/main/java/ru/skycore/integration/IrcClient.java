package ru.skycore.integration;

import com.adl.nativeprotect.User;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.HttpURLConnection;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import ru.skycore.recovered.RecoveredWhClass;
import ru.skycore.recovered.RecoveredWzClass;

public final class IrcClient {
   private static long lastConnectAttemptMs;
   private static volatile int connectFailures;
   private static String lastTimestamp = "";
   private static long lastSendAtMs;
   private static String currentPrefix = "user";
   private static volatile boolean userEnabled = true;
   private static final long CONNECT_BACKOFF_MS = TimeUnit.MINUTES.toMillis(10L);
   private static volatile long nextConnectAttemptMs;
   private static volatile boolean quietReconnect;
   private static final int CONNECT_FAILURES_BEFORE_BACKOFF = 3;
   private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(1);
   private static final ExecutorService SEND_EXECUTOR = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Skycore-IRC-Send");
      var1.setDaemon(true);
      return var1;
   });
   private static volatile boolean connecting;
   private static final long CONNECT_RETRY_MS = 5000L;
   private static final long SEND_COOLDOWN_MS = 4000L;
   private static volatile boolean recentMessagesLoaded;
   private static volatile boolean connected;

   public static boolean isUserEnabled() {
      return false;
   }

   private IrcClient() {
   }

   public static void setPrefix(String var0) {
   }

   public static void disconnect() {
   }

   private static MutableComponent gradientRole(String var0, int var1, int var2) {
      MutableComponent var3 = Component.empty();
      int var4 = Math.max(1, var0.length() - 1);

      for (int var5 = 0; var5 < var0.length(); var5++) {
         float var6 = (float)var5 / var4;
         int var7 = Math.round((var1 >> 16 & 0xFF) + ((var2 >> 16 & 0xFF) - (var1 >> 16 & 0xFF)) * var6);
         int var8 = Math.round((var1 >> 8 & 0xFF) + ((var2 >> 8 & 0xFF) - (var1 >> 8 & 0xFF)) * var6);
         int var9 = Math.round((var1 & 0xFF) + ((var2 & 0xFF) - (var1 & 0xFF)) * var6);
         var3.append(
            Component.literal(String.valueOf(var0.charAt(var5)))
               .withStyle(var3x -> var3x.withColor(TextColor.fromRgb(var7 << 16 | var8 << 8 | var9)).withBold(true))
         );
      }

      return var3;
   }

   private static void displayIrcMessage(String var0, String var1, String var2, String var3) {
   }

   private static String readError(HttpURLConnection var0) {
      return "";
   }

   private static String resolveUsername() {
      return RecoveredWzClass.resolveUsername();
   }

   public static void sendDm(String var0, String var1, String var2) {
   }

   private static MutableComponent labeledRole(String var0) {
      return switch (var0) {
         case "owner" -> gradientRole("OWNER", -5636096, -43691);
         case "admin" -> gradientRole("ADMIN", -22016, -171);
         case "media" -> gradientRole("YT", -43691, -1);
         case "beta" -> gradientRole("BETA", -5614081, -43521);
         default -> gradientRole("USER", -11141291, -16733696);
      };
   }

   public static void ensureRecentMessagesLoaded() {
   }

   public static boolean isConnected() {
      return false;
   }

   public static void connect() {
   }

   private static synchronized void resetReconnectCycle() {
   }

   private static void runOnMainThread(Runnable var0) {
   }

   public static String getCurrentPrefix() {
      return currentPrefix;
   }

   private static String resolveSendPrefix() {
      String var0 = resolveUsername();
      if (RecoveredWhClass.isOwnerUsername(var0)) {
         return "owner";
      }

      try {
         String var1 = User.getInstance().profile("role");
         if (var1 != null && !var1.isBlank()) {
            return mapProfileRole(var1);
         }
      } catch (Throwable var2) {
      }

      return currentPrefix;
   }

   private static void resetMessageCursorOnConnect() throws Exception {
   }

   private static boolean testConnection() throws Exception {
      return false;
   }

   private static MutableComponent formatPrefixComponent(String var0, String var1) {
      if (RecoveredWhClass.isOwnerUsername(var1)) {
         return labeledRole("owner");
      }

      String var2 = normalizeRole(var0);

      return switch (var2) {
         case "owner" -> labeledRole("owner");
         case "admin" -> labeledRole("admin");
         case "beta", "betatester", "beta_tester", "beta tester" -> labeledRole("beta");
         case "media", "yt", "youtube" -> labeledRole("media");
         default -> labeledRole("user");
      };
   }

   public static void sendDm(String var0, String var1) {
   }

   private static void ircSystem(String var0) {
   }

   private static String formatHttpError(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();

         try {
            JsonObject var2 = JsonParser.parseString(var1).getAsJsonObject();
            if (var2.has("message")) {
               return ": " + var2.get("message").getAsString();
            }
         } catch (RuntimeException var3) {
         }

         if (!var1.regionMatches(true, 0, "<!DOCTYPE", 0, 9) && !var1.regionMatches(true, 0, "<html", 0, 5)) {
            return var1.length() > 180 ? ": " + var1.substring(0, 180) + "..." : ": " + var1;
         } else {
            return ": Internal Server Error";
         }
      } else {
         return "";
      }
   }

   public static void sendMessage(String var0, String var1) {
   }

   public static void turnOn() {
   }

   public static void sendMessage(String var0, String var1, String var2) {
   }

   private static String mapProfileRole(String var0) {
      String var1 = normalizeRole(var0);

      return switch (var1) {
         case "admin" -> "admin";
         case "owner" -> "owner";
         case "beta", "betatester", "beta_tester", "beta tester" -> "beta";
         case "media", "yt", "youtube" -> "media";
         default -> !"user".equals(var1) && !var1.isBlank() ? var1 : currentPrefix;
      };
   }

   public static void turnOff() {
   }

   private static JsonObject parseJson(String var0) {
      JsonElement var1 = JsonParser.parseString(var0);
      return var1.getAsJsonObject();
   }

   public static boolean isOwner() {
      return "owner".equalsIgnoreCase(resolveSendPrefix());
   }

   private static String formatUtcNow() {
      ZonedDateTime var0 = ZonedDateTime.now(ZoneOffset.UTC);
      return String.format(
         Locale.ROOT,
         "%04d-%02d-%02dT%02d:%02d:%02d.%06dZ",
         var0.getYear(),
         var0.getMonthValue(),
         var0.getDayOfMonth(),
         var0.getHour(),
         var0.getMinute(),
         var0.getSecond(),
         var0.getNano() / 1000
      );
   }

   private static String normalizeRole(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
   }

   private static void displayDmMessage(String var0, String var1, String var2, boolean var3) {
   }

   public static void init() {
      class Anonymous1 implements Runnable {
         public Anonymous1() {
         }

         @Override
         public void run() {
            try {
               if (!IrcClient.userEnabled) {
                  return;
               }

               if (IrcClient.connected) {
                  IrcClient.checkForUpdates();
               } else if (!IrcClient.connecting) {
                  long var1 = System.currentTimeMillis();
                  if (var1 >= IrcClient.nextConnectAttemptMs && var1 - IrcClient.lastConnectAttemptMs >= 5000L) {
                     IrcClient.lastConnectAttemptMs = var1;
                     IrcClient.quietReconnect = true;
                     IrcClient.connect();
                  }
               }
            } catch (Exception var3) {
            }
         }
      }

   }

   private static boolean checkSendCooldown() {
      return false;
   }

   private static void syncPrefixOnConnect() {
   }

   private static synchronized void recordConnectFailure(String var0) {
   }

   private static String describeError(Throwable var0) {
      if (var0 == null) {
         return "unknown";
      }

      String var1 = var0.getMessage();
      if (var1 != null && !var1.isBlank()) {
         return var0.getClass().getSimpleName() + ": " + var1;
      }

      Throwable var2 = var0.getCause();
      return var2 != null && var2.getMessage() != null && !var2.getMessage().isBlank()
         ? var0.getClass().getSimpleName() + " <- " + var2.getClass().getSimpleName() + ": " + var2.getMessage()
         : var0.getClass().getSimpleName();
   }

   private static void displayIrcMessage(String var0, String var1, String var2) {
   }

   private static void checkForUpdates() {
   }

   public static void sendMessage(String var0) {
   }

   static {
      IrcClient.class.getName();
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {}));
   }
}
