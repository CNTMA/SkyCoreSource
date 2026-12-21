package ru.skycore.recovered;

import java.util.ArrayList;
import java.util.List;
import ru.skycore.setting.ActionSetting;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ColorSetting;
import ru.skycore.setting.KeybindSetting;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;
import ru.skycore.setting.Setting;
import ru.skycore.setting.StringSetting;

public final class RecoveredVaClass {
   public static RecoveredUyClass create(Setting<?> var0) {
      if (var0 instanceof ActionSetting var11) {
         return new RecoveredVcClass(var11);
      } else if (var0 instanceof BooleanSetting var10) {
         return new RecoveredVbClass(var10);
      } else if (var0 instanceof NumberSetting var9) {
         return new RecoveredViClass(var9);
      } else if (var0 instanceof ModeSetting var8) {
         return new RecoveredVgClass(var8);
      } else if (var0 instanceof ModeSetSetting var7) {
         return new RecoveredVhClass(var7);
      } else if (var0 instanceof StringSetting var6) {
         return new RecoveredVjClass(var6);
      } else if (var0 instanceof ColorSetting var5) {
         return new RecoveredVdClass(var5);
      } else if (var0 instanceof KeybindSetting var1) {
         return new RecoveredVeClass(var1);
      } else {
         throw new IllegalArgumentException("Unsupported setting type: " + var0.getClass().getName());
      }
   }

   public static List<RecoveredUyClass> create(List<Setting<?>> var0) {
      ArrayList var1 = new ArrayList(var0.size());

      for (Setting var3 : var0) {
         var1.add(create(var3));
      }

      return var1;
   }

   private RecoveredVaClass() {
   }
}
