package ru.skycore.module.player;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredUeClass;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetSetting;

public final class AutoLeaveModule extends Module {
   public static final AutoLeaveModule INSTANCE = new AutoLeaveModule();
   private static final String DISCONNECT = "Покинуть сервер";
   private static final String SPAWN = "/spawn";
   private static final String HUB = "/hub";
   private final DoubleSetting distance = this.add(new DoubleSetting("Дистанция блоков", 10.0, 1.0, 100.0, 1.0));
   private final AutoLeaveModule.SingleActionSetting action = this.add(
      new AutoLeaveModule.SingleActionSetting("Действие", List.of("/spawn", "/hub", "Покинуть сервер"), "/spawn")
   );

   private AutoLeaveModule() {
      super("AutoLeave", "Автоматически выходит при приближении игроков, кроме друзей", Category.PLAYER);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null && var1.player.connection != null && this.hasNearbyStranger(var1)) {
         try {
            if (this.action.isSelected("Покинуть сервер")) {
               var1.disconnect(new TitleScreen(), false);
            } else if (this.action.isSelected("/hub")) {
               var1.player.connection.sendCommand("hub");
            } else {
               var1.player.connection.sendCommand("spawn");
            }
         } finally {
            this.setEnabled(false);
         }
      }
   }

   private boolean hasNearbyStranger(Minecraft var1) {
      LocalPlayer var2 = var1.player;
      double var3 = this.distance.get() * this.distance.get();

      for (AbstractClientPlayer var6 : var1.level.players()) {
         if (var6 != var2
            && !var6.isRemoved()
            && var6.isAlive()
            && !var6.isSpectator()
            && !RecoveredUeClass.INSTANCE.isFriend(var6.getGameProfile().name())
            && var2.distanceToSqr(var6) <= var3) {
            return true;
         }
      }

      return false;
   }

   public static final class SingleActionSetting extends ModeSetSetting {
      private final String fallback;

      private static boolean containsIgnoreCase(Set<String> var0, String var1) {
         for (String var3 : var0) {
            if (var1.equalsIgnoreCase(var3)) {
               return true;
            }
         }

         return false;
      }

      private SingleActionSetting(String var1, List<String> var2, String var3) {
         super(var1, var2, Set.of(var3));
         this.fallback = var3;
      }

      @Override
      public void toggle(String var1) {
         for (String var3 : this.getModes()) {
            if (var3.equalsIgnoreCase(var1)) {
               if (!this.isSelected(var3)) {
                  super.set(Set.of(var3));
               }

               return;
            }
         }
      }

      @Override
      public void set(Set<String> var1) {
         String var2 = this.fallback != null ? this.fallback : this.getModes().get(0);
         if (var1 != null && !var1.isEmpty()) {
            for (String var4 : this.getModes()) {
               if (containsIgnoreCase(var1, var4) && !this.isSelected(var4)) {
                  super.set(Set.of(var4));
                  return;
               }
            }

            for (String var10 : this.getModes()) {
               if (containsIgnoreCase(var1, var10)) {
                  super.set(Set.of(var10));
                  return;
               }
            }

            super.set(Set.of(var2));
         } else {
            String var3 = this.get() != null && !this.get().isEmpty() ? this.get().iterator().next() : var2;
            super.set(Set.of(var3));
         }
      }
   }
}
