package ru.skycore.recovered;

import ru.skycore.setting.ColorSetting;

public final class RecoveredVdClass extends RecoveredUyClass {
   private final ColorSetting color;

   public RecoveredVdClass(ColorSetting var1) {
      super(var1);
      this.color = var1;
   }

   @Override
   public float rawHeight() {
      return 14.0F;
   }

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      var1.text(var2, var3, 11.0F, var1.localize(this.color.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      float var9 = 12.0F * var5;
      float var10 = var2 + var4 - var9;
      int var11 = this.color.get();
      RecoveredMfClass.rect(var10, var3, var9, var9)
         .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(RecoveredUxClass.alpha(var11, 0.48F), var11, var8), var6))
         .radius(var9 * 0.5F)
         .draw();
      var1.addHit(RecoveredUoClass.COLOR, this.color, null, var2, var3 - 3.0F * var5, var4, 20.0F * var5, var7);
   }
}
