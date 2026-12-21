package ru.skycore.recovered;

public final class RecoveredXxClass {
   private Object owner;
   private Object level;
   private int tick;

   public RecoveredXxClass() {
   }

   public void clear() {
      this.owner = null;
      this.level = null;
   }

   public boolean shouldHide(Object var1, Object var2, int var3, boolean var4) {
      long var5 = (long)var3 - this.tick;
      return !var4 && var1 != null && var2 != null && this.owner == var1 && this.level == var2 && var5 >= 0L && var5 <= 1L;
   }

   public void mark(Object var1, Object var2, int var3) {
      this.owner = var1;
      this.level = var2;
      this.tick = var3;
   }
}
