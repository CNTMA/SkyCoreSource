package ru.skycore.module.player;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.DoubleSetting;

public final class ItemScrollerModule extends Module {
   public final DoubleSetting delay = this.add(new DoubleSetting("Delay", 8.0, 0.0, 10.0, 1.0));
   public static final ItemScrollerModule INSTANCE = new ItemScrollerModule();

   private ItemScrollerModule() {
      super("Item Scroller", "Quickly moves items while holding the mouse button", Category.PLAYER);
   }
}
