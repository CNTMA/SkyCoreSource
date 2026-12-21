package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class RctCommand extends Command {
   public RctCommand() {
      super("rct");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text(".rct requires ServerHandler/HolyWorld (not available)"));
         return 1;
      });
   }
}
