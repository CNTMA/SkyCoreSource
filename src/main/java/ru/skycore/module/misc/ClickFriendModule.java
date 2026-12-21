package ru.skycore.module.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MouseInputEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredUeClass;

public final class ClickFriendModule extends Module {
   public static final ClickFriendModule INSTANCE = new ClickFriendModule();

   private void onMouse(MouseInputEvent var1) {
      Minecraft var2 = var1.client();
      if (this.isEnabled()
         && var1.pressed()
         && var1.button().button() == 2
         && var2.player != null
         && var2.hitResult instanceof EntityHitResult var3
         && var3.getEntity() instanceof Player var4) {
         String var11 = var4.getGameProfile().name();
         int var6 = RecoveredUeClass.INSTANCE.isFriend(var11) && RecoveredUeClass.INSTANCE.remove(var11) ? 1 : 0;
         if (var6 == 0) {
            RecoveredUeClass.INSTANCE.add(var11);
         }

         RecoveredQqClass.displayInfo(var11 + (var6 != 0 ? " removed from friends" : " added to friends"));
      }
   }

   private ClickFriendModule() {
      super("Click Friend", "Adds a player as a friend with the middle mouse button", Category.MISC);
      SkycoreClient.events().subscribe(MouseInputEvent.class, this::onMouse);
   }
}
