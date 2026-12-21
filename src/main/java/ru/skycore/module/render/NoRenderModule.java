package ru.skycore.module.render;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;

public final class NoRenderModule extends Module {
   public static final NoRenderModule INSTANCE = new NoRenderModule();
   public final BooleanSetting cameraClip = this.add(new BooleanSetting("Камера клип", true));

   public boolean cameraClipEnabled() {
      return this.isEnabled() && this.cameraClip.get();
   }

   private NoRenderModule() {
      super("No Render", "Убирает помехи рендера и расширяет обзор F5", Category.RENDER);
   }
}
