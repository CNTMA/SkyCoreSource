package ru.skycore.command;

import baritone.api.command.manager.ICommandManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.impl.BindCommand;
import ru.skycore.command.impl.CfgCommand;
import ru.skycore.command.impl.CraftCommand;
import ru.skycore.command.impl.CustomnameCommand;
import ru.skycore.command.impl.DonateCommand;
import ru.skycore.command.impl.FakeplayerCommand;
import ru.skycore.command.impl.FriendCommand;
import ru.skycore.command.impl.GpsCommand;
import ru.skycore.command.impl.GriefCommand;
import ru.skycore.command.impl.HclipCommand;
import ru.skycore.command.impl.HelpCommand;
import ru.skycore.command.impl.IpprotectCommand;
import ru.skycore.command.impl.IrcCommand;
import ru.skycore.command.impl.KillCommand;
import ru.skycore.command.impl.MacroCommand;
import ru.skycore.command.impl.MuteCommand;
import ru.skycore.command.impl.NeuroCommand;
import ru.skycore.command.impl.OnlineCommand;
import ru.skycore.command.impl.PartyCommand;
import ru.skycore.command.impl.PrefixCommand;
import ru.skycore.command.impl.PvpBlacklistCommand;
import ru.skycore.command.impl.RctCommand;
import ru.skycore.command.impl.RubCommand;
import ru.skycore.command.impl.StaffCommand;
import ru.skycore.command.impl.TargetCommand;
import ru.skycore.command.impl.TpCommand;
import ru.skycore.command.impl.VclipCommand;
import ru.skycore.recovered.RecoveredAkClass;
import ru.skycore.recovered.RecoveredAlClass;
import ru.skycore.recovered.RecoveredIClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class CommandManager {
   private final Set<String> baritoneNames;
   private final Map<String, String> baritoneAliases;
   private final CommandDispatcher<ClientSuggestionProvider> dispatcher;
   private final List<Command> commands;
   private String prefix = ".";

   public void setPrefix(String var1) {
      if (validatePrefix(var1) == null) {
         this.prefix = var1;
      }
   }

   public ClientSuggestionProvider getSource() {
      ClientPacketListener var1 = Minecraft.getInstance().getConnection();
      return var1 != null ? var1.getSuggestionsProvider() : null;
   }

   public void loadPrefix(String var1) {
      if (validatePrefix(var1) == null) {
         this.prefix = var1;
      }
   }

   public static String validatePrefix(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         if (var0.length() > 5) {
            return "Prefix is too long (max. 5 characters)";
         } else if (var0.contains(" ")) {
            return "Prefix cannot contain spaces";
         } else {
            return var0.startsWith("/") ? "Prefix cannot start with /" : null;
         }
      } else {
         return "Prefix cannot be empty";
      }
   }

   public CommandDispatcher<ClientSuggestionProvider> getDispatcher() {
      this.syncBaritoneCommands();
      return this.dispatcher;
   }

   private void syncBaritoneCommands() {
      try {
         ICommandManager var1 = RecoveredIClass.manager();
         if (var1 == null) {
            return;
         }

         var1.getRegistry()
            .stream()
            .filter(var0 -> var0.getNames().stream().noneMatch("farm"::equalsIgnoreCase))
            .flatMap(var0 -> var0.getNames().stream())
            .filter(var0 -> !"baritone".equalsIgnoreCase(var0))
            .distinct()
            .forEach(var1x -> {
               if (this.baritoneNames.add(var1x)) {
                  String var2x = var1x;
                  if (this.dispatcher.getRoot().getChild(var2x) != null) {
                     var2x = "b" + var1x;

                     while (this.dispatcher.getRoot().getChild(var2x) != null) {
                        var2x = "b" + var2x;
                     }
                  }

                  this.registerCommand(new RecoveredIClass(var2x, var1x));
                  this.baritoneAliases.put(var2x, var1x);
               }
            });
      } catch (LinkageError | RuntimeException var2) {
      }
   }

   public CommandManager() {
      this.dispatcher = new CommandDispatcher();
      this.commands = new ArrayList<>();
      this.baritoneAliases = new HashMap<>();
      this.baritoneNames = new HashSet<>();
      this.registerCommand(new HelpCommand(this));
      this.registerCommand(new BindCommand());
      this.registerCommand(new CfgCommand());
      this.registerCommand(new CraftCommand());
      this.registerCommand(new PvpBlacklistCommand());
      this.registerCommand(new VclipCommand());
      this.registerCommand(new HclipCommand());
      this.registerCommand(new KillCommand());
      this.registerCommand(new FriendCommand());
      this.registerCommand(new CustomnameCommand());
      this.registerCommand(new DonateCommand());
      this.registerCommand(new GriefCommand());
      this.registerCommand(new IpprotectCommand());
      this.registerCommand(new RubCommand());
      this.registerCommand(new MacroCommand());
      this.registerCommand(new MuteCommand());
      this.registerCommand(new RctCommand());
      this.registerCommand(new StaffCommand());
      this.registerCommand(new TargetCommand());
      this.registerCommand(new GpsCommand());
      this.registerCommand(new OnlineCommand());
      this.registerCommand(new PartyCommand());
      this.registerCommand(new IrcCommand());
      this.registerCommand(new NeuroCommand());
      this.registerCommand(new PrefixCommand());
      this.registerCommand(FakeplayerCommand.INSTANCE);
      this.registerCommand(new TpCommand());
      this.registerCommand(new RecoveredAkClass());
      this.registerCommand(new RecoveredAkClass("vm"));
      this.registerCommand(new RecoveredAlClass("way"));
      this.registerCommand(new RecoveredAlClass("waypoint"));
   }

   public List<Command> getCommands() {
      return List.copyOf(this.commands);
   }

   public String getPrefix() {
      return this.prefix;
   }

   public void registerCommand(Command var1) {
      if (var1 != null) {
         var1.register(this.dispatcher);
         this.commands.add(var1);
      }
   }

   public boolean tryExecute(String var1) {
      if (var1 == null || this.prefix == null || this.prefix.isEmpty()) {
         return false;
      }

      if (!var1.startsWith(this.prefix)) {
         return false;
      }

      String var2 = var1.substring(this.prefix.length()).trim();
      if (var2.isEmpty()) {
         return true;
      }

      ClientSuggestionProvider var3 = this.getSource();
      if (var3 == null) {
         RecoveredQqClass.displayError(RecoveredUuClass.text("Not connected"));
         return true;
      }

      try {
         this.syncBaritoneCommands();
         int var4 = var2.indexOf(32);
         String var14 = var4 < 0 ? var2 : var2.substring(0, var4);
         String var6 = this.baritoneAliases.get(var14);
         if (var6 != null) {
            ICommandManager var7 = RecoveredIClass.manager();
            if (var7 == null) {
               RecoveredQqClass.displayError("Baritone: not connected");
            } else if (!var7.execute(var6 + (var4 < 0 ? "" : var2.substring(var4)))) {
               RecoveredQqClass.displayError("Baritone: unknown command " + var6);
            }

            return true;
         }

         this.dispatcher.execute(var2, var3);
      } catch (CommandSyntaxException var11) {
         String var5 = var11.getRawMessage() != null ? var11.getRawMessage().getString() : var11.getMessage();
         RecoveredQqClass.displayError(var5 != null ? var5 : "Command error");
      } catch (LinkageError var12) {
         RecoveredQqClass.displayError("Optional command dependency is unavailable");
      } catch (Exception var13) {
         RecoveredQqClass.displayError(RecoveredUuClass.format("Error: %s", var13.getMessage()));
      }

      return true;
   }
}
