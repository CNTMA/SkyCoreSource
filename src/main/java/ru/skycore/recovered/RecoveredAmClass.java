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

public final class RecoveredAmClass implements ArgumentType<String> {
   public RecoveredAmClass() {
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      return SkycoreClient.config() == null ? Suggestions.empty() : SharedSuggestionProvider.suggest(SkycoreClient.config().listProfiles(), var2);
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readUnquotedString();
   }

   public static RecoveredAmClass create() {
      return new RecoveredAmClass();
   }

   public Collection<String> getExamples() {
      return List.of("default", "pvp");
   }
}
