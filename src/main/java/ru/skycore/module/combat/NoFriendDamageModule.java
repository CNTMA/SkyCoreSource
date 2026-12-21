package ru.skycore.module.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredUeClass;

public final class NoFriendDamageModule extends Module {
   public static final NoFriendDamageModule INSTANCE = new NoFriendDamageModule();

   private NoFriendDamageModule() {
      super("NoFriendDamage", "Убирает дамаг по друзьям", Category.COMBAT);
   }

   public boolean shouldCancelAttack(Entity var1) {
      return this.isEnabled() && var1 instanceof Player var2 && RecoveredUeClass.INSTANCE.isFriend(var2.getName().getString());
   }
}
