package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;

public final class EntityESPModule extends Module {
   public static final EntityESPModule INSTANCE = new EntityESPModule();
   private final BooleanSetting jackRwFix = this.add(new BooleanSetting("Фикс Джека", false));

   public boolean isJackRwFixEnabled() {
      return this.isEnabled() && this.jackRwFix.get();
   }

   private EntityESPModule() {
      super("EntityESP", "Настройки отображения сущностей и кастомных голов", Category.RENDER);
   }
}
