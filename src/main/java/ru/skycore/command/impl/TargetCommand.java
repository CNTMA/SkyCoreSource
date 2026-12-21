package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredCoClass;

public final class TargetCommand extends Command {
   private static void refreshAuraTarget() {
      SkycoreClient.modules().get(AttackAuraModule.class).ifPresent(AttackAuraModule::refreshPriorityTarget);
   }

   public TargetCommand() {
      super("target");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("add")
            .then(
               arg("player", StringArgumentType.string()).suggests((var0, var1x) -> RecoveredAqClass.create().listSuggestions(var0, var1x)).executes(var0 -> {
                  String var1x = (String)var0.getArgument("player", String.class);
                  if (!RecoveredCoClass.set(var1x)) {
                     CommandMessages.displayError("Некорректный ник: " + var1x);
                     return 0;
                  } else {
                     refreshAuraTarget();
                     CommandMessages.displayInfo("Приоритетная цель: " + ChatFormatting.WHITE + var1x);
                     return 1;
                  }
               })
            )
      );
      var1.then(literal("remove").executes(var0 -> {
         RecoveredCoClass.clear();
         refreshAuraTarget();
         CommandMessages.displayInfo("Приоритетная цель удалена");
         return 1;
      }));
      var1.then(literal("clear").executes(var0 -> {
         RecoveredCoClass.clear();
         refreshAuraTarget();
         CommandMessages.displayInfo("Приоритетная цель удалена");
         return 1;
      }));
      var1.then(literal("list").executes(var0 -> {
         String var1x = RecoveredCoClass.name().orElse(null);
         if (var1x == null) {
            CommandMessages.displayInfo("Приоритетная цель не выбрана");
         } else {
            CommandMessages.displayInfo("Приоритетная цель: " + ChatFormatting.WHITE + var1x);
         }

         return 1;
      }));
      var1.executes(var0 -> {
         CommandMessages.displayInfo("Использование: .target add <ник> / remove / list");
         return 1;
      });
   }
}
