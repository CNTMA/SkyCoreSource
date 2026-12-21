package ru.skycore.recovered;

import net.minecraft.world.phys.Vec3;

public final class RecoveredTqClass {
   private RecoveredTqClass() {
   }

   public static Vec3 predict(Vec3 var0, float var1, float var2, double var3) {
      return var0.add(Vec3.directionFromRotation(var1, var2).scale(var3));
   }
}
