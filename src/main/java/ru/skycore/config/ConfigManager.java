package ru.skycore.config;

import com.adl.nativeprotect.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import ru.skycore.input.BindMode;
import ru.skycore.module.Module;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.module.movement.NoWebModule;
import ru.skycore.module.render.InterfaceModule;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.Setting;
import ru.skycore.setting.StringSetting;
import ru.skycore.theme.Theme;
import ru.skycore.theme.ThemeManager;

public final class ConfigManager {
   private final Map<String, ConfigManager.PanelPosition> panelPositions;
   private String cosmeticSubcategory;
   private final ModuleRegistry modules;
   private final ThemeManager themes;
   private final LinkedHashSet<String> favoriteModules;
   private int mainMenuBackground;
   private final Map<String, ConfigManager.DraggablePosition> draggablePositions;
   private final Path file;
   private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
   private String categoryDock;
   private ConfigManager.ProfileWindowState profileWindow;
   private String activeProfile;

   public void setDraggablePosition(String var1, float var2, float var3) {
      if (var1 != null && Float.isFinite(var2) && Float.isFinite(var3)) {
         this.draggablePositions.put(var1, new ConfigManager.DraggablePosition(clamp01(var2), clamp01(var3)));
      }
   }

   private JsonElement writeSetting(Setting<?> var1) {
      if (!(var1 instanceof ModeSetSetting var2)) {
         return this.gson.toJsonTree(var1.get());
      } else {
         JsonArray var3 = new JsonArray();

         for (String var5 : var2.get()) {
            var3.add(var5);
         }

         return var3;
      }
   }

   public void setProfileWindow(float var1, float var2, float var3) {
      if (Float.isFinite(var1) && Float.isFinite(var2) && Float.isFinite(var3)) {
         this.profileWindow = new ConfigManager.ProfileWindowState(Math.max(0.45F, Math.min(1.35F, var1)), clamp01(var2), clamp01(var3));
      }
   }

   public ConfigManager.PanelPosition getPanelPosition(String var1) {
      return this.panelPositions.get(var1);
   }

   private static String cleanProfileName(String var0) {
      return var0 != null && !var0.isBlank() && var0.indexOf(47) < 0 && var0.indexOf(92) < 0 && !var0.contains("..")
         ? var0.trim().toLowerCase(Locale.ROOT)
         : null;
   }

   public boolean loadProfile(String var1) {
      Path var2 = this.resolveExistingProfile(var1);
      if (var2 != null && Files.isRegularFile(var2) && this.file != null) {
         try {
            Path var3 = this.file.getParent();
            if (var3 != null) {
               Files.createDirectories(var3);
            }

            Files.copy(var2, this.file, StandardCopyOption.REPLACE_EXISTING);
            InterfaceModule var4 = this.modules.get(InterfaceModule.class).orElse(null);
            if (var4 != null) {
               var4.notifications().setSuppress(true);
            }

            boolean var11 = false;

            try {
               var11 = true;
               this.load();
               var11 = false;
            } finally {
               if (var11 && var4 != null) {
                  var4.notifications().setSuppress(false);
               }
            }

            if (var4 != null) {
               var4.notifications().setSuppress(false);
            }

            this.activeProfile = cleanProfileName(var1);
            this.modules.get(InterfaceModule.class).ifPresent(var1x -> {
               if (var1x.isNotificationsEnabled()) {
                  var1x.notifications().onConfigLoaded(this.activeProfile);
               }
            });
            return true;
         } catch (Exception var13) {
            return false;
         }
      } else {
         return false;
      }
   }

   private Path legacyProfilePath(String var1) {
      String var2 = cleanProfileName(var1);
      return var2 == null ? null : this.getProfilesDirectory().resolve(var2 + ".json");
   }

   public List<String> listProfiles() {
      Path var1 = this.getProfilesDirectory();
      if (!Files.isDirectory(var1)) {
         return List.of();
      }

      try (Stream<Path> var2 = Files.list(var1)) {
         return var2.filter(var0 -> {
               String var1x = var0.getFileName().toString().toLowerCase(Locale.ROOT);
               return var1x.endsWith(".cfg") || var1x.endsWith(".json");
            })
            .map(var0 -> var0.getFileName().toString().replaceFirst("(?i)\\.(cfg|json)$", ""))
            .distinct()
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .collect(Collectors.toList());
      } catch (Exception var10) {
         return List.of();
      }
   }

   public String profileAuthor(String var1) {
      return this.profileInfo(var1).author();
   }

   public void applySharedContent(String var1) {
      JsonObject var2 = validateSharedContent(var1);
      InterfaceModule var3 = this.modules.get(InterfaceModule.class).orElse(null);
      if (var3 != null) {
         var3.notifications().setSuppress(true);
      }

      String var4 = this.exportSharedContent();

      try {
         Module.runSilently(() -> this.applyConfigRoot(var2));
         this.activeProfile = null;
         this.save();
      } catch (RuntimeException var12) {
         Module.runSilently(() -> this.applyConfigRoot(JsonParser.parseString(var4).getAsJsonObject()));
         throw var12;
      } finally {
         if (var3 != null) {
            var3.notifications().setSuppress(false);
         }
      }

      if (var3 != null && var3.isNotificationsEnabled()) {
         var3.notifications().onConfigLoaded("Cloud");
      }
   }

   public boolean saveProfile(String var1) {
      Path var2 = this.profilePath(var1);
      if (var2 != null && this.file != null) {
         try {
            boolean var3 = this.isProfileFavorite(var1);
            this.save();
            Files.createDirectories(var2.getParent());
            JsonObject var4 = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            JsonObject var5 = var4.has("meta") && var4.get("meta").isJsonObject() ? var4.getAsJsonObject("meta") : new JsonObject();
            var5.addProperty("author", currentUsername());
            var5.addProperty("favorite", var3);
            var4.add("meta", var5);
            Files.writeString(var2, this.gson.toJson(var4));
            this.activeProfile = cleanProfileName(var1);
            return true;
         } catch (Exception var9) {
            return false;
         }
      } else {
         return false;
      }
   }

   public ConfigManager.ProfileWindowState profileWindow() {
      return this.profileWindow;
   }

   private static JsonElement mergedNoRenderConfig(JsonObject var0, JsonElement var1) {
      JsonObject var2 = var0.getAsJsonObject("Removals");
      JsonObject var3 = var1 != null && var1.isJsonObject() ? var1.getAsJsonObject() : null;
      JsonObject var4 = var3 != null && var3.has("settings") ? var3.getAsJsonObject("settings") : null;
      if (var4 != null && var4.has("Overlay")) {
         return var1;
      }

      if (var2 == null && var3 == null) {
         return var1;
      }

      JsonObject var5 = var2 != null ? var2.deepCopy() : var3.deepCopy();
      JsonObject var6 = var5.has("settings") && var5.get("settings").isJsonObject() ? var5.getAsJsonObject("settings") : new JsonObject();
      byte var7 = (byte)(configEnabled(var3) ? 1 : 0);
      boolean var8 = configEnabled(var2);
      byte var9 = var7;
      if (var4 != null) {
         for (Entry var11 : var4.entrySet()) {
            if ("Camera Clip".equals(LocalizedNames.english((String)var11.getKey())) && ((JsonElement)var11.getValue()).isJsonPrimitive()) {
               var9 = (byte)(var7 != 0 && ((JsonElement)var11.getValue()).getAsBoolean() ? 1 : 0);
               break;
            }
         }
      }

      var6.addProperty("Camera Clip", var9 != 0);
      if (!var8) {
         var6.add("Overlay", new JsonArray());
         var6.add("World", new JsonArray());
         var6.add("Sounds", new JsonArray());
      }

      var5.add("settings", var6);
      var5.addProperty("enabled", var7 != 0 || var8);
      if (var3 != null) {
         if (var3.has("keyBind")) {
            var5.add("keyBind", var3.get("keyBind").deepCopy());
         }

         if (var3.has("bindMode")) {
            var5.add("bindMode", var3.get("bindMode").deepCopy());
         }
      }

      return var5;
   }

   public void load() {
      Module.runSilently(() -> this.loadInternal());
   }

   private static String currentUsername() {
      try {
         String var0 = User.getInstance().profile("username");
         return var0 != null && !var0.isBlank() ? var0.trim() : "Unknown";
      } catch (Exception var4) {
         return "Unknown";
      }
   }

   private void loadPanels(JsonObject var1) {
      if (var1 != null) {
         for (Entry var3 : var1.entrySet()) {
            try {
               JsonObject var4 = ((JsonElement)var3.getValue()).getAsJsonObject();
               float var5 = var4.get("x").getAsFloat();
               float var6 = var4.get("y").getAsFloat();
               this.setPanelPosition((String)var3.getKey(), var5, var6);
            } catch (Exception var7) {
            }
         }
      }
   }

   public String exportSharedContent() {
      JsonObject var1 = new JsonObject();
      var1.add("modules", this.saveModules());
      JsonArray var2 = new JsonArray();

      for (String var4 : this.favoriteModules) {
         var2.add(var4);
      }

      var1.add("favorites", var2);
      JsonArray var11 = new JsonArray();

      for (Theme var5 : this.themes.customThemes()) {
         JsonObject var6 = new JsonObject();
         var6.addProperty("id", var5.id());
         var6.addProperty("name", var5.name());
         var6.addProperty("accent", var5.accent());
         var6.addProperty("base", var5.base());
         var6.addProperty("backgroundHud", var5.backgroundHud());
         var6.addProperty("backgroundGui", var5.backgroundGui());
         var6.addProperty("textPrimary", var5.textPrimary());
         var6.addProperty("textSecondary", var5.textSecondary());
         var6.addProperty("textTertiary", var5.textTertiary());
         var11.add(var6);
      }

      var1.add("customThemes", var11);
      JsonObject var13 = new JsonObject();
      var13.addProperty("id", this.themes.currentId());
      if (this.themes.accentOverride() != null) {
         var13.addProperty("accent", this.themes.accentOverride());
      }

      if (this.themes.textOverride() != null) {
         var13.addProperty("text", this.themes.textOverride());
      }

      if (this.themes.secondaryOverride() != null) {
         var13.addProperty("secondary", this.themes.secondaryOverride());
      }

      if (this.themes.tertiaryOverride() != null) {
         var13.addProperty("tertiary", this.themes.tertiaryOverride());
      }

      if (this.themes.backgroundHudOverride() != null) {
         var13.addProperty("backgroundHud", this.themes.backgroundHudOverride());
      }

      if (this.themes.backgroundGuiOverride() != null) {
         var13.addProperty("backgroundGui", this.themes.backgroundGuiOverride());
      }

      var1.add("theme", var13);
      JsonObject var14 = new JsonObject();
      this.panelPositions.forEach((var1x, var2x) -> {
         JsonObject var3 = new JsonObject();
         var3.addProperty("x", var2x.x());
         var3.addProperty("y", var2x.y());
         var14.add(var1x, var3);
      });
      var1.add("panels", var14);
      JsonObject var15 = new JsonObject();
      this.draggablePositions.forEach((var1x, var2x) -> {
         JsonObject var3 = new JsonObject();
         var3.addProperty("x", var2x.x());
         var3.addProperty("y", var2x.y());
         var15.add(var1x, var3);
      });
      var1.add("draggables", var15);
      JsonObject var7 = new JsonObject();
      var7.addProperty("background", this.mainMenuBackground);
      var1.add("mainMenu", var7);
      JsonObject var8 = new JsonObject();
      var8.addProperty("cosmeticSubcategory", this.cosmeticSubcategory);
      var8.addProperty("categoryDock", this.categoryDock);
      var1.add("clickGui", var8);
      JsonObject var9 = new JsonObject();
      var9.addProperty("scale", this.profileWindow.scale());
      var9.addProperty("centerX", this.profileWindow.centerX());
      var9.addProperty("centerY", this.profileWindow.centerY());
      var1.add("profileWindow", var9);
      return this.gson.toJson(var1);
   }

   public boolean isProfileFavorite(String var1) {
      return this.profileInfo(var1).favorite();
   }

   public String cosmeticSubcategory() {
      return this.cosmeticSubcategory;
   }

   private void loadTheme(JsonObject var1) {
      if (var1 != null) {
         try {
            if (var1.has("id")) {
               JsonPrimitive var2 = requirePrimitive(var1.get("id"));
               if (var2.isString()) {
                  this.themes.select(var2.getAsString());
               }
            }

            if (var1.has("accent")) {
               this.themes.setSlot(1, var1.get("accent").getAsInt());
            }

            if (var1.has("text")) {
               this.themes.setSlot(2, var1.get("text").getAsInt());
            }

            if (var1.has("secondary")) {
               this.themes.setSlot(3, var1.get("secondary").getAsInt());
            }

            if (var1.has("tertiary")) {
               this.themes.setSlot(4, var1.get("tertiary").getAsInt());
            }

            if (var1.has("backgroundHud")) {
               this.themes.setSlot(5, var1.get("backgroundHud").getAsInt());
            }

            if (var1.has("backgroundGui")) {
               this.themes.setSlot(6, var1.get("backgroundGui").getAsInt());
            }
         } catch (Exception var3) {
         }
      }
   }

   private JsonObject saveModules() {
      JsonObject var1 = new JsonObject();

      for (Module var3 : this.modules.getModules()) {
         JsonObject var4 = new JsonObject();
         var4.addProperty("enabled", var3.isEnabled());
         var4.addProperty("keyBind", var3.getKeyBind());
         var4.addProperty("bindMode", var3.getBindMode().name());
         JsonObject var5 = new JsonObject();

         for (Setting var7 : var3.getSettings()) {
            var5.add(var7.getName(), this.writeSetting(var7));
         }

         var4.add("settings", var5);
         var1.add(var3.getName(), var4);
      }

      return var1;
   }

   public void toggleProfileFavorite(String var1) {
      Path var2 = this.resolveExistingProfile(var1);
      if (var2 != null && Files.isRegularFile(var2)) {
         try {
            JsonObject var3 = JsonParser.parseString(Files.readString(var2)).getAsJsonObject();
            JsonObject var4 = var3.has("meta") && var3.get("meta").isJsonObject() ? var3.getAsJsonObject("meta") : new JsonObject();
            ConfigManager.ProfileInfo var5 = this.profileInfo(var1);
            var4.addProperty("author", var5.author());
            var4.addProperty("favorite", !var5.favorite());
            var3.add("meta", var4);
            Files.writeString(var2, this.gson.toJson(var3));
         } catch (Exception var6) {
         }
      }
   }

   public List<ConfigManager.ProfileInfo> listProfileInfos() {
      return this.listProfiles().stream().map(this::profileInfo).toList();
   }

   public int mainMenuBackground() {
      return this.mainMenuBackground;
   }

   public ConfigManager(ModuleRegistry var1, ThemeManager var2, Path var3) {
      this.panelPositions = new LinkedHashMap<>();
      this.draggablePositions = new LinkedHashMap<>();
      this.favoriteModules = new LinkedHashSet<>();
      this.cosmeticSubcategory = "head";
      this.categoryDock = "BOTTOM";
      this.profileWindow = ConfigManager.ProfileWindowState.defaults();
      this.modules = var1;
      this.themes = var2;
      this.file = var3;
   }

   private void loadModules(JsonObject var1) {
      if (var1 != null) {
         for (Module var3 : this.modules.getModules()) {
            JsonElement var4 = var1.get(var3.getName());
            if ("No Render".equals(var3.getName())) {
               var4 = mergedNoRenderConfig(var1, var4);
            } else if (var4 == null && "AirStuck".equals(var3.getName())) {
               var4 = var1.get("Air Stuck");
            }

            if (var4 != null && var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               this.loadModuleMeta(var3, var5);
               JsonObject var6 = var5.has("settings") && var5.get("settings").isJsonObject() ? var5.getAsJsonObject("settings") : null;
               if (var6 != null) {
                  for (Setting var8 : var3.getSettings()) {
                     JsonElement var9 = var6.get(var8.getName());
                     if (var9 == null && "Super Firework".equals(var3.getName()) && var8 instanceof ModeSetting) {
                        for (String var13 : new String[]{"Мод", "Boost Mode", "Mode", "Режим"}) {
                           var9 = var6.get(var13);
                           if (var9 != null) {
                              break;
                           }
                        }
                     }

                     if (var9 == null && "NoWeb".equals(var3.getName())) {
                        for (Entry var21 : var6.entrySet()) {
                           if (var8.getName().equals(NoWebModule.normalizeLegacyLabel((String)var21.getKey()))) {
                              var9 = (JsonElement)var21.getValue();
                              break;
                           }
                        }
                     }

                     if (var9 == null && "Aimbot".equals(var3.getName())) {
                        var9 = legacyAimbotSetting(var6, var8);
                     }

                     if (var9 == null && "AirStuck".equals(var3.getName()) && "Ловить момент".equals(var8.getName())) {
                        var9 = var6.get("Catch peak");
                     }

                     if (var9 == null && "World Tweaks".equals(var3.getName()) && "Aurora Intensity".equals(var8.getName())) {
                        for (Entry var22 : var6.entrySet()) {
                           if (!"Intensity".equalsIgnoreCase((String)var22.getKey())
                              && "Intensity".equalsIgnoreCase(LocalizedNames.english((String)var22.getKey()))) {
                              var9 = (JsonElement)var22.getValue();
                              break;
                           }
                        }
                     }

                     if (var9 == null) {
                        for (Entry var23 : var6.entrySet()) {
                           if ((
                                 !"World Tweaks".equals(var3.getName())
                                    || !"Intensity".equals(var8.getName())
                                    || "Intensity".equalsIgnoreCase((String)var23.getKey())
                              )
                              && var8.getName().equalsIgnoreCase(LocalizedNames.english((String)var23.getKey()))) {
                              var9 = (JsonElement)var23.getValue();
                              break;
                           }
                        }
                     }

                     if (var9 != null) {
                        try {
                           if (var8 instanceof ModeSetting && var9.isJsonPrimitive() && var9.getAsJsonPrimitive().isString()) {
                              if ("NoWeb".equals(var3.getName())) {
                                 var9 = new JsonPrimitive(NoWebModule.normalizeLegacyLabel(var9.getAsString()));
                              } else if ("Super Firework".equals(var3.getName())) {
                                 String var20 = var9.getAsString();
                                 var9 = new JsonPrimitive(!var20.equalsIgnoreCase("BravoHvH") && !var20.equalsIgnoreCase("Bravo") ? "ReallyWorld" : "Bravo");
                              }
                           }

                           this.readSetting(var8, var9);
                        } catch (Exception var15) {
                           var8.reset();
                        }
                     }
                  }
               }

               try {
                  if (var5.has("enabled")) {
                     JsonPrimitive var16 = requirePrimitive(var5.get("enabled"));
                     if (!var16.isBoolean()) {
                        throw new IllegalArgumentException("enabled is not boolean");
                     }

                     var3.setEnabled(var16.getAsBoolean());
                  }
               } catch (Exception var14) {
               }
            }
         }
      }
   }

   private void loadInternal() {
      if (this.file != null && Files.isRegularFile(this.file)) {
         try {
            JsonObject var1 = JsonParser.parseString(Files.readString(this.file)).getAsJsonObject();
            this.applyConfigRoot(var1);
         } catch (Exception var2) {
         }
      }
   }

   public void save() {
      if (this.file != null) {
         try {
            Path var1 = this.file.getParent();
            if (var1 != null) {
               Files.createDirectories(var1);
            }

            Files.writeString(this.file, this.exportSharedContent());
         } catch (Exception var2) {
         }
      }
   }

   public void toggleFavorite(Module var1) {
      if (var1 != null) {
         if (this.isFavorite(var1)) {
            this.favoriteModules.removeIf(var1xx -> var1xx.equalsIgnoreCase(var1.getName()));
         } else {
            this.favoriteModules.add(var1.getName());
         }
      }
   }

   private void loadDraggables(JsonObject var1) {
      if (var1 != null) {
         for (Entry var3 : var1.entrySet()) {
            try {
               JsonObject var4 = ((JsonElement)var3.getValue()).getAsJsonObject();
               float var5 = var4.get("x").getAsFloat();
               float var6 = var4.get("y").getAsFloat();
               this.setDraggablePosition((String)var3.getKey(), var5, var6);
            } catch (Exception var7) {
            }
         }
      }
   }

   public ConfigManager.ProfileInfo profileInfo(String var1) {
      JsonObject var2 = this.profileMeta(var1);
      String var3 = currentUsername();
      byte var4 = 0;
      if (var2 != null) {
         if (var2.has("author")) {
            try {
               String var5 = var2.get("author").getAsString();
               if (var5 != null && !var5.isBlank()) {
                  var3 = var5.trim();
               }
            } catch (Exception var7) {
            }
         }

         if (var2.has("favorite")) {
            try {
               var4 = (byte)(var2.get("favorite").getAsBoolean() ? 1 : 0);
            } catch (Exception var6) {
            }
         }
      }

      return new ConfigManager.ProfileInfo(var1, var3, var4 != 0);
   }

   public ConfigManager.DraggablePosition getDraggablePosition(String var1) {
      return this.draggablePositions.get(var1);
   }

   public boolean deleteProfile(String var1) {
      Path var2 = this.profilePath(var1);
      Path var3 = this.legacyProfilePath(var1);

      try {
         byte var4 = 0;
         if (var2 != null) {
            var4 |= (byte)(Files.deleteIfExists(var2) ? 1 : 0);
         }

         if (var3 != null) {
            var4 |= (byte)(Files.deleteIfExists(var3) ? 1 : 0);
         }

         if (this.activeProfile != null && this.activeProfile.equalsIgnoreCase(cleanProfileName(var1))) {
            this.activeProfile = null;
         }

         return var4 != 0;
      } catch (Exception var8) {
         return false;
      }
   }

   private static String canonicalMode(Iterable<String> var0, String var1) {
      if (var1 == null) {
         return null;
      }

      for (String var3 : var0) {
         if (var3.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   private JsonObject profileMeta(String var1) {
      Path var2 = this.resolveExistingProfile(var1);
      if (var2 != null && Files.isRegularFile(var2)) {
         try {
            JsonObject var3 = JsonParser.parseString(Files.readString(var2)).getAsJsonObject();
            return var3.has("meta") && var3.get("meta").isJsonObject() ? var3.getAsJsonObject("meta") : null;
         } catch (Exception var7) {
            return null;
         }
      } else {
         return null;
      }
   }

   public void setPanelPosition(String var1, float var2, float var3) {
      if (var1 != null && Float.isFinite(var2) && Float.isFinite(var3)) {
         this.panelPositions.put(var1, new ConfigManager.PanelPosition(clamp01(var2), clamp01(var3)));
      }
   }

   private void loadProfileWindow(JsonObject var1) {
      this.profileWindow = ConfigManager.ProfileWindowState.defaults();
      if (var1 != null) {
         this.setProfileWindow(
            readProfileFloat(var1, "scale", this.profileWindow.scale()),
            readProfileFloat(var1, "centerX", this.profileWindow.centerX()),
            readProfileFloat(var1, "centerY", this.profileWindow.centerY())
         );
      }
   }

   public void setMainMenuBackground(int var1) {
      this.mainMenuBackground = Math.max(0, var1);
   }

   private void applyConfigRoot(JsonObject var1) {
      this.loadModules(var1.getAsJsonObject("modules"));
      this.loadFavorites(var1.getAsJsonArray("favorites"));
      this.loadCustomThemes(var1.getAsJsonArray("customThemes"));
      this.loadTheme(var1.getAsJsonObject("theme"));
      this.loadPanels(var1.getAsJsonObject("panels"));
      this.loadDraggables(var1.getAsJsonObject("draggables"));
      this.loadMainMenu(var1.getAsJsonObject("mainMenu"));
      this.loadProfileWindow(var1.getAsJsonObject("profileWindow"));
      JsonObject var2 = var1.getAsJsonObject("clickGui");
      if (var2 != null && var2.has("cosmeticSubcategory")) {
         this.setCosmeticSubcategory(var2.get("cosmeticSubcategory").getAsString());
      }

      this.setCategoryDock(var2 != null && var2.has("categoryDock") ? var2.get("categoryDock").getAsString() : "BOTTOM");
   }

   public static JsonObject validateSharedContent(String var0) {
      if (var0 != null && !var0.isBlank() && var0.length() <= 1048576) {
         JsonElement var1 = JsonParser.parseString(var0);
         if (var1.isJsonObject() && var1.getAsJsonObject().has("modules") && var1.getAsJsonObject().get("modules").isJsonObject()) {
            JsonObject var2 = var1.getAsJsonObject();

            for (String var4 : List.of("theme", "panels", "draggables", "mainMenu", "profileWindow", "clickGui")) {
               if (var2.has(var4) && !var2.get(var4).isJsonObject()) {
                  throw new IllegalArgumentException("Некорректный раздел конфига: " + var4);
               }
            }

            for (String var9 : List.of("favorites", "customThemes")) {
               if (var2.has(var9) && !var2.get(var9).isJsonArray()) {
                  throw new IllegalArgumentException("Некорректный раздел конфига: " + var9);
               }
            }

            return var2;
         } else {
            throw new IllegalArgumentException("Неподдерживаемый формат конфига для этой версии клиента");
         }
      } else {
         throw new IllegalArgumentException("Пустой или слишком большой конфиг");
      }
   }

   private static float readProfileFloat(JsonObject var0, String var1, float var2) {
      try {
         float var3 = var0.has(var1) ? var0.get(var1).getAsFloat() : var2;
         return Float.isFinite(var3) ? var3 : var2;
      } catch (RuntimeException var7) {
         return var2;
      }
   }

   public String categoryDock() {
      return this.categoryDock;
   }

   public String activeProfile() {
      return this.activeProfile;
   }

   private static boolean containsIgnoreCase(Iterable<String> var0, String var1) {
      return canonicalMode(var0, var1) != null;
   }

   public boolean profileExists(String var1) {
      Path var2 = this.resolveExistingProfile(var1);
      return var2 != null && Files.isRegularFile(var2);
   }

   private void loadFavorites(JsonArray var1) {
      this.favoriteModules.clear();
      if (var1 != null) {
         for (JsonElement var3 : var1) {
            try {
               JsonPrimitive var4 = requirePrimitive(var3);
               if (var4.isString()) {
                  String var5 = var4.getAsString();
                  if ("Air Stuck".equalsIgnoreCase(var5)) {
                     var5 = "AirStuck";
                  } else if ("Removals".equalsIgnoreCase(var5)) {
                     var5 = "No Render";
                  }

                  this.favoriteModules.add(var5);
               }
            } catch (Exception var6) {
            }
         }
      }
   }

   private void readSetting(Setting<?> var1, JsonElement var2) {
      if (var1 instanceof BooleanSetting var15) {
         JsonPrimitive var21 = requirePrimitive(var2);
         if (!var21.isBoolean()) {
            throw new IllegalArgumentException("boolean setting is not boolean");
         }

         var15.set(var21.getAsBoolean());
      } else if (var1 instanceof NumberSetting var14) {
         JsonPrimitive var20 = requirePrimitive(var2);
         if (!var20.isNumber()) {
            throw new IllegalArgumentException("number setting is not numeric");
         }

         double var23 = var20.getAsDouble();
         if (!Double.isFinite(var23) || var23 < var14.getMin() || var23 > var14.getMax()) {
            throw new IllegalArgumentException("number setting outside range");
         }

         var14.set(var23);
      } else if (var1 instanceof ModeSetting var13) {
         JsonPrimitive var19 = requirePrimitive(var2);
         if (!var19.isString()) {
            throw new IllegalArgumentException("mode setting is not string");
         }

         String var22 = var19.getAsString();
         String var24 = containsIgnoreCase(var13.getModes(), var22) ? var22 : LocalizedNames.english(var22);
         if (var1 == ElytraTargetModule.INSTANCE.predictionMode) {
            if (var24.equalsIgnoreCase("От ротации")) {
               var24 = "По взгляду";
            } else if (var24.equalsIgnoreCase("От скорости")) {
               var24 = "По движению";
            }
         }

         if (!containsIgnoreCase(var13.getModes(), var24)) {
            throw new IllegalArgumentException("unknown mode");
         }

         var13.set(var24);
      } else if (var1 instanceof StringSetting var12) {
         JsonPrimitive var18 = requirePrimitive(var2);
         if (!var18.isString()) {
            throw new IllegalArgumentException("string setting is not string");
         }

         var12.set(var18.getAsString());
      } else if (var1 instanceof ColorSetting var11) {
         JsonPrimitive var17 = requirePrimitive(var2);
         if (!var17.isNumber()) {
            throw new IllegalArgumentException("color setting is not numeric");
         }

         var11.set(var17.getAsInt());
      } else if (var1 instanceof KeybindSetting var10) {
         JsonPrimitive var16 = requirePrimitive(var2);
         if (!var16.isNumber()) {
            throw new IllegalArgumentException("keybind setting is not numeric");
         }

         var10.set(var16.getAsInt());
      } else if (var1 instanceof ModeSetSetting var3) {
         if (!var2.isJsonArray()) {
            throw new IllegalArgumentException("multi setting is not array");
         }

         LinkedHashSet var4 = new LinkedHashSet();

         for (JsonElement var6 : var2.getAsJsonArray()) {
            JsonPrimitive var7 = requirePrimitive(var6);
            if (!var7.isString()) {
               throw new IllegalArgumentException("multi entry is not string");
            }

            String var8 = var7.getAsString();
            String var9 = containsIgnoreCase(var3.getModes(), var8) ? var8 : LocalizedNames.english(var8);
            if (!containsIgnoreCase(var3.getModes(), var9)) {
               throw new IllegalArgumentException("unknown multi mode");
            }

            var4.add(canonicalMode(var3.getModes(), var9));
         }

         var3.set(var4);
      }
   }

   public boolean isFavorite(Module var1) {
      if (var1 == null) {
         return false;
      }

      for (String var3 : this.favoriteModules) {
         if (var3.equalsIgnoreCase(var1.getName())) {
            return true;
         }
      }

      return false;
   }

   public void setCategoryDock(String var1) {
      if (var1 == null) {
         this.categoryDock = "BOTTOM";
      } else {
         switch (var1.toUpperCase(Locale.ROOT)) {
            case "TOP":
            case "BOTTOM":
            case "LEFT":
            case "RIGHT":
               this.categoryDock = var1.toUpperCase(Locale.ROOT);
               break;
            default:
               this.categoryDock = "BOTTOM";
         }
      }
   }

   private Path resolveExistingProfile(String var1) {
      Path var2 = this.profilePath(var1);
      if (var2 != null && Files.isRegularFile(var2)) {
         return var2;
      }

      Path var3 = this.legacyProfilePath(var1);
      return var3 != null && Files.isRegularFile(var3) ? var3 : var2;
   }

   private static JsonElement legacyAimbotSetting(JsonObject var0, Setting<?> var1) {
      if ("Дистанция обнаружения".equals(var1.getName())
         && var1 instanceof NumberSetting var2
         && var0.get("Дистанция") instanceof JsonPrimitive var3
         && var3.isNumber()) {
         return new JsonPrimitive(Math.clamp(var3.getAsDouble(), var2.getMin(), var2.getMax()));
      } else if ("Таргеты".equals(var1.getName()) && var0.get("Цели") instanceof JsonArray var10) {
         JsonArray var12 = new JsonArray();

         for (JsonElement var5 : var10) {
            if (!(
               var5 instanceof JsonPrimitive var6
                  && var6.isString()
                  && ("Голые".equalsIgnoreCase(var6.getAsString()) || "Животные".equalsIgnoreCase(var6.getAsString()))
            )) {
               var12.add(var5);
            }
         }

         return var12;
      } else {
         return null;
      }
   }

   private static JsonPrimitive requirePrimitive(JsonElement var0) {
      if (var0 != null && !var0.isJsonNull() && var0.isJsonPrimitive()) {
         return var0.getAsJsonPrimitive();
      } else {
         throw new IllegalArgumentException("expected primitive");
      }
   }

   private static float clamp01(float var0) {
      return Math.max(0.0F, Math.min(1.0F, var0));
   }

   private static boolean configEnabled(JsonObject var0) {
      try {
         return var0 != null && var0.has("enabled") && var0.get("enabled").getAsBoolean();
      } catch (Exception var5) {
         return false;
      }
   }

   private void loadMainMenu(JsonObject var1) {
      if (var1 != null && var1.has("background")) {
         try {
            this.mainMenuBackground = Math.max(0, var1.get("background").getAsInt());
         } catch (Exception var3) {
         }
      }
   }

   private void loadCustomThemes(JsonArray var1) {
      this.themes.clearCustomThemes();
      if (var1 != null) {
         for (JsonElement var3 : var1) {
            try {
               JsonObject var4 = var3.getAsJsonObject();
               this.themes
                  .addLoadedPreset(
                     new Theme(
                        var4.get("id").getAsString(),
                        var4.get("name").getAsString(),
                        var4.get("accent").getAsInt(),
                        var4.get("base").getAsInt(),
                        var4.has("backgroundHud") ? var4.get("backgroundHud").getAsInt() : var4.get("base").getAsInt(),
                        var4.has("backgroundGui") ? var4.get("backgroundGui").getAsInt() : var4.get("base").getAsInt(),
                        var4.get("textPrimary").getAsInt(),
                        var4.get("textSecondary").getAsInt(),
                        var4.get("textTertiary").getAsInt()
                     )
                  );
            } catch (Exception var5) {
            }
         }
      }
   }

   public Path getProfilesDirectory() {
      Path var1 = this.file == null ? null : this.file.getParent();
      return var1 == null ? Path.of("configs") : var1.resolve("profiles");
   }

   private void loadModuleMeta(Module var1, JsonObject var2) {
      if (var2.has("keyBind")) {
         try {
            JsonPrimitive var3 = requirePrimitive(var2.get("keyBind"));
            if (!var3.isNumber()) {
               throw new IllegalArgumentException("keyBind is not numeric");
            }

            var1.setKeyBind(var3.getAsInt());
         } catch (Exception var5) {
         }
      }

      if (var2.has("bindMode")) {
         try {
            JsonPrimitive var9 = requirePrimitive(var2.get("bindMode"));
            if (!var9.isString()) {
               throw new IllegalArgumentException("bindMode is not string");
            }

            var1.setBindMode(BindMode.valueOf(var9.getAsString()));
         } catch (Exception var4) {
         }
      }
   }

   public void setCosmeticSubcategory(String var1) {
      String var2 = var1 == null ? "" : var1.toLowerCase(Locale.ROOT);

      this.cosmeticSubcategory = switch (var2) {
         case "head", "wings", "backpacks", "arms", "legs", "pets", "swords" -> var2;
         default -> "head";
      };
   }

   private Path profilePath(String var1) {
      String var2 = cleanProfileName(var1);
      return var2 == null ? null : this.getProfilesDirectory().resolve(var2 + ".cfg");
   }

   public record DraggablePosition(float x, float y) {
      public DraggablePosition {
      }
   }

   public record PanelPosition(float x, float y) {
      public PanelPosition {
      }
   }

   public record ProfileInfo(String name, String author, boolean favorite) {
      public ProfileInfo {
      }
   }

   public record ProfileWindowState(float scale, float centerX, float centerY) {
      public ProfileWindowState {
      }

      public static ConfigManager.ProfileWindowState defaults() {
         return new ConfigManager.ProfileWindowState(1.0F, 0.5F, 0.565F);
      }
   }
}
