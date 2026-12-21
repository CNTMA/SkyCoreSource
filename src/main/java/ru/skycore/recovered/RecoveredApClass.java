package ru.skycore.recovered;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Module;
import ru.skycore.module.render.ClickGUIModule;

public final class RecoveredApClass implements ArgumentType<String> {
   private static final DynamicCommandExceptionType MISSING = new DynamicCommandExceptionType(var0 -> Component.literal(var0 + " does not exist."));

   public RecoveredApClass() {
   }

   public static Module resolve(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.replaceAll("\\s+", "");

      for (Module var3 : SkycoreClient.modules().getModules()) {
         if (!(var3 instanceof ClickGUIModule) && var3.getName().replaceAll("\\s+", "").equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      if (!"Aura".equalsIgnoreCase(var1) && !"AttackAura".equalsIgnoreCase(var1)) {
         Module var7 = SkycoreClient.modules().get(var1).orElse(null);
         return var7 instanceof ClickGUIModule ? null : var7;
      } else {
         return SkycoreClient.modules().get("AttackAura").orElse(null);
      }
   }

   public String parse(StringReader var1) throws CommandSyntaxException {
      String var2 = var1.readUnquotedString();
      if (resolve(var2) == null) {
         throw MISSING.create(var2);
      } else {
         return var2;
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> var1, SuggestionsBuilder var2) {
      ArrayList var3 = new ArrayList();

      for (Module var5 : SkycoreClient.modules().getModules()) {
         if (!(var5 instanceof ClickGUIModule)) {
            var3.add(var5.getName());
         }
      }

      return SharedSuggestionProvider.suggest(var3, var2);
   }

   public static RecoveredApClass create() {
      return new RecoveredApClass();
   }

   public Collection<String> getExamples() {
      return List.of("AttackAura", "Sprint");
   }
}
