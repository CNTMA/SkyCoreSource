package ru.skycore.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;

public abstract class Command {
   private final String command;

   public String getCommand() {
      return this.command;
   }

   public abstract void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1);

   public static <T> RequiredArgumentBuilder<ClientSuggestionProvider, T> arg(String var0, ArgumentType<T> var1) {
      return RequiredArgumentBuilder.argument(var0, var1);
   }

   public static LiteralArgumentBuilder<ClientSuggestionProvider> literal(String var0) {
      return LiteralArgumentBuilder.literal(var0);
   }

   public Command(String var1) {
      this.command = var1;
   }

   public void register(CommandDispatcher<ClientSuggestionProvider> var1) {
      LiteralArgumentBuilder var2 = LiteralArgumentBuilder.literal(this.command);
      this.execute(var2);
      var1.register(var2);
   }
}
