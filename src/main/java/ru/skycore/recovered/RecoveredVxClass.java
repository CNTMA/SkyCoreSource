package ru.skycore.recovered;

import ru.skycore.input.KeyInput;
import ru.skycore.setting.KeybindSetting;

public final class RecoveredVxClass extends RecoveredVrClass {
   private final KeybindSetting keybind;

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      int var9 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, var4 * 0.66F, 16.0F * var5, 11.0F, var1.localize(this.keybind.getName()), var9, 500, var5, var6);
      var1.description(var2, var3 + 16.0F * var5, var4 * 0.66F, var1.localize(this.keybind.getDescription()), var1.settingDescriptionColor(var8), var5, var6);
      int var10 = var1.bindingSetting() == this.keybind ? 1 : 0;
      int var11 = this.keybind.get() != -1 ? 1 : 0;
      float var12 = var1.motion(this.keybind, var10 != 0 ? 1.0F : 0.0F);
      float var13 = var1.pulse(this.keybind);
      String var14 = var10 != 0 ? "..." : (var11 != 0 ? var1.localize(KeyInput.name(this.keybind.get())) : var1.localize("n/a"));
      int var15 = var11;
      float var16 = RecoveredMzClass.forWeight(500).getWidth(var14, 10.0F * var5);
      float var17 = var15 != 0 ? 14.0F * var5 : 0.0F;
      float var18 = Math.max(27.0F * var5, var16 + var17 + 12.0F * var5);
      float var19 = 20.0F * var5;
      float var20 = var2 + var4 - var18;
      float var21 = var3 - 4.0F * var5;
      int var22 = var11 != 0 ? var1.fieldActiveColor() : var1.surfaceColor();
      int var23 = var11 != 0 ? var1.accentColor() : var1.fieldColor();
      int var24 = RecoveredVqClass.mixColor(var22, var23, var8);
      if (var12 > 0.0F || var13 > 0.0F) {
         var24 = RecoveredVqClass.mixColor(var24, var11 != 0 ? var1.accentColor() : var1.fieldActiveColor(), Math.max(var12, var13 * 0.22F));
      }

      RecoveredMfClass.rect(var20, var21, var18, var19).color(RecoveredVqClass.alpha(var24, var6)).radius(8.0F * var5).draw();
      float var25 = var16 + var17;
      float var26 = var20 + (var18 - var25) * 0.5F;
      int var27 = var11 != 0 ? var1.secondaryColor() : var1.tertiaryColor();
      int var28 = var11 != 0 ? var1.primaryColor() : var1.secondaryColor();
      int var29 = RecoveredVqClass.mixColor(var27, var28, var8);
      if (var12 > 0.0F) {
         var29 = RecoveredVqClass.mixColor(var29, var11 != 0 ? var1.primaryColor() : var1.secondaryColor(), var12);
      }

      var1.text(var26, var21 + 4.0F * var5, 10.0F, var14, var29, 500, var5, var6);
      if (var15 != 0) {
         float var30 = 10.0F * var5;
         float var31 = var26 + var16 + 4.0F * var5;
         RecoveredMfClass.text(var31, var21 + 5.0F * var5, var30, "\ue004")
            .font(RecoveredMzClass.csGuiIcons())
            .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var1.tertiaryColor(), var1.primaryColor(), Math.max(var8, var12)), var6))
            .draw();
      }

      var1.addHit(RecoveredUoClass.KEYBIND, this.keybind, null, var20, var21, var18, var19, var7);
   }

   public RecoveredVxClass(KeybindSetting var1) {
      super(var1);
      this.keybind = var1;
   }

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(187.88F, 28.0F);
   }
}
