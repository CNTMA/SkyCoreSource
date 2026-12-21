package ru.skycore.recovered;

public enum RecoveredMcClass {
   RIGHT("Right", 1.0F),
   CENTER("Center", 0.5F),
   LEFT("Left", 0.0F);

   private final String mode;
   private final float factor;

   public float x(float var1, float var2, float var3) {
      float var4 = Math.max(0.0F, var1 - var2);
      float var5 = Math.max(0.0F, Math.min(var3, var4 * 0.5F));
      return var5 + (var4 - var5 * 2.0F) * this.factor;
   }

   RecoveredMcClass(String nullxx, float nullxxx) {
      this.mode = nullxx;
      this.factor = nullxxx;
   }

   public static RecoveredMcClass fromMode(String var0) {
      for (RecoveredMcClass var4 : values()) {
         if (var4.mode.equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return LEFT;
   }
}
