package ru.skycore.module.render;

import net.minecraft.client.renderer.fog.FogData;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredPzClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.NumberSetting;

public final class FogModule extends Module {
   private final BooleanSetting blurTint;
   private final RecoveredPzClass blurRenderer;
   private final NumberSetting fogStart = this.add(new NumberSetting("Fog Start", "", 8.0, 0.0, 512.0, 1.0, " blocks"));
   private final NumberSetting blurStrength;
   private final ColorSetting fogColor;
   private final BooleanSetting changeColor;
   private final NumberSetting blurDistance;
   private final NumberSetting fogEnd = this.add(new NumberSetting("Fog End", "", 48.0, 1.0, 512.0, 1.0, " blocks"));
   private final BooleanSetting fogBlur;

   public Number blurStrength() {
      return this.blurStrength.get();
   }

   public RecoveredPzClass blurRenderer() {
      return this.blurRenderer;
   }

   public BooleanSetting blurTint() {
      return this.blurTint;
   }

   public boolean usesFogBlur() {
      return this.isEnabled() && this.fogBlur.get();
   }

   public int resolveBlurTint() {
      return SkycoreClient.themes().accent();
   }

   public void applyFog(FogData var1) {
      float var2 = Math.max(0.0F, this.fogStart.get().floatValue());
      float var3 = Math.max(var2 + 0.25F, this.fogEnd.get().floatValue());
      var1.environmentalStart = var2;
      var1.renderDistanceStart = var2;
      var1.environmentalEnd = var3;
      var1.renderDistanceEnd = var3;
      var1.skyEnd = var3;
      var1.cloudEnd = var3;
      if (this.changeColor.get()) {
         int var4 = this.fogColor.get();
         float var5 = (var4 >>> 24) / 255.0F;
         float var6 = (var4 >> 16 & 0xFF) / 255.0F;
         float var7 = (var4 >> 8 & 0xFF) / 255.0F;
         float var8 = (var4 & 0xFF) / 255.0F;
         var1.color
            .set(var1.color.x + (var6 - var1.color.x) * var5, var1.color.y + (var7 - var1.color.y) * var5, var1.color.z + (var8 - var1.color.z) * var5, 1.0F);
      }
   }

   public Number blurDistance() {
      return this.blurDistance.get();
   }

   public static FogModule enabled() {
      return SkycoreClient.modules().get(FogModule.class).filter(Module::isEnabled).orElse(null);
   }

   public FogModule() {
      super("Fog", "Hex distance fog and optional depth blur", Category.RENDER);
      this.changeColor = this.add(new BooleanSetting("Change Color", false));
      this.fogColor = this.add(new ColorSetting("Fog Color", -1, true));
      this.fogBlur = this.add(new BooleanSetting("Fog Blur", false));
      this.blurStrength = this.add(new NumberSetting("Blur Strength", "", 6.0, 1.0, 20.0, 0.5, ""));
      this.blurDistance = this.add(new NumberSetting("Blur Distance", "", 40.0, 8.0, 128.0, 1.0, " blocks"));
      this.blurTint = this.add(new BooleanSetting("Blur Tint", false));
      this.blurRenderer = new RecoveredPzClass(this);
      this.fogColor.visibleWhen(this.changeColor::get);
      this.blurStrength.visibleWhen(this.fogBlur::get);
      this.blurDistance.visibleWhen(this.fogBlur::get);
      this.blurTint.visibleWhen(this.fogBlur::get);
   }

   @Override
   public void onDisable() {
      this.blurRenderer.release();
   }
}
