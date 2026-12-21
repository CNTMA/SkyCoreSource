package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.misc.StreamerModeModule;

public final class RubCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(arg("amount", StringArgumentType.word()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "amount");
         if (!StreamerModeModule.INSTANCE.setRub(var1x)) {
            CommandMessages.displayError("Укажи сумму цифрами.");
            return 0;
         }

         if (SkycoreClient.config() != null) {
            SkycoreClient.config().save();
         }

         CommandMessages.displayInfo("Баланс: " + StreamerModeModule.INSTANCE.rubAmount());
         return 1;
      }));
   }

   public RubCommand() {
      super("rub");
   }
}
