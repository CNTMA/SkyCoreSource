package ru.skycore.command;

import net.minecraft.network.chat.Component;
import ru.skycore.recovered.RecoveredQqClass;

public final class CommandMessages {
   public static void displayError(String var0) {
      RecoveredQqClass.displayError(var0);
   }

   public static void send(Component var0) {
      RecoveredQqClass.send(var0);
   }

   private CommandMessages() {
   }

   public static void displayInfo(String var0) {
      RecoveredQqClass.displayInfo(var0);
   }
}
