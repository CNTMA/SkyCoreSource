package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class ClickGUIModule extends Module {
   private final NumberSetting renderFactor = this.add(new NumberSetting("Render factor", "ClickGUI render scale", 0.5, 0.35, 0.75, 0.01, "x"));
   private final ActionSetting resetSize = this.add(
      new ActionSetting("Reset Size", "Reset ClickGUI size to its default").action(() -> this.renderFactor.reset())
   );
   private final ModeSetting style;
   private final ModeSetting transition = this.add(new ModeSetting("Transition", "Current", "Current", "Ease Out", "Linear"));
   private Runnable openAction;
   private final BooleanSetting windowOutline = this.add(new BooleanSetting("Window Outline", true));

   public boolean showWindowOutline() {
      return this.windowOutline.get();
   }

   public ModeSetting style() {
      return this.style;
   }

   public ModeSetting transition() {
      return this.transition;
   }

   @Override
   public void onEnable() {
      if (this.openAction != null) {
         this.openAction.run();
      }

      this.setEnabled(false);
   }

   public boolean usesImprovedInterface() {
      return true;
   }

   public boolean usesNewInterface() {
      return false;
   }

   public ClickGUIModule() {
      super("ClickGUI", "Opens the Skycore interface", Category.RENDER);
      this.style = this.add(new ModeSetting("Style", "Transparent", "Solid", "Transparent"));
      this.setKeyBind(344);
      this.renderFactor.visibleWhen(() -> false);
      this.transition.visibleWhen(() -> !this.usesLegacyInterface());
      this.windowOutline.visibleWhen(() -> true);
      this.style.visibleWhen(this::usesLegacyInterface);
   }

   public void setOpenAction(Runnable var1) {
      this.openAction = var1;
   }

   public NumberSetting renderFactor() {
      return this.renderFactor;
   }

   public boolean usesLegacyInterface() {
      return false;
   }
}
