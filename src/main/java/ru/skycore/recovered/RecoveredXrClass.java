package ru.skycore.recovered;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;

public final class RecoveredXrClass {
   private static final ThreadLocal<Integer> SUPPRESS_VIA_MOVE_DEPTH = ThreadLocal.withInitial(() -> 0);

   public static boolean shouldDropViaPosRot(Object var0) {
      return SUPPRESS_VIA_MOVE_DEPTH.get() > 0 && var0 instanceof ServerboundMovePlayerPacket
         ? RecoveredXsClass.isTarget117x() || var0 instanceof PosRot
         : false;
   }

   private RecoveredXrClass() {
   }

   public static void endSuppressViaPosRot() {
      SUPPRESS_VIA_MOVE_DEPTH.set(Math.max(0, SUPPRESS_VIA_MOVE_DEPTH.get() - 1));
   }

   public static void beginSuppressViaPosRot() {
      if (RecoveredXsClass.needsInteractMoveSync()) {
         SUPPRESS_VIA_MOVE_DEPTH.set(SUPPRESS_VIA_MOVE_DEPTH.get() + 1);
      }
   }
}
