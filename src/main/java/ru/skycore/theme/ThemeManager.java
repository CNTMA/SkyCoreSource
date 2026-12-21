package ru.skycore.theme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ThemeManager {
   private static final Theme DEFAULT_THEME = new Theme(
      "light-purple", "Light Purple", -2836993, -1207038195, -1207038195, -1207038195, -1, -1191182337, 2063597567
   );
   private Integer textOverride;
   private Theme current;
   private Integer tertiaryOverride;
   private Integer accentOverride;
   private final List<Theme> themes;
   private Integer secondaryOverride;
   private Integer backgroundGuiOverride;
   private Integer backgroundHudOverride;
   private static final List<Theme> BUILTIN_THEMES = List.of(
      new Theme("rose", "Rose", -20575, -1207038195, -1207038195, -1207038195, -1, -1191182337, 2063597567),
      new Theme("orange", "Orange", -14943, -1207038195, -1207038195, -1207038195, -1, -1191182337, 2063597567),
      new Theme("sun", "Sun", -4959, -1207038195, -1207038195, -1207038195, -1, -1191182337, 2063597567),
      paletteTheme("lime", "Lime", -4194399),
      new Theme("skycore", "Skycore", -10388481, -1072425709, -1072425709, -1072425709, -1, -1023410177, -2097152001),
      paletteTheme("sky-blue", "Sky Blue", -10634241),
      paletteTheme("light-blue", "Light Blue", -5249281),
      paletteTheme("purple", "Purple", -5868033),
      DEFAULT_THEME,
      paletteTheme("pink", "Pink", -29749),
      paletteTheme("deep-blue", "Deep Blue", -12093953),
      paletteTheme("electric-cyan", "Electric Cyan", -16722433)
   );
   private static final int BUILTIN_COUNT = BUILTIN_THEMES.size();

   public String currentId() {
      return this.current.id();
   }

   public int textSecondary() {
      return this.secondaryOverride == null ? this.current.textSecondary() : this.secondaryOverride;
   }

   public int textTertiary() {
      return this.tertiaryOverride == null ? this.current.textTertiary() : this.tertiaryOverride;
   }

   public Integer secondaryOverride() {
      return this.secondaryOverride;
   }

   public List<Theme> themes() {
      return Collections.unmodifiableList(this.themes);
   }

   public boolean isBuiltin(String var1) {
      if (var1 == null) {
         return false;
      }

      for (int var2 = 0; var2 < Math.min(BUILTIN_COUNT, this.themes.size()); var2++) {
         if (this.themes.get(var2).id().equalsIgnoreCase(var1)) {
            return true;
         }
      }

      return false;
   }

   public Integer tertiaryOverride() {
      return this.tertiaryOverride;
   }

   public void setAccent(int var1) {
      this.setSlot(1, var1 | 0xFF000000);
   }

   private Theme find(String var1) {
      if (var1 == null) {
         return null;
      }

      for (Theme var3 : this.themes) {
         if (var3.id().equalsIgnoreCase(var1) || var3.name().equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   public Integer backgroundHudOverride() {
      return this.backgroundHudOverride;
   }

   public Theme current() {
      return this.current;
   }

   public void clearCustomThemes() {
      while (this.themes.size() > BUILTIN_COUNT) {
         this.themes.remove(this.themes.size() - 1);
      }

      if (!this.themes.contains(this.current)) {
         this.current = DEFAULT_THEME;
         this.clearOverrides();
      }
   }

   public boolean select(String var1) {
      Theme var2 = this.find(var1);
      if (var2 == null) {
         return false;
      }

      this.current = var2;
      this.clearOverrides();
      return true;
   }

   public int backgroundHud() {
      return this.backgroundHudOverride == null ? this.current.backgroundHud() : this.backgroundHudOverride;
   }

   public List<Theme> customThemes() {
      return Collections.unmodifiableList(this.themes.subList(Math.min(BUILTIN_COUNT, this.themes.size()), this.themes.size()));
   }

   public int textPrimary() {
      return this.textOverride == null ? this.current.textPrimary() : this.textOverride;
   }

   public Theme addPreset(String var1) {
      String var2 = var1 == null ? "" : var1.trim();
      if (var2.isEmpty()) {
         return null;
      }

      String var3 = var2.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
      if (var3.isEmpty()) {
         var3 = "preset";
      }

      String var4 = var3;
      int var5 = 2;

      while (this.find(var4) != null) {
         var4 = var3 + "-" + var5++;
      }

      Theme var6 = new Theme(
         var4,
         var2,
         this.accent(),
         this.backgroundGui(),
         this.backgroundHud(),
         this.backgroundGui(),
         this.textPrimary(),
         this.textSecondary(),
         this.textTertiary()
      );
      this.themes.add(var6);
      this.current = var6;
      this.clearOverrides();
      return var6;
   }

   private void clearOverrides() {
      this.accentOverride = null;
      this.textOverride = null;
      this.secondaryOverride = null;
      this.tertiaryOverride = null;
      this.backgroundHudOverride = null;
      this.backgroundGuiOverride = null;
   }

   public int backgroundGui() {
      return this.backgroundGuiOverride == null ? this.current.backgroundGui() : this.backgroundGuiOverride;
   }

   public boolean removeCustom(String var1) {
      if (var1 != null && !this.isBuiltin(var1)) {
         for (int var2 = BUILTIN_COUNT; var2 < this.themes.size(); var2++) {
            Theme var3 = this.themes.get(var2);
            if (var3.id().equalsIgnoreCase(var1) || var3.name().equalsIgnoreCase(var1)) {
               int var4 = var3 == this.current ? 1 : 0;
               this.themes.remove(var2);
               if (var4 != 0) {
                  this.current = DEFAULT_THEME;
                  this.clearOverrides();
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public Integer textOverride() {
      return this.textOverride;
   }

   public void addLoadedPreset(Theme var1) {
      if (var1 != null && var1.id() != null && var1.name() != null && this.find(var1.id()) == null) {
         this.themes.add(var1);
      }
   }

   public Integer backgroundGuiOverride() {
      return this.backgroundGuiOverride;
   }

   private static Theme paletteTheme(String var0, String var1, int var2) {
      return new Theme(var0, var1, var2, -1207038195, -1207038195, -1207038195, -1, -1191182337, 2063597567);
   }

   public void setSlot(int var1, int var2) {
      if (!this.isBuiltin(this.current.id())) {
         Theme var3 = new Theme(
            this.current.id(),
            this.current.name(),
            var1 == 1 ? var2 | 0xFF000000 : this.current.accent(),
            var1 == 6 ? var2 : this.current.base(),
            var1 == 5 ? var2 : this.current.backgroundHud(),
            var1 == 6 ? var2 : this.current.backgroundGui(),
            var1 == 2 ? var2 : this.current.textPrimary(),
            var1 == 3 ? var2 : this.current.textSecondary(),
            var1 == 4 ? var2 : this.current.textTertiary()
         );
         int var4 = this.themes.indexOf(this.current);
         this.themes.set(var4, var3);
         this.current = var3;
         this.clearOverrides();
      } else {
         switch (var1) {
            case 1:
               this.accentOverride = var2 | 0xFF000000;
               break;
            case 2:
               this.textOverride = var2;
               break;
            case 3:
               this.secondaryOverride = var2;
               break;
            case 4:
               this.tertiaryOverride = var2;
               break;
            case 5:
               this.backgroundHudOverride = var2;
               break;
            case 6:
               this.backgroundGuiOverride = var2;
               break;
            default:
               throw new IllegalArgumentException("Unknown theme slot: " + var1);
         }
      }
   }

   public ThemeManager() {
      this.themes = new ArrayList<>(BUILTIN_THEMES);
      this.current = DEFAULT_THEME;
   }

   public int base() {
      return this.backgroundGui();
   }

   public int accent() {
      return this.accentOverride == null ? this.current.accent() : this.accentOverride;
   }

   public int slot(int var1) {
      return switch (var1) {
         case 1 -> this.accent();
         case 2 -> this.textPrimary();
         case 3 -> this.textSecondary();
         case 4 -> this.textTertiary();
         case 5 -> this.backgroundHud();
         case 6 -> this.backgroundGui();
         default -> throw new IllegalArgumentException("Unknown theme slot: " + var1);
      };
   }

   public Integer accentOverride() {
      return this.accentOverride;
   }
}
