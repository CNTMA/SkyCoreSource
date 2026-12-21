package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWlClass;

public final class OnlineCommand extends Command {
   public OnlineCommand() {
      super("online");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         RecoveredWlClass.fetchAsync(var0x -> CommandMessages.displayInfo(RecoveredUuClass.format("Онлайн SkyCore: %s", var0x)));
         return 1;
      });
   }
}
