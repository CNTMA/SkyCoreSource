package ru.skycore.module.player;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.ModeSetSetting;

public final class LockSlotModule extends Module {
   private final ModeSetSetting slots = this.add(new ModeSetSetting("Slots", List.of("1", "2", "3", "4", "5", "6", "7", "8", "9"), Set.of()));
   public static final LockSlotModule INSTANCE = new LockSlotModule();

   public boolean isHotbarDropLocked(int var1) {
      return this.isEnabled() && var1 >= 0 && var1 < 9 && this.slots.isSelected(Integer.toString(var1 + 1));
   }

   private void onPacket(PacketEventBf var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && var2.player != null
         && var1.getPacket() instanceof ServerboundPlayerActionPacket var3
         && (var3.getAction() == Action.DROP_ITEM || var3.getAction() == Action.DROP_ALL_ITEMS)
         && this.slots.isSelected(Integer.toString(var2.player.getInventory().getSelectedSlot() + 1))) {
         var1.cancel();
      }
   }

   private LockSlotModule() {
      super("Lock Slot", "Prevents dropping items from selected slots", Category.PLAYER);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacket);
   }
}
