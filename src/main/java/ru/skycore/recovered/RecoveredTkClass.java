package ru.skycore.recovered;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RecoveredTkClass {
   public static float calcPitch(Vec3 var0) {
      return (float)(-Math.toDegrees(Math.atan2(var0.y, Math.hypot(var0.x, var0.z))));
   }

   public static float jitterPitch(Vec3 var0) {
      float var1 = randomRange(0.0F, 2.0F);
      return calcPitch(var0) + randomRange(-var1, var1);
   }

   public static float calcYaw(Vec3 var0) {
      return (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var0.z, var0.x)) - 90.0);
   }

   private RecoveredTkClass() {
   }

   public static void update(Vec3 var0) {
      if (var0 != null) {
         RecoveredTeClass.update(new RecoveredTdClass(jitterYaw(var0), jitterPitch(var0)), 960.0F, 1.0F, 6, 1);
      }
   }

   public static float jitterYaw(Vec3 var0) {
      float var1 = randomRange(0.0F, 3.0F);
      return calcYaw(var0) + randomRange(-var1, var1);
   }

   private static float randomRange(float var0, float var1) {
      return var0 >= var1 ? var0 : var0 + ThreadLocalRandom.current().nextFloat() * (var1 - var0);
   }
}
