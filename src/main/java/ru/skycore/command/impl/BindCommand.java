package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.Module;
import ru.skycore.module.render.ClickGUIModule;
import ru.skycore.recovered.RecoveredApClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class BindCommand extends Command {
   private static int resolveKey(String var0) {
      for (int var1 = 32; var1 <= 348; var1++) {
         String var2 = GLFW.glfwGetKeyName(var1, 0);
         if (var2 != null && var2.equalsIgnoreCase(var0)) {
            return var1;
         }
      }

      return -1;
   }

   public BindCommand() {
      super("bind");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text("Usage: .bind add <module> <key> | remove <module> | list | clear"));
         return 1;
      });
      var1.then(literal("add").then(arg("module", RecoveredApClass.create()).then(arg("key", StringArgumentType.word()).executes(var0 -> {
         Module var1x = RecoveredApClass.resolve((String)var0.getArgument("module", String.class));
         String var2 = StringArgumentType.getString(var0, "key").toUpperCase(Locale.ROOT);
         int var3 = resolveKey(var2);
         if (var1x == null) {
            CommandMessages.displayInfo(RecoveredUuClass.text("Module not found"));
            return 0;
         } else if (var3 <= 0) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Key %s not found", var2));
            return 0;
         } else {
            var1x.setKeyBind(var3);
            CommandMessages.displayInfo(RecoveredUuClass.format("Bind %s to %s", var2, var1x.getName()));
            return 1;
         }
      }))));
      var1.then(literal("remove").then(arg("module", RecoveredApClass.create()).executes(var0 -> {
         Module var1x = RecoveredApClass.resolve((String)var0.getArgument("module", String.class));
         if (var1x == null) {
            CommandMessages.displayInfo(RecoveredUuClass.text("Module not found"));
            return 0;
         } else {
            var1x.setKeyBind(-1);
            CommandMessages.displayInfo(RecoveredUuClass.format("Unbound %s", var1x.getName()));
            return 1;
         }
      })));
      var1.then(
         literal("list")
            .executes(
               var0 -> {
                  byte var1x = 0;

                  for (Module var3 : SkycoreClient.modules().getModules()) {
                     if (!(var3 instanceof ClickGUIModule) && var3.getKeyBind() > 0) {
                        var1x = 1;
                        String var4 = GLFW.glfwGetKeyName(var3.getKeyBind(), 0);
                        CommandMessages.send(
                           Component.literal(var3.getName())
                              .withStyle(ChatFormatting.WHITE)
                              .append(Component.literal(" — ").withStyle(ChatFormatting.GRAY))
                              .append(Component.literal(var4 != null ? var4 : String.valueOf(var3.getKeyBind())).withStyle(ChatFormatting.WHITE))
                        );
                     }
                  }

                  if (var1x == 0) {
                     CommandMessages.displayInfo(RecoveredUuClass.text("No keybinds"));
                  }

                  return 1;
               }
            )
      );
      var1.then(literal("clear").executes(var0 -> {
         for (Module var2 : SkycoreClient.modules().getModules()) {
            if (!(var2 instanceof ClickGUIModule)) {
               var2.setKeyBind(-1);
            }
         }

         CommandMessages.displayInfo(RecoveredUuClass.text("All keybinds cleared"));
         return 1;
      }));
   }
}
