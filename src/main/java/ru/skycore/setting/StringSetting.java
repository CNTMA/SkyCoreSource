package ru.skycore.setting;

public final class StringSetting extends Setting<String> {
   private final int maxLength;

   public void set(String var1) {
      String var2 = var1 == null ? "" : var1;
      super.set(var2.length() > this.maxLength ? var2.substring(0, this.maxLength) : var2);
   }

   public StringSetting(String var1, String var2, int var3) {
      super(var1, var2 == null ? "" : var2);
      this.maxLength = Math.max(1, var3);
      this.set(var2);
   }

   public int getMaxLength() {
      return this.maxLength;
   }
}
