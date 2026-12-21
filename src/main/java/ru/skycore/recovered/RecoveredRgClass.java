package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;

public final class RecoveredRgClass {
   private static final Map<Integer, String> MSDF_SYMBOL_REPLACEMENTS = new HashMap<>();
   private static final Map<Integer, Integer> RANK_COLORS = new HashMap<>();

   private static int applyOpacity(int var0, float var1) {
      int var2 = Math.round(Math.min(1.0F, Math.max(0.0F, var1)) * 255.0F);
      return var2 << 24 | var0 & 16777215;
   }

   public static int getGradientColorForReplacement(int var0, int var1, int var2, float var3, int var4) {
      if (var2 <= 1) {
         return applyOpacity(var4, var3);
      }

      Integer var5 = RANK_COLORS.get(var0);
      if (var5 == null) {
         return applyOpacity(var4, var3);
      }

      int var6 = darken(var5, 0.8F);
      float var7 = (float)var1 / (var2 - 1);
      int var8 = interpolate(var6, var5, var7);
      return applyOpacity(var8, var3);
   }

   public static Component sanitizeDisplayText(Component var0) {
      if (var0 == null) {
         return Component.empty();
      }

      MutableComponent var1 = Component.empty();
      sanitizeDisplayText(var1, var0);
      return var1;
   }

   public static Component stripRankSymbols(Component var0) {
      if (var0 == null) {
         return Component.empty();
      }

      MutableComponent var1 = Component.empty();
      var0.getVisualOrderText().accept((var1xx, var2, var3) -> {
         if (!isRankCodePoint(var3)) {
            appendDisplayCodePoint(var1, var3, var2);
         }

         return true;
      });
      return var1;
   }

   private static void appendSanitizedLiteral(MutableComponent var0, String var1, Style var2) {
      Style var3 = var2;
      StringBuilder var4 = new StringBuilder();
      int var5 = 0;

      while (var5 < var1.length()) {
         int var6 = var1.codePointAt(var5);
         int var7 = Character.charCount(var6);
         if (var6 == 167 && var5 + var7 < var1.length()) {
            if (!var4.isEmpty()) {
               var0.append(Component.literal(var4.toString()).setStyle(var3));
               var4.setLength(0);
            }

            char var8 = var1.charAt(var5 + var7);
            ChatFormatting var9 = ChatFormatting.getByCode(var8);
            if (var9 != null) {
               var3 = var9 == ChatFormatting.RESET ? var2 : var3.applyFormat(var9);
            }

            var5 += var7 + 1;
         } else if (!isDisplayChar(var6)) {
            var5 += var7;
         } else {
            var4.appendCodePoint(var6);
            var5 += var7;
         }
      }

      if (!var4.isEmpty()) {
         var0.append(Component.literal(var4.toString()).setStyle(var3));
      }
   }

   private static String replaceCodePointForMsdf(int var0) {
      return MSDF_SYMBOL_REPLACEMENTS.get(var0);
   }

   private static boolean shouldStripDisplayCodePoint(int var0) {
      String var1 = replaceCodePointForMsdf(var0);
      if (var1 != null && var1.isEmpty()) {
         return true;
      } else if (var1 != null) {
         return false;
      } else if (Character.isISOControl(var0)) {
         return true;
      } else {
         int var2 = Character.getType(var0);
         if (var2 == 16 || var2 == 18 || var2 == 19) {
            return true;
         } else if (var0 >= 57344 && var0 <= 63743) {
            return true;
         } else if (var0 >= 40960 && var0 <= 42239) {
            return true;
         } else if (var0 >= 8203 && var0 <= 8207) {
            return true;
         } else {
            return var0 >= 8288 && var0 <= 8303 ? true : var0 >= 65024 && var0 <= 65039;
         }
      }
   }

   private static void sanitizeDisplayText(MutableComponent var0, Component var1) {
      ComponentContents var2 = var1.getContents();
      Style var3 = var1.getStyle();
      if (var2 instanceof PlainTextContents var4) {
         appendSanitizedLiteral(var0, var4.text(), var3);
      }

      for (Component var5 : var1.getSiblings()) {
         sanitizeDisplayText(var0, var5);
      }
   }

   private static int darken(int var0, float var1) {
      int var2 = (int)((var0 >> 16 & 0xFF) * var1);
      int var3 = (int)((var0 >> 8 & 0xFF) * var1);
      int var4 = (int)((var0 & 0xFF) * var1);
      return rgb(var2, var3, var4);
   }

   public static boolean isVoiceIndicator(int var0) {
      return var0 == 9679
         || var0 == 9675
         || var0 == 9673
         || var0 == 9672
         || var0 == 8226
         || var0 == 183
         || var0 == 8729
         || var0 == 11044
         || var0 == 9899
         || var0 == 9898
         || var0 == 128994
         || var0 == 128308
         || var0 == 128992
         || var0 == 128993;
   }

   private static void appendDisplayCodePoint(MutableComponent var0, int var1, Style var2) {
      var0.append(Component.literal(new String(Character.toChars(var1))).setStyle(var2));
   }

   private RecoveredRgClass() {
   }

   public static Component replace(Component var0, String var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         MutableComponent var3 = Component.empty().setStyle(var0.getStyle());
         appendReplaced(var3, var0, var1, var2);
         return var3;
      } else {
         return var0;
      }
   }

   private static int rgb(int var0, int var1, int var2) {
      return var0 << 16 | var1 << 8 | var2;
   }

   public static Component replaceLiteral(Component var0, String var1, String var2) {
      if (var0 == null) {
         return null;
      }

      String var3 = var0.getString();
      if (!var3.toLowerCase().contains(var1.toLowerCase())) {
         return var0;
      }

      var3 = var3.replaceAll("(?i)" + Pattern.quote(var1), var2);
      MutableComponent var4 = Component.empty();
      List<RecoveredRgClass.StyledChar> var5 = flatten(var0);
      int var6 = 0;

      for (int var7 = 0; var7 < var3.length(); var7++) {
         Style var8 = var6 < var5.size() ? var5.get(var6).style() : Style.EMPTY;
         var4.append(Component.literal(String.valueOf(var3.charAt(var7))).setStyle(var8));
         var6++;
      }

      return var4;
   }

   private static int interpolate(int var0, int var1, float var2) {
      int var3 = var0 >> 16 & 0xFF;
      int var4 = var0 >> 8 & 0xFF;
      int var5 = var0 & 0xFF;
      int var6 = var1 >> 16 & 0xFF;
      int var7 = var1 >> 8 & 0xFF;
      int var8 = var1 & 0xFF;
      return rgb(Math.round(var3 + (var6 - var3) * var2), Math.round(var4 + (var7 - var4) * var2), Math.round(var5 + (var8 - var5) * var2));
   }

   public static String replaceCodePoint(int var0) {
      return replaceCodePointForMsdf(var0);
   }

   public static Component replaceSymbols(Component var0) {
      if (var0.getString().contains("◆")) {
         var0 = replace(var0, "◆", "@");
      }

      if (var0.getString().contains("┃")) {
         var0 = replace(var0, "┃", "|");
      }

      if (var0.getString().contains("\ud83d\udd25")) {
         var0 = replace(var0, "\ud83d\udd25", "@");
      }

      if (var0.getString().contains("ᴀ")) {
         var0 = replace(var0, "ᴀ", "A");
      }

      if (var0.getString().contains("ʙ")) {
         var0 = replace(var0, "ʙ", "B");
      }

      if (var0.getString().contains("ᴄ")) {
         var0 = replace(var0, "ᴄ", "C");
      }

      if (var0.getString().contains("ᴅ")) {
         var0 = replace(var0, "ᴅ", "D");
      }

      if (var0.getString().contains("ᴇ")) {
         var0 = replace(var0, "ᴇ", "E");
      }

      if (var0.getString().contains("ғ")) {
         var0 = replace(var0, "ғ", "F");
      }

      if (var0.getString().contains("ɢ")) {
         var0 = replace(var0, "ɢ", "G");
      }

      if (var0.getString().contains("ʜ")) {
         var0 = replace(var0, "ʜ", "H");
      }

      if (var0.getString().contains("ɪ")) {
         var0 = replace(var0, "ɪ", "I");
      }

      if (var0.getString().contains("ᴊ")) {
         var0 = replace(var0, "ᴊ", "J");
      }

      if (var0.getString().contains("ᴋ")) {
         var0 = replace(var0, "ᴋ", "K");
      }

      if (var0.getString().contains("ʟ")) {
         var0 = replace(var0, "ʟ", "L");
      }

      if (var0.getString().contains("ᴍ")) {
         var0 = replace(var0, "ᴍ", "M");
      }

      if (var0.getString().contains("ɴ")) {
         var0 = replace(var0, "ɴ", "N");
      }

      if (var0.getString().contains("ꜱ")) {
         var0 = replace(var0, "ꜱ", "S");
      }

      if (var0.getString().contains("ᴏ")) {
         var0 = replace(var0, "ᴏ", "O");
      }

      if (var0.getString().contains("ᴘ")) {
         var0 = replace(var0, "ᴘ", "P");
      }

      if (var0.getString().contains("ǫ")) {
         var0 = replace(var0, "ǫ", "Q");
      }

      if (var0.getString().contains("ʀ")) {
         var0 = replace(var0, "ʀ", "R");
      }

      if (var0.getString().contains("ᴛ")) {
         var0 = replace(var0, "ᴛ", "T");
      }

      if (var0.getString().contains("ᴜ")) {
         var0 = replace(var0, "ᴜ", "U");
      }

      if (var0.getString().contains("ᴠ")) {
         var0 = replace(var0, "ᴠ", "V");
      }

      if (var0.getString().contains("ᴡ")) {
         var0 = replace(var0, "ᴡ", "W");
      }

      if (var0.getString().contains("ꜰ")) {
         var0 = replace(var0, "ꜰ", "F");
      }

      if (var0.getString().contains("ʏ")) {
         var0 = replace(var0, "ʏ", "Y");
      }

      if (var0.getString().contains("ᴢ")) {
         var0 = replace(var0, "ᴢ", "Z");
      }

      return var0;
   }

   private static List<RecoveredRgClass.StyledChar> flatten(Component var0) {
      ArrayList var1 = new ArrayList();
      collect(var0, var1);
      return var1;
   }

   public static boolean isDisplayChar(int var0) {
      if (isVoiceIndicator(var0)) {
         return true;
      } else if (shouldStripDisplayCodePoint(var0)) {
         return false;
      } else if (replaceCodePointForMsdf(var0) != null) {
         return true;
      } else if (var0 == 32 || var0 == 95 || var0 == 45 || var0 == 46 || var0 == 124 || var0 == 64) {
         return true;
      } else if (var0 >= 48 && var0 <= 57) {
         return true;
      } else if (var0 >= 65 && var0 <= 90) {
         return true;
      } else {
         return var0 >= 97 && var0 <= 122 ? true : var0 >= 1024 && var0 <= 1279;
      }
   }

   private static void appendReplaced(MutableComponent var0, Component var1, String var2, String var3) {
      ComponentContents var4 = var1.getContents();
      Style var5 = var1.getStyle();
      if (var4 instanceof PlainTextContents var6) {
         Pattern var7 = Pattern.compile(Pattern.quote(var2), 2);
         String var8 = var7.matcher(var6.text()).replaceAll(var3);
         var0.append(Component.literal(var8).setStyle(var5));
      }

      for (Component var13 : var1.getSiblings()) {
         appendReplaced(var0, var13, var2, var3);
      }
   }

   private static void collect(Component var0, List<RecoveredRgClass.StyledChar> var1) {
      Style var2 = var0.getStyle();
      if (var0.getContents() instanceof PlainTextContents var3) {
         String var10 = var3.text();

         for (int var5 = 0; var5 < var10.length(); var5++) {
            var1.add(new RecoveredRgClass.StyledChar(var10.charAt(var5), var2));
         }
      }

      for (Component var11 : var0.getSiblings()) {
         collect(var11, var1);
      }
   }

   public static Component truncateAfterPlayerName(Component var0, String var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         MutableComponent var2 = Component.empty();
         ArrayList var3 = new ArrayList();
         var0.getVisualOrderText().accept((var1x, var2x, var3xx) -> {
            var3.add(new RecoveredRgClass.OrderedChar(var2x, var3xx));
            return true;
         });
         int var4 = 0;
         byte var5 = 0;
         byte var6 = 0;

         for (Object recoveredElement408 : var3) {
            RecoveredRgClass.OrderedChar var8 = (RecoveredRgClass.OrderedChar)recoveredElement408;
            int var9 = var8.codePoint;
            Style var10 = var8.style;
            if (isDisplayChar(var9)) {
               String var11 = replaceCodePointForMsdf(var9);
               if (var11 != null) {
                  if (!var11.isEmpty()) {
                     appendDisplayCodePoint(var2, var9, var10);
                     var4 = 0;
                     var6 = 0;
                  }
               } else {
                  String var12 = new String(Character.toChars(var9));
                  char var13 = var12.charAt(0);
                  if (var5 == 0) {
                     var2.append(Component.literal(var12).setStyle(var10));
                     if (var13 == var1.charAt(var4)) {
                        if (++var4 == var1.length()) {
                           var5 = 1;
                           var6 = 1;
                        }
                     } else {
                        var4 = var13 == var1.charAt(0) ? 1 : 0;
                     }
                  } else {
                     if (var6 == 0 || !Character.isDigit(var13)) {
                        break;
                     }

                     var2.append(Component.literal(var12).setStyle(var10));
                  }
               }
            }
         }

         return (Component)(var2.getString().isEmpty() ? var0 : var2);
      } else {
         return (Component)(var0 == null ? Component.empty() : var0);
      }
   }

   public static String replaceSymbols(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         StringBuilder var1 = new StringBuilder(var0.length() + 8);
         int var2 = 0;

         while (var2 < var0.length()) {
            int var3 = var0.codePointAt(var2);
            int var4 = Character.charCount(var3);
            if (var3 == 42327 && var2 + var4 < var0.length() && var0.charAt(var2 + var4) == 'ꕘ') {
               var1.append("SPONSOR");
               var2 += var4 + 1;
            } else {
               String var5 = replaceCodePointForMsdf(var3);
               if (var5 != null) {
                  var1.append(var5);
               } else {
                  var1.appendCodePoint(var3);
               }

               var2 += var4;
            }
         }

         return var1.toString();
      } else {
         return var0;
      }
   }

   public static String toQwerty(String var0) {
      return var0.replace("й", "q")
         .replace("ц", "w")
         .replace("у", "e")
         .replace("к", "r")
         .replace("е", "t")
         .replace("н", "y")
         .replace("г", "u")
         .replace("ш", "i")
         .replace("щ", "o")
         .replace("з", "p")
         .replace("х", "[")
         .replace("ъ", "]")
         .replace("ф", "a")
         .replace("ы", "s")
         .replace("в", "d")
         .replace("а", "f")
         .replace("п", "g")
         .replace("р", "h")
         .replace("о", "j")
         .replace("л", "k")
         .replace("д", "l")
         .replace("ж", ";")
         .replace("э", "'")
         .replace("я", "z")
         .replace("ч", "x")
         .replace("с", "c")
         .replace("м", "v")
         .replace("и", "b")
         .replace("т", "n")
         .replace("ь", "m")
         .replace("б", ",")
         .replace("ю", ".")
         .replace("ё", "`")
         .replace("Й", "Q")
         .replace("Ц", "W")
         .replace("У", "E")
         .replace("К", "R")
         .replace("Е", "T")
         .replace("Н", "Y")
         .replace("Г", "U")
         .replace("Ш", "I")
         .replace("Щ", "O")
         .replace("З", "P")
         .replace("Х", "{")
         .replace("Ъ", "}")
         .replace("Ф", "A")
         .replace("Ы", "S")
         .replace("В", "D")
         .replace("А", "F")
         .replace("П", "G")
         .replace("Р", "H")
         .replace("О", "J")
         .replace("Л", "K")
         .replace("Д", "L")
         .replace("Ж", ":")
         .replace("Э", "\"")
         .replace("Я", "Z")
         .replace("Ч", "X")
         .replace("С", "C")
         .replace("М", "V")
         .replace("И", "B")
         .replace("Т", "N")
         .replace("Ь", "M")
         .replace("Б", "<")
         .replace("Ю", ">")
         .replace("Ё", "~");
   }

   public static boolean isRankCodePoint(int var0) {
      if (var0 >= 42240 && var0 <= 42559) {
         return true;
      }

      String var1 = replaceCodePointForMsdf(var0);
      return var1 != null && var1.length() > 1;
   }

   static {
      MSDF_SYMBOL_REPLACEMENTS.put(9889, "");
      MSDF_SYMBOL_REPLACEMENTS.put(9733, "");
      MSDF_SYMBOL_REPLACEMENTS.put(42240, "PLAYER");
      MSDF_SYMBOL_REPLACEMENTS.put(42244, "HERO");
      MSDF_SYMBOL_REPLACEMENTS.put(42248, "TITAN");
      MSDF_SYMBOL_REPLACEMENTS.put(42258, "AVENGER");
      MSDF_SYMBOL_REPLACEMENTS.put(42262, "OVERLORD");
      MSDF_SYMBOL_REPLACEMENTS.put(42272, "MAGISTER");
      MSDF_SYMBOL_REPLACEMENTS.put(42276, "IMPERATOR");
      MSDF_SYMBOL_REPLACEMENTS.put(42280, "DRAGON");
      MSDF_SYMBOL_REPLACEMENTS.put(42336, "D.HELPER");
      MSDF_SYMBOL_REPLACEMENTS.put(42290, "BULL");
      MSDF_SYMBOL_REPLACEMENTS.put(42294, "TIGER");
      MSDF_SYMBOL_REPLACEMENTS.put(42308, "DRACULA");
      MSDF_SYMBOL_REPLACEMENTS.put(42326, "BUNNY");
      MSDF_SYMBOL_REPLACEMENTS.put(42312, "COBRA");
      MSDF_SYMBOL_REPLACEMENTS.put(42304, "HYDRA");
      MSDF_SYMBOL_REPLACEMENTS.put(42322, "RABBIT");
      MSDF_SYMBOL_REPLACEMENTS.put(42249, "HELPER");
      MSDF_SYMBOL_REPLACEMENTS.put(42259, "ML.MODER");
      MSDF_SYMBOL_REPLACEMENTS.put(42263, "MODER");
      MSDF_SYMBOL_REPLACEMENTS.put(42273, "MODER+");
      MSDF_SYMBOL_REPLACEMENTS.put(42277, "ST.MODER");
      MSDF_SYMBOL_REPLACEMENTS.put(42281, "GL.MODER");
      MSDF_SYMBOL_REPLACEMENTS.put(42291, "ML.ADMIN");
      MSDF_SYMBOL_REPLACEMENTS.put(42295, "ADMIN");
      MSDF_SYMBOL_REPLACEMENTS.put(42241, "MEDIA");
      MSDF_SYMBOL_REPLACEMENTS.put(42245, "YT");
      MSDF_SYMBOL_REPLACEMENTS.put(42305, "GOD");
      MSDF_SYMBOL_REPLACEMENTS.put(42313, "PEGAS");
      MSDF_SYMBOL_REPLACEMENTS.put(42327, "SPONSOR");
      MSDF_SYMBOL_REPLACEMENTS.put(42328, "");
      MSDF_SYMBOL_REPLACEMENTS.put(42242, "D.MODER");
      MSDF_SYMBOL_REPLACEMENTS.put(9670, "@");
      MSDF_SYMBOL_REPLACEMENTS.put(9475, "|");
      MSDF_SYMBOL_REPLACEMENTS.put(128293, "@");
      MSDF_SYMBOL_REPLACEMENTS.put(7424, "A");
      MSDF_SYMBOL_REPLACEMENTS.put(665, "B");
      MSDF_SYMBOL_REPLACEMENTS.put(7428, "C");
      MSDF_SYMBOL_REPLACEMENTS.put(7429, "D");
      MSDF_SYMBOL_REPLACEMENTS.put(7431, "E");
      MSDF_SYMBOL_REPLACEMENTS.put(42800, "F");
      MSDF_SYMBOL_REPLACEMENTS.put(610, "G");
      MSDF_SYMBOL_REPLACEMENTS.put(668, "H");
      MSDF_SYMBOL_REPLACEMENTS.put(618, "I");
      MSDF_SYMBOL_REPLACEMENTS.put(7434, "J");
      MSDF_SYMBOL_REPLACEMENTS.put(7435, "K");
      MSDF_SYMBOL_REPLACEMENTS.put(671, "L");
      MSDF_SYMBOL_REPLACEMENTS.put(7437, "M");
      MSDF_SYMBOL_REPLACEMENTS.put(628, "N");
      MSDF_SYMBOL_REPLACEMENTS.put(7439, "O");
      MSDF_SYMBOL_REPLACEMENTS.put(7448, "P");
      MSDF_SYMBOL_REPLACEMENTS.put(491, "Q");
      MSDF_SYMBOL_REPLACEMENTS.put(640, "R");
      MSDF_SYMBOL_REPLACEMENTS.put(7451, "T");
      MSDF_SYMBOL_REPLACEMENTS.put(7452, "U");
      MSDF_SYMBOL_REPLACEMENTS.put(42801, "S");
      MSDF_SYMBOL_REPLACEMENTS.put(7456, "V");
      MSDF_SYMBOL_REPLACEMENTS.put(7457, "W");
      MSDF_SYMBOL_REPLACEMENTS.put(7521, "X");
      MSDF_SYMBOL_REPLACEMENTS.put(655, "Y");
      MSDF_SYMBOL_REPLACEMENTS.put(7458, "Z");
      RANK_COLORS.put(42240, rgb(120, 120, 120));
      RANK_COLORS.put(42244, rgb(100, 113, 251));
      RANK_COLORS.put(42248, rgb(214, 200, 42));
      RANK_COLORS.put(42258, rgb(101, 189, 56));
      RANK_COLORS.put(42262, rgb(85, 255, 255));
      RANK_COLORS.put(42272, rgb(202, 130, 60));
      RANK_COLORS.put(42276, rgb(202, 60, 60));
      RANK_COLORS.put(42280, rgb(245, 51, 238));
      RANK_COLORS.put(42336, rgb(214, 200, 42));
      RANK_COLORS.put(42290, rgb(121, 81, 202));
      RANK_COLORS.put(42294, rgb(202, 130, 60));
      RANK_COLORS.put(42308, rgb(202, 60, 60));
      RANK_COLORS.put(42326, rgb(68, 65, 66));
      RANK_COLORS.put(42312, rgb(127, 214, 86));
      RANK_COLORS.put(42304, rgb(92, 120, 7));
      RANK_COLORS.put(42322, rgb(120, 120, 120));
      RANK_COLORS.put(42249, rgb(214, 200, 42));
      RANK_COLORS.put(42259, rgb(100, 113, 251));
      RANK_COLORS.put(42263, rgb(100, 113, 251));
      RANK_COLORS.put(42273, rgb(121, 81, 202));
      RANK_COLORS.put(42277, rgb(100, 113, 251));
      RANK_COLORS.put(42281, rgb(121, 81, 202));
      RANK_COLORS.put(42291, rgb(64, 151, 214));
      RANK_COLORS.put(42295, rgb(202, 60, 60));
      RANK_COLORS.put(42241, rgb(121, 81, 202));
      RANK_COLORS.put(42245, rgb(255, 255, 255));
      RANK_COLORS.put(42305, rgb(214, 200, 42));
      RANK_COLORS.put(42313, rgb(238, 171, 32));
      RANK_COLORS.put(42327, rgb(255, 215, 0));
   }

   public static final class OrderedChar {
      private final Style style;
      private final int codePoint;

      private OrderedChar(Style var1, int var2) {
         this.style = var1;
         this.codePoint = var2;
      }
   }

   public record StyledChar(char c, Style style) {
      public StyledChar {
      }
   }
}
