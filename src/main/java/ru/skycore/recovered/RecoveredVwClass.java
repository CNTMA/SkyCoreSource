package ru.skycore.recovered;

import ru.skycore.setting.ColorSetting;

public final class RecoveredVwClass extends RecoveredVrClass {
   private final ColorSetting color;

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      int var9 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, var4 - 95.0F * var5, 16.0F * var5, 11.0F, var1.localize(this.color.getName()), var9, 500, var5, var6);
      var1.description(
         var2, var3 + 16.0F * var5, var4 - 95.0F * var5, var1.localize(this.color.getDescription()), var1.settingDescriptionColor(var8), var5, var6
      );
      float var10 = 87.0F * var5;
      float var11 = 22.0F * var5;
      float var12 = var2 + var4 - var10;
      float var13 = var3 - 4.0F * var5;
      float var14 = var1.pulse(this.color);
      RecoveredMfClass.rect(var12, var13, var10, var11)
         .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.settingFieldColor(var8), var1.accentColor(), var14 * 0.16F * var8), var6))
         .radius(8.0F * var5)
         .draw();
      int var15 = this.color.get();
      String var16 = String.format("%06X", var15 & 16777215);
      var1.text(var12 + 6.0F * var5, var13 + 4.0F * var5, 11.0F, "#", var1.settingDescriptionColor(var8), 400, var5, var6);
      var1.text(var12 + 14.0F * var5, var13 + 4.0F * var5, 11.0F, var16, var1.settingValueColor(var8), 500, var5, var6);
      float var17 = (12.0F + var14) * var5;
      RecoveredMfClass.rect(var12 + var10 - (18.0F + var14 * 0.5F) * var5, var13 + (5.0F - var14 * 0.5F) * var5, var17, var17)
         .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.quaternaryColor(), var15, var8), var6))
         .radius(512.0F * var5)
         .draw();
      var1.addHit(RecoveredUoClass.COLOR, this.color, null, var12, var13, var10, var11, var7);
   }

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(189.67F, 28.0F);
   }

   public RecoveredVwClass(ColorSetting var1) {
      super(var1);
      this.color = var1;
   }
}
