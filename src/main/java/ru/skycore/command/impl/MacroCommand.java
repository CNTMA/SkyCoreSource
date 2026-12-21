package ru.skycore.command.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.config.MacroManager;
import ru.skycore.input.KeyInput;
import ru.skycore.recovered.RecoveredUuClass;

public final class MacroCommand extends Command {
   @Override
   public void register(CommandDispatcher<ClientSuggestionProvider> var1) {
      for (String var3 : List.of("macro", "mac")) {
         LiteralArgumentBuilder var4 = LiteralArgumentBuilder.literal(var3);
         this.execute(var4);
         var1.register(var4);
      }
   }

   public MacroCommand() {
      super("macro");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("add")
            .then(
               arg("name", StringArgumentType.word())
                  .then(
                     arg("bind", StringArgumentType.word())
                        .then(
                           arg("text", StringArgumentType.greedyString())
                              .executes(
                                 var0 -> {
                                    String var1x = StringArgumentType.getString(var0, "name");
                                    String var2 = StringArgumentType.getString(var0, "bind");
                                    String var3 = StringArgumentType.getString(var0, "text");
                                    int var4 = KeyInput.parse(var2);
                                    if (var4 < 0) {
                                       CommandMessages.displayInfo(
                                          RecoveredUuClass.format(
                                             "Key %s%s%s not found", ChatFormatting.WHITE, var2.toUpperCase(Locale.ROOT), ChatFormatting.GRAY
                                          )
                                       );
                                       return 1;
                                    } else {
                                       SkycoreClient.macros().addMacro(var1x, var4, var3);
                                       CommandMessages.displayInfo(
                                          RecoveredUuClass.format(
                                             "Macro %s%s%s on key %s%s%s added",
                                             ChatFormatting.WHITE,
                                             var1x,
                                             ChatFormatting.GRAY,
                                             ChatFormatting.WHITE,
                                             KeyInput.name(var4),
                                             ChatFormatting.GRAY
                                          )
                                       );
                                       return 1;
                                    }
                                 }
                              )
                        )
                  )
            )
      );
      var1.then(literal("remove").then(arg("name", StringArgumentType.word()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "name");
         boolean var2 = SkycoreClient.macros().getMacros().stream().anyMatch(var1xxx -> var1xxx.name().equalsIgnoreCase(var1x));
         if (!var2) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Macro %s%s%s not found", ChatFormatting.WHITE, var1x, ChatFormatting.GRAY));
            return 1;
         } else {
            SkycoreClient.macros().removeMacro(var1x);
            CommandMessages.displayInfo(RecoveredUuClass.format("Macro %s%s%s removed", ChatFormatting.WHITE, var1x, ChatFormatting.GRAY));
            return 1;
         }
      })));
      var1.then(
         literal("list")
            .executes(
               var0 -> {
                  List<MacroManager.Macro> var1x = SkycoreClient.macros().getMacros();
                  if (var1x.isEmpty()) {
                     CommandMessages.displayInfo(RecoveredUuClass.text("No macros"));
                     return 1;
                  }

                  StringBuilder var2 = new StringBuilder();

                  for (Object recoveredElement100 : var1x) {
                     MacroManager.Macro var4 = (MacroManager.Macro)recoveredElement100;
                     var2.append("\n")
                        .append(ChatFormatting.GRAY)
                        .append(var4.name())
                        .append(ChatFormatting.WHITE)
                        .append(" [")
                        .append(KeyInput.name(var4.keyCode()))
                        .append("] ")
                        .append(ChatFormatting.GREEN)
                        .append(var4.text());
                  }

                  CommandMessages.displayInfo(var2.toString());
                  return 1;
               }
            )
      );
      var1.then(literal("clear").executes(var0 -> {
         if (SkycoreClient.macros().getMacros().isEmpty()) {
            CommandMessages.displayInfo(RecoveredUuClass.text("No macros"));
            return 1;
         } else {
            SkycoreClient.macros().clear();
            CommandMessages.displayInfo(RecoveredUuClass.text("Macro list cleared"));
            return 1;
         }
      }));
   }
}
