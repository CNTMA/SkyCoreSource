package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.recovered.RecoveredUuClass;

public final class HclipCommand extends Command {
   public HclipCommand() {
      super("hclip");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(arg("distance", DoubleArgumentType.doubleArg()).executes(var0 -> {
         LocalPlayer var1x = Minecraft.getInstance().player;
         if (var1x != null && Minecraft.getInstance().getConnection() != null) {
            double var2 = DoubleArgumentType.getDouble(var0, "distance");
            double var4 = Math.toRadians(var1x.getYRot());
            double var6 = var1x.getX() - Math.sin(var4) * var2;
            double var8 = var1x.getY();
            double var10 = var1x.getZ() + Math.cos(var4) * var2;
            var1x.setDeltaMovement(0.0, 0.0, 0.0);
            var1x.connection.send(new Pos(var6, var8, var10, false, var1x.horizontalCollision));
            var1x.setPos(var6, var8, var10);
            CommandMessages.displayInfo(RecoveredUuClass.format("Teleported %s blocks horizontally", var2));
            return 1;
         } else {
            return 0;
         }
      }));
   }
}
