package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class SantaHatModule extends Module {
   public static final SantaHatModule INSTANCE = new SantaHatModule();

   private SantaHatModule() {
      super("SantaHat", "Новогодняя шапка", Category.RENDER);
   }
}
