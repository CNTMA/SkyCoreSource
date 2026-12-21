package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.recovered.RecoveredSnClass;
import ru.skycore.recovered.RecoveredWwClass;

public final class SprintModule extends Module {
   public static final SprintModule INSTANCE = new SprintModule();

   public void preTick() {
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.level != null && var1.options != null) {
            if (this.canSprint()) {
               var1.options.keySprint.setDown(true);
            } else {
               var1.options.keySprint.setDown(false);
               var1.player.setSprinting(false);
            }
         }
      }
   }

   private SprintModule() {
      super("Sprint", "Automatically enables sprint", Category.MOVEMENT);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.preTick());
   }

   public boolean canSprint() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 == null || RecoveredSnClass.isStop() || NoWebModule.shouldResetSprint(var2)) {
         return false;
      }

      if (var2.isUsingItem()) {
         return false;
      }

      if (CriticalsModule.INSTANCE.shouldSuppressLavaSprint(var2)) {
         return false;
      }

      AttackAuraModule var3 = SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
      int var4 = var3 != null && var3.isEnabled() && var3.currentTarget() != null ? 1 : 0;
      int var5 = !var2.isInWater() && !var2.isSuppressingSlidingDownLadder() && !var2.isInLava() ? 0 : 1;
      return RecoveredWwClass.allows(var4 != 0, var2.onGround(), var2.getAbilities().flying, var5 != 0);
   }
}
