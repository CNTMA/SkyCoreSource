package ru.skycore.setting;

public final class ColorSetting extends Setting<Integer> {
   private final boolean alpha;

   public boolean hasAlpha() {
      return this.alpha;
   }

   public ColorSetting(String var1, int var2, boolean var3) {
      super(var1, var2);
      this.alpha = var3;
      this.set(var2);
   }

   public void set(Integer var1) {
      int var2 = var1 == null ? this.getDefault() : var1;
      super.set(this.alpha ? var2 : var2 | 0xFF000000);
   }
}
