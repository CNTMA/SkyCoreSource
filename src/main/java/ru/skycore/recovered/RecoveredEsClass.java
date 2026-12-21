package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.mutable.MutableObject;
import ru.skycore.mixin.BlockStatePredictionHandlerMixin_c;
import ru.skycore.mixin.ClientLevelMixin_g;
import ru.skycore.mixin.MultiPlayerGameModeMixin_u;

public final class RecoveredEsClass {
   private static final ThreadLocal<Boolean> DROP_FAILED_USE_ON = ThreadLocal.withInitial(() -> false);

   private RecoveredEsClass() {
   }

   public static boolean shouldDropFailedUseOn(Object var0) {
      return Boolean.TRUE.equals(DROP_FAILED_USE_ON.get()) && var0 instanceof ServerboundUseItemOnPacket;
   }

   public static InteractionResult useItemOn(LocalPlayer var0, InteractionHand var1, BlockHitResult var2) {
      Minecraft var3 = Minecraft.getInstance();
      MultiPlayerGameMode var4 = var3.gameMode;
      ClientLevel var5 = var3.level;
      if (var0 == null || var4 == null || var5 == null || var2 == null || RecoveredEaClass.shouldDeferSelectedSlot() || !RecoveredEaClass.canInteract()) {
         return InteractionResult.PASS;
      }

      if (var4 instanceof MultiPlayerGameModeMixin_u var6) {
         var6.skycore$ensureHasSentCarriedItem();
         MutableObject var7 = new MutableObject(InteractionResult.PASS);
         RecoveredXrClass.beginSuppressViaPosRot();

         try {
            var6.skycore$startPrediction(var5, var5x -> {
               InteractionResult var6x = var6.skycore$performUseItemOn(var0, var1, var2);
               var7.setValue(var6x);
               DROP_FAILED_USE_ON.set(false);
               return new ServerboundUseItemOnPacket(var1, var2, var5x);
            });
         } finally {
            DROP_FAILED_USE_ON.set(false);
            RecoveredXrClass.endSuppressViaPosRot();
         }

         return (InteractionResult)var7.getValue();
      } else {
         return var4.useItemOn(var0, var1, var2);
      }
   }

   public static boolean isPredictionPending(BlockPos var0) {
      return var0 != null
         && Minecraft.getInstance().level instanceof ClientLevelMixin_g var2
         && var2.skycore$getBlockStatePredictionHandler() instanceof BlockStatePredictionHandlerMixin_c var1
         && var1.skycore$pendingBlockStates().containsKey(var0.asLong());
   }
}
