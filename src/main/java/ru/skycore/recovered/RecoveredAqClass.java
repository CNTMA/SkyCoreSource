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
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SharedSuggestionProvider;

public final class RecoveredAqClass implements ArgumentType<String> {
   public RecoveredAqClass() {
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      return var1.readUnquotedString();
   }

   public static RecoveredAqClass create() {
      return new RecoveredAqClass();
   }

   public Collection<String> getExamples() {
      return List.of("Steve", "Alex");
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      ClientPacketListener var3 = Minecraft.getInstance().getConnection();
      return var3 == null
         ? Suggestions.empty()
         : SharedSuggestionProvider.suggest(var3.getOnlinePlayers().stream().map(var0 -> var0.getProfile().name()), var2);
   }
}
