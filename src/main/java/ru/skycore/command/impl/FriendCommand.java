package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredAoClass;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class FriendCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(literal("add").then(arg("player", RecoveredAqClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("player", String.class);
         if (FakeplayerCommand.INSTANCE.getFakePlayers().stream().anyMatch(var1xxx -> var1xxx.getGameProfile().name().equalsIgnoreCase(var1x))) {
            CommandMessages.displayInfo("Нельзя добавить фейк-игрока в друзья");
            return 0;
         }

         if (RecoveredUeClass.INSTANCE.isFriend(var1x)) {
            CommandMessages.displayInfo("Игрок " + ChatFormatting.WHITE + var1x + ChatFormatting.GRAY + " уже в списке друзей");
         } else if (RecoveredUeClass.INSTANCE.add(var1x)) {
            CommandMessages.displayInfo("Игрок " + ChatFormatting.WHITE + var1x + ChatFormatting.GRAY + " добавлен в список друзей");
         } else {
            CommandMessages.displayError("Некорректный ник: " + var1x);
         }

         return 1;
      })));
      var1.then(literal("remove").then(arg("player", RecoveredAoClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("player", String.class);
         if (RecoveredUeClass.INSTANCE.remove(var1x)) {
            CommandMessages.displayInfo("Игрок " + ChatFormatting.WHITE + var1x + ChatFormatting.GRAY + " удален из списка друзей");
         } else {
            CommandMessages.displayInfo("Игрок не найден в списке друзей");
         }

         return 1;
      })));
      var1.then(literal("list").executes(var0 -> {
         Collection<String> var1x = RecoveredUeClass.INSTANCE.getFriends();
         if (var1x.isEmpty()) {
            CommandMessages.displayInfo("Список друзей пуст");
         } else {
            CommandMessages.displayInfo(RecoveredUeClass.INSTANCE.getFriendDescriptions().toString());
         }

         return 1;
      }));
      var1.then(literal("clear").executes(var0 -> {
         if (RecoveredUeClass.INSTANCE.clear()) {
            CommandMessages.displayInfo("Список друзей очищен");
         } else {
            CommandMessages.displayInfo("Список друзей уже пуст");
         }

         return 1;
      }));
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text("Использование: .friend add/remove/list/clear"));
         return 1;
      });
   }

   public FriendCommand() {
      super("friend");
   }
}
