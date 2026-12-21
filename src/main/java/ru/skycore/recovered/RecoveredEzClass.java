package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

public final class RecoveredEzClass {
   private RecoveredEzClass() {
   }

   public static Vector2f aim(Vec3 var0, Vec3 var1) {
      Vec3 var2 = var1.subtract(var0);
      double var3 = Math.hypot(var2.x, var2.z);
      float var5 = (float)(Mth.atan2(var2.z, var2.x) * 180.0 / Math.PI) - 90.0F;
      float var6 = (float)(-(Mth.atan2(var2.y, var3) * 180.0 / Math.PI));
      var5 = Mth.wrapDegrees(var5);
      var6 = (float)Mth.clamp(var6, -90.0, 90.0);
      return new Vector2f(var5, var6);
   }
}
