package ru.skycore.recovered;

import java.util.List;
import ru.skycore.setting.ModeSetSetting;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.Setting;

public final class RecoveredVfClass {
   public static float rawHeight(List<String> var0) {
      float var1 = 0.0F;
      int var2 = 1;

      for (String var4 : var0) {
         float var5 = Math.min(176.0F, RecoveredMzClass.forWeight(500).getWidth(RecoveredUuClass.text(var4), 10.0F) + 12.0F);
         if (var1 > 0.0F && var1 + 4.0F + var5 > 176.0F) {
            var2++;
            var1 = var5;
         } else {
            var1 += (var1 > 0.0F ? 4.0F : 0.0F) + var5;
         }
      }

      return 22.0F + var2 * 20.0F + Math.max(0, var2 - 1) * 4.0F;
   }

   public static void render(
      RecoveredUzClass var0, ModeSetting var1, ModeSetSetting var2, float var3, float var4, float var5, float var6, float var7, Object var8, float var9
   ) {
      List<String> var10 = var1 != null ? var1.getModes() : var2.getModes();
      float var11 = var3;
      float var12 = var4;

      for (Object recoveredElement34 : var10) {
         String var14 = (String)recoveredElement34;
         String var15 = var0.localize(var14);
         float var16 = RecoveredMzClass.forWeight(500).getWidth(var15, 10.0F * var6);
         float var17 = Math.min(var5, var16 + 12.0F * var6);
         if (var11 + var17 > var3 + var5 + 0.1F) {
            var11 = var3;
            var12 += 24.0F * var6;
         }

         boolean var18 = var1 != null ? var1.is(var14) : var2.isSelected(var14);
         Setting var19 = var1 != null ? var1 : var2;
         float var20 = var0.motionNamed("chip:" + System.identityHashCode(var19) + ":" + var14, var18 ? 1.0F : 0.0F);
         int var21 = RecoveredUxClass.mixColor(704643071, var0.accentColor(), var9);
         int var22 = RecoveredUxClass.mixColor(117440511, 184549375, var9);
         RecoveredMfClass.rect(var11, var12, var17, 20.0F * var6)
            .color(RecoveredUxClass.alpha(RecoveredUxClass.mixColor(var22, var21, var20), var7))
            .border(Math.max(0.5F, var6), RecoveredUxClass.alpha(318767103, var7))
            .radius(4.0F * var6 + 0.5F)
            .draw();
         int var23 = RecoveredUxClass.mixColor(1040187391, 2063597567, var9);
         int var24 = RecoveredUxClass.mixColor(2063597567, -15855859, var9);
         float var25 = var11 + (var17 - var16) * 0.5F;
         RecoveredMfClass.pushScissor(var11 + 3.0F * var6, var12, Math.max(0.0F, var17 - 6.0F * var6), 20.0F * var6);

         try {
            var0.text(var25, var12 + 4.0F * var6, 10.0F, var15, RecoveredUxClass.mixColor(var23, var24, var20), 500, var6, var7);
         } finally {
            RecoveredMfClass.popScissor();
         }

         var0.addHit(var1 != null ? RecoveredUoClass.MODE : RecoveredUoClass.MULTI, var1 != null ? var1 : var2, var14, var11, var12, var17, 20.0F * var6, var8);
         var11 += var17 + 4.0F * var6;
      }
   }

   private RecoveredVfClass() {
   }
}
