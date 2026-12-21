package ru.skycore.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredKkClass;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.recovered.RecoveredQiClass;
import ru.skycore.recovered.RecoveredQjClass;
import ru.skycore.recovered.RecoveredQpClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class WorldTweaksModule extends Module implements RecoveredQiClass {
   private final NumberSetting fogDistance;
   private final ModeSetting skyColorMode;
   private String lastSelectedTime;
   public static final String SKY_PLASMA = "Plasma";
   private final BooleanSetting changeTemperature;
   private final ColorSetting skyColor2;
   private final BooleanSetting changeSky;
   public static final String FOG_VANILLA = "Vanilla";
   public static final String SKY_CLOUDS = "Clouds";
   private final ModeSetting timeOfDay;
   private final NumberSetting sourceOutline;
   private final NumberSetting sourceGlow;
   private final NumberSetting customTime;
   public static final String SKY_SOURCE_PLASMA = "SkyCore Plasma";
   private final BooleanSetting changeTime = this.add(new BooleanSetting("Change Time", false));
   private RecoveredQjClass sourceRenderer;
   private final NumberSetting sourceScale;
   private final BooleanSetting weatherControl;
   private float animationTarget;
   private final ModeSetting summerMode;
   private final NumberSetting cycleDuration;
   private final ModeSetting worldColorMode;
   private final NumberSetting timeSpeed;
   private long timeReferenceNanos;
   public static final String FOG_DISABLE = "Disable";
   private final NumberSetting skyIntensity;
   private final ModeSetting weatherMode;
   private final NumberSetting cycleTo;
   public static final String SKY_DEEP_SPACE = "Deep Space";
   private final NumberSetting sourceFill;
   private final NumberSetting skySpeed;
   public static final String SKY_SIYANIE = "Aurora";
   private final NumberSetting sourceAlpha;
   private final NumberSetting siyanieIntensity;
   private final NumberSetting celestialRotation;
   private final BooleanSetting changeWorldColor;
   private final BooleanSetting changeSaturation;
   private long animationStartedAt;
   public static final String SKY_NEBULA = "Nebula";
   private final ColorSetting worldColor;
   private final BooleanSetting endSkyOverride;
   private final NumberSetting sourceSpeed;
   private final ModeSetting fogMode;
   public static final String SKY_SOURCE_SUMMER = "SkyCore Summer";
   private final NumberSetting siyanieSpeed;
   private static final long TIME_TRANSITION_MILLIS = 5000L;
   private RecoveredQpClass renderer;
   public static final String FOG_CUSTOM = "Custom";
   private float animationStart;
   private final NumberSetting temperatureAmount;
   private final ColorSetting skyColor1;
   private final NumberSetting siyanieSoftness;
   private final NumberSetting saturationAmount;
   private final NumberSetting cycleFrom;
   private final BooleanSetting smoothTimeCycle;
   private final NumberSetting siyanieCoverage;
   private final ModeSetting skyEffect;

   public int resolvedWorldColor() {
      return this.worldColorMode.is("Custom") ? this.worldColor.get() : SkycoreClient.themes().accent();
   }

   private void resetTimeAnimation() {
      float var1 = this.targetTime(this.timeOfDay.get());
      this.animationStart = var1;
      this.animationTarget = var1;
      this.animationStartedAt = System.nanoTime();
      this.timeReferenceNanos = this.animationStartedAt;
      this.lastSelectedTime = this.timeOfDay.get();
   }

   private boolean isSourceSky() {
      return this.skyEffect.is("SkyCore Plasma") || this.skyEffect.is("SkyCore Summer");
   }

   public RecoveredQjClass.Settings sourceSkySettings() {
      return new RecoveredQjClass.Settings(
         this.primarySkyColor(),
         this.sourceSpeed.get().floatValue(),
         this.sourceScale.get().floatValue(),
         this.sourceOutline.get().floatValue(),
         this.sourceGlow.get().floatValue(),
         this.sourceFill.get().floatValue(),
         this.sourceAlpha.get().floatValue() + 1.0F,
         this.summerMode.is("Night")
      );
   }

   public float saturationAmount() {
      return this.saturationAmount.get().floatValue();
   }

   @Override
   public int primarySkyColor() {
      if (this.skyEffect.is("Aurora")) {
         return SkycoreClient.themes().accent();
      } else {
         return this.skyColorMode.is("Sync") ? SkycoreClient.themes().accent() : this.skyColor1.get();
      }
   }

   private void releaseRenderer() {
      if (this.sourceRenderer != null) {
         this.sourceRenderer.close();
         this.sourceRenderer = null;
      }

      if (this.renderer != null) {
         this.renderer.release();
         this.renderer = null;
      }
   }

   public boolean usesTemperature() {
      return this.changeTemperature.get() && Math.abs(this.temperatureAmount.get()) > 1.0E-4;
   }

   public boolean usesColorGrade() {
      return this.usesSaturation() || this.usesTemperature();
   }

   private float currentAnimatedTime() {
      if (this.animationStart == this.animationTarget) {
         return this.animationTarget;
      }

      float var1 = (float)(System.nanoTime() - this.animationStartedAt) / 1000000.0F;
      float var2 = Math.clamp(var1 / 5000.0F, 0.0F, 1.0F);
      float var3 = 1.0F - (float)Math.pow(1.0F - var2, 3.0);
      return this.animationStart + (this.animationTarget - this.animationStart) * var3;
   }

   public float temperatureAmount() {
      return this.temperatureAmount.get().floatValue();
   }

   public float siyanieCoverage() {
      return this.siyanieCoverage.get().floatValue();
   }

   private boolean siyanieVisible() {
      return this.changeSky.get() && this.skyEffect.is("Aurora");
   }

   @Override
   public void onEnable() {
      this.resetTimeAnimation();
   }

   public float siyanieSoftness() {
      return this.siyanieSoftness.get().floatValue();
   }

   @Override
   public float skySpeed() {
      return this.skyEffect.is("Aurora") ? this.siyanieSpeed.get().floatValue() : this.skySpeed.get().floatValue();
   }

   private float targetTime(String var1) {
      return switch (var1) {
         case "Night" -> 13000.0F;
         case "Sunset" -> 12000.0F;
         case "Midnight" -> 18000.0F;
         case "Sunrise" -> 23000.0F;
         case "Custom" -> this.customTime.get().floatValue();
         default -> 1000.0F;
      };
   }

   public boolean usesSaturation() {
      return this.changeSaturation.get() && Math.abs(this.saturationAmount.get()) > 1.0E-4;
   }

   @Override
   public void onDisable() {
      this.releaseRenderer();
   }

   public void applyVanillaFog(FogData var1, float var2) {
      if (this.fogMode.is("Disable")) {
         float var10 = Math.max(var2 * 4.0F, 1024.0F);
         var1.environmentalStart = var10;
         var1.environmentalEnd = var10;
         var1.renderDistanceStart = var10;
         var1.renderDistanceEnd = var10;
         var1.skyEnd = var10;
         var1.cloudEnd = var10;
      } else if (this.fogMode.is("Custom")) {
         float var3 = Mth.clamp(this.fogDistance.get().floatValue(), 1.0F, var2 * 0.82F);
         float var4 = Mth.clamp(Math.max(var3 * 0.45F, var2 * 0.28F), 6.0F, var2 * 0.55F);
         float var5 = Math.max(0.0F, var3 - var4);
         int var6 = 0xFF000000 | SkycoreClient.themes().accent() & 16777215;
         var1.color.set(RecoveredPmClass.red(var6) / 255.0F, RecoveredPmClass.green(var6) / 255.0F, RecoveredPmClass.blue(var6) / 255.0F, 1.0F);
         var1.environmentalStart = var5;
         var1.environmentalEnd = var3;
         var1.renderDistanceStart = var5;
         var1.renderDistanceEnd = var3;
         var1.skyEnd = Math.max(var1.skyEnd, var3);
         var1.cloudEnd = Math.max(var1.cloudEnd, var3);
      }
   }

   public boolean changesTime() {
      return this.changeTime.get() || this.changeSky.get() && this.skyEffect.is("SkyCore Summer");
   }

   public static WorldTweaksModule enabled() {
      WorldTweaksModule var0 = SkycoreClient.modules().get(WorldTweaksModule.class).orElse(null);
      return var0 != null && var0.isEnabled() ? var0 : null;
   }

   private boolean shouldRenderSky() {
      if (!this.usesSky()) {
         return false;
      }

      ClientLevel var1 = Minecraft.getInstance().level;
      return var1 == null || var1.dimension() != Level.END || this.endSkyOverride.get();
   }

   public boolean modifiesVanillaFog() {
      return !this.fogMode.is("Vanilla");
   }

   public void renderWorldEnd(CameraRenderState var1) {
      this.applyWeather();
      if (!this.usesColorGrade()) {
         if (!this.shouldRenderSky()) {
            this.releaseRenderer();
         }
      } else {
         if (this.renderer == null) {
            this.renderer = new RecoveredQpClass();
         }

         this.renderer.renderColorGrade(this);
      }
   }

   @Override
   public int secondarySkyColor() {
      if (this.skyEffect.is("Aurora")) {
         return RecoveredPmClass.lerp(SkycoreClient.themes().accent(), -1, 0.34F);
      } else {
         return !this.skyColorMode.is("Sync") ? this.skyColor2.get() : RecoveredPmClass.lerp(SkycoreClient.themes().accent(), -1, 0.34F);
      }
   }

   private boolean timeControlsVisible() {
      return this.changeTime.get() && (!this.changeSky.get() || !this.skyEffect.is("SkyCore Summer"));
   }

   public String skyEffect() {
      return this.skyEffect.get();
   }

   private boolean sourcePlasmaVisible() {
      return this.changeSky.get() && this.skyEffect.is("SkyCore Plasma");
   }

   public boolean usesWorldColor() {
      return this.changeWorldColor.get();
   }

   private void applyWeather() {
      if (this.weatherControl.get()) {
         ClientLevel var1 = Minecraft.getInstance().level;
         if (var1 != null) {
            if (this.weatherMode.is("Thunder")) {
               var1.setRainLevel(1.0F);
               var1.setThunderLevel(1.0F);
            } else if (this.weatherMode.is("Rain")) {
               var1.setRainLevel(1.0F);
               var1.setThunderLevel(0.0F);
            } else {
               var1.setRainLevel(0.0F);
               var1.setThunderLevel(0.0F);
            }
         }
      }
   }

   public void renderSkyOverlay(CameraRenderState var1) {
      if (this.shouldRenderSky()) {
         if (this.isSourceSky()) {
            if (this.sourceRenderer == null) {
               this.sourceRenderer = new RecoveredQjClass();
            }

            this.sourceRenderer
               .renderSky(
                  var1,
                  new RecoveredQjClass.Settings(
                     this.primarySkyColor(),
                     this.sourceSpeed.get().floatValue(),
                     this.sourceScale.get().floatValue(),
                     this.sourceOutline.get().floatValue(),
                     this.sourceGlow.get().floatValue(),
                     this.sourceFill.get().floatValue(),
                     this.sourceAlpha.get().floatValue() + 1.0F,
                     this.summerMode.is("Night")
                  ),
                  this.skyEffect.is("SkyCore Summer")
               );
         } else {
            if (this.sourceRenderer != null) {
               this.sourceRenderer.close();
               this.sourceRenderer = null;
            }

            if (this.renderer == null) {
               this.renderer = new RecoveredQpClass();
            }

            this.renderer.renderSky(this, var1);
         }
      }
   }

   public boolean reflectsSiyanie() {
      return this.isEnabled() && this.skyEffect.is("Aurora") && this.shouldRenderSky();
   }

   public long getCustomTime() {
      if (this.changeSky.get() && this.skyEffect.is("SkyCore Summer")) {
         return 18000L;
      }

      double var3 = Math.max(0.0, (System.nanoTime() - this.timeReferenceNanos) / 1.0E9);
      double var1;
      if (this.smoothTimeCycle.get()) {
         var1 = RecoveredKkClass.cycle(this.cycleFrom.get(), this.cycleTo.get(), var3, this.cycleDuration.get(), this.timeSpeed.get());
      } else {
         String var5 = this.timeOfDay.get();
         float var6 = this.targetTime(var5);
         if (!var5.equals(this.lastSelectedTime) || Math.abs(RecoveredKkClass.shortestDifference(this.animationTarget, var6)) > 0.5) {
            float var7 = this.currentAnimatedTime();
            float var8 = var6;
            this.animationStart = var7;
            this.animationTarget = var7 + (float)RecoveredKkClass.shortestDifference(var7, var8);
            this.animationStartedAt = System.nanoTime();
            this.timeReferenceNanos = this.animationStartedAt;
            this.lastSelectedTime = var5;
            var3 = 0.0;
         }

         var1 = this.currentAnimatedTime();
      }

      return RecoveredKkClass.withCelestialRotation(var1, this.celestialRotation.get());
   }

   @Override
   public float skyIntensity() {
      return this.skyEffect.is("Aurora") ? this.siyanieIntensity.get().floatValue() : this.skyIntensity.get().floatValue();
   }

   public boolean usesSky() {
      return this.changeSky.get();
   }

   public boolean reflectsSky() {
      return this.isEnabled() && this.shouldRenderSky();
   }

   public WorldTweaksModule() {
      super("World Tweaks", "Time, weather, sky, fog, grading, and world lighting", Category.RENDER);
      this.timeOfDay = this.add(new ModeSetting("Time of Day", "Day", "Day", "Night", "Sunset", "Midnight", "Sunrise", "Custom"));
      this.customTime = this.add(new NumberSetting("Custom Time", "", 6000.0, 0.0, 23999.0, 1.0, " ticks"));
      this.smoothTimeCycle = this.add(new BooleanSetting("Smooth Time Cycle", false));
      this.cycleFrom = this.add(new NumberSetting("Cycle From", "", 12000.0, 0.0, 23999.0, 1.0, " ticks"));
      this.cycleTo = this.add(new NumberSetting("Cycle To", "", 23000.0, 0.0, 23999.0, 1.0, " ticks"));
      this.cycleDuration = this.add(new NumberSetting("Cycle Duration", "", 30.0, 2.0, 300.0, 1.0, "s"));
      this.celestialRotation = this.add(new NumberSetting("Celestial Rotation", "", 0.0, -180.0, 180.0, 1.0, "°"));
      this.timeSpeed = this.add(new NumberSetting("Time Speed", "", 0.0, 0.0, 10.0, 0.1, "x"));
      this.weatherControl = this.add(new BooleanSetting("Weather Control", false));
      this.weatherMode = this.add(new ModeSetting("Weather", "Clear", "Clear", "Rain", "Thunder"));
      this.changeSky = this.add(new BooleanSetting("Change Sky", false));
      this.skyEffect = this.add(
         new ModeSetting("Effect", "Deep Space", "Deep Space", "Nebula", "Plasma", "Clouds", "Aurora", "SkyCore Plasma", "SkyCore Summer")
      );
      this.skyColorMode = this.add(new ModeSetting("Sky Color Mode", "Sync", "Sync", "Custom Color"));
      this.skyColor1 = this.add(new ColorSetting("Primary Color", -8812853, false));
      this.skyColor2 = this.add(new ColorSetting("Secondary Color", -8812853, false));
      this.endSkyOverride = this.add(new BooleanSetting("End Sky Override", true));
      this.skySpeed = this.add(new NumberSetting("Speed", "", 4.0, 0.1, 8.0, 0.1, "x"));
      this.skyIntensity = this.add(new NumberSetting("Intensity", "", 3.0, 0.1, 5.0, 0.1, "x"));
      this.siyanieSpeed = this.add(new NumberSetting("Aurora Speed", 1.2, 0.1, 5.0, 0.1));
      this.siyanieIntensity = this.add(new NumberSetting("Aurora Intensity", 1.5, 0.1, 4.0, 0.1));
      this.siyanieSoftness = this.add(new NumberSetting("Softness", 0.4, 0.0, 1.0, 0.01));
      this.siyanieCoverage = this.add(new NumberSetting("Coverage", 0.5, 0.0, 1.0, 0.01));
      this.summerMode = this.add(new ModeSetting("Summer Mode", "Day", "Day", "Night"));
      this.sourceSpeed = this.add(new NumberSetting("Shader Speed", 1.2, 0.1, 5.0, 0.1));
      this.sourceScale = this.add(new NumberSetting("Shader Scale", 1.0, 0.2, 4.0, 0.1));
      this.sourceOutline = this.add(new NumberSetting("Shader Outline", 0.1, 0.01, 1.0, 0.01));
      this.sourceGlow = this.add(new NumberSetting("Shader Glow", 10.0, 0.0, 30.0, 0.5));
      this.sourceFill = this.add(new NumberSetting("Shader Fill", 0.6, 0.0, 2.0, 0.05));
      this.sourceAlpha = this.add(new NumberSetting("Shader Alpha", 1.0, 0.0, 2.0, 0.05));
      this.changeSaturation = this.add(new BooleanSetting("Change Saturation", false));
      this.saturationAmount = this.add(new NumberSetting("Saturation", "", 0.5, -1.0, 2.0, 0.05, ""));
      this.changeTemperature = this.add(new BooleanSetting("Temperature", false));
      this.temperatureAmount = this.add(new NumberSetting("Temperature Amount", "", 0.0, -1.0, 1.0, 0.05, ""));
      this.changeWorldColor = this.add(new BooleanSetting("Change World Color", false));
      this.worldColorMode = this.add(new ModeSetting("World Color Mode", "Sync", "Sync", "Custom"));
      this.worldColor = this.add(new ColorSetting("World Color", -1, false));
      this.fogMode = this.add(new ModeSetting("Fog", "Vanilla", "Vanilla", "Disable", "Custom"));
      this.fogDistance = this.add(new NumberSetting("Fog Distance", "", 90.0, 10.0, 200.0, 1.0, " blocks"));
      this.timeOfDay.visibleWhen(() -> this.timeControlsVisible() && !this.smoothTimeCycle.get());
      this.customTime.visibleWhen(() -> this.timeControlsVisible() && !this.smoothTimeCycle.get() && this.timeOfDay.is("Custom"));
      this.smoothTimeCycle.visibleWhen(this::timeControlsVisible);
      this.cycleFrom.visibleWhen(() -> this.timeControlsVisible() && this.smoothTimeCycle.get());
      this.cycleTo.visibleWhen(() -> this.timeControlsVisible() && this.smoothTimeCycle.get());
      this.cycleDuration.visibleWhen(() -> this.timeControlsVisible() && this.smoothTimeCycle.get());
      this.celestialRotation.visibleWhen(this::timeControlsVisible);
      this.timeSpeed.visibleWhen(() -> this.timeControlsVisible() && this.smoothTimeCycle.get());
      this.weatherMode.visibleWhen(this.weatherControl::get);
      this.skyEffect.visibleWhen(this.changeSky::get);
      this.skyColorMode.visibleWhen(() -> this.changeSky.get() && !this.skyEffect.is("Aurora"));
      this.skyColor1.visibleWhen(() -> this.changeSky.get() && !this.skyEffect.is("Aurora") && this.skyColorMode.is("Custom Color"));
      this.skyColor2.visibleWhen(() -> this.changeSky.get() && !this.isSourceSky() && !this.skyEffect.is("Aurora") && this.skyColorMode.is("Custom Color"));
      this.endSkyOverride.visibleWhen(this.changeSky::get);
      this.skySpeed.visibleWhen(() -> this.changeSky.get() && !this.isSourceSky() && !this.skyEffect.is("Aurora"));
      this.skyIntensity.visibleWhen(() -> this.changeSky.get() && !this.isSourceSky() && !this.skyEffect.is("Aurora"));
      this.siyanieSpeed.visibleWhen(this::siyanieVisible);
      this.siyanieIntensity.visibleWhen(this::siyanieVisible);
      this.siyanieSoftness.visibleWhen(this::siyanieVisible);
      this.siyanieCoverage.visibleWhen(this::siyanieVisible);
      this.summerMode.visibleWhen(() -> this.changeSky.get() && this.skyEffect.is("SkyCore Summer"));
      this.sourceScale.visibleWhen(() -> this.changeSky.get() && this.isSourceSky());
      this.sourceSpeed.visibleWhen(this::sourcePlasmaVisible);
      this.sourceOutline.visibleWhen(this::sourcePlasmaVisible);
      this.sourceGlow.visibleWhen(this::sourcePlasmaVisible);
      this.sourceFill.visibleWhen(this::sourcePlasmaVisible);
      this.sourceAlpha.visibleWhen(this::sourcePlasmaVisible);
      this.saturationAmount.visibleWhen(this.changeSaturation::get);
      this.temperatureAmount.visibleWhen(this.changeTemperature::get);
      this.worldColorMode.visibleWhen(this.changeWorldColor::get);
      this.worldColor.visibleWhen(() -> this.changeWorldColor.get() && this.worldColorMode.is("Custom"));
      this.fogDistance.visibleWhen(() -> this.fogMode.is("Custom"));
      this.resetTimeAnimation();
   }
}
