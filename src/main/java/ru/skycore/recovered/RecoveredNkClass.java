package ru.skycore.recovered;

public final class RecoveredNkClass {
   private float lastPeck = -10.0F;
   public static final float ALL_EGGS_LAID_AT = 37.0F;
   private int damage;

   public RecoveredNkClass() {
   }

   public float peckAmount(float var1) {
      float var2 = var1 - this.lastPeck;
      return !(var2 < 0.0F) && !(var2 >= 0.5F) ? (float)Math.sin(var2 * Math.PI / 0.5) : 0.0F;
   }

   public boolean tryPeck(float var1, double var2, double var4) {
      if (!(var1 < 37.0F) && !(var1 >= 60.0F) && !(var2 >= 2.5600000000000005) && !(Math.abs(var4) > 1.8) && !(var1 - this.lastPeck < 1.2F)) {
         this.lastPeck = var1;
         this.damage = Math.min(1000, this.damage + 2);
         return true;
      } else {
         return false;
      }
   }

   public void clear() {
      this.damage = 0;
      this.lastPeck = -10.0F;
   }

   public int displayedHealth(int var1) {
      return var1 <= 0 ? var1 : Math.max(1, var1 - this.damage);
   }
}
