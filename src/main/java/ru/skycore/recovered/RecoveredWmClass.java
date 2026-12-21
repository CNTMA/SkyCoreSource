package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class RecoveredWmClass {
   private static volatile int onlineCount;
   private static volatile boolean ready;
   private static final Set<String> TAG_EXCLUDED_SITE_LOGINS = Set.of("youngleqzhe", "fametyca", "kodek");
   private static volatile List<String> onlineUsers = List.of();
   private static volatile List<RecoveredWmClass.Session> onlineSessions = List.of();

   public static boolean isExcludedSiteLogin(String var0) {
      return var0 != null && !var0.isBlank() ? TAG_EXCLUDED_SITE_LOGINS.contains(var0.trim().toLowerCase(Locale.ROOT)) : false;
   }

   public static void update(int var0, List<String> var1, List<RecoveredWmClass.Session> var2) {
      onlineCount = Math.max(0, var0);
      ready = true;
      if (var1 != null && !var1.isEmpty()) {
         onlineUsers = Collections.unmodifiableList(new ArrayList<>(var1));
      } else {
         onlineUsers = List.of();
      }

      if (var2 != null && !var2.isEmpty()) {
         onlineSessions = Collections.unmodifiableList(new ArrayList<>(var2));
      } else {
         onlineSessions = List.of();
      }
   }

   public static void update(int var0, List<String> var1) {
      update(var0, var1, null);
   }

   private RecoveredWmClass() {
   }

   public static int getOnlineCount() {
      return onlineCount;
   }

   public static boolean isOnline(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = RecoveredWzClass.resolveUsername();
         if (!var1.isBlank() && var1.equalsIgnoreCase(var0)) {
            return true;
         }

         String var2 = var0.trim().toLowerCase(Locale.ROOT);

         for (String var4 : onlineUsers) {
            if (var4 != null && var4.trim().toLowerCase(Locale.ROOT).equals(var2)) {
               return true;
            }
         }

         for (RecoveredWmClass.Session var9 : onlineSessions) {
            if (var9.matches(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasPresenceData() {
      return ready;
   }

   public static List<RecoveredWmClass.Session> getOnlineSessions() {
      return onlineSessions;
   }

   public static List<String> getOnlineUsers() {
      return onlineUsers;
   }

   public static boolean shouldShowSkycoreTag(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = resolveSiteLogin(var0);
         return var1 != null && !var1.isBlank() ? !isExcludedSiteLogin(var1) : false;
      } else {
         return false;
      }
   }

   public static String resolveSiteLogin(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = RecoveredWzClass.resolveGameNick();
         String var2 = RecoveredWzClass.resolveUsername();
         if (!var1.isBlank() && var1.equalsIgnoreCase(var0) && !var2.isBlank()) {
            return var2.trim();
         }

         if (!var2.isBlank() && var2.equalsIgnoreCase(var0)) {
            return var2.trim();
         }

         String var3 = var0.trim().toLowerCase(Locale.ROOT);

         for (RecoveredWmClass.Session var5 : onlineSessions) {
            if (var5.matches(var3)) {
               return var5.login;
            }
         }

         for (String var10 : onlineUsers) {
            if (var10 != null && var10.trim().toLowerCase(Locale.ROOT).equals(var3)) {
               return var10.trim();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static final class Session {
      public final String login;
      public final String gameNick;

      private boolean matches(String var1) {
         return !this.login.isEmpty() && this.login.toLowerCase(Locale.ROOT).equals(var1)
            ? true
            : !this.gameNick.isEmpty() && this.gameNick.toLowerCase(Locale.ROOT).equals(var1);
      }

      public Session(String var1, String var2) {
         this.login = var1 == null ? "" : var1.trim();
         this.gameNick = var2 == null ? "" : var2.trim();
      }
   }
}
