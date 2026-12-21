package ru.skycore.recovered;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

public final class RecoveredDzClass {
   private static final Map<BlockPos, Integer> reserved = new HashMap<>();
   private static int activeTick = Integer.MIN_VALUE;

   public RecoveredDzClass() {
   }

   public static boolean reserved(BlockPos var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null && var0 != null) {
         Integer var2 = reserved.get(var0);
         if (var2 == null) {
            return false;
         } else if (var1.tickCount > var2) {
            reserved.remove(var0);
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void reserve(BlockPos var0) {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var0 != null && var1 != null) {
         if (reserved.size() > 64) {
            reserved.values().removeIf(var1xx -> var1.tickCount > var1xx);
         }

         reserved.put(var0.immutable(), var1.tickCount + 4);
      }
   }

   public static void action() {
      RecoveredEbClass.markAction();
   }

   public static void touch() {
      if (Minecraft.getInstance().player != null) {
         activeTick = Minecraft.getInstance().player.tickCount;
      }
   }

   public static void reset() {
      reserved.clear();
      activeTick = Integer.MIN_VALUE;
   }
}
