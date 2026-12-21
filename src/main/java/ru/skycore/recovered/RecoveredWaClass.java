package ru.skycore.recovered;

import java.util.StringJoiner;
import ru.skycore.setting.ModeSetSetting;

public final class RecoveredWaClass extends RecoveredVrClass {
   private final ModeSetSetting multi;

   @Override
   public float rawHeight() {
      return this.descriptiveHeight(138.33F, 28.0F);
   }

   public RecoveredWaClass(ModeSetSetting var1) {
      super(var1);
      this.multi = var1;
   }

   @Override
   public void render(RecoveredVsClass var1, float var2, float var3, float var4, float var5, float var6, Object var7, float var8) {
      boolean var9 = var1.dropdownOpen(this.multi);
      float var10 = var1.motion(this.multi, var9 ? 1.0F : 0.0F);
      float var11 = var1.pulse(this.multi);
      int var12 = var1.settingTitleColor(var8);
      var1.clippedText(var2, var3, (var4 - 8.0F * var5) * 0.5F, 16.0F * var5, 11.0F, var1.localize(this.multi.getName()), var12, 500, var5, var6);
      var1.description(
         var2, var3 + 16.0F * var5, (var4 - 8.0F * var5) * 0.5F, var1.localize(this.multi.getDescription()), var1.settingDescriptionColor(var8), var5, var6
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
      StringJoiner var20 = new StringJoiner(", ");

      for (String var22 : this.multi.get()) {
         var20.add(var1.localize(var22));
      }

      String var33 = var20.length() == 0 ? var1.localize("None") : var20.toString();
      if (var33.length() > 18) {
         var33 = var1.localize(this.multi.get().size() + " selected");
      }

      RecoveredMfClass.pushScissor(var15 + 8.0F * var5, var16, var13 - 32.0F * var5, var14);

      try {
         var1.text(var15 + 10.0F * var5, var16 + 8.0F * var5, 10.0F, var33, var1.settingValueColor(var8), 500, var5, var6);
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
      var1.addHit(RecoveredUoClass.MULTI, this.multi, "__toggle__", var15, var16, var13, var14, var7);
      if (!(var10 <= 0.001F)) {
         float var34 = var16 + var14 + 4.0F * var5;
         float var23 = Math.max(0.0F, this.multi.getModes().size() * 24.0F - 2.0F) * var5 * var10;
         RecoveredMfClass.rect(var15, var34, var13, var23).color(RecoveredVqClass.alpha(var1.settingFieldColor(var8), var6 * var10)).radius(8.0F * var5).draw();
         int var24 = 0;

         for (String var26 : this.multi.getModes()) {
            float var27 = var34 + var24 * 24.0F * var5 * var10;
            boolean var28 = this.multi.isSelected(var26);
            float var29 = var1.motionNamed("multi:" + System.identityHashCode(this.multi) + ":" + var26, var28 ? 1.0F : 0.0F);
            var1.text(
               var15 + 10.0F * var5,
               var27 + 5.0F * var5,
               10.0F,
               var1.localize(var26),
               RecoveredVqClass.mixColor(var1.settingDescriptionColor(var8), var1.primaryColor(), var29),
               500,
               var5,
               var6 * var10
            );
            if (var29 > 0.02F) {
               var1.iconText(var15 + var13 - 18.0F * var5, var27 + 8.0F * var5, 8.0F, "n", var1.primaryColor(), var5, var6 * var10 * var29 * var8);
            }

            if (var10 > 0.92F) {
               var1.addHit(RecoveredUoClass.MULTI, this.multi, var26, var15, var27, var13, 22.0F * var5, var7);
            }

            var24++;
         }
      }
   }
}
