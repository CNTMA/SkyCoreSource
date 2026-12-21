package ru.skycore.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class AutoRespawnModule extends Module {
   public static final AutoRespawnModule INSTANCE = new AutoRespawnModule();

   private AutoRespawnModule() {
      super("Auto Respawn", "Respawns automatically after death", Category.MISC);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.gui.screen() instanceof DeathScreen && var1.player.deathTime > 5) {
         var1.player.respawn();
         var1.gui.setScreen(null);
      }
   }
}
