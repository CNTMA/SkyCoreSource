package ru.skycore.recovered;

import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.StringSetting;

public interface RecoveredUzClass {
   float motion(Object var1, float var2);

   int secondaryColor();

   int accentColor();

   float motionNamed(String var1, float var2);

   KeybindSetting bindingSetting();

   int primaryColor();

   default void text(float var1, float var2, float var3, String var4, int var5, int var6, float var7, float var8) {
      RecoveredMfClass.text(var1, var2, var3 * var7, var4).weight(var6).color(RecoveredUxClass.alpha(var5, var8)).draw();
   }

   String stringBuffer();

   void addHit(RecoveredUoClass var1, Object var2, String var3, float var4, float var5, float var6, float var7, Object var8);

   int tertiaryColor();

   StringSetting editingString();

   default void iconText(float var1, float var2, float var3, String var4, int var5, float var6, float var7) {
      RecoveredMfClass.text(var1, var2 - 5.5F * var6, var3 * var6, var4)
         .font(RecoveredMzClass.clickGuiIcons())
         .color(RecoveredUxClass.alpha(var5, var7))
         .draw();
   }

   default String localize(String var1) {
      return RecoveredUuClass.text(var1);
   }
}
