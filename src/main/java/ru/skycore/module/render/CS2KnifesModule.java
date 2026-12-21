package ru.skycore.module.render;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ModeSetting;

public final class CS2KnifesModule extends Module {
   private final Map<String, ModeSetting> skins = new LinkedHashMap<>();
   private static final List<CS2KnifesModule.Knife> CATALOG = List.of(
      new CS2KnifesModule.Knife("Bayonet Knife", "Default", "bayonet", "bayonet"),
      new CS2KnifesModule.Knife("Bowie Knife", "Default", "bowie", "bowie"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Default", "butterfly", "butterfly"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Crimson Web", "butterfly", "butterfly_crimsonweb"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Doppler Phase 4", "butterfly", "butterfly_doppler_p4"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Gamma Doppler", "butterfly", "butterfly_gammadoppler"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Lore", "butterfly", "butterfly_lore"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Slaughter", "butterfly", "butterfly_slaughter"),
      new CS2KnifesModule.Knife("Butterfly Knife", "Tiger Tooth", "butterfly", "butterfly_tigertooth"),
      new CS2KnifesModule.Knife("Survival Knife", "Default", "canis", "canis"),
      new CS2KnifesModule.Knife("Paracord Knife", "Default", "cord", "cord"),
      new CS2KnifesModule.Knife("Classic Knife", "Default", "css", "css"),
      new CS2KnifesModule.Knife("CT Knife", "Default", "default_ct", "default_ct"),
      new CS2KnifesModule.Knife("T Knife", "Default", "default_t", "default_t"),
      new CS2KnifesModule.Knife("Falchion Knife", "Default", "falchion", "falchion"),
      new CS2KnifesModule.Knife("Flip Knife", "Default", "flip", "flip"),
      new CS2KnifesModule.Knife("Gut Knife", "Default", "gut", "gut"),
      new CS2KnifesModule.Knife("Karambit Knife", "Default", "karambit", "karambit"),
      new CS2KnifesModule.Knife("Karambit Knife", "Crimson Web", "karambit", "karambit_crimsonweb"),
      new CS2KnifesModule.Knife("Karambit Knife", "Doppler Phase 4", "karambit", "karambit_doppler_p4"),
      new CS2KnifesModule.Knife("Karambit Knife", "Gamma Doppler", "karambit", "karambit_gammadoppler"),
      new CS2KnifesModule.Knife("Karambit Knife", "Lore", "karambit", "karambit_lore"),
      new CS2KnifesModule.Knife("Karambit Knife", "Slaughter", "karambit", "karambit_slaughter"),
      new CS2KnifesModule.Knife("Karambit Knife", "Tiger Tooth", "karambit", "karambit_tigertooth"),
      new CS2KnifesModule.Knife("Kukri Knife", "Default", "kukri", "kukri"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Default", "m9", "m9"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Crimson Web", "m9", "m9_crimsonweb"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Doppler Phase 4", "m9", "m9_doppler_p4"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Gamma Doppler", "m9", "m9_gammadoppler"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Slaughter", "m9", "m9_slaughter"),
      new CS2KnifesModule.Knife("M9 Bayonet Knife", "Tiger Tooth", "m9", "m9_tigertooth"),
      new CS2KnifesModule.Knife("Navaja Knife", "Default", "navaja", "navaja"),
      new CS2KnifesModule.Knife("Nomad Knife", "Default", "outdoor", "outdoor"),
      new CS2KnifesModule.Knife("Shadow Daggers", "Default", "push", "push"),
      new CS2KnifesModule.Knife("Skeleton Knife", "Default", "skeleton", "skeleton"),
      new CS2KnifesModule.Knife("Skeleton Knife", "Slaughter", "skeleton", "skeleton_slaughter"),
      new CS2KnifesModule.Knife("Stiletto Knife", "Default", "stiletto", "stiletto"),
      new CS2KnifesModule.Knife("Stiletto Knife", "Crimson Web", "stiletto", "stiletto_crimsonweb"),
      new CS2KnifesModule.Knife("Stiletto Knife", "Doppler Phase 4", "stiletto", "stiletto_doppler_p4"),
      new CS2KnifesModule.Knife("Stiletto Knife", "Slaughter", "stiletto", "stiletto_slaughter"),
      new CS2KnifesModule.Knife("Stiletto Knife", "Tiger Tooth", "stiletto", "stiletto_tigertooth"),
      new CS2KnifesModule.Knife("Huntsman Knife", "Default", "tactical", "tactical"),
      new CS2KnifesModule.Knife("Talon Knife", "Default", "talon", "talon"),
      new CS2KnifesModule.Knife("Ursus Knife", "Default", "ursus", "ursus"),
      new CS2KnifesModule.Knife("Ursus Knife", "Crimson Web", "ursus", "ursus_crimsonweb"),
      new CS2KnifesModule.Knife("Ursus Knife", "Doppler Phase 4", "ursus", "ursus_doppler_p4"),
      new CS2KnifesModule.Knife("Ursus Knife", "Gamma Doppler", "ursus", "ursus_gammadoppler"),
      new CS2KnifesModule.Knife("Ursus Knife", "Slaughter", "ursus", "ursus_slaughter"),
      new CS2KnifesModule.Knife("Ursus Knife", "Tiger Tooth", "ursus", "ursus_tigertooth")
   );
   public static final CS2KnifesModule INSTANCE = new CS2KnifesModule();
   private final ModeSetting knife;

   public CS2KnifesModule.Knife selected() {
      String var1 = this.knife.get();
      ModeSetting var2 = this.skins.get(var1);
      String var3 = var2 == null ? "Default" : var2.get();
      return CATALOG.stream().filter(var2x -> var2x.name().equals(var1) && var2x.skin().equals(var3)).findFirst().orElse(CATALOG.getFirst());
   }

   private CS2KnifesModule() {
      super("CS2 Knifes", "Client-side CS2 knife models and skins for swords", Category.RENDER);
      String[] var1 = CATALOG.stream().map(CS2KnifesModule.Knife::name).distinct().sorted().toArray(String[]::new);
      this.knife = this.add(new ModeSetting("Knife", "Butterfly Knife", var1));

      for (String var5 : var1) {
         String[] var6 = CATALOG.stream().filter(var1x -> var1x.name().equals(var5)).map(CS2KnifesModule.Knife::skin).distinct().toArray(String[]::new);
         if (var6.length > 1) {
            ModeSetting var7 = this.add(new ModeSetting("Skin - " + var5, "Default", var6));
            var7.visibleWhen(() -> this.knife.is(var5));
            this.skins.put(var5, var7);
         }
      }
   }

   public record Knife(String name, String skin, String model, String texture) {
      public Knife {
      }
   }
}
