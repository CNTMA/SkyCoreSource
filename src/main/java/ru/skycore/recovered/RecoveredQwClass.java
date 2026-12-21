package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import ru.skycore.input.KeyInput;
import ru.skycore.setting.KeybindSetting;

public final class RecoveredQwClass {
   public static boolean isDown(KeybindSetting var0) {
      return var0 != null && isDown(var0.get());
   }

   public static boolean isDown(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      return var1 != null && var1.getWindow() != null && var0 >= 0 ? KeyInput.isPressed(var1.getWindow().handle(), var0) : false;
   }

   private RecoveredQwClass() {
   }
}
