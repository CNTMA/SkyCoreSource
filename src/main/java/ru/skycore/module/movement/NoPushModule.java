package ru.skycore.module.movement;

import java.util.List;
import java.util.Set;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.ModeSetSetting;

public final class NoPushModule extends Module {
   private final ModeSetSetting mode = this.add(
      new ModeSetSetting("Type", List.of("Players", "Blocks", "Water", "Fishing rod"), Set.of("Players", "Blocks", "Water", "Fishing rod"))
   );
   private final BooleanSetting blocksVisibility = this.add(new BooleanSetting("Visible in blocks", true));
   public static final NoPushModule INSTANCE = new NoPushModule();

   public static boolean allowsBlockVisibility() {
      NoPushModule var0 = enabled();
      return var0 != null && var0.mode.isSelected("Blocks") && var0.blocksVisibility.get();
   }

   public static boolean playersPush() {
      NoPushModule var0 = enabled();
      return var0 != null && var0.mode.isSelected("Players");
   }

   public static boolean blocksPush() {
      NoPushModule var0 = enabled();
      return var0 != null && var0.mode.isSelected("Blocks");
   }

   public static boolean waterPush() {
      NoPushModule var0 = enabled();
      return var0 != null && var0.mode.isSelected("Water");
   }

   public static boolean fishingRodPush() {
      NoPushModule var0 = enabled();
      return var0 != null && var0.mode.isSelected("Fishing rod");
   }

   private NoPushModule() {
      super("No Push", "Avoids knockback from players, blocks, water, and fishing hooks", Category.MOVEMENT);
      this.blocksVisibility.visibleWhen(() -> this.mode.isSelected("Blocks"));
   }

   private static NoPushModule enabled() {
      NoPushModule var0 = SkycoreClient.modules().get(NoPushModule.class).orElse(null);
      return var0 != null && var0.isEnabled() ? var0 : null;
   }
}
