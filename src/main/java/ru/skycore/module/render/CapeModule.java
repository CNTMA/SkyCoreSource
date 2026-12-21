package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredSaClass;
import ru.skycore.recovered.RecoveredSdClass;
import ru.skycore.recovered.RecoveredSeClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class CapeModule extends Module {
   private static final String MOVEMENT_SIM = "Simulation";
   private static final String MOVEMENT_VANILLA = "Vanilla";
   private final ModeSetting movement = this.add(new ModeSetting("Movement", "Simulation", "Simulation", "Vanilla"));
   public static final CapeModule INSTANCE = new CapeModule();
   private final NumberSetting gravity;
   private final BooleanSetting wind = this.add(new BooleanSetting("Wind", false));

   private CapeModule() {
      super("Cape", "Custom wavey cape behind the player", Category.RENDER);
      this.gravity = this.add(new NumberSetting("Gravity", 25.0, 5.0, 50.0, 1.0));
      this.gravity.visibleWhen(() -> this.movement.is("Simulation"));
      this.applyConfig();
   }

   @Override
   public void onEnable() {
      this.applyConfig();
   }

   public void applyConfig() {
      RecoveredSdClass.config.capeMovement = this.movement.is("Vanilla") ? RecoveredSaClass.VANILLA : RecoveredSaClass.BASIC_SIMULATION;
      RecoveredSdClass.config.windMode = this.wind.get() ? RecoveredSeClass.WAVES : RecoveredSeClass.NONE;
      RecoveredSdClass.config.gravity = (int)Math.round(this.gravity.get());
   }

   public void syncConfigIfNeeded() {
      if (this.isEnabled()) {
         this.applyConfig();
      }
   }
}
