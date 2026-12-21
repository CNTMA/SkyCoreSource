package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class RecoveredTdClass {
   private final float yaw;
   private final float pitch;
   public static final RecoveredTdClass ZERO = new RecoveredTdClass(0.0F, 0.0F);

   public float getYaw() {
      return this.yaw;
   }

   public float getPitch() {
      return this.pitch;
   }

   public Vec3 toVector() {
      return Vec3.directionFromRotation(this.pitch, this.yaw);
   }

   public RecoveredTdClass(float var1, float var2) {
      this.yaw = var1;
      this.pitch = var2;
   }

   public static RecoveredTdClass lookingAt(Vec3 var0, Vec3 var1) {
      Vec3 var2 = var0.subtract(var1);
      return new RecoveredTdClass(
         (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0),
         (float)Mth.wrapDegrees(-Math.toDegrees(Math.atan2(var2.y, Math.hypot(var2.x, var2.z))))
      );
   }

   public float getXRot() {
      return this.pitch;
   }

   public float getDelta(RecoveredTdClass var1) {
      return (float)Math.hypot(Mth.wrapDegrees(var1.yaw - this.yaw), var1.pitch - this.pitch);
   }

   public float getYRot() {
      return this.yaw;
   }
}
