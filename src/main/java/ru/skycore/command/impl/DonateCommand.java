package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.misc.StreamerModeModule;

public final class DonateCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("set")
            .then(
               arg("donation", StringArgumentType.string())
                  .suggests((var0, var1x) -> SharedSuggestionProvider.suggest(StreamerModeModule.INSTANCE.donations(), var1x))
                  .executes(var0 -> {
                     String var1x = StringArgumentType.getString(var0, "donation");
                     if (!StreamerModeModule.INSTANCE.setDonation(var1x)) {
                        CommandMessages.displayError("Неизвестный донат. Выбери вариант из подсказок.");
                        return 0;
                     }

                     if (SkycoreClient.config() != null) {
                        SkycoreClient.config().save();
                     }

                     CommandMessages.displayInfo("Донат: " + StreamerModeModule.INSTANCE.donationName());
                     return 1;
                  })
            )
      );
   }

   public DonateCommand() {
      super("donate");
   }
}
