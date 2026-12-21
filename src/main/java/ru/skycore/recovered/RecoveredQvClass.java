package ru.skycore.recovered;

import ru.skycore.module.movement.GuiMoveModule;

public final class RecoveredQvClass {
   public static void runPrioritySwap(Runnable var0) {
      GuiMoveModule.INSTANCE.runPriorityInventorySwap(var0);
   }

   public static void prepareEmergencySwap() {
      GuiMoveModule.INSTANCE.prepareEmergencyInventorySwap();
   }

   public static void runWithBypass(Runnable var0) {
      GuiMoveModule var1 = GuiMoveModule.INSTANCE;
      if (var1 != null && var1.isReallyworldMode()) {
         boolean var2 = var1.bypassInventorySwap;
         var1.bypassInventorySwap = true;

         try {
            var0.run();
         } finally {
            var1.bypassInventorySwap = var2;
         }
      } else {
         var0.run();
      }
   }

   private RecoveredQvClass() {
   }
}
