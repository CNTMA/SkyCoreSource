package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandManager;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class PrefixCommand extends Command {
   public PrefixCommand() {
      super("prefix");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(
         var0 -> {
            String var1x = SkycoreClient.commands().getPrefix();
            CommandMessages.displayInfo(
               RecoveredUuClass.format("Current prefix: %s%s%s  |  Usage: %sprefix \"new\"", ChatFormatting.WHITE, var1x, ChatFormatting.GRAY, var1x)
            );
            return 1;
         }
      );
      var1.then(arg("prefix", StringArgumentType.string()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "prefix");
         String var2 = CommandManager.validatePrefix(var1x);
         if (var2 != null) {
            CommandMessages.displayInfo(var2);
            return 0;
         } else {
            SkycoreClient.commands().setPrefix(var1x);
            CommandMessages.displayInfo(RecoveredUuClass.format("Command prefix changed to %s%s", ChatFormatting.WHITE, var1x));
            return 1;
         }
      }));
   }
}
