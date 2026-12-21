package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class VclipCommand extends Command {
   private int clipBy(double var1) {
      LocalPlayer var3 = Minecraft.getInstance().player;
      if (var3 != null && Minecraft.getInstance().getConnection() != null) {
         double var4 = var3.getX();
         double var6 = var3.getY();
         double var8 = var3.getZ();
         var3.setDeltaMovement(0.0, 0.0, 0.0);
         var3.connection.send(new Pos(var4, var6 + var1, var8, false, var3.horizontalCollision));
         var3.setPos(var4, var6 + var1, var8);
         CommandMessages.displayInfo(RecoveredUuClass.format("Teleported %s blocks vertically", var1));
         return 1;
      } else {
         return 0;
      }
   }

   public VclipCommand() {
      super("vclip");
   }

   private int clipAuto(boolean var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 == null) {
         return 0;
      }

      double var3 = this.findOffset(var2.blockPosition(), var1);
      return this.clipBy(var3);
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(literal("up").executes(var1x -> this.clipAuto(true)));
      var1.then(literal("down").executes(var1x -> this.clipAuto(false)));
      var1.then(arg("distance", DoubleArgumentType.doubleArg()).executes(var1x -> {
         double var2 = DoubleArgumentType.getDouble(var1x, "distance");
         return this.clipBy(var2);
      }));
   }

   private double findOffset(BlockPos var1, boolean var2) {
      ClientLevel var3 = Minecraft.getInstance().level;
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (var3 != null && var4 != null) {
         if (var2) {
            for (int var5 = 3; var5 < 255; var5++) {
               BlockPos var6 = var1.offset(0, var5, 0);
               if (var3.getBlockState(var6).isAir() && var3.getBlockState(var6.above()).isAir()) {
                  return var6.getY() - var4.getY();
               }
            }
         } else {
            for (int var12 = -1; var12 > -255; var12--) {
               BlockPos var13 = var1.offset(0, var12, 0);
               BlockPos var7 = var13.below();
               BlockPos var8 = var7.below();
               if (!var3.getBlockState(var13).isAir() && var3.getBlockState(var7).isAir() && var3.getBlockState(var8).isAir()) {
                  return var8.getY() - var4.getY();
               }
            }
         }

         return 0.0;
      } else {
         return 0.0;
      }
   }
}
