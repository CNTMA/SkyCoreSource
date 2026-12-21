package ru.skycore.recovered;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Vector2f;

public final class RecoveredFcClass {
   private float pitch;
   private float yaw;

   public float pitch() {
      return this.pitch;
   }

   public RecoveredFcClass(float var1, float var2) {
      this.yaw = var1;
      this.pitch = var2;
   }

   public float yaw() {
      return this.yaw;
   }

   public double angleDistance(RecoveredFcClass var1) {
      double var2 = Mth.wrapDegrees(var1.yaw - this.yaw);
      double var4 = Mth.wrapDegrees(var1.pitch - this.pitch);
      return Math.hypot(Math.abs(var2), Math.abs(var4));
   }

   public static RecoveredFcClass fromFreeLook() {
      return RecoveredEwClass.snapshot();
   }

   public RecoveredFcClass(Entity var1) {
      this(var1.getYRot(), var1.getXRot());
   }

   public RecoveredFcClass(Vector2f var1) {
      this(var1.x, var1.y);
   }
}
