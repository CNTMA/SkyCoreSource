package ru.skycore.recovered;

import net.minecraft.resources.Identifier;
import ru.skycore.theme.ThemeManager;

public final class RecoveredUiClass {
   private static final Identifier ICON = Identifier.parse("skycore:textures/gui/language.png");

   public static RecoveredUpClass render(int var0, float var1, float var2, ThemeManager var3) {
      float var4 = Math.max(0.5F, var1);
      float var5 = 38.0F * var4;
      float var6 = 38.0F * var4;
      float var7 = Math.max(4.0F, var0 - var5 - 8.0F);
      float var8 = 8.0F;
      int var9 = RecoveredUxClass.alpha(RecoveredUuClass.isRussian() ? var3.accent() : var3.textSecondary(), var2);
      RecoveredMfClass.rect(var7, var8, var5, var6).color(RecoveredUxClass.alpha(var3.backgroundGui(), var2)).radius(16.0F * var4).draw();
      float var10 = 12.0F * var4;
      RecoveredMfClass.texture(var7 + (var5 - var10) * 0.5F, var8 + (var6 - var10) * 0.5F, var10, var10, ICON).color(var9).draw();
      return new RecoveredUpClass(RecoveredUoClass.LANGUAGE, null, null, var7, var8, var5, var6, null);
   }

   private RecoveredUiClass() {
   }
}
