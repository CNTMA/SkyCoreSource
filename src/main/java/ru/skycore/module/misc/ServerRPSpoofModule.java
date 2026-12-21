package ru.skycore.module.misc;

import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;

public final class ServerRPSpoofModule extends Module {
   private final BooleanSetting onMainThread = this.add(new BooleanSetting("On main thread", false));
   public static final ServerRPSpoofModule INSTANCE = new ServerRPSpoofModule();

   private ServerRPSpoofModule() {
      super("Server RP Spoof", "Only ACK server RP without downloading — turn OFF on 1.17.x if custom heads look identical", Category.MISC);
   }

   public boolean finishOnMainThread() {
      return this.onMainThread.get();
   }
}
