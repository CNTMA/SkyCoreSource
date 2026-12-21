package ru.skycore.recovered;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.command.manager.ICommandManager;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;

public final class RecoveredIClass extends Command {
   private final String originalName;

   private int run(String var1) {
      ICommandManager var2 = manager();
      if (var2 == null) {
         RecoveredQqClass.displayError("Baritone: not connected");
         return 0;
      } else if (!var2.execute(var1)) {
         RecoveredQqClass.displayError("Baritone: unknown command");
         return 0;
      } else {
         return 1;
      }
   }

   public static ICommandManager manager() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0.player != null && var0.level != null) {
         try {
            IBaritone var1 = BaritoneAPI.getProvider().getBaritoneForPlayer(var0.player);
            return var1 == null ? null : var1.getCommandManager();
         } catch (LinkageError | RuntimeException var5) {
            return null;
         }
      } else {
         return null;
      }
   }

   public RecoveredIClass(String var1, String var2) {
      super(var1);
      this.originalName = var2;
   }

   private CompletableFuture<Suggestions> suggest(SuggestionsBuilder var1) {
      ICommandManager var2 = manager();
      if (var2 == null) {
         return var1.buildFuture();
      }

      String var3 = var1.getRemaining();
      int var4 = var3.lastIndexOf(32);
      SuggestionsBuilder var5 = var1.createOffset(var1.getStart() + var4 + 1);

      try {
         var2.tabComplete(this.originalName + " " + var3).distinct().forEach(var5::suggest);
      } catch (RuntimeException var7) {
      }

      return var5.buildFuture();
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var1x -> this.run(this.originalName));
      var1.then(
         arg("arguments", StringArgumentType.greedyString())
            .suggests((var1x, var2) -> this.suggest(var2))
            .executes(var1x -> this.run(this.originalName + " " + StringArgumentType.getString(var1x, "arguments")))
      );
   }
}
