package ru.skycore.recovered;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;

public final class RecoveredRcClass {
   private static final Set<Packet<?>> SILENT = Collections.newSetFromMap(new ConcurrentHashMap<>());

   private RecoveredRcClass() {
   }

   public static void transferSilent(Packet<?> var0, Packet<?> var1) {
      if (var0 != var1 && SILENT.remove(var0)) {
         SILENT.add(var1);
      }
   }

   public static void sendSilentPacket(Packet<?> var0) {
      if (var0 != null) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.getConnection() != null) {
            SILENT.add(var0);
            var1.getConnection().send(var0);
         }
      }
   }

   public static boolean consumeSilent(Packet<?> var0) {
      return var0 != null && SILENT.remove(var0);
   }
}
