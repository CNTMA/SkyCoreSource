package ru.skycore.command.impl;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.config.ApiKeyStorage;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredAmClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class CfgCommand extends Command {
   @Override
   public void register(CommandDispatcher<ClientSuggestionProvider> var1) {
      LiteralArgumentBuilder var2 = LiteralArgumentBuilder.literal(this.getCommand());
      this.execute(var2);
      var1.register(var2);
      LiteralArgumentBuilder var3 = LiteralArgumentBuilder.literal("config");
      this.execute(var3);
      var1.register(var3);
   }

   public CfgCommand() {
      super("cfg");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("saveKey")
            .executes(
               var0 -> {
                  CommandMessages.displayInfo("Генерирую cloud ключ...");
                  ApiKeyStorage.saveKeyAsync(
                     var0x -> {
                        String var1x = SkycoreClient.commands().getPrefix();
                        CommandMessages.send(
                           Component.literal("Cloud ключ: ")
                              .withStyle(ChatFormatting.GRAY)
                              .append(
                                 Component.literal(var0x)
                                    .setStyle(
                                       Style.EMPTY
                                          .withColor(ChatFormatting.WHITE)
                                          .withClickEvent(new CopyToClipboard(var0x))
                                          .withHoverEvent(new ShowText(Component.literal("Нажми, чтобы скопировать")))
                                    )
                              )
                              .append(
                                 Component.literal(" [Загрузить]")
                                    .setStyle(
                                       Style.EMPTY
                                          .withColor(ChatFormatting.GREEN)
                                          .withClickEvent(new SuggestCommand(var1x + "cfg loadKey " + var0x))
                                          .withHoverEvent(new ShowText(Component.literal("Подставить команду загрузки")))
                                    )
                              )
                        );
                     },
                     CommandMessages::displayError
                  );
                  return 1;
               }
            )
      );
      var1.then(literal("loadKey").then(arg("key", StringArgumentType.word()).executes(var0 -> {
         String var1x = StringArgumentType.getString(var0, "key");
         if (ApiKeyStorage.normalizeKey(var1x) == null) {
            CommandMessages.displayError("Неверный ключ конфига");
            return 0;
         } else {
            CommandMessages.displayInfo("Загружаю cloud конфиг...");
            ApiKeyStorage.loadKeyAsync(var1x, () -> CommandMessages.displayInfo("Cloud конфиг загружен"), CommandMessages::displayError);
            return 1;
         }
      })));
      var1.then(
         literal("save")
            .then(arg("name", StringArgumentType.word()).suggests((var0, var1x) -> RecoveredAmClass.create().listSuggestions(var0, var1x)).executes(var0 -> {
               String var1x = StringArgumentType.getString(var0, "name");
               if (SkycoreClient.config().saveProfile(var1x)) {
                  CommandMessages.displayInfo(RecoveredUuClass.format("Config \"%s\" saved!", var1x));
                  return 1;
               } else {
                  CommandMessages.displayError(RecoveredUuClass.format("Could not save \"%s\"", var1x));
                  return 0;
               }
            }))
      );
      var1.then(literal("load").then(arg("name", RecoveredAmClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("name", String.class);
         if (!SkycoreClient.config().profileExists(var1x)) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Config \"%s\" not found.", var1x));
            return 0;
         } else if (SkycoreClient.config().loadProfile(var1x)) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Config \"%s\" loaded!", var1x));
            return 1;
         } else {
            CommandMessages.displayError(RecoveredUuClass.format("Could not load \"%s\"", var1x));
            return 0;
         }
      })));
      var1.then(literal("remove").then(arg("name", RecoveredAmClass.create()).executes(var0 -> {
         String var1x = (String)var0.getArgument("name", String.class);
         if (SkycoreClient.config().deleteProfile(var1x)) {
            CommandMessages.displayInfo(RecoveredUuClass.format("Config \"%s\" deleted!", var1x));
         } else {
            CommandMessages.displayInfo(RecoveredUuClass.format("Config \"%s\" not found.", var1x));
         }

         return 1;
      })));
      var1.then(literal("list").executes(var0 -> {
         List<String> var1x = SkycoreClient.config().listProfiles();
         if (var1x.isEmpty()) {
            CommandMessages.displayInfo(RecoveredUuClass.text("No configurations found!"));
         } else {
            CommandMessages.displayInfo(RecoveredUuClass.format("Configs: %s", String.join(", ", var1x)));
         }

         return 1;
      }));
      var1.then(literal("dir").executes(var0 -> {
         try {
            Path var1x = SkycoreClient.config().getProfilesDirectory();
            Files.createDirectories(var1x);
            File var2 = var1x.toAbsolutePath().normalize().toFile();
            openDirectory(var2);
            CommandMessages.displayInfo(RecoveredUuClass.format("%sFolder: %s%s", ChatFormatting.GRAY, ChatFormatting.WHITE, var2.getAbsolutePath()));
         } catch (Exception var6) {
            CommandMessages.displayError(RecoveredUuClass.format("Could not open folder: %s", var6.getMessage()));
         }

         return 1;
      }));
      var1.then(literal("reset").executes(var0 -> {
         int var1x = 0;

         for (Module var3 : SkycoreClient.modules().getModules()) {
            if (var3.isEnabled()) {
               var3.setEnabled(false);
               var1x++;
            }
         }

         SkycoreClient.config().save();
         CommandMessages.displayInfo(RecoveredUuClass.format("Disabled %s modules and saved current config", var1x));
         return 1;
      }));
      var1.executes(var0 -> {
         CommandMessages.displayInfo(RecoveredUuClass.text("Usage: .cfg save/load/remove/list/dir/reset/saveKey/loadKey"));
         return 1;
      });
   }

   private static void openDirectory(File var0) throws Exception {
      if (!var0.exists() && !var0.mkdirs()) {
         throw new IllegalStateException("could not create " + var0);
      }

      String var1 = System.getProperty("os.name", "").toLowerCase();
      if (var1.contains("win")) {
         new ProcessBuilder("explorer.exe", var0.getAbsolutePath()).start();
      } else if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.OPEN)) {
         Desktop.getDesktop().open(var0);
      } else if (var1.contains("mac")) {
         new ProcessBuilder("open", var0.getAbsolutePath()).start();
      } else {
         new ProcessBuilder("xdg-open", var0.getAbsolutePath()).start();
      }
   }
}
