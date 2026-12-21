package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import ru.skycore.mixin.MinecraftMixin_s;

public final class RecoveredQzClass {
   public static void setItemUseCooldown(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null) {
         ((MinecraftMixin_s)var1).skycore$setRightClickDelay(Math.max(0, var0));
      }
   }

   private RecoveredQzClass() {
   }
}
