package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class CustomnameCommand extends Command {
   public CustomnameCommand() {
      super("customname");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("remove")
            .then(
               arg("player", StringArgumentType.word())
                  .suggests((var0, var1x) -> SharedSuggestionProvider.suggest(SkycoreClient.customNames().getItems(), var1x))
                  .executes(var0 -> {
                     String var1x = StringArgumentType.getString(var0, "player");
                     SkycoreClient.customNames().remove(var1x);
                     CommandMessages.displayInfo(
                        RecoveredUuClass.format("Custom nickname for %s%s%s removed", ChatFormatting.WHITE, var1x, ChatFormatting.GRAY)
                     );
                     return 1;
                  })
            )
      );
      var1.then(literal("clear").executes(var0 -> {
         SkycoreClient.customNames().clear();
         CommandMessages.displayInfo(RecoveredUuClass.text("All custom nicknames removed"));
         return 1;
      }));
      var1.then(literal("list").executes(var0 -> {
         Collection<String> var1x = SkycoreClient.customNames().getItems();
         CommandMessages.displayInfo(var1x.isEmpty() ? "No custom nicknames" : var1x.toString());
         return 1;
      }));
      var1.then(
         arg("player", RecoveredAqClass.create())
            .then(
               arg("displayName", StringArgumentType.greedyString())
                  .executes(
                     var0 -> {
                        String var1x = (String)var0.getArgument("player", String.class);
                        String var2 = StringArgumentType.getString(var0, "displayName");
                        SkycoreClient.customNames().set(var1x, var2);
                        CommandMessages.displayInfo(
                           RecoveredUuClass.format(
                              "For %s%s%s nickname set to %s%s", ChatFormatting.WHITE, var1x, ChatFormatting.GRAY, ChatFormatting.WHITE, var2
                           )
                        );
                        return 1;
                     }
                  )
            )
      );
   }
}
