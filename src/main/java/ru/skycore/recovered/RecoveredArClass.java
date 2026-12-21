package ru.skycore.recovered;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import ru.skycore.client.SkycoreClient;

public final class RecoveredArClass implements ArgumentType<String> {
   public RecoveredArClass() {
   }

   public static RecoveredArClass create() {
      return new RecoveredArClass();
   }

   public Collection<String> getExamples() {
      return List.of();
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readUnquotedString();
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      return SharedSuggestionProvider.suggest(SkycoreClient.staff().getItems(), var2);
   }
}
