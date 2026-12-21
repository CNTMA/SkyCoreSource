package ru.skycore.module.render;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredJxClass;
import ru.skycore.recovered.RecoveredPtClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class AtmosphereModule extends Module {
   private final NumberSetting fogEnd;
   private final NumberSetting fogStart;
   private final BooleanSetting themeFogColor;
   private final ModeSetting style = this.add(new ModeSetting("Style", "Default", "Default", "Winter", "Autumn"));
   private final NumberSetting rainIntensity;
   private final ColorSetting customFogColor;
   private final BooleanSetting volumetricFog = this.add(new BooleanSetting("Volumetric Fog", true));
   private final NumberSetting softness;
   private final BooleanSetting duskVeil = this.add(new BooleanSetting("Dusk Layer", true));
   private final BooleanSetting rainSplashes;
   private final RecoveredPtClass renderer;
   private final NumberSetting wetBlocks;
   private final NumberSetting height;
   private final BooleanSetting rainAlways;
   private final NumberSetting wetWater;
   private final NumberSetting rainStreakSize;
   private final BooleanSetting wetReflections = this.add(new BooleanSetting("Reflections", true));
   private boolean checkingRainLevel;
   private final BooleanSetting skyReflections = this.add(new BooleanSetting("Sky Reflections", true));
   private final NumberSetting rainSplashSize;
   private final NumberSetting wetSlope;
   private final NumberSetting distanceBlur;
   private final NumberSetting duskStrength;
   public static final AtmosphereModule INSTANCE = new AtmosphereModule();
   private final NumberSetting density;
   private final BooleanSetting themeRain = this.add(new BooleanSetting("Rain", true));

   public float height() {
      return this.height.get().floatValue();
   }

   public float wetBlocks() {
      return this.wetBlocks.get().floatValue();
   }

   public boolean needsWorldCapture() {
      return this.autumn()
         || this.winter()
         || this.isEnabled() && (this.volumetricFog.get() || this.duskVeil.get() || this.wetReflections.get() || this.themeRain.get());
   }

   private AtmosphereModule() {
      super("Atmosphere", "Fog, dusk lighting, reflections, and rain", Category.RENDER);
      this.rainAlways = this.add(new BooleanSetting("Always", true));
      this.rainIntensity = this.add(new NumberSetting("Intensity", 0.55, 0.0, 1.0, 0.05));
      this.rainStreakSize = this.add(new NumberSetting("Drops", 1.1, 0.4, 2.0, 0.05));
      this.rainSplashes = this.add(new BooleanSetting("Splashes", true));
      this.rainSplashSize = this.add(new NumberSetting("Ripples", 0.5, 0.15, 1.0, 0.05));
      this.wetBlocks = this.add(new NumberSetting("Block Reflections", 0.7, 0.0, 1.0, 0.05));
      this.wetWater = this.add(new NumberSetting("Water Reflections", 0.7, 0.0, 1.0, 0.05));
      this.wetSlope = this.add(new NumberSetting("Surface Slope", 0.42, 0.2, 0.9, 0.05));
      this.density = this.add(new NumberSetting("Density", 1.1, 0.2, 3.0, 0.05));
      this.height = this.add(new NumberSetting("Layer Height", 48.0, 8.0, 120.0, 1.0));
      this.softness = this.add(new NumberSetting("Softness", 1.0, 0.25, 2.5, 0.05));
      this.fogStart = this.add(new NumberSetting("Fog Start", 12.0, 1.0, 96.0, 1.0));
      this.fogEnd = this.add(new NumberSetting("Fog End", 96.0, 24.0, 220.0, 1.0));
      this.duskStrength = this.add(new NumberSetting("Layer Strength", 0.7, 0.1, 1.5, 0.05));
      this.distanceBlur = this.add(new NumberSetting("Distant Blur", 0.4, 0.0, 1.0, 0.05));
      this.themeFogColor = this.add(new BooleanSetting("Theme Color", true));
      this.customFogColor = this.add(new ColorSetting("Fog Color", -4667160, false));
      this.renderer = new RecoveredPtClass(this);
      this.volumetricFog.visibleWhen(this::defaultStyle);
      this.duskVeil.visibleWhen(this::defaultStyle);
      this.wetReflections.visibleWhen(this::defaultStyle);
      this.themeRain.visibleWhen(this::defaultStyle);
      this.themeFogColor.visibleWhen(this::defaultStyle);
      this.rainAlways.visibleWhen(() -> this.defaultStyle() && this.themeRain.get());
      this.rainIntensity.visibleWhen(() -> this.defaultStyle() && this.themeRain.get());
      this.rainStreakSize.visibleWhen(() -> this.defaultStyle() && this.themeRain.get());
      this.rainSplashes.visibleWhen(() -> this.defaultStyle() && this.themeRain.get());
      this.rainSplashSize.visibleWhen(() -> this.defaultStyle() && this.themeRain.get() && this.rainSplashes.get());
      this.wetBlocks.visibleWhen(() -> this.defaultStyle() && this.wetReflections.get());
      this.skyReflections.visibleWhen(() -> this.defaultStyle() && this.wetReflections.get());
      this.wetWater.visibleWhen(() -> this.defaultStyle() && this.wetReflections.get());
      this.wetSlope.visibleWhen(() -> this.defaultStyle() && this.wetReflections.get());
      this.density.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.height.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.softness.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.fogStart.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.fogEnd.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.duskStrength.visibleWhen(() -> this.defaultStyle() && this.duskVeil.get());
      this.distanceBlur.visibleWhen(() -> this.defaultStyle() && this.volumetricFog.get());
      this.customFogColor.visibleWhen(() -> this.defaultStyle() && !this.themeFogColor.get());
   }

   public int blurSteps() {
      return 1;
   }

   public boolean volumetricFog() {
      return this.volumetricFog.get();
   }

   public float softness() {
      return this.softness.get().floatValue();
   }

   @Override
   public void onDisable() {
      RecoveredJxClass.INSTANCE.stop();
      this.renderer.release();
   }

   @Override
   public void onEnable() {
      this.renderer.resetFailure();
      RecoveredJxClass.INSTANCE.tick(this.style.is("Winter"), this.style.is("Autumn"));
   }

   public boolean skyReflections() {
      return !this.autumn() && !this.winter() && this.wetReflections() && this.skyReflections.get();
   }

   public boolean shouldHideVanillaWeather() {
      return this.autumn() || this.winter() || this.shouldRenderCustomRain();
   }

   private boolean defaultStyle() {
      return this.style.is("Default");
   }

   public boolean winter() {
      return RecoveredJxClass.snowEnabled();
   }

   public boolean shouldRenderCustomRain() {
      if (!this.autumn() && !this.winter() && !RecoveredJxClass.snowEnabled() && this.isEnabled() && this.themeRain.get()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level == null) {
            return false;
         }

         if (this.rainAlways.get()) {
            return true;
         }

         if (this.checkingRainLevel) {
            return false;
         }

         this.checkingRainLevel = true;

         try {
            return var1.level.getRainLevel(1.0F) > 0.02F;
         } finally {
            this.checkingRainLevel = false;
         }
      } else {
         return false;
      }
   }

   public boolean wetReflections() {
      return this.wetReflections.get() && !RecoveredJxClass.snowEnabled() && !this.autumn() && !this.winter();
   }

   public static AtmosphereModule enabled() {
      return SkycoreClient.modules().get(AtmosphereModule.class).filter(Module::isEnabled).orElse(null);
   }

   @Override
   public void onTick() {
      RecoveredJxClass.INSTANCE.tick(this.style.is("Winter"), this.style.is("Autumn"));
      if (this.shouldHideVanillaWeather()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.level != null) {
            var1.level.setRainLevel(0.0F);
            var1.level.setThunderLevel(0.0F);
         }
      }
   }

   public boolean duskVeil() {
      return this.duskVeil.get();
   }

   public static boolean autumnTerrain() {
      return RecoveredJxClass.autumnEnabled();
   }

   public boolean rainOwnsWet() {
      return this.shouldRenderCustomRain() && this.wetReflections();
   }

   public boolean autumn() {
      return RecoveredJxClass.autumnEnabled();
   }

   public int resolveFogColor() {
      return this.themeFogColor.get() ? SkycoreClient.themes().accent() : this.customFogColor.get();
   }

   public boolean rainAlways() {
      return this.rainAlways.get();
   }

   public float duskStrength() {
      return this.duskStrength.get().floatValue();
   }

   public void render(CameraRenderState var1) {
      this.renderer.render(var1);
   }

   public float rainSplashSize() {
      return this.rainSplashSize.get().floatValue();
   }

   public float distanceBlur() {
      return this.distanceBlur.get().floatValue();
   }

   public float fogEnd() {
      return this.fogEnd.get().floatValue();
   }

   public boolean needsBlurCapture() {
      if (this.autumn() || this.winter() || RecoveredJxClass.snowEnabled()) {
         return false;
      } else if (!this.isEnabled()) {
         return false;
      } else {
         return this.wetReflections.get() && !this.shouldRenderCustomRain() ? true : this.distanceBlur.get().floatValue() > 0.01F && this.volumetricFog.get();
      }
   }

   public boolean ownsFog() {
      return this.autumn() || this.winter() || this.isEnabled() && this.volumetricFog.get();
   }

   public boolean needsFogPass() {
      if (this.autumn() || this.winter()) {
         return true;
      } else if (!this.isEnabled()) {
         return false;
      } else if (!this.volumetricFog.get() && !this.duskVeil.get()) {
         return this.wetReflections.get() && !this.shouldRenderCustomRain() ? true : this.distanceBlur.get().floatValue() > 0.01F;
      } else {
         return true;
      }
   }

   public boolean rainSplashes() {
      return this.rainSplashes.get();
   }

   public void tickAutumnLeaves(Minecraft var1) {
      if (var1.level != null && var1.player != null) {
         ThreadLocalRandom var2 = ThreadLocalRandom.current();
         BlockPos var3 = var1.player.blockPosition();

         for (int var4 = 0; var4 < 3; var4++) {
            double var5 = var2.nextDouble(Math.PI * 2);
            double var7 = Math.sqrt(var2.nextDouble()) * 20.0;
            int var9 = var3.getX() + (int)(Math.cos(var5) * var7);
            int var10 = var3.getZ() + (int)(Math.sin(var5) * var7);
            if (var1.level.hasChunkAt(new BlockPos(var9, var3.getY(), var10))) {
               int var11 = var1.level.getHeight(Types.MOTION_BLOCKING, var9, var10);
               double var12 = Math.max(var3.getY() + 9, var11 + 2) + var2.nextDouble(0.0, 7.0);
               if (!(var12 > var3.getY() + 26)) {
                  int var14 = switch (var2.nextInt(5)) {
                     case 0 -> -5422042;
                     case 1 -> -3048919;
                     case 2 -> -1660347;
                     case 3 -> -7916254;
                     default -> -4105432;
                  };
                  var1.level
                     .addParticle(
                        ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, var14),
                        var9 + var2.nextDouble(),
                        var12,
                        var10 + var2.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                     );
               }
            }
         }
      }
   }

   public float wetWater() {
      return this.wetWater.get().floatValue();
   }

   public float rainIntensity() {
      return this.rainIntensity.get().floatValue();
   }

   public float rainStreakSize() {
      return this.rainStreakSize.get().floatValue();
   }

   public float density() {
      return this.density.get().floatValue();
   }

   public float wetSlope() {
      return this.wetSlope.get().floatValue();
   }

   public boolean themeFogColor() {
      return this.themeFogColor.get();
   }

   public float fogStart() {
      return this.fogStart.get().floatValue();
   }
}
