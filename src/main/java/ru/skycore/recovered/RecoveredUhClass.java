package ru.skycore.recovered;

import ru.skycore.module.Category;

public final class RecoveredUhClass {
   public static final String MOVEMENT = "d";
   public static final String LOGO = "a";
   public static final String THEMES = "h";
   public static final String PLAYER = "e";
   public static final String TRASH = "m";
   public static final String MISC = "g";
   public static final String MONITOR = "g";
   public static final String FILTERS = "o";
   public static final String SKYCORE_LOGO = "a";
   public static final String COSMETICS = "f";
   public static final String CHECK = "n";
   public static final String CONFIGS = "i";
   public static final String SEARCH = "b";
   public static final String TEXT = "l";
   public static final String COMBAT = "c";
   public static final String COMMAND = "k";
   public static final String CHEVRON = "j";
   public static final String RENDER = "g";

   public static String category(Category var0) {
      return switch (var0) {
         case COMBAT -> "c";
         case MOVEMENT -> "d";
         case PLAYER -> "e";
         case RENDER -> "g";
         case MISC -> "g";
      };
   }

   private RecoveredUhClass() {
   }
}
