package ru.skycore.module.misc;

import ru.skycore.integration.IrcClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class IRCModule extends Module {
   public static final IRCModule INSTANCE = new IRCModule();

   private IRCModule() {
      super("IRC", "In-game IRC between client users", Category.MISC);
   }

   @Override
   public void onEnable() {
      if (!IrcClient.isUserEnabled()) {
         IrcClient.turnOn();
      }
   }

   @Override
   public void onDisable() {
      if (IrcClient.isUserEnabled()) {
         IrcClient.turnOff();
      }
   }
}
