package ru.skycore.module.render;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;

public final class NoRenderModule_jv extends Module {
   private final ModeSetSetting sounds;
   private final ModeSetSetting world;
   private final ModeSetSetting overlay;
   private final BooleanSetting cameraClip = this.add(new BooleanSetting("Camera Clip", false));
   private boolean lastGrass;
   private final BooleanSetting removeVignette = this.add(new BooleanSetting("Убрать затемнение", false));

   public static boolean shouldRemoveTotemOverlay() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Totem Overlay");
   }

   public static boolean shouldHideGrass(BlockState var0) {
      if (shouldRemoveGrass() && var0 != null) {
         Block var1 = var0.getBlock();
         return var1 == Blocks.SHORT_GRASS
            || var1 == Blocks.TALL_GRASS
            || var1 == Blocks.FERN
            || var1 == Blocks.LARGE_FERN
            || var1 == Blocks.DEAD_BUSH
            || var1 == Blocks.SEAGRASS
            || var1 == Blocks.TALL_SEAGRASS
            || var1 == Blocks.KELP
            || var1 == Blocks.KELP_PLANT
            || var1 == Blocks.VINE
            || var1 == Blocks.GLOW_LICHEN;
      } else {
         return false;
      }
   }

   @Override
   public void onTick() {
      boolean var1 = isGrassSelected();
      if (var1 != this.lastGrass) {
         this.lastGrass = var1;
         this.reloadTerrain();
      }
   }

   public static boolean shouldRemoveShaking() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Shaking");
   }

   public static boolean shouldRemoveGrass() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.world.isSelected("Grass");
   }

   public static boolean shouldRemoveWeather() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.world.isSelected("Weather");
   }

   @Override
   public void onEnable() {
      if (isGrassSelected()) {
         this.reloadTerrain();
      }

      this.lastGrass = isGrassSelected();
   }

   public static boolean shouldRemoveScoreboard() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Scoreboard");
   }

   private static NoRenderModule_jv enabled() {
      NoRenderModule_jv var0 = SkycoreClient.modules().get(NoRenderModule_jv.class).orElse(null);
      return var0 != null && var0.isEnabled() ? var0 : null;
   }

   public NoRenderModule_jv() {
      super("No Render", "Hides overlays, world effects, sounds, and third-person camera clipping", Category.RENDER);
      this.overlay = this.add(
         new ModeSetSetting(
            "Overlay", List.of("Fire", "Bad Effects", "Effect Icons", "Shaking", "Totem Overlay", "Scoreboard", "Boss Bar"), Set.of("Fire", "Bad Effects")
         )
      );
      this.world = this.add(
         new ModeSetSetting("World", List.of("Weather", "Totem Particles", "Effects", "Grass", "Third Person Self", "Players"), Set.of("Weather"))
      );
      this.sounds = this.add(new ModeSetSetting("Sounds", List.of("Hit", "Hurt", "Totem", "Step", "Eat", "Firework", "Warden"), Set.of()));
   }

   public static boolean shouldRemoveBossBar() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Boss Bar");
   }

   public static boolean shouldRemoveSound(SoundEvent var0) {
      NoRenderModule_jv var1 = enabled();
      if (var0 == null) {
         return false;
      }

      String var2 = var0.location().getPath();
      if (!AtmosphereModule.INSTANCE.shouldHideVanillaWeather() || !var2.contains("weather.rain") && !var2.contains("ambient.weather")) {
         if (var1 == null) {
            return false;
         }

         if (var1.sounds.isSelected("Totem") && var2.contains("totem")) {
            return true;
         }

         if (var1.sounds.isSelected("Firework") && var2.contains("firework")) {
            return true;
         }

         if (var1.sounds.isSelected("Step") && var2.contains("step")) {
            return true;
         }

         if (!var1.sounds.isSelected("Eat") || !var2.contains("eat") && !var2.contains("drink") && !var2.contains("burp")) {
            if (!var1.sounds.isSelected("Hit") || !var2.contains("attack") && !var2.contains("hit")) {
               return !var1.sounds.isSelected("Warden")
                     || !var2.contains("warden") && !var2.contains("sculk_sensor") && !var2.contains("sculk_shrieker") && !var2.contains("shriek")
                  ? var1.sounds.isSelected("Hurt") && var2.contains("hurt")
                  : true;
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private static boolean isGrassSelected() {
      NoRenderModule_jv var0 = SkycoreClient.modules().get(NoRenderModule_jv.class).orElse(null);
      return var0 != null && var0.isEnabled() && var0.world.isSelected("Grass");
   }

   public static boolean shouldRemoveParticle(ParticleOptions var0) {
      NoRenderModule_jv var1 = enabled();
      if (var1 != null && var0 != null) {
         if (var1.world.isSelected("Totem Particles") && var0.getType() == ParticleTypes.TOTEM_OF_UNDYING) {
            return true;
         } else {
            return var0.getType() == ParticleTypes.FIREWORK ? false : var1.world.isSelected("Effects");
         }
      } else {
         return false;
      }
   }

   public static boolean shouldDisableCameraClipping() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.cameraClip.get();
   }

   public static boolean shouldRemoveEffectIcons() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Effect Icons");
   }

   private void reloadTerrain() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level != null) {
         var1.levelExtractor.allChanged();
      }
   }

   public static boolean shouldRemoveBadEffectsVisuals() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Bad Effects");
   }

   public static boolean shouldRemoveThirdPersonSelf() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.world.isSelected("Third Person Self");
   }

   @Override
   public void onDisable() {
      if (this.lastGrass) {
         this.reloadTerrain();
      }

      this.lastGrass = false;
   }

   public static boolean shouldRemoveVignette() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.removeVignette.get();
   }

   public static boolean shouldRemoveFireOverlay() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.overlay.isSelected("Fire");
   }

   public static boolean shouldRemoveOtherPlayers() {
      NoRenderModule_jv var0 = enabled();
      return var0 != null && var0.world.isSelected("Players");
   }
}
