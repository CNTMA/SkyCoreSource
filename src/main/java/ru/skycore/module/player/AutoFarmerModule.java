package ru.skycore.module.player;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.process.IFarmProcess;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;

public final class AutoFarmerModule extends Module {
   private IFarmProcess farm;
   private static final long SELL_INTERVAL_NS = 60000000000L;
   public static final AutoFarmerModule INSTANCE = new AutoFarmerModule();
   private Object world;
   private Object player;
   private long sellSince;
   private final BooleanSetting autoSell = this.add(new BooleanSetting("Автоматическая продажа", false));

   private AutoFarmerModule() {
      super("AutoFarmer", "Farm crops with Baritone", Category.PLAYER);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.player.isAlive() && !var1.player.isSpectator()) {
         if (this.farm != null && (this.world != var1.level || this.player != var1.player)) {
            this.stop();
         }

         if (this.farm == null) {
            this.start();
         } else if (!this.farm.isActive()) {
            this.setEnabled(false);
         }

         if (this.farm != null && this.farm.isActive() && this.autoSell.get() && var1.getConnection() != null) {
            long var2 = System.nanoTime();
            if (this.sellSince == 0L) {
               this.sellSince = var2;
            } else if (var2 - this.sellSince >= 60000000000L) {
               this.sellSince = var2;
               var1.getConnection().sendCommand("sellfarm");
            }
         } else {
            this.sellSince = 0L;
         }
      } else {
         this.stop();
      }
   }

   private void start() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.player.isAlive() && !var1.player.isSpectator()) {
         IBaritone var2 = BaritoneAPI.getProvider().getBaritoneForPlayer(var1.player);
         if (var2 != null) {
            this.farm = var2.getFarmProcess();
            this.world = var1.level;
            this.player = var1.player;
            this.farm.farm();
         }
      }
   }

   private void stop() {
      this.sellSince = 0L;
      if (this.farm != null && this.farm.isActive()) {
         Settings.Setting<Consumer<Component>> var1 = BaritoneAPI.getSettings().logger;
         Consumer<Component> var2 = var1.value;

         try {
            var1.value = var0 -> {};
            this.farm.onLostControl();
         } finally {
            var1.value = var2;
         }
      }

      this.farm = null;
      this.world = null;
      this.player = null;
   }

   @Override
   public void onDisable() {
      this.stop();
   }

   @Override
   public void onEnable() {
      this.start();
   }
}
