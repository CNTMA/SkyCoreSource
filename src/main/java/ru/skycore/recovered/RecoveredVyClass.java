package ru.skycore.recovered;

import java.util.List;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.Setting;

public final class RecoveredVyClass {
   public static void render(
      RecoveredVsClass var0, ModeSetting var1, ModeSetSetting var2, float var3, float var4, float var5, float var6, float var7, Object var8, float var9
   ) {
      List<String> var10 = var1 != null ? var1.getModes() : var2.getModes();
      float var11 = var3;
      float var12 = var4;

      for (Object recoveredElement17 : var10) {
         String var14 = (String)recoveredElement17;
         float var15 = RecoveredMzClass.forWeight(500).getWidth(var14, 10.0F * var6);
         float var16 = Math.min(var5, var15 + 12.0F * var6);
         if (var11 + var16 > var3 + var5 + 0.1F) {
            var11 = var3;
            var12 += 24.0F * var6;
         }

         boolean var17 = var1 != null ? var1.is(var14) : var2.isSelected(var14);
         Setting var18 = var1 != null ? var1 : var2;
         float var19 = var0.motionNamed("chip:" + System.identityHashCode(var18) + ":" + var14, var17 ? 1.0F : 0.0F);
         int var20 = RecoveredVqClass.mixColor(var0.fieldActiveColor(), var0.accentColor(), var9);
         int var21 = RecoveredVqClass.mixColor(var0.surfaceColor(), var0.fieldColor(), var9);
         RecoveredMfClass.rect(var11, var12, var16, 20.0F * var6)
            .color(RecoveredVqClass.alpha(RecoveredVqClass.mixColor(var21, var20, var19), var7))
            .border(Math.max(0.5F, var6), RecoveredVqClass.alpha(318767103, var7))
            .radius(4.0F * var6)
            .draw();
         int var22 = RecoveredVqClass.mixColor(var0.quaternaryColor(), var0.tertiaryColor(), var9);
         int var23 = RecoveredVqClass.mixColor(var0.tertiaryColor(), var0.primaryColor(), var9);
         float var24 = var11 + (var16 - var15) * 0.5F;
         var0.text(var24, var12 + 4.0F * var6, 10.0F, var0.localize(var14), RecoveredVqClass.mixColor(var22, var23, var19), 500, var6, var7);
         var0.addHit(var1 != null ? RecoveredUoClass.MODE : RecoveredUoClass.MULTI, var1 != null ? var1 : var2, var14, var11, var12, var16, 20.0F * var6, var8);
         var11 += var16 + 4.0F * var6;
      }
   }

   public static float rawHeight(List<String> var0) {
      float var1 = 0.0F;
      int var2 = 1;

      for (String var4 : var0) {
         float var5 = RecoveredMzClass.forWeight(500).getWidth(var4, 10.0F) + 12.0F;
         if (var1 > 0.0F && var1 + 4.0F + var5 > 176.0F) {
            var2++;
            var1 = var5;
         } else {
            var1 += (var1 > 0.0F ? 4.0F : 0.0F) + var5;
         }
      }

      return 22.0F + var2 * 20.0F + Math.max(0, var2 - 1) * 4.0F;
   }

   private RecoveredVyClass() {
   }
}
