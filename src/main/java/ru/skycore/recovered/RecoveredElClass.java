package ru.skycore.recovered;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredElClass {
   private static int stopTicks;
   private static boolean armed;
   private static final ArrayDeque<Runnable> queued = new ArrayDeque<>();
   private static Runnable current;

   private static void execute() {
      LocalPlayer var0 = Minecraft.getInstance().player;
      if (var0 != null && var0.containerMenu != var0.inventoryMenu) {
         armed = true;
      } else {
         Runnable var1 = current;
         current = null;
         if (var1 != null) {
            var1.run();
            LocalPlayer var2 = Minecraft.getInstance().player;
            if (var2 != null && var2.connection != null && var2.containerMenu == var2.inventoryMenu) {
               var2.connection.send(new ServerboundContainerClosePacket(var2.inventoryMenu.containerId));
            }
         }
      }
   }

   public static void fixInput(MovementInputEvent var0) {
      if (stopTicks > 0) {
         var0.clearMovement(false, false);
         var0.setSprint(false);
      }
   }

   public static void tick() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player != null && var0.level != null) {
         int var1 = stopTicks > 0 ? 1 : 0;
         if (stopTicks > 0) {
            stopTicks--;
         }

         if (armed) {
            armed = false;
            execute();
         } else {
            if (current == null) {
               current = queued.poll();
               if (current == null) {
                  return;
               }
            }

            if (var1 == 0) {
               stopTicks = 1;
            } else {
               stopTicks = Math.max(stopTicks, 1);
               armed = true;
            }
         }
      } else {
         reset();
      }
   }

   public static void reset() {
      queued.clear();
      current = null;
      stopTicks = 0;
      armed = false;
   }

   private RecoveredElClass() {
   }

   public static boolean busy() {
      return current != null || !queued.isEmpty();
   }

   public static void beforePacket() {
      if (armed) {
         armed = false;
         execute();
      }
   }

   public static void submit(Runnable var0) {
      queued.add(var0);
   }
}
