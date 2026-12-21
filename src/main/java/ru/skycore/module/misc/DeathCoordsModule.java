package ru.skycore.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredUuClass;

public final class DeathCoordsModule extends Module {
   public static final DeathCoordsModule INSTANCE = new DeathCoordsModule();
   private boolean sent;

   @Override
   public void onDisable() {
      this.sent = false;
   }

   private DeathCoordsModule() {
      super("Death Coords", "Shows death coordinates in chat", Category.MISC);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player == null) {
         this.sent = false;
      } else if (var1.player.getHealth() > 0.0F) {
         this.sent = false;
      } else if (!this.sent && var1.gui.screen() instanceof DeathScreen && var1.player.deathTime >= 1) {
         RecoveredQqClass.displayInfo(
            RecoveredUuClass.format("Coordinates: X: %s Y: %s Z: %s", (int)var1.player.getX(), (int)var1.player.getY(), (int)var1.player.getZ())
         );
         this.sent = true;
      }
   }
}
