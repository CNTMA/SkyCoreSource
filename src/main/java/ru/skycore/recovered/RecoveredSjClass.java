package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class RecoveredSjClass {
   private RecoveredSjClass() {
   }

   public static void sendFixedAttack(Player var0, Entity var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.gameMode != null && var0 != null && var1 != null) {
         var2.gameMode.attack(var0, var1);
         var0.swing(InteractionHand.MAIN_HAND);
      }
   }
}
