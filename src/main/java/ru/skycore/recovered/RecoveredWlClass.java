package ru.skycore.recovered;

import java.net.HttpURLConnection;
import java.util.Set;
import java.util.function.Consumer;

public final class RecoveredWlClass {
   private static final Set<String> ALLOWED_USERS = Set.of("fametyca");
   private static volatile int onlineCount = -1;
   private static final long REFRESH_INTERVAL_MS = 15000L;
   private static volatile long lastFetchMs;

   public static int getCount() {
      return 0;
   }

   public static void refreshIfNeeded() {
   }

   private static void runOnMain(Runnable var0) {
   }

   private RecoveredWlClass() {
   }

   private static int requestOnlineCount() throws Exception {
      return 0;
   }

   public static boolean isAllowedUser(String var0) {
      return false;
   }

   public static void fetchAsync(Consumer<Integer> var0) {
   }

   private static String readBody(HttpURLConnection var0) {
      return "";
   }
}
