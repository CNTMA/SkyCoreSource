package ru.skycore.setting;

public class BooleanSetting extends Setting<Boolean> {
   public BooleanSetting(String var1, boolean var2) {
      super(var1, var2);
   }

   public BooleanSetting(String var1, String var2, boolean var3) {
      super(var1, var2, var3);
   }

   public void toggle() {
      this.set(!this.get());
   }
}
