package ru.skycore.recovered;

import ru.skycore.setting.ModeSetting;

public final class RecoveredVzClass extends RecoveredVrClass {
   private final ModeSetting mode;

   public RecoveredVzClass(ModeSetting var1) {
      super(var1);
      this.mode = var1;
   }

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      boolean var9 = var1.dropdownOpen(this.mode);
      float var10 = var1.motion(this.mode, var9 ? 1.0F : 0.0F);
      float var11 = var1.pulse(this.mode);
      int var12 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, (var4 - 8.0F * var5) * 0.5F, 16.0F * var5, 11.0F, var1.localize(this.mode.getName()), var12, 500, var5, var6);
      var1.description(
         var2, var3 + 16.0F * var5, (var4 - 8.0F * var5) * 0.5F, var1.localize(this.mode.getDescription()), var1.settingDescriptionColor(var8), var5, var6
      );
      float var13 = (var4 - 8.0F * var5) * 0.5F;
      float var14 = 28.0F * var5;
      float var15 = var2 + var4 - var13;
      float var16 = var3 - 7.0F * var5;
      int var17 = var1.settingFieldColor(var8);
      int var18 = var1.fieldActiveColor();
      int var19 = RecoveredVqClass.mixColor(var17, var18, var10 * var8);
      var19 = RecoveredVqClass.mixColor(var19, var1.accentColor(), var11 * 0.18F * var8);
      RecoveredMfClass.rect(var15, var16, var13, var14).color(RecoveredVqClass.alpha(var19, var6)).radius(8.0F * var5).draw();
      RecoveredMfClass.pushScissor(var15 + 8.0F * var5, var16, var13 - 32.0F * var5, var14);

      try {
         var1.text(var15 + 10.0F * var5, var16 + 8.0F * var5, 10.0F, var1.localize(this.mode.get()), var1.settingValueColor(var8), 500, var5, var6);
      } finally {
         RecoveredMfClass.popScissor();
      }

      var1.iconText(
         var15 + var13 - 18.0F * var5,
         var16 + (10.0F + 1.5F * var10) * var5,
         9.0F,
         "j",
         RecoveredVqClass.mixColor(var1.quaternaryColor(), var1.tertiaryColor(), var8),
         var5,
         var6
      );
      var1.addHit(RecoveredUoClass.MODE, this.mode, "__toggle__", var15, var16, var13, var14, var7);
      if (!(var10 <= 0.001F)) {
         float var20 = var16 + var14 + 4.0F * var5;
         float var21 = Math.max(0.0F, this.mode.getModes().size() * 24.0F - 2.0F) * var5 * var10;
         RecoveredMfClass.rect(var15, var20, var13, var21).color(RecoveredVqClass.alpha(var1.settingFieldColor(var8), var6 * var10)).radius(8.0F * var5).draw();
         int var22 = 0;

         for (String var24 : this.mode.getModes()) {
            float var25 = var20 + var22 * 24.0F * var5 * var10;
            boolean var26 = this.mode.is(var24);
            float var27 = var1.motionNamed("mode:" + System.identityHashCode(this.mode) + ":" + var24, var26 ? 1.0F : 0.0F);
            var1.text(
               var15 + 10.0F * var5,
               var25 + 5.0F * var5,
               10.0F,
               var1.localize(var24),
               RecoveredVqClass.mixColor(var1.settingDescriptionColor(var8), var1.primaryColor(), var27),
               500,
               var5,
               var6 * var10
            );
            if (var10 > 0.92F) {
               var1.addHit(RecoveredUoClass.MODE, this.mode, var24, var15, var25, var13, 22.0F * var5, var7);
            }

            var22++;
         }
      }
   }

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(138.33F, 28.0F);
   }
}
