package ru.skycore.recovered;

import ru.skycore.setting.StringSetting;

public final class RecoveredWcClass extends RecoveredVrClass {
   private final StringSetting string;

   public RecoveredWcClass(StringSetting var1) {
      super(var1);
      this.string = var1;
   }

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      int var9 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, (var4 - 8.0F * var5) * 0.5F, 16.0F * var5, 11.0F, var1.localize(this.string.getName()), var9, 500, var5, var6);
      var1.description(
         var2, var3 + 16.0F * var5, (var4 - 8.0F * var5) * 0.5F, var1.localize(this.string.getDescription()), var1.settingDescriptionColor(var8), var5, var6
      );
      float var10 = (var4 - 8.0F * var5) * 0.5F;
      float var11 = 28.0F * var5;
      float var12 = var2 + var4 - var10;
      int var13 = var1.editingString() == this.string ? 1 : 0;
      float var14 = var1.motion(this.string, var13 != 0 ? 1.0F : 0.0F);
      float var15 = var1.pulse(this.string);
      RecoveredMfClass.rect(var12, var3 - 7.0F * var5, var10, var11)
         .color(
            RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.settingFieldColor(var8), var1.fieldActiveColor(), Math.max(var14, var15 * 0.3F) * var8), var6)
         )
         .radius(12.0F * var5)
         .draw();
      String var16 = var13 != 0 ? var1.stringBuffer() : this.string.get();
      RecoveredMfClass.pushScissor(var12 + 8.0F * var5, var3 - 7.0F * var5, var10 - 16.0F * var5, var11);

      try {
         var1.text(
            var12 + (12.0F + var14 * 2.0F) * var5,
            var3,
            10.0F,
            var16.isEmpty() ? var1.localize("Input") : var16,
            var16.isEmpty() ? var1.settingDescriptionColor(var8) : var1.settingValueColor(var8),
            500,
            var5,
            var6
         );
      } finally {
         RecoveredMfClass.popScissor();
      }

      var1.addHit(RecoveredUoClass.STRING, this.string, null, var12, var3 - 7.0F * var5, var10, var11, var7);
   }

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(138.33F, 28.0F);
   }
}
