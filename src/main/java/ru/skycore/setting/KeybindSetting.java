package ru.skycore.setting;

public final class KeybindSetting extends Setting<Integer> {
   public static final int UNBOUND = -1;

   public KeybindSetting(String var1, String var2, int var3) {
      super(var1, var2, var3);
   }

   public KeybindSetting(String var1, int var2) {
      super(var1, var2);
   }
}
