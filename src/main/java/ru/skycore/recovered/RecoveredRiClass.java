package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.phys.Vec3;

public final class RecoveredRiClass {
   private static boolean rotationKnown;
   private static Vec3 position;
   private static Connection connection;
   private static float pitch;
   private static boolean sprinting;
   private static float yaw;

   public static boolean sprinting(LocalPlayer var0) {
      return var0.connection != null && connection == var0.connection.getConnection() && sprinting;
   }

   public static void sent(Connection var0, Packet<?> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.getConnection() != null && var0 == var2.getConnection().getConnection()) {
         if (connection != var0) {
            connection = var0;
            position = null;
            rotationKnown = false;
            sprinting = false;
         }

         if (var1 instanceof ServerboundMovePlayerPacket var3) {
            if (var3.hasPosition()) {
               position = new Vec3(var3.getX(0.0), var3.getY(0.0), var3.getZ(0.0));
            }

            if (var3.hasRotation()) {
               yaw = var3.getYRot(0.0F);
               pitch = var3.getXRot(0.0F);
               rotationKnown = true;
            }
         } else if (var1 instanceof ServerboundPlayerCommandPacket var4) {
            if (var4.getAction() == Action.START_SPRINTING) {
               sprinting = true;
            }

            if (var4.getAction() == Action.STOP_SPRINTING) {
               sprinting = false;
            }
         }
      }
   }

   private RecoveredRiClass() {
   }

   public static RecoveredRiClass.Snapshot snapshot(LocalPlayer var0) {
      int var1 = var0.connection != null && connection == var0.connection.getConnection() ? 1 : 0;
      return new RecoveredRiClass.Snapshot(
         var1 != 0 && position != null ? position : var0.position(),
         var1 != 0 && rotationKnown ? yaw : var0.getYRot(),
         var1 != 0 && rotationKnown ? pitch : var0.getXRot()
      );
   }

   public record Snapshot(Vec3 position, float yaw, float pitch) {
      public Snapshot {
      }
   }
}
