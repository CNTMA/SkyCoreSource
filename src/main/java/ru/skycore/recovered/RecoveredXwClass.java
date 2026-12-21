package ru.skycore.recovered;

import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredXwClass {
   private static final double LOOKAHEAD_TICKS = 2.0;

   public static AABB scanBox(AABB var0, Vec3 var1) {
      return padded(var0).expandTowards(var1.x * 2.0, var1.y * 2.0, var1.z * 2.0);
   }

   public static boolean intersects(AABB var0, Vec3 var1, AABB var2) {
      AABB var3 = padded(var0);
      Vec3 var4 = var3.getCenter();
      AABB var5 = var2.inflate((var3.maxX - var3.minX) * 0.5, (var3.maxY - var3.minY) * 0.5, (var3.maxZ - var3.minZ) * 0.5);
      return var5.contains(var4) || var5.clip(var4, var4.add(var1.scale(2.0))).isPresent();
   }

   private static AABB padded(AABB var0) {
      return var0.inflate(0.12, 0.01, 0.12);
   }

   public static Input withoutSprint(Input var0) {
      return !var0.sprint() ? var0 : new Input(var0.forward(), var0.backward(), var0.left(), var0.right(), var0.jump(), var0.shift(), false);
   }

   private RecoveredXwClass() {
   }
}
