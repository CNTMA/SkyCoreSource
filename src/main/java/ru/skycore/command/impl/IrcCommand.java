package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.integration.IrcClient;
import ru.skycore.recovered.RecoveredUuClass;

public final class IrcCommand extends Command {
   public IrcCommand() {
      super("irc");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(
         var0 -> {
            CommandMessages.displayInfo(
               RecoveredUuClass.format(
                  "IRC %s",
                  IrcClient.isUserEnabled() ? ChatFormatting.GREEN + (IrcClient.isConnected() ? "онлайн" : "подключается...") : ChatFormatting.RED + "выключен"
               )
            );
            CommandMessages.displayInfo(
               RecoveredUuClass.format(
                  "Отправка: %s%sсообщение%s или .irc <текст> | выкл: %s.irc off", ChatFormatting.WHITE, "$", ChatFormatting.GRAY, ChatFormatting.WHITE
               )
            );
            return 1;
         }
      );
      var1.then(literal("off").executes(var0 -> {
         IrcClient.turnOff();
         return 1;
      }));
      var1.then(literal("on").executes(var0 -> {
         IrcClient.turnOn();
         return 1;
      }));
      var1.then(arg("message", StringArgumentType.greedyString()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "message");
         if ("off".equalsIgnoreCase(var1x.trim())) {
            IrcClient.turnOff();
            return 1;
         } else if ("on".equalsIgnoreCase(var1x.trim())) {
            IrcClient.turnOn();
            return 1;
         } else if (!IrcClient.isUserEnabled()) {
            CommandMessages.displayInfo(RecoveredUuClass.text("IRC выключен. Напиши .irc on"));
            return 0;
         } else {
            IrcClient.sendMessage(var1x);
            return 1;
         }
      }));
   }
}
