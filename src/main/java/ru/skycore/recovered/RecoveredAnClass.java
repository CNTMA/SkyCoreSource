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
import java.util.function.Supplier;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.player.Player;

public final class RecoveredAnClass implements ArgumentType<String> {
   private final Supplier<List<Player>> players;

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readUnquotedString();
   }

   public Collection<String> getExamples() {
      return List.of("FakePlayer1");
   }

   public static RecoveredAnClass create(List<Player> var0) {
      return new RecoveredAnClass(() -> var0);
   }

   private RecoveredAnClass(Supplier<List<Player>> var1) {
      this.players = var1;
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      List<Player> var3 = this.players.get();
      return var3 != null && !var3.isEmpty()
         ? SharedSuggestionProvider.suggest(var3.stream().map(var0 -> var0.getGameProfile().name()), var2)
         : Suggestions.empty();
   }
}
