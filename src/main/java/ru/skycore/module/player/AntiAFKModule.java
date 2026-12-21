package ru.skycore.module.player;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ModeSetSetting;

public final class AntiAFKModule extends Module {
   public static final AntiAFKModule INSTANCE = new AntiAFKModule();
   private final ModeSetSetting actions = this.add(
      new ModeSetSetting("Actions", List.of("Jump", "Command", "Swing Arm"), Set.of("Jump", "Command", "Swing Arm"))
   );
   private long nextAction;

   @Override
   public void onEnable() {
      this.nextAction = System.currentTimeMillis() + 20000L;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.gui.screen() == null && System.currentTimeMillis() >= this.nextAction) {
         if (this.actions.isSelected("Jump") && var1.player.onGround()) {
            var1.player.jumpFromGround();
         }

         if (this.actions.isSelected("Command")) {
            StringBuilder var2 = new StringBuilder(5);

            for (int var3 = 0; var3 < 5; var3++) {
               var2.append((char)(97 + ThreadLocalRandom.current().nextInt(26)));
            }

            var1.player.connection.sendCommand(var2.toString());
         }

         if (this.actions.isSelected("Swing Arm")) {
            var1.player.swing(InteractionHand.MAIN_HAND);
         }

         this.nextAction = System.currentTimeMillis() + 20000L;
      }
   }

   private AntiAFKModule() {
      super("Anti AFK", "Prevents idle disconnects", Category.PLAYER);
   }
}
