package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class RecoveredKlClass {
   public RecoveredKlClass() {
   }

   public static boolean щ(int var0) {
      if (var0 != -1 && var0 != 0 && var0 != 67) {
         Minecraft var1 = Minecraft.getInstance();
         return var1.gui.screen() == null && GLFW.glfwGetKey(var1.getWindow().handle(), var0) == 1;
      } else {
         return false;
      }
   }
}
