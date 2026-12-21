package ru.skycore.command.impl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.misc.StreamerModeModule;

public final class IpprotectCommand extends Command {
   public IpprotectCommand() {
      super("ipprotect");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         boolean var1x = StreamerModeModule.INSTANCE.toggleIpProtection();
         if (SkycoreClient.config() != null) {
            SkycoreClient.config().save();
         }

         CommandMessages.displayInfo(var1x ? "IP Protect: включён (https://t.me/skycorexyz)" : "IP Protect: выключен");
         return 1;
      });
   }
}
