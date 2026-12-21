package ru.skycore.recovered;

import java.util.Locale;
import java.util.Set;

public final class RecoveredWhClass {
   public static final String CHAT_PREFIX = "$";
   private static final Set<String> OWNER_USERNAMES = Set.of("kodek", "fametyca", "youngleqzhe");
   private static final Set<String> IRC_MODERATORS = Set.of("fametyca", "shlf1337", "shlf", "youngleqzhe", "nrznew", "niorze");

   public static String getApiUrl() {
      return "";
   }

   public static String getApiKey() {
      return "";
   }

   public static boolean canMuteUsername(String var0) {
      return var0 != null && IRC_MODERATORS.contains(var0.trim().toLowerCase(Locale.ROOT));
   }

   public static boolean isOwnerUsername(String var0) {
      return var0 != null && !var0.isBlank() ? OWNER_USERNAMES.contains(var0.toLowerCase(Locale.ROOT)) : false;
   }

   private RecoveredWhClass() {
   }
}
