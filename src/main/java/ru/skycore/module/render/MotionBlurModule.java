package ru.skycore.module.render;

import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQeClass;
import ru.skycore.setting.NumberSetting;

public final class MotionBlurModule extends Module {
   private final RecoveredQeClass renderer;
   private final NumberSetting strength = this.add(new NumberSetting("Strength", "", 50.0, 1.0, 100.0, 1.0, ""));

   @Override
   public void onEnable() {
      this.renderer.resetHistory();
   }

   public static MotionBlurModule enabled() {
      return SkycoreClient.modules().get(MotionBlurModule.class).filter(Module::isEnabled).orElse(null);
   }

   public Number strength() {
      return this.strength.get();
   }

   public MotionBlurModule() {
      super("Motion Blur", "Screen motion trail from previous frames", Category.RENDER);
      this.renderer = new RecoveredQeClass(this);
   }

   @Override
   public void onDisable() {
      this.renderer.release();
   }

   public RecoveredQeClass renderer() {
      return this.renderer;
   }
}
