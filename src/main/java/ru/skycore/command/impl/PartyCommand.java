package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.recovered.RecoveredWxClass;

public final class PartyCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(
         var0 -> {
            CommandMessages.displayInfo(
               RecoveredUuClass.format(
                  "Party %s", RecoveredWxClass.hasParty() ? ChatFormatting.GREEN + RecoveredWxClass.getPartyName() : ChatFormatting.RED + "не в пати"
               )
            );
            CommandMessages.displayInfo(
               RecoveredUuClass.format(
                  "%s.party create <название> | invite <ник> | accept | decline | leave | disband | kick <ник> | chat <текст>", ChatFormatting.GRAY
               )
            );
            return 1;
         }
      );
      var1.then(literal("create").then(arg("name", StringArgumentType.greedyString()).executes(var0 -> {
         RecoveredWxClass.create(StringArgumentType.getString(var0, "name"));
         return 1;
      })));
      var1.then(literal("invite").then(arg("player", StringArgumentType.word()).executes(var0 -> {
         RecoveredWxClass.invite(StringArgumentType.getString(var0, "player"));
         return 1;
      })));
      var1.then(literal("accept").executes(var0 -> {
         RecoveredWxClass.accept();
         return 1;
      }));
      var1.then(literal("decline").executes(var0 -> {
         RecoveredWxClass.decline();
         return 1;
      }));
      var1.then(literal("leave").executes(var0 -> {
         RecoveredWxClass.leave();
         return 1;
      }));
      var1.then(literal("disband").executes(var0 -> {
         RecoveredWxClass.disband();
         return 1;
      }));
      var1.then(literal("kick").then(arg("player", StringArgumentType.word()).executes(var0 -> {
         RecoveredWxClass.kick(StringArgumentType.getString(var0, "player"));
         return 1;
      })));
      var1.then(literal("chat").then(arg("message", StringArgumentType.greedyString()).executes(var0 -> {
         RecoveredWxClass.sendChat(StringArgumentType.getString(var0, "message"));
         return 1;
      })));
   }

   public PartyCommand() {
      super("party");
   }
}
