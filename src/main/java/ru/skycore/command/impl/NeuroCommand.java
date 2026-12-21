package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class NeuroCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text(".neuro requires the Neuro module (not available)"));
         return 1;
      });
   }

   public NeuroCommand() {
      super("neuro");
   }
}
