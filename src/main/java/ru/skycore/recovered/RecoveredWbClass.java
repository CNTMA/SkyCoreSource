package ru.skycore.recovered;

import ru.skycore.setting.NumberSetting;

public final class RecoveredWbClass extends RecoveredVrClass {
   private final NumberSetting number;

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(138.33F, 28.0F);
   }

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      float var9 = (var4 - 8.0F * var5) * 0.5F;
      int var10 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, var9, 16.0F * var5, 11.0F, var1.localize(this.number.getName()), var10, 500, var5, var6);
      var1.description(var2, var3 + 16.0F * var5, var9, var1.localize(this.number.getDescription()), var1.settingDescriptionColor(var8), var5, var6);
      float var11 = var2 + var4 - var9;
      String var12 = this.number.formatValue();
      String var13 = this.number.getSuffix();
      float var14 = RecoveredMzClass.forWeight(500).getWidth(var13, 11.0F * var5);
      float var15 = RecoveredMzClass.forWeight(500).getWidth(var12, 11.0F * var5);
      var1.text(var11 + var9 - var15 - var14, var3, 11.0F, var12, var1.settingValueColor(var8), 500, var5, var6);
      if (!var13.isEmpty()) {
         var1.text(var11 + var9 - var14, var3, 11.0F, var13, var1.settingDescriptionColor(var8), 500, var5, var6);
      }

      float var16 = var1.motion(this.number, (float)this.number.ratio());
      float var17 = var1.pulse(this.number);
      float var18 = var3 + 18.0F * var5;
      float var19 = 6.0F * var5;
      RecoveredMfClass.rect(var11, var18, var9, var19).color(RecoveredVqClass.alpha(var1.settingTrackColor(var8), var6)).radius(512.0F * var5).draw();
      float var20 = (4.0F + 2.0F * var17) * var5;
      float var21 = var11 + var20 * 0.5F + (var9 - var20) * var16;
      float var22 = Math.max(0.0F, var21 - var11);
      if (var22 > 0.0F) {
         RecoveredMfClass.rect(var11, var18, var22 + 1.3F, var19)
            .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.fieldActiveColor(), var1.accentColor(), var8), var6))
            .radius(512.0F * var5)
            .draw();
      }

      RecoveredMfClass.rect(var21 - var20 * 0.5F, var18 + (var19 - var20) * 0.5F, var20, var20)
         .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.quaternaryColor(), var1.primaryColor(), var8), var6))
         .radius(512.0F * var5)
         .draw();
      var1.addHit(RecoveredUoClass.NUMBER, this.number, null, var11, var18 - 7.0F * var5, var9, 20.0F * var5, var7);
   }

   public RecoveredWbClass(NumberSetting var1) {
      super(var1);
      this.number = var1;
   }
}
