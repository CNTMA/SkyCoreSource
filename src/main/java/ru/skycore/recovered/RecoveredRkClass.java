package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public final class RecoveredRkClass {
   private RecoveredRkClass() {
   }

   public static boolean isConnectedToServer(String var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.getConnection() == null) {
         return false;
      }

      ServerData var2 = var1.getCurrentServer();
      return var2 != null && var2.ip != null && var2.ip.toLowerCase().contains(var0.toLowerCase());
   }

   public static boolean isReallyWorld() {
      return isConnectedToServer("reallyworld") || isConnectedToServer("playrw");
   }
}
