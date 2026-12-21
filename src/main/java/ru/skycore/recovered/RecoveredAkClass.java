package ru.skycore.recovered;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.command.Command;
import ru.skycore.module.render.ViewModelModule;

public final class RecoveredAkClass extends Command {
   public RecoveredAkClass() {
      this("viewmodel");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var0 -> {
         ViewModelModule.openWorldEditor(true);
         return 1;
      });
   }

   public RecoveredAkClass(String var1) {
      super(var1);
   }
}
