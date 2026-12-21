package ru.skycore.recovered;

import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredSnClass {
   public static int stopTicks;
   public static boolean stop;

   public static void reset() {
      stop = false;
      stopTicks = 0;
   }

   private RecoveredSnClass() {
   }

   public static boolean isStop() {
      return RecoveredXsClass.needsSkycoreActionStop() && (stop || RecoveredWoClass.isBlockingSprint());
   }

   public static void apply(MovementInputEvent var0) {
      if (!RecoveredXsClass.needsSkycoreActionStop()) {
         reset();
      } else {
         if (stop || RecoveredWoClass.isBlockingSprint()) {
            var0.setMoveVector(Vec2.ZERO);
            var0.setKeyPresses(Input.EMPTY);
         }

         if (stopTicks > 0 && --stopTicks == 0) {
            stop = false;
         }
      }
   }
}
