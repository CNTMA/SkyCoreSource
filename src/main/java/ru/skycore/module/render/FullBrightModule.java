package ru.skycore.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.LightLayer;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class FullBrightModule extends Module {
   private final NumberSetting brightness;
   private double savedGamma;
   private final BooleanSetting adaptiveBrightness;
   private float renderGamma;
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "Gamma", "Gamma", "Potion"));

   public FullBrightModule() {
      super("Full Bright", "Brightens dark areas of the world", Category.RENDER);
      this.adaptiveBrightness = this.add(new BooleanSetting("Adaptive Brightness", false));
      this.brightness = this.add(new NumberSetting("Brightness", "", 8.0, 0.5, 20.0, 0.1, ""));
      this.adaptiveBrightness.visibleWhen(() -> this.mode.is("Gamma"));
      this.brightness.visibleWhen(() -> !this.adaptiveBrightness.get() || this.mode.is("Potion"));
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.options != null) {
         this.savedGamma = (Double)var1.options.gamma().get();
         this.renderGamma = (float)this.savedGamma;
      }
   }

   public static float getBrightnessForRendering(float var0) {
      FullBrightModule var1 = enabled();
      if (var1 == null) {
         return var0;
      } else if (var1.mode.is("Gamma")) {
         return var1.renderGamma;
      } else {
         return var1.mode.is("Potion") ? Math.max(var0, var1.renderGamma) : var0;
      }
   }

   @Override
   public void onDisable() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.options != null) {
         var1.options.gamma().set(this.savedGamma);
      }

      this.renderGamma = 0.0F;
      LocalPlayer var2 = var1.player;
      if (var2 != null) {
         var2.removeEffect(MobEffects.NIGHT_VISION);
      }
   }

   public static FullBrightModule enabled() {
      return SkycoreClient.modules().get(FullBrightModule.class).filter(Module::isEnabled).orElse(null);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var1.options != null) {
         if (this.mode.is("Gamma")) {
            if (this.adaptiveBrightness.get()) {
               BlockPos var3 = var2.blockPosition();
               int var4 = Math.max(var1.level.getBrightness(LightLayer.BLOCK, var3), var1.level.getBrightness(LightLayer.SKY, var3));
               double var5 = 1.2 + Math.pow(1.0 - var4 / 15.0, 2.0) * 10.8;
               float var7 = Mth.clamp((float)var5, 1.2F, 12.0F);
               this.renderGamma = this.renderGamma + (var7 - this.renderGamma) * 0.3F;
            } else {
               this.renderGamma = this.brightness.get().floatValue() / 5.0F;
            }
         } else if (this.mode.is("Potion")) {
            this.renderGamma = this.brightness.get().floatValue() / 5.0F;
         }

         if (this.mode.is("Potion")) {
            MobEffectInstance var11 = var2.getEffect(MobEffects.NIGHT_VISION);
            if (var11 == null || var11.getDuration() < 220) {
               var2.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1337, 1, false, false, false));
            }
         } else {
            var2.removeEffect(MobEffects.NIGHT_VISION);
         }
      }
   }
}
