package ru.skycore.recovered;

import ru.skycore.setting.BooleanSetting;

public final class RecoveredVuClass extends RecoveredVrClass {
   private final BooleanSetting bool;

   public RecoveredVuClass(BooleanSetting var1) {
      super(var1);
      this.bool = var1;
   }

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      int var9 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, var4 - 20.0F * var5, 16.0F * var5, 11.0F, var1.localize(this.bool.getName()), var9, 500, var5, var6);
      var1.description(
         var2, var3 + 16.0F * var5, var4 - 20.0F * var5, var1.localize(this.bool.getDescription()), var1.settingDescriptionColor(var8), var5, var6
      );
      float var10 = var1.motion(this.bool, this.bool.get() ? 1.0F : 0.0F);
      float var11 = var1.pulse(this.bool);
      float var12 = (12.0F + var11) * var5;
      float var13 = var2 + var4 - var12;
      int var14 = var1.settingFieldColor(var8);
      int var15 = var1.fieldActiveColor();
      int var16 = RecoveredVqClass.mixColor(var15, var1.accentColor(), var8);
      float var17 = Math.max(var10, var11 * 0.35F);
      RecoveredMfClass.rect(var13, var3, var12, var12)
         .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var14, var16, var17), var6))
         .radius(4.0F * var5)
         .draw();
      if (var10 > 0.02F) {
         int var18 = RecoveredVqClass.mixColor(var1.tertiaryColor(), var1.primaryColor(), var8);
         var1.iconText(var13 + 2.0F * var5, var3 + 2.0F * var5, 8.0F, "n", var18, var5, var6 * var10);
      }

      var1.addHit(RecoveredUoClass.BOOLEAN, this.bool, null, var2, var3 - 2.0F * var5, var4, 32.0F * var5, var7);
   }

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(264.67F, 28.0F);
   }
}
