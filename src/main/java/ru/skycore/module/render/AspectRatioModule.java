package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class AspectRatioModule extends Module {
   public static final AspectRatioModule INSTANCE = new AspectRatioModule();
   private final ModeSetting mode = this.add(new ModeSetting("Mode", "16:9", "4:3", "16:10", "16:9", "Custom"));
   private final DoubleSetting customHeight;
   private final DoubleSetting customWidth = this.add(new DoubleSetting("Width", 16.0, 1.0, 100.0, 1.0));

   private AspectRatioModule() {
      super("AspectRatio", "Stretch the world to a selected aspect ratio", Category.RENDER);
      this.customHeight = this.add(new DoubleSetting("Height", 9.0, 1.0, 100.0, 1.0));
      this.customWidth.visibleWhen(() -> this.mode.is("Custom"));
      this.customHeight.visibleWhen(() -> this.mode.is("Custom"));
   }

   public float aspect(float var1) {
      if (!this.isEnabled()) {
         return var1;
      }

      return switch ((String)this.mode.get()) {
         case "4:3" -> 1.3333334F;
         case "16:10" -> 1.6F;
         case "Custom" -> (float)(this.customWidth.get() / this.customHeight.get());
         default -> 1.7777778F;
      };
   }

   public float width(float var1, float var2) {
      return this.isEnabled() && !(var2 <= 0.0F) ? var2 * this.aspect(var1 / var2) : var1;
   }
}
