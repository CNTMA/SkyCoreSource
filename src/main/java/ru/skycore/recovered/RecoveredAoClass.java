package ru.skycore.recovered;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public final class RecoveredAoClass implements ArgumentType<String> {
   private static final DynamicCommandExceptionType NOT_FRIEND = new DynamicCommandExceptionType(var0 -> Component.literal("No friend named " + var0));

   public RecoveredAoClass() {
   }

   public static RecoveredAoClass create() {
      return new RecoveredAoClass();
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      String var2 = var1.readUnquotedString();
      if (!RecoveredUeClass.INSTANCE.isFriend(var2)) {
         throw NOT_FRIEND.create(var2);
      } else {
         return var2;
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(RecoveredUeClass.INSTANCE.getFriends(), var2);
   }

   public Collection<String> getExamples() {
      return List.of();
   }
}
