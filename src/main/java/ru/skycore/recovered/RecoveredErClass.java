package ru.skycore.recovered;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RecoveredErClass {
   public final LivingEntity entity;
   public final AABB box;
   public final Vec3 feet;

   public RecoveredErClass(LivingEntity var1, AABB var2) {
      this.entity = var1;
      this.box = var2;
      this.feet = RecoveredEdClass.feet(var2);
   }
}
