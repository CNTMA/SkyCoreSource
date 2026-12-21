package ru.skycore.command.impl;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredWgClass;
import ru.skycore.recovered.RecoveredWhClass;
import ru.skycore.recovered.RecoveredWzClass;

public final class MuteCommand extends Command {
   public MuteCommand() {
      super("mute");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         CommandMessages.displayInfo(".mute <ник с сайта> <90day/30minutes/2hour>");
         return 1;
      });
      var1.then(
         arg("username", StringArgumentType.word())
            .then(
               arg("duration", StringArgumentType.word())
                  .executes(var0 -> mute(StringArgumentType.getString(var0, "username"), StringArgumentType.getString(var0, "duration")))
            )
      );
   }

   private static int mute(String var0, String var1) {
      String var2 = RecoveredWzClass.resolveUsername();
      if (!RecoveredWhClass.canMuteUsername(var2)) {
         CommandMessages.displayError("У тебя нет доступа к команде .mute");
         return 0;
      } else if (var0.matches("[A-Za-z0-9_]{1,32}") && var1.matches("(?i)[1-9][0-9]{0,8}(days?|hours?|minutes?)")) {
         JsonObject var3 = new JsonObject();
         var3.addProperty("username", var2);
         var3.addProperty("target", var0);
         var3.addProperty("duration", var1);
         CompletableFuture.runAsync(() -> {
            try {
               RecoveredWgClass.post("/mute_user", var3);
               Minecraft.getInstance().execute(() -> CommandMessages.displayInfo("Мут IRC для " + var0 + " на " + var1));
            } catch (Exception var7) {
               if (var7 instanceof InterruptedException) {
                  Thread.currentThread().interrupt();
               }

               Minecraft.getInstance().execute(() -> CommandMessages.displayError("Не удалось выдать мут: " + var7.getMessage()));
            }
         });
         return 1;
      } else {
         CommandMessages.displayError("Используй .mute <ник с сайта> <90day/30minutes/2hour>");
         return 0;
      }
   }
}
