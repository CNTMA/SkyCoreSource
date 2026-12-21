package ru.skycore.recovered;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RecoveredFyClass {
   private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
   private static final Pattern STAFF_RANK = Pattern.compile(
      "(?iu)(?<![a-zа-я])(?:owner|admin(?:istrator)?|moderator|moder|mod|sr[. _-]*mod|st[. _-]*mod|helper|staff|support|developer|curator|админ(?:истратор)?|модер(?:атор)?|ст[. _-]*модер|хелпер|куратор|персонал)(?![a-zа-я])"
   );
   private static final Pattern RANKED_NAME = Pattern.compile(
      "(?iu)(?:\\[|<|\\()\\s*(owner|admin(?:istrator)?|moderator|moder|mod|sr[. _-]*mod|st[. _-]*mod|helper|staff|support|developer|curator|админ(?:истратор)?|модер(?:атор)?|ст[. _-]*модер|хелпер|куратор|персонал)\\s*(?:\\]|>|\\))\\s+([A-Za-z0-9_]{3,16})(?=\\b|\\s|:|»)"
   );
   private static final Pattern WORD = Pattern.compile("(?<![A-Za-z0-9_])[A-Za-z0-9_]{3,16}(?![A-Za-z0-9_])");
   public static final long CHAT_EVIDENCE_TTL_MS = 90000L;
   private final Map<String, RecoveredFyClass.Evidence> recent = new LinkedHashMap<>();
   private static final int MAX_EVIDENCE = 128;
   private static final Pattern SERVER_PRESENCE = Pattern.compile(
      "(?iu)(?<![a-zа-я])(?:joined|left|online|offline|vanish|заш[её]л|вышел|появился|скрылся|исчез|онлайн|офлайн|модератор|администратор)(?![a-zа-я])"
   );
   private static final Pattern FORMATTING = Pattern.compile("(?i)§[0-9a-fk-orx]");
   private static final String RANK_WORDS = "owner|admin(?:istrator)?|moderator|moder|mod|sr[. _-]*mod|st[. _-]*mod|helper|staff|support|developer|curator|админ(?:истратор)?|модер(?:атор)?|ст[. _-]*модер|хелпер|куратор|персонал";

   public RecoveredFyClass() {
   }

   public void clear() {
      this.recent.clear();
   }

   public void observe(String var1, String var2, Map<String, String> var3, long var4) {
      if (var1 != null && !var1.isBlank()) {
         String var6 = FORMATTING.matcher(var1).replaceAll("").trim();
         if (var6.length() > 512) {
            var6 = var6.substring(0, 512);
         }

         if (valid(var2)) {
            String var7 = normalize(var2);
            if (var3.containsKey(var7)) {
               this.remember(var2, "", var4);
            }
         }

         Matcher var14 = RANKED_NAME.matcher(var6);

         while (var14.find()) {
            String var8 = var14.group(2);
            if (valid(var8)) {
               this.remember(var8, var14.group(1), var4);
            }
         }

         if (var2 == null && SERVER_PRESENCE.matcher(var6).find()) {
            Matcher var15 = WORD.matcher(var6);

            while (var15.find()) {
               String var9 = var15.group();
               String var10 = var3.get(normalize(var9));
               if (var10 != null) {
                  this.remember(var9, "", var4);
               }
            }
         }

         this.expire(var4);
      }
   }

   public static boolean valid(String var0) {
      return var0 != null && USERNAME.matcher(var0).matches();
   }

   private void remember(String var1, String var2, long var3) {
      if (valid(var1)) {
         String var5 = normalize(var1);
         RecoveredFyClass.Evidence var6 = this.recent.get(var5);
         String var7 = var2 != null && !var2.isBlank() ? var2 : (var6 == null ? "" : var6.rank());
         this.recent.remove(var5);
         this.recent.put(var5, new RecoveredFyClass.Evidence(var1, var7, var3));
         if (this.recent.size() > 128) {
            this.recent.remove(this.recent.keySet().iterator().next());
         }
      }
   }

   private void expire(long var1) {
      this.recent.values().removeIf(var2 -> var1 < var2.seenAt() || var1 - var2.seenAt() > 90000L);
   }

   public static String normalize(String var0) {
      return var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
   }

   public static boolean hasStaffRank(String var0) {
      return var0 != null && STAFF_RANK.matcher(FORMATTING.matcher(var0).replaceAll("")).find();
   }

   public Map<String, RecoveredFyClass.Evidence> snapshot(long var1) {
      this.expire(var1);
      return Map.copyOf(this.recent);
   }

   public record Evidence(String name, String rank, long seenAt) {
      public Evidence {
      }
   }
}
