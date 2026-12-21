package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.module.combat.AutoSpearModule_cp;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredQqClass;

public final class KillCommand extends Command {
   public KillCommand() {
      super("kill");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         RecoveredQqClass.displayInfo("Usage: .kill <nick> | .kill lowhp | .kill off (requires Auto Spear)");
         return 1;
      });
      var1.then(literal("lowhp").executes(var0 -> AutoSpearModule_cp.INSTANCE.requestLowHp() ? 1 : 0));
      var1.then(literal("off").executes(var1x -> this.clear()));
      var1.then(literal("cancel").executes(var1x -> this.clear()));
      var1.then(
         arg("nick", RecoveredAqClass.create()).executes(var0 -> AutoSpearModule_cp.INSTANCE.requestKill(StringArgumentType.getString(var0, "nick")) ? 1 : 0)
      );
   }

   private int clear() {
      if (!AutoSpearModule_cp.INSTANCE.isEnabled()) {
         RecoveredQqClass.displayError("SpearExploit: enable the module first");
         return 0;
      } else {
         AutoSpearModule_cp.INSTANCE.cancelKill();
         return 1;
      }
   }
}
