package ru.skycore.recovered;

import java.util.ArrayList;

public final class RecoveredNcClass {
   private RecoveredNcClass() {
   }

   private static Integer parseColor(String var0, int var1, int var2) {
      if ("reset".equalsIgnoreCase(var0)) {
         return var1;
      }

      boolean var3 = var0.regionMatches(true, 0, "rgba(", 0, 5);
      boolean var4 = var0.regionMatches(true, 0, "rgb(", 0, 4);
      if ((var3 || var4) && var0.endsWith(")")) {
         String[] var5 = var0.substring(var3 ? 5 : 4, var0.length() - 1).split(",", -1);
         if (var5.length != (var3 ? 4 : 3)) {
            return null;
         }

         try {
            int[] var6 = new int[var5.length];

            for (int var7 = 0; var7 < var6.length; var7++) {
               var6[var7] = Integer.parseInt(var5[var7].trim());
               if (var6[var7] < 0 || var6[var7] > 255) {
                  return null;
               }
            }

            int var12 = var3 ? var6[3] : var2 >>> 24;
            return var12 << 24 | var6[0] << 16 | var6[1] << 8 | var6[2];
         } catch (NumberFormatException var11) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static RecoveredNcClass.Parsed parse(String var0, int var1) {
      StringBuilder var2 = new StringBuilder(var0.length());
      ArrayList var3 = new ArrayList(var0.length());
      int var4 = var1;
      int var5 = 0;

      while (var5 < var0.length()) {
         if (var0.charAt(var5) == 167 && var5 + 1 < var0.length() && "0123456789abcdefklmnor".indexOf(Character.toLowerCase(var0.charAt(var5 + 1))) >= 0) {
            var5 += 2;
         } else {
            if (var0.startsWith("${", var5)) {
               int var6 = var0.indexOf(125, var5 + 2);
               if (var6 >= 0) {
                  String var7 = var0.substring(var5 + 2, var6);
                  Integer var8 = parseColor(var7, var1, var4);
                  if (var8 != null) {
                     var4 = var8;
                     var5 = var6 + 1;
                     continue;
                  }
               }
            }

            int var13 = var0.codePointAt(var5);
            var2.appendCodePoint(var13);
            var3.add(var4);
            var5 += Character.charCount(var13);
         }
      }

      int[] var12 = new int[var3.size()];

      for (int var14 = 0; var14 < var12.length; var14++) {
         var12[var14] = (Integer)var3.get(var14);
      }

      return new RecoveredNcClass.Parsed(var2.toString(), var12);
   }

   public record Parsed(String text, int[] colors) {
      public Parsed {
      }
   }
}
