package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredArClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class StaffCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(literal("add").then(arg("player", RecoveredAqClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("player", String.class);
         if (SkycoreClient.staff().contains(var1x)) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Already added %s", var1x));
         } else {
            SkycoreClient.staff().add(var1x);
            CommandMessages.displayInfo(RecoveredUuClass.format("Added %s", var1x));
         }

         return 1;
      })));
      var1.then(literal("remove").then(arg("player", RecoveredArClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("player", String.class);
         SkycoreClient.staff().remove(var1x);
         CommandMessages.displayInfo(RecoveredUuClass.format("%s removed from staff", var1x));
         return 1;
      })));
      var1.then(literal("list").executes(var0 -> {
         Collection<String> var1x = SkycoreClient.staff().getItems();
         CommandMessages.displayInfo(var1x.isEmpty() ? "Staff list is empty" : "Staff: " + String.join(", ", var1x));
         return 1;
      }));
      var1.then(literal("clear").executes(var0 -> {
         SkycoreClient.staff().clear();
         CommandMessages.displayInfo(RecoveredUuClass.text("Staff list cleared"));
         return 1;
      }));
   }

   public StaffCommand() {
      super("staff");
   }
}
