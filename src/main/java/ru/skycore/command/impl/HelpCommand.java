package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.Serializable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandManager;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class HelpCommand extends Command {
   private final CommandManager manager;

   public HelpCommand(CommandManager var1) {
      super("help");
      this.manager = var1;
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var1x -> {
         Serializable var2 = this.manager.getPrefix();
         CommandMessages.displayInfo(RecoveredUuClass.format("Commands (%s):", var2));

         for (Command var4 : this.manager.getCommands()) {
            CommandMessages.displayInfo(ChatFormatting.WHITE.toString() + var2 + var4.getCommand());
         }

         return 1;
      });
   }
}
