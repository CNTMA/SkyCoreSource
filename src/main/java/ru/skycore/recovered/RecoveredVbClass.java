package ru.skycore.recovered;

import ru.skycore.setting.BooleanSetting;

public final class RecoveredVbClass extends RecoveredUyClass {
   private final BooleanSetting bool;

   public RecoveredVbClass(BooleanSetting var1) {
      super(var1);
      this.bool = var1;
   }

   @Override
   public float rawHeight() {
      return 14.0F;
   }

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = var1.motion(this.bool, this.bool.get() ? 1.0F : 0.0F);
      var1.text(var2, var3, 11.0F, var1.localize(this.bool.getName()), RecoveredUxClass.mixColor(-1191182337, -1, var8), 500, var5, var6);
      float var10 = 12.0F * var5;
      float var11 = var2 + var4 - var10;
      RecoveredMfClass.rect(var11, var3, var10, var10)
         .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(67108863, RecoveredUxClass.mixColor(704643071, var1.accentColor(), var8), var9), var6))
         .border(Math.max(0.5F, var5), RecoveredUxClass.alpha(234881023, var6))
         .radius(4.0F * var5)
         .draw();
      if (var9 > 0.02F) {
         float var12 = 8.0F * var5;
         float var13 = var11 + (var10 - var12) * 0.5F;
         float var14 = var3 + (var10 - var12) * 0.5F - 0.25F * var5;
         var1.iconText(var13, var14, 8.0F, "n", RecoveredUxClass.mixColor(2063597567, -15855859, var8), var5, var6 * var9);
      }

      var1.addHit(RecoveredUoClass.BOOLEAN, this.bool, null, var2, var3 - 3.0F * var5, var4, 20.0F * var5, var7);
   }
}
