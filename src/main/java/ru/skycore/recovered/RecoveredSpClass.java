package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class RecoveredSpClass {
   private RecoveredSpClass() {
   }

   public static boolean hasPlayerMovement() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      return var0 != null && var0.input != null && var0.input.getMoveVector().lengthSquared() > 0.0F;
   }
}
