package ru.skycore.recovered;

import ru.skycore.client.SkycoreClient;

public final class RecoveredUfClass {
   private static boolean initialized;
   private static boolean lastActive;

   public static void resetToVanilla() {
      RecoveredTeClass.INSTANCE.stopRotation();
      RecoveredThClass.INSTANCE.stopRotation();
      RecoveredSsClass.clear();
      RecoveredSxClass.reset();
      RecoveredSnClass.reset();
      RecoveredWoClass.cancel();
   }

   public static boolean isActive() {
      return SkycoreClient.modules().hasEnabledGameplayModules();
   }

   public static void synchronize() {
      boolean var0 = isActive();
      if (!initialized || var0 != lastActive) {
         initialized = true;
         lastActive = var0;
         if (!var0) {
            resetToVanilla();
         }
      }
   }

   private RecoveredUfClass() {
   }
}
