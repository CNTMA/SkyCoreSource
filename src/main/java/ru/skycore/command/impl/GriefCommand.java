package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.misc.StreamerModeModule;

public final class GriefCommand extends Command {
   public GriefCommand() {
      super("grief");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(literal("set").then(arg("number", StringArgumentType.word()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "number");
         if (!StreamerModeModule.INSTANCE.setGrief(var1x)) {
            CommandMessages.displayError("Укажи номер грифа цифрами.");
            return 0;
         }

         if (SkycoreClient.config() != null) {
            SkycoreClient.config().save();
         }

         CommandMessages.displayInfo("Гриф: #" + StreamerModeModule.INSTANCE.griefNumber());
         return 1;
      })));
   }
}
