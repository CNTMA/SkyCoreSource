package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;

public final class RecoveredRnClass {
   private final Map<String, String> aliases = new LinkedHashMap<>();
   private final Pattern names;

   private static void appendRange(MutableComponent var0, StringBuilder var1, List<Style> var2, int var3, int var4) {
      while (var3 < var4) {
         Style var5 = var2.get(var3);
         int var6 = var3 + 1;

         while (var6 < var4 && var5.equals(var2.get(var6))) {
            var6++;
         }

         var0.append(Component.literal(var1.substring(var3, var6)).setStyle(var5));
         var3 = var6;
      }
   }

   public RecoveredRnClass(Map<String, String> var1) {
      var1.forEach((var1x, var2x) -> {
         if (var1x != null && !var1x.isEmpty() && var2x != null && !var2x.isEmpty()) {
            this.aliases.put(var1x.toLowerCase(Locale.ROOT), var2x);
         }
      });
      String var2 = this.aliases
         .keySet()
         .stream()
         .sorted(Comparator.comparingInt(String::length).reversed())
         .map(Pattern::quote)
         .collect(Collectors.joining("|"));
      this.names = var2.isEmpty() ? null : Pattern.compile("(?i)(?<![A-Za-z0-9_])(?:" + var2 + ")(?![A-Za-z0-9_])");
   }

   public Component mask(Component var1) {
      if (var1 != null && this.names != null) {
         StringBuilder var2 = new StringBuilder();
         ArrayList var3 = new ArrayList();
         var1.visit((var2xx, var3xx) -> {
            StringDecomposer.iterateFormatted(var3xx, 0, var2xx, var2xx, (var2xxxx, var3xxx, var4x) -> {
               var2.appendCodePoint(var4x);

               for (int var5x = 0; var5x < Character.charCount(var4x); var5x++) {
                  var3.add(var3xxx);
               }

               return true;
            });
            return Optional.empty();
         }, Style.EMPTY);
         Matcher var4 = this.names.matcher(var2);
         if (!var4.find()) {
            return var1;
         }

         MutableComponent var5 = Component.empty();
         int var6 = 0;

         do {
            appendRange(var5, var2, var3, var6, var4.start());
            var5.append(Component.literal(this.aliases.get(var4.group().toLowerCase(Locale.ROOT))).setStyle((Style)var3.get(var4.start())));
            var6 = var4.end();
         } while (var4.find());

         appendRange(var5, var2, var3, var6, var2.length());
         return var5;
      } else {
         return var1;
      }
   }
}
