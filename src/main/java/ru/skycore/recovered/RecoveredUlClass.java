package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import ru.skycore.config.ConfigManager;
import ru.skycore.module.ModuleRegistry;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.theme.ThemeManager;
import ru.skycore.ui.ClickGuiScreen;
import ru.skycore.ui.recovered.RecoveredVkClass;
import ru.skycore.ui.recovered.RecoveredVpClass;

public final class RecoveredUlClass {
   public static boolean blocksMovementInput(Screen var0) {
      if (var0 instanceof RecoveredVkClass var6) {
         return var6.blocksMovementInput();
      } else if (var0 instanceof RecoveredVpClass var5) {
         return var5.blocksMovementInput();
      } else {
         return var0 instanceof ClickGuiScreen var1 ? var1.blocksMovementInput() : false;
      }
   }

   public static boolean isClickGui(Screen var0) {
      return var0 instanceof RecoveredVkClass || var0 instanceof RecoveredVpClass || var0 instanceof ClickGuiScreen;
   }

   private RecoveredUlClass() {
   }

   public static Screen createCosmetics(ModuleRegistry var0, ThemeManager var1, ConfigManager var2, ClickGUIModule var3, Screen var4) {
      return RecoveredVpClass.forCosmetics(var0, var1, var2, var3, var4);
   }

   public static Screen create(ModuleRegistry var0, ThemeManager var1, ConfigManager var2, ClickGUIModule var3) {
      return new RecoveredVkClass(var0, var1, var2, var3);
   }

   public static boolean stabilizeOpeningBlur() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null && var0.gui.screen() instanceof RecoveredVpClass) {
         return RecoveredVpClass.stabilizeOpeningBlur();
      } else {
         return var0 != null && var0.gui.screen() instanceof RecoveredVkClass ? RecoveredVkClass.stabilizeOpeningBlur() : ClickGuiScreen.stabilizeOpeningBlur();
      }
   }
}
