package ru.skycore.recovered;

import ru.skycore.setting.ActionSetting;

public final class RecoveredVvClass extends RecoveredVrClass {
   private final ActionSetting button;

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = var1.pulse(this.button);
      if (!this.button.hasSeparateLabel()) {
         String var19 = var1.localize(this.button.getName());
         float var20 = 38.0F * var5;
         float var21 = var9 * 1.0F * var5;
         RecoveredMfClass.rect(var2, var3 + var21, var4, var20 - var21)
            .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.settingFieldColor(var8), var1.accentColor(), var9 * 0.2F * var8), var6))
            .radius(16.0F * var5)
            .draw();
         float var22 = RecoveredMzClass.forWeight(500).getWidth(var19, 11.0F * var5);
         var1.text(var2 + (var4 - var22) * 0.5F, var3 + 12.0F * var5, 11.0F, var19, var1.settingValueColor(var8), 500, var5, var6);
         var1.description(var2, var3 + 44.0F * var5, var4, var1.localize(this.button.getDescription()), var1.settingDescriptionColor(var8), var5, var6);
         var1.addHit(RecoveredUoClass.BUTTON, this.button, null, var2, var3, var4, var20, var7);
      } else {
         int var10 = var1.settingTitleColor(var8);
         var1.clippedText(var2, var3, var4 * 0.66F, 16.0F * var5, 11.0F, var1.localize(this.button.getName()), var10, 500, var5, var6);
         var1.description(var2, var3 + 16.0F * var5, var4 * 0.66F, var1.localize(this.button.getDescription()), var1.settingDescriptionColor(var8), var5, var6);
         String var11 = var1.localize(this.button.getActionLabel());
         float var12 = RecoveredMzClass.forWeight(500).getWidth(var11, 10.0F * var5);
         float var13 = Math.max(54.0F * var5, var12 + 16.0F * var5);
         float var14 = 22.0F * var5;
         float var15 = var2 + var4 - var13;
         float var16 = var3 - 4.0F * var5;
         RecoveredMfClass.rect(var15, var16 + var9 * var5, var13, var14 - var9 * var5)
            .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.settingFieldColor(var8), var1.accentColor(), var9 * 0.22F * var8), var6))
            .radius(8.0F * var5)
            .draw();
         var1.text(var15 + (var13 - var12) * 0.5F, var16 + 5.0F * var5, 10.0F, var11, var1.settingValueColor(var8), 500, var5, var6);
         var1.addHit(RecoveredUoClass.BUTTON, this.button, null, var15, var16, var13, var14, var7);
      }
   }

   @Override
   public float rawHeight() {
      return this.button.hasSeparateLabel() ? this.descriptiveHeight(187.88F, 28.0F) : 42.0F + 12.0F * Math.max(1, this.descriptionLines(284.67F));
   }

   public RecoveredVvClass(ActionSetting var1) {
      super(var1);
      this.button = var1;
   }
}
