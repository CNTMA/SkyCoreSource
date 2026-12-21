package ru.skycore.recovered;

import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public final class RecoveredQtClass {
   private static LocalPlayer owner;
   private static final EnumSet<InteractionHand> pending = EnumSet.noneOf(InteractionHand.class);
   private static boolean flushing;

   public static void beforeMovement(LocalPlayer var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (!pending.isEmpty()) {
         EnumSet var2 = EnumSet.copyOf(pending);
         pending.clear();
         if (owner == var0 && var0 == var1.player && var1.level != null && var1.gameMode != null && var0.connection != null && var0.isAlive()) {
            flushing = true;

            try {
               for (Object recoveredElement23 : var2) {
                  InteractionHand var4 = (InteractionHand)recoveredElement23;
                  if (var0.getItemInHand(var4).is(Items.EXPERIENCE_BOTTLE) && !var0.isUsingItem()) {
                     var1.gameMode.useItem(var0, var4);
                  }
               }
            } finally {
               flushing = false;
            }
         } else {
            owner = null;
         }
      }
   }

   public static boolean defer(LocalPlayer var0, InteractionHand var1) {
      if (!flushing
         && RecoveredUfClass.isActive()
         && !var0.isPassenger()
         && var0 == Minecraft.getInstance().player
         && var0.getItemInHand(var1).is(Items.EXPERIENCE_BOTTLE)) {
         if (owner != var0) {
            pending.clear();
            owner = var0;
         }

         pending.add(var1);
         return true;
      } else {
         return false;
      }
   }

   private RecoveredQtClass() {
   }
}
