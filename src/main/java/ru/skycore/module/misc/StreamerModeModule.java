package ru.skycore.module.misc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredRgClass;
import ru.skycore.recovered.RecoveredRnClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.StringSetting;

public final class StreamerModeModule extends Module {
   private final StringSetting grief;
   public static final StreamerModeModule INSTANCE = new StreamerModeModule();
   private static final ThreadLocal<StreamerModeModule.TextCache> TEXT_CACHE = ThreadLocal.withInitial(StreamerModeModule.TextCache::new);
   private static final Pattern BRACKET_PREFIX = Pattern.compile("(?:§[0-9a-fk-or])*\\s*\\[.*?\\]\\s*");
   private static final Pattern GRIEF_NUMBER = Pattern.compile("(ГРИФ\\s*#)\\d+");
   private static final Pattern RANK_SYMBOLS = Pattern.compile("[ꔀꔄꔈꔒꔖꔠꔤꔨꕠꕡꔲꔶꕄꕖꕈꕀꕒꔉꔓꔗꔡꔥꔩꔳꔷꔁꔅꕁꕉꕅꕓ]");
   private final ModeSetting donation;
   private final BooleanSetting ipProtect = this.add(new BooleanSetting("IP Protect", false));
   private final StringSetting rub;

   private String getDonationSymbol() {
      return switch (this.donation.get().toLowerCase(Locale.ROOT)) {
         case "hero" -> "ꔄ";
         case "titan" -> "ꔈ";
         case "avenger" -> "ꔒ";
         case "overlord" -> "ꔖ";
         case "magister" -> "ꔠ";
         case "imperator" -> "ꔤ";
         case "dragon" -> "ꔨ";
         case "d.helper" -> "ꕠ";
         case "bull" -> "ꔲ";
         case "tiger" -> "ꔶ";
         case "dracula" -> "ꕄ";
         case "bunny" -> "ꕖ";
         case "cobra" -> "ꕈ";
         case "hydra" -> "ꕀ";
         case "rabbit" -> "ꕒ";
         case "ml.moder" -> "ꔓ";
         case "moder" -> "ꔗ";
         case "moder+" -> "ꔡ";
         case "st.moder" -> "ꔥ";
         case "glmoder" -> "ꔩ";
         case "mladmin" -> "ꔳ";
         case "admin" -> "ꔷ";
         case "media" -> "ꔁ";
         case "yt" -> "ꔅ";
         case "god" -> "ꕁ";
         default -> "ꔀ";
      };
   }

   public String rubAmount() {
      return this.rub.get();
   }

   private static String protectScoreboardLine(String var0) {
      if (containsIgnoreCase(var0, "Ранг:")) {
         int var1 = var0.toLowerCase(Locale.ROOT).indexOf("ранг:");
         return var0.substring(0, var1 + "Ранг:".length()) + " " + INSTANCE.getDonationSymbol();
      }

      if (containsIgnoreCase(var0, "ГРИФ")) {
         return GRIEF_NUMBER.matcher(var0).replaceAll(var0x -> var0x.group(1) + INSTANCE.grief.get());
      }

      if (!INSTANCE.ipProtect.get()
         || !var0.contains(".ru")
            && !var0.contains(".net")
            && !var0.contains(".com")
            && !var0.contains(".su")
            && !var0.contains(".org")
            && !var0.contains(".me")) {
         if (containsIgnoreCase(var0, "Баланс:")) {
            return replaceValue(var0, "Баланс:", INSTANCE.rub.get());
         } else if (var0.contains("Ник:")) {
            return replaceValue(var0, "Ник:", INSTANCE.getMaskedNickname());
         } else {
            return var0.contains("ник:") ? replaceValue(var0, "ник:", INSTANCE.getMaskedNickname()) : var0;
         }
      } else {
         return "t.me/skycorexyz";
      }
   }

   private static boolean containsIgnoreCase(String var0, String var1) {
      for (int var2 = 0; var2 <= var0.length() - var1.length(); var2++) {
         if (var0.regionMatches(true, var2, var1, 0, var1.length())) {
            return true;
         }
      }

      return false;
   }

   private String getMaskedNickname() {
      return "Protected";
   }

   public static String getCustomName(String var0) {
      if (var0 != null && !var0.isEmpty() && INSTANCE.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player == null) {
            return var0;
         }

         StreamerModeModule.TextCache var2 = TEXT_CACHE.get();
         var2.refresh(var1);
         String var3 = var2.names.get(var0);
         if (var3 != null) {
            return var3;
         }

         String var4 = var0;
         String var5 = var1.getUser() != null ? var1.getUser().getName() : null;
         if (var5 != null && !var5.isEmpty() && var4.contains(var5)) {
            var4 = var4.replace(var5, INSTANCE.getMaskedNickname());
         }

         String var6 = var1.player.getScoreboardName();
         if (var6 != null && !var6.isEmpty() && !var6.equals(var5) && var4.contains(var6)) {
            var4 = var4.replace(var6, INSTANCE.getMaskedNickname());
         }

         if (INSTANCE.ipProtect.get()) {
            var4 = replaceIgnoreCase(var4, "ReallyWorld", "t.me/skycorexyz");
         }

         for (StreamerModeModule.FriendReplacement var8 : var2.friends) {
            var4 = var8.pattern().matcher(var4).replaceAll(var8.replacement());
         }

         var4 = getCleanName(protectScoreboardLine(var4), false);
         var2.names.put(var0, var4);
         return var4;
      } else {
         return var0;
      }
   }

   public String griefNumber() {
      return this.grief.get();
   }

   private static String replaceValue(String var0, String var1, String var2) {
      int var3 = var0.toLowerCase(Locale.ROOT).indexOf(var1.toLowerCase(Locale.ROOT));
      if (var3 < 0) {
         return var0;
      }

      int var4 = var3 + var1.length();

      while (var4 < var0.length() && Character.isWhitespace(var0.charAt(var4))) {
         var4++;
      }

      int var5 = var4;
      boolean var6 = containsIgnoreCase(var1, "Баланс");

      while (var5 < var0.length() && (var6 ? Character.isDigit(var0.charAt(var5)) : !Character.isWhitespace(var0.charAt(var5)))) {
         var5++;
      }

      String var7 = var0.substring(var5);
      if (var6) {
         var7 = var7.replaceFirst("\\d+$", "");
      }

      return var0.substring(0, var3 + var1.length()) + " " + var2 + var7;
   }

   public boolean toggleIpProtection() {
      int var1 = !this.ipProtect.get() ? 1 : 0;
      this.ipProtect.set(var1 != 0);
      return var1 != 0;
   }

   public static Component protectScoreboardText(Component var0) {
      if (var0 != null && INSTANCE.isEnabled()) {
         String var1 = var0.getString();
         String var2 = protectScoreboardString(var1);
         return var1.equals(var2) ? var0 : RecoveredRgClass.replaceLiteral(var0, var1, var2);
      } else {
         return var0;
      }
   }

   public static Component protectTabName(Component var0, String var1) {
      if (var0 != null && INSTANCE.isEnabled()) {
         Component var2 = protectDisplayNames(var0);
         if (RecoveredUeClass.INSTANCE.isFriend(var1) && var2 == var0) {
            String var3 = SkycoreClient.customNames().getDisplay(var1);
            if (var3 == null || var3.isEmpty()) {
               var3 = "Protected";
            }

            if (!var0.getString().contains(var3)) {
               return Component.literal(var3).setStyle(var0.getStyle());
            }
         }

         return var2;
      } else {
         return var0;
      }
   }

   public static String maskOwnNametag(String var0, String var1) {
      if (var0 != null && var1 != null && INSTANCE.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         String var3 = var2.player != null ? var2.player.getScoreboardName() : "";
         if (!var1.equalsIgnoreCase(var3) && !var1.equalsIgnoreCase(INSTANCE.getMaskedNickname())) {
            return var0;
         }

         String var4 = RANK_SYMBOLS.matcher(var0).replaceAll("");
         return INSTANCE.getDonationSymbol() + var4;
      } else {
         return var0;
      }
   }

   public boolean setGrief(String var1) {
      if (var1 != null && var1.matches("[0-9]+") && var1.length() <= this.grief.getMaxLength()) {
         this.grief.set(var1);
         return true;
      } else {
         return false;
      }
   }

   public static Component protectDisplayNames(Component var0) {
      if (var0 != null && INSTANCE.isEnabled()) {
         StreamerModeModule.TextCache var1 = TEXT_CACHE.get();
         var1.refresh(Minecraft.getInstance());
         return var1.displayMask.mask(var0);
      } else {
         return var0;
      }
   }

   public String donationName() {
      return this.donation.get();
   }

   private StreamerModeModule() {
      super("Streamer Mode", "Toggleable streamer privacy protection", Category.MISC);
      this.grief = this.add(new StringSetting("Grief", "67", 32));
      this.rub = this.add(new StringSetting("Rub", "15", 512));
      this.donation = new ModeSetting(
         "Donation",
         "Player",
         "Player",
         "Hero",
         "Titan",
         "Avenger",
         "Overlord",
         "Magister",
         "Imperator",
         "Dragon",
         "D.Helper",
         "Bull",
         "Tiger",
         "Dracula",
         "Bunny",
         "Cobra",
         "Hydra",
         "Rabbit",
         "Ml.Moder",
         "Moder",
         "Moder+",
         "St.Moder",
         "GlModer",
         "MlAdmin",
         "Admin",
         "Media",
         "YT",
         "God"
      );
      this.add(this.donation);
   }

   public boolean setDonation(String var1) {
      if (var1 == null) {
         return false;
      }

      for (String var3 : this.donation.getModes()) {
         if (var3.equalsIgnoreCase(var1.trim())) {
            this.donation.set(var3);
            return true;
         }
      }

      return false;
   }

   private static String replaceIgnoreCase(String var0, String var1, String var2) {
      if (!containsIgnoreCase(var0, var1)) {
         return var0;
      }

      StringBuilder var3 = new StringBuilder(var0.length());
      String var4 = var0.toLowerCase(Locale.ROOT);
      String var5 = var1.toLowerCase(Locale.ROOT);
      int var6 = 0;

      int var7;
      while ((var7 = var4.indexOf(var5, var6)) >= 0) {
         var3.append(var0, var6, var7).append(var2);
         var6 = var7 + var1.length();
      }

      return var3.append(var0, var6, var0.length()).toString();
   }

   public static String getCustomName() {
      if (INSTANCE.isEnabled()) {
         return INSTANCE.getMaskedNickname();
      }

      Minecraft var0 = Minecraft.getInstance();
      return var0.player != null ? var0.player.getScoreboardName() : "";
   }

   public static String protectScoreboardString(String var0) {
      if (var0 != null && INSTANCE.isEnabled()) {
         StreamerModeModule.TextCache var1 = TEXT_CACHE.get();
         var1.refresh(Minecraft.getInstance());
         return var1.scoreboard.computeIfAbsent(var0, StreamerModeModule::protectScoreboardLine);
      } else {
         return var0;
      }
   }

   public boolean setRub(String var1) {
      if (var1 != null && var1.matches("[0-9]+") && var1.length() <= this.rub.getMaxLength()) {
         this.rub.set(var1);
         return true;
      } else {
         return false;
      }
   }

   public List<String> donations() {
      return this.donation.getModes();
   }

   public static String getCleanName(String var0, boolean var1) {
      if (var0 == null || var0.isEmpty() || !INSTANCE.isEnabled()) {
         return var0;
      }

      if (var0.indexOf(91) < 0) {
         return var0;
      }

      String var2 = var0;

      String var3;
      do {
         var3 = var2;
         var2 = BRACKET_PREFIX.matcher(var2).replaceAll("");
      } while (!var2.equals(var3));

      return var2.trim().isEmpty() ? var0 : var2;
   }

   public boolean shouldHidePrefixes() {
      return true;
   }

   public record FriendReplacement(Pattern pattern, String replacement) {
      public FriendReplacement {
      }
   }

   public static final class TextCache {
      private List<StreamerModeModule.FriendReplacement> friends;
      private final Map<String, String> scoreboard;
      private int settings;
      private String rub;
      private String donation;
      private RecoveredRnClass displayMask;
      private String sessionName;
      private final Map<String, String> names = boundedCache();
      private String grief;
      private long friendsRevision;
      private String scoreboardName;
      private long customNamesRevision;

      private void refresh(Minecraft var1) {
         long var2 = RecoveredUeClass.INSTANCE.revision();
         long var4 = SkycoreClient.customNames().revision();
         int var6 = StreamerModeModule.INSTANCE.ipProtect.get() ? 1 : 0;
         String var7 = StreamerModeModule.INSTANCE.donation.get();
         String var8 = StreamerModeModule.INSTANCE.grief.get();
         String var9 = StreamerModeModule.INSTANCE.rub.get();
         String var10 = var1.getUser() != null ? var1.getUser().getName() : null;
         String var11 = var1.player != null ? var1.player.getScoreboardName() : null;
         int var12 = this.displayMask != null
               && this.friendsRevision == var2
               && this.customNamesRevision == var4
               && Objects.equals(this.sessionName, var10)
               && Objects.equals(this.scoreboardName, var11)
            ? 0
            : 1;
         if (this.friendsRevision != var2 || this.customNamesRevision != var4) {
            ArrayList var13 = new ArrayList();

            for (String var15 : RecoveredUeClass.INSTANCE.getFriends()) {
               String var16 = SkycoreClient.customNames().getDisplay(var15);
               String var17 = var16 != null && !var16.isEmpty() ? var16 : "Protected";
               var13.add(
                  new StreamerModeModule.FriendReplacement(
                     Pattern.compile("(?i)(?<![A-Za-z0-9_])" + Pattern.quote(var15) + "(?![A-Za-z0-9_])"), Matcher.quoteReplacement(var17)
                  )
               );
            }

            this.friends = List.copyOf(var13);
            this.names.clear();
            this.friendsRevision = var2;
            this.customNamesRevision = var4;
         }

         if (var12 != 0) {
            LinkedHashMap var19 = new LinkedHashMap();

            for (String var21 : RecoveredUeClass.INSTANCE.getFriends()) {
               String var22 = SkycoreClient.customNames().getDisplay(var21);
               var19.put(var21, var22 != null && !var22.isEmpty() ? var22 : "Protected");
            }

            if (var10 != null && !var10.isEmpty()) {
               var19.put(var10, StreamerModeModule.INSTANCE.getMaskedNickname());
            }

            if (var11 != null && !var11.isEmpty()) {
               var19.put(var11, StreamerModeModule.INSTANCE.getMaskedNickname());
            }

            this.displayMask = new RecoveredRnClass(var19);
         }

         if (this.settings != var6
            || !Objects.equals(this.donation, var7)
            || !Objects.equals(this.grief, var8)
            || !Objects.equals(this.rub, var9)
            || !Objects.equals(this.sessionName, var10)
            || !Objects.equals(this.scoreboardName, var11)) {
            this.names.clear();
            this.scoreboard.clear();
            this.settings = var6;
            this.donation = var7;
            this.grief = var8;
            this.rub = var9;
            this.sessionName = var10;
            this.scoreboardName = var11;
         }
      }

      private TextCache() {
         this.scoreboard = boundedCache();
         this.friendsRevision = -1L;
         this.customNamesRevision = -1L;
         this.settings = -1;
         this.friends = List.of();
      }

      private static Map<String, String> boundedCache() {
         class Anonymous1 extends LinkedHashMap<String, String> {
            public Anonymous1(int var1, float var2, boolean var3) {
               super(var1, var2, var3);
            }

            @Override
            public boolean removeEldestEntry(Entry<String, String> var1) {
               return this.size() > 2048;
            }
         }

         return new Anonymous1(256, 0.75F, true);
      }
   }
}
