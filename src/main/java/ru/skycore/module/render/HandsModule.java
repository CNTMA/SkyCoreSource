package ru.skycore.module.render;

import net.minecraft.world.InteractionHand;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredNjClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class HandsModule extends Module {
   public final DoubleSetting shaderAlpha;
   public final DoubleSetting flameFlicker;
   private boolean prevFlameEnabled;
   public final DoubleSetting flameTurb;
   public final DoubleSetting plasmaSpeed;
   public static final HandsModule INSTANCE = new HandsModule();
   public final DoubleSetting flameRays;
   public final DoubleSetting glowRadius;
   public final DoubleSetting fillAlpha;
   public final DoubleSetting glowExposure;
   public final DoubleSetting flameIntensity;
   public final DoubleSetting shaderSpeed;
   public final DoubleSetting glassBlur;
   public final DoubleSetting flameBlur;
   public final DoubleSetting outlineWidth;
   public final BooleanSetting keepShading;
   public final DoubleSetting flameFade;
   public final ModeSetting glowColor;
   public final DoubleSetting saturation;
   public final DoubleSetting flameSpeed;
   public final BooleanSetting flameEnabled;
   public final DoubleSetting flameAmount;
   public final ModeSetting mode = this.add(new ModeSetting("Режим", "Заливка", "Заливка", "Стекло", "Плазма", "Шейдер"));
   public final BooleanSetting fillRainbow;
   public final DoubleSetting flameBurstPower;
   public final BooleanSetting glassMirror;
   public final DoubleSetting rainbowSpeed;
   public final DoubleSetting rainbowScale;
   public final BooleanSetting outerGlow;
   public final BooleanSetting flameBurst;
   public final BooleanSetting outlineEnabled;
   public final DoubleSetting glowRays;
   public final DoubleSetting flameRise;
   public final DoubleSetting flameTrail;
   public final BooleanSetting glowEnabled;
   public final ModeSetting flameMode;
   public final DoubleSetting shadingStrength;
   public final DoubleSetting flameSway;
   private final RecoveredNjClass renderer;

   public boolean shouldRenderGlow() {
      return this.glowEnabled.get() && !this.flameEnabled.get();
   }

   private HandsModule() {
      super("Hands", "Applies effects to your hands", Category.RENDER);
      this.shaderAlpha = this.add(new DoubleSetting("Прозрачность шейдера", 0.72, 0.0, 1.0, 0.05));
      this.shaderSpeed = this.add(new DoubleSetting("Скорость шейдера", 0.75, 0.05, 3.0, 0.05));
      this.fillRainbow = this.add(new BooleanSetting("Радужная", false));
      this.rainbowSpeed = this.add(new DoubleSetting("Скорость радуги", 0.4, 0.0, 2.0, 0.05));
      this.rainbowScale = this.add(new DoubleSetting("Масштаб радуги", 1.0, 0.2, 3.0, 0.1));
      this.fillAlpha = this.add(new DoubleSetting("Прозрачность заливки", 0.8, 0.0, 1.0, 0.05));
      this.keepShading = this.add(new BooleanSetting("Сохранить тени", true));
      this.shadingStrength = this.add(new DoubleSetting("Сила теней", 0.3, 0.0, 1.0, 0.05));
      this.glassBlur = this.add(new DoubleSetting("Размытие стекла", 19.0, 0.0, 128.0, 1.0));
      this.glassMirror = this.add(new BooleanSetting("Зеркало", true));
      this.plasmaSpeed = this.add(new DoubleSetting("Скорость плазмы", 1.0, 0.1, 5.0, 0.1));
      this.outlineEnabled = this.add(new BooleanSetting("Обводка", false));
      this.outlineWidth = this.add(new DoubleSetting("Толщина обводки", 1.0, 0.5, 3.0, 0.5));
      this.glowEnabled = this.add(new BooleanSetting("Глоу", true));
      this.glowColor = this.add(new ModeSetting("Цвет глоу/пламени", "Цвет темы", "Цвет темы", "Цвет предмета", "Небесный"));
      this.glowRadius = this.add(new DoubleSetting("Размытие", 4.0, 1.0, 10.0, 1.0));
      this.outerGlow = this.add(new BooleanSetting("Внешний глоу", true));
      this.glowExposure = this.add(new DoubleSetting("Яркость", 1.45, 0.5, 5.0, 0.1));
      this.glowRays = this.add(new DoubleSetting("Сила лучей", 1.0, 0.0, 2.5, 0.05));
      this.saturation = this.add(new DoubleSetting("Насыщенность", 1.4, 0.5, 3.0, 0.1));
      this.flameEnabled = this.add(new BooleanSetting("Пламя", false));
      this.flameMode = this.add(new ModeSetting("Мод пламени", "Mode 1", "Mode 1", "Mode 2", "Mode 3", "Mode 4"));
      this.flameFade = this.add(new DoubleSetting("Скорость затухания", 0.012, 0.002, 0.2, 0.002));
      this.flameRise = this.add(new DoubleSetting("Подъём", 0.22, 0.0, 1.5, 0.05));
      this.flameSway = this.add(new DoubleSetting("Качание", 0.04, 0.0, 0.2, 0.005));
      this.flameTurb = this.add(new DoubleSetting("Турбулентность", 0.35, 0.0, 0.6, 0.01));
      this.flameFlicker = this.add(new DoubleSetting("Мерцание", 0.08, 0.0, 0.2, 0.01));
      this.flameSpeed = this.add(new DoubleSetting("Скорость пламени", 1.1, 0.1, 5.0, 0.1));
      this.flameTrail = this.add(new DoubleSetting("Шлейф пламени", 0.7, 0.0, 1.0, 0.01));
      this.flameAmount = this.add(new DoubleSetting("Количество пламени", 1.8, 0.3, 4.0, 0.1));
      this.flameBlur = this.add(new DoubleSetting("Размытие пламени", 4.0, 1.0, 12.0, 1.0));
      this.flameRays = this.add(new DoubleSetting("Сила лучей", 1.2, 0.0, 2.5, 0.05));
      this.flameIntensity = this.add(new DoubleSetting("Яркость", 1.8, 0.5, 5.0, 0.1));
      this.flameBurst = this.add(new BooleanSetting("Сдув при ударе", true));
      this.flameBurstPower = this.add(new DoubleSetting("Сила сдува", 2.5, 1.0, 10.0, 0.5));
      this.renderer = new RecoveredNjClass(this);
      this.shaderAlpha.reset();
      this.shaderSpeed.reset();
      this.rainbowSpeed.reset();
      this.rainbowScale.reset();
      this.fillAlpha.reset();
      this.shadingStrength.reset();
      this.glassBlur.reset();
      this.plasmaSpeed.reset();
      this.outlineWidth.reset();
      this.glowRadius.reset();
      this.glowExposure.reset();
      this.glowRays.reset();
      this.saturation.reset();
      this.flameFade.reset();
      this.flameRise.reset();
      this.flameSway.reset();
      this.flameTurb.reset();
      this.flameFlicker.reset();
      this.flameSpeed.reset();
      this.flameTrail.reset();
      this.flameAmount.reset();
      this.flameBlur.reset();
      this.flameRays.reset();
      this.flameIntensity.reset();
      this.flameBurstPower.reset();
      this.shaderAlpha.visibleWhen(() -> this.mode.is("Шейдер"));
      this.shaderSpeed.visibleWhen(() -> this.mode.is("Шейдер"));
      this.fillRainbow.visibleWhen(() -> this.mode.is("Заливка"));
      this.rainbowSpeed.visibleWhen(() -> this.mode.is("Заливка") && this.fillRainbow.get());
      this.rainbowScale.visibleWhen(() -> this.mode.is("Заливка") && this.fillRainbow.get());
      this.fillAlpha.visibleWhen(() -> this.mode.is("Заливка") || this.mode.is("Стекло") || this.mode.is("Плазма"));
      this.keepShading.visibleWhen(() -> this.mode.is("Заливка"));
      this.shadingStrength.visibleWhen(() -> this.mode.is("Заливка") && this.keepShading.get());
      this.glassBlur.visibleWhen(() -> this.mode.is("Стекло"));
      this.glassMirror.visibleWhen(() -> this.mode.is("Стекло"));
      this.plasmaSpeed.visibleWhen(() -> this.mode.is("Плазма"));
      this.outlineWidth.visibleWhen(() -> this.outlineEnabled.get());
      this.glowColor.visibleWhen(() -> this.glowEnabled.get() || this.flameEnabled.get());
      this.glowRadius.visibleWhen(() -> this.glowEnabled.get() || this.flameEnabled.get() && !this.flameMode.is("Mode 4"));
      this.outerGlow.visibleWhen(() -> this.glowEnabled.get() && !this.flameEnabled.get());
      this.glowExposure.visibleWhen(() -> this.glowEnabled.get() && this.outerGlow.get() && !this.flameEnabled.get());
      this.glowRays.visibleWhen(() -> this.glowEnabled.get() && this.outerGlow.get() && !this.flameEnabled.get());
      this.saturation.visibleWhen(() -> this.glowEnabled.get() && !this.flameEnabled.get() || this.outlineEnabled.get());
      this.flameMode.visibleWhen(() -> this.flameEnabled.get());
      this.flameFade.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 1"));
      this.flameRise.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 1"));
      this.flameSway.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 1"));
      this.flameTurb.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 1"));
      this.flameFlicker.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 1"));
      this.flameSpeed.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 3"));
      this.flameTrail.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 3"));
      this.flameAmount.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 3"));
      this.flameBlur.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 4"));
      this.flameRays.visibleWhen(() -> this.flameEnabled.get() && this.flameMode.is("Mode 4"));
      this.flameIntensity.visibleWhen(() -> this.flameEnabled.get());
      this.flameBurst.visibleWhen(() -> this.flameEnabled.get() && !this.flameMode.is("Mode 3") && !this.flameMode.is("Mode 4"));
      this.flameBurstPower.visibleWhen(() -> this.flameEnabled.get() && this.flameBurst.get() && !this.flameMode.is("Mode 3") && !this.flameMode.is("Mode 4"));
   }

   public RecoveredNjClass renderer() {
      return this.renderer;
   }

   public int glowColorModeIndex() {
      if (this.glowColor.is("Небесный")) {
         return 0;
      } else {
         return this.glowColor.is("Цвет предмета") ? 2 : 1;
      }
   }

   public boolean isFlameMode4() {
      return this.flameEnabled.get() && this.flameMode.is("Mode 4");
   }

   public void observeSwing(InteractionHand var1, float var2) {
   }

   public void onHit() {
   }

   public boolean isFillMode() {
      return this.mode.is("Заливка") || this.mode.is("Стекло") || this.mode.is("Плазма") || this.mode.is("Шейдер");
   }

   public boolean isFlameMode1() {
      return this.flameEnabled.get() && this.flameMode.is("Mode 1");
   }

   public void syncFlameGlow() {
      if (this.flameEnabled.get() && !this.prevFlameEnabled) {
         this.glowEnabled.set(false);
      }

      this.prevFlameEnabled = this.flameEnabled.get();
   }

   @Override
   public void onDisable() {
      this.renderer.release();
   }

   public boolean isFlameMode3() {
      return this.flameEnabled.get() && this.flameMode.is("Mode 3");
   }

   public boolean isFlameWeak() {
      return this.isFlameMode1();
   }

   public boolean isFlameMode2() {
      return this.flameEnabled.get() && this.flameMode.is("Mode 2");
   }
}
