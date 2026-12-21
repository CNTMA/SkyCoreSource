package ru.skycore.module.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionHand;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBf;
import ru.skycore.mixin.ClientLevelMixin_g;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredRcClass;

public final class BlockGhosterModule extends Module {
   public static final BlockGhosterModule INSTANCE = new BlockGhosterModule();

   private void onPacket(PacketEventBf var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.level != null && var2.player != null && var1.getPacket() instanceof ServerboundUseItemOnPacket var3) {
         InteractionHand var16 = var3.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
         var1.cancel();
         RecoveredRcClass.sendSilentPacket(new ServerboundUseItemOnPacket(var16, var3.getHitResult(), var3.getSequence()));

         for (int var5 = 0; var5 < 8; var5++) {
            BlockStatePredictionHandler var6 = ((ClientLevelMixin_g)var2.level).skycore$getBlockStatePredictionHandler().startPredicting();

            try {
               RecoveredRcClass.sendSilentPacket(new ServerboundUseItemOnPacket(var16, var3.getHitResult(), var6.currentSequence()));
            } catch (Throwable var12) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var10) {
                     var12.addSuppressed(var10);
                  }
               }

               throw var12;
            }

            if (var6 != null) {
               var6.close();
            }
         }

         BlockStatePredictionHandler var17 = ((ClientLevelMixin_g)var2.level).skycore$getBlockStatePredictionHandler().startPredicting();

         try {
            RecoveredRcClass.sendSilentPacket(new ServerboundUseItemOnPacket(var3.getHand(), var3.getHitResult(), var17.currentSequence()));
         } catch (Throwable var11) {
            if (var17 != null) {
               try {
                  var17.close();
               } catch (Throwable var9) {
                  var11.addSuppressed(var9);
               }
            }

            throw var11;
         }

         if (var17 != null) {
            var17.close();
         }
      }
   }

   private BlockGhosterModule() {
      super("BlockGhoster", "Sends opposite-hand block interactions with prediction sequences", Category.PLAYER);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacket);
   }
}
