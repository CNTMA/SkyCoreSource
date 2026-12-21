package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;
import ru.skycore.module.combat.AutoWebTrapModule;
import ru.skycore.module.combat.BlockerModule;
import ru.skycore.module.combat.CrystalAuraModule;

public final class RecoveredEaClass {
   private static final RecoveredEaClass.State STATE = new RecoveredEaClass.State();
   private static int restoreSlot = -1;
   private static int internalSlotChangeDepth;
   private static int restoreFrom = -1;

   public static boolean canInteract() {
      return STATE.canInteract();
   }

   public static boolean shouldDeferSelectedSlot() {
      Minecraft var0 = Minecraft.getInstance();
      int var1 = !CrystalAuraModule.INSTANCE.isReallyWorldModeActive() && !AutoWebTrapModule.INSTANCE.isEnabled() && !BlockerModule.INSTANCE.isEnabled()
         ? 0
         : 1;
      return var1 != 0 && var0.player != null && !STATE.canSelect(var0.player.getInventory().getSelectedSlot());
   }

   public static boolean isInternalSlotChange() {
      return internalSlotChangeDepth > 0;
   }

   public static void restoreLater(int var0, int var1) {
      restoreSlot = var0;
      restoreFrom = var1;
   }

   public static boolean select(int var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var0 >= 0 && var0 <= 8 && var1.player != null && var1.gameMode != null && STATE.canSelect(var0)) {
         internalSlotChangeDepth++;

         try {
            var1.player.getInventory().setSelectedSlot(var0);
         } finally {
            internalSlotChangeDepth--;
         }

         if (var1.gameMode instanceof MultiPlayerGameModeMixin_u var2) {
            var2.skycore$ensureHasSentCarriedItem();
         }

         return var1.player.getInventory().getSelectedSlot() == var0 && STATE.canSelect(var0);
      } else {
         return false;
      }
   }

   public static void reset() {
      STATE.serverSlot = -1;
      restoreFrom = -1;
      restoreSlot = -1;
      STATE.boundary();
   }

   public static void beforeTick() {
      if (restoreSlot >= 0 && (STATE.serverSlot != restoreFrom || select(restoreSlot))) {
         restoreFrom = -1;
         restoreSlot = -1;
      }
   }

   public static boolean canSelect(int var0) {
      return STATE.canSelect(var0);
   }

   public static boolean guardsCombatInteractions() {
      return CrystalAuraModule.INSTANCE.isEnabled() || AutoWebTrapModule.INSTANCE.isEnabled() || BlockerModule.INSTANCE.isEnabled();
   }

   public static void sent(Packet<?> var0) {
      if (!(var0 instanceof ServerboundClientTickEndPacket) && (!(var0 instanceof ServerboundMovePlayerPacket) || RecoveredXsClass.needsPacketOrderSafe())) {
         if (var0 instanceof ServerboundSetCarriedItemPacket var1) {
            STATE.selected(var1.getSlot());
         } else if (!(var0 instanceof ServerboundAttackPacket)
            && !(var0 instanceof ServerboundUseItemOnPacket)
            && !(var0 instanceof ServerboundUseItemPacket)
            && !(var0 instanceof ServerboundInteractPacket)) {
            if (var0 instanceof ServerboundPlayerCommandPacket
               || var0 instanceof ServerboundPlayerActionPacket var2 && var2.getAction() == Action.RELEASE_USE_ITEM) {
               STATE.action();
            }
         } else {
            STATE.interaction();
         }
      } else {
         STATE.boundary();
      }
   }

   private RecoveredEaClass() {
   }

   public static final class State {
      private int serverSlot = -1;
      private boolean action;
      private boolean interaction;

      public State() {
      }

      public void action() {
         this.action = true;
      }

      public boolean canInteract() {
         return !this.interaction;
      }

      public boolean canSelect(int var1) {
         return !this.action || var1 == this.serverSlot;
      }

      public void selected(int var1) {
         this.serverSlot = var1;
      }

      public void interaction() {
         this.action = true;
         this.interaction = true;
      }

      public void boundary() {
         this.action = false;
         this.interaction = false;
      }
   }
}
