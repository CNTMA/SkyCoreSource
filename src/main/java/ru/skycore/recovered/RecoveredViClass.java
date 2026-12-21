package ru.skycore.recovered;

import ru.skycore.setting.NumberSetting;

public final class RecoveredViClass extends RecoveredUyClass {
   private final NumberSetting number;

   @Override
   public void render(RecoveredUzClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = var1.motion(this.number, (float)this.number.ratio());
      int var10 = RecoveredUxClass.mixColor(-1191182337, -1, var8);
      var1.text(var2, var3, 11.0F, var1.localize(this.number.getName()), var10, 500, var5, var6);
      String var11 = this.number.formatValue() + this.number.getSuffix();
      float var12 = RecoveredMzClass.forWeight(500).getWidth(var11, 10.0F * var5);
      var1.text(var2 + var4 - var12, var3, 10.0F, var11, RecoveredUxClass.mixColor(2063597567, -1, var8), 500, var5, var6);
      float var13 = var3 + 23.0F * var5;
      float var14 = 4.0F * var5;
      RecoveredMfClass.rect(var2, var13, var4, var14).color(RecoveredUxClass.alpha(184549375, var6)).radius(var14 * 0.5F).draw();
      float var15 = var4 * var9;
      if (var15 > 0.0F) {
         RecoveredMfClass.rect(var2, var13, var15, var14)
            .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(704643071, var1.accentColor(), var8), var6))
            .radius(var14 * 0.5F)
            .draw();
      }

      float var16 = 6.0F * var5;
      int var17 = RecoveredUxClass.mixColor(-1191182337, -15855859, var8);
      int var18 = RecoveredUxClass.mixColor(318767103, var1.accentColor(), var8);
      RecoveredMfClass.rect(var2 + var15 - var16 * 0.5F, var13 - (var16 - var14) * 0.5F, var16, var16)
         .color(RecoveredUxClass.alpha(var17, var6))
         .border(Math.max(0.5F, var5), RecoveredUxClass.alpha(var18, var6))
         .radius(var16 * 0.5F)
         .draw();
      var1.addHit(RecoveredUoClass.NUMBER, this.number, null, var2, var13 - 7.0F * var5, var4, 18.0F * var5, var7);
   }

   @Override
   public float rawHeight() {
      return 26.0F;
   }

   public RecoveredViClass(NumberSetting var1) {
      super(var1);
      this.number = var1;
   }
}
