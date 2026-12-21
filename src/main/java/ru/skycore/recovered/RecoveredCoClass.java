package ru.skycore.recovered;

import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class RecoveredCoClass {
   private static String targetName;

   public static synchronized boolean set(String var0) {
      if (var0 != null && var0.matches("[A-Za-z0-9_]{1,16}")) {
         targetName = var0;
         return true;
      } else {
         return false;
      }
   }

   public static synchronized boolean matches(LivingEntity var0) {
      return var0 instanceof Player var1 && targetName != null && var1.getGameProfile().name().equalsIgnoreCase(targetName);
   }

   public static synchronized void clear() {
      targetName = null;
   }

   private RecoveredCoClass() {
   }

   public static synchronized Optional<String> name() {
      return Optional.ofNullable(targetName);
   }
}
