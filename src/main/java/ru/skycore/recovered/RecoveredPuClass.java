package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public final class RecoveredPuClass {
   private AABB to;
   private long startedAt;
   private AABB from;
   private BlockPos position;

   public RecoveredPuClass() {
   }

   public AABB update(BlockPos var1, AABB var2, long var3) {
      if (this.position == null) {
         this.position = var1.immutable();
         this.from = this.to = var2;
         this.startedAt = var3 - 170L;
      } else if (!this.position.equals(var1)) {
         this.from = this.current(var3);
         this.to = var2;
         this.position = var1.immutable();
         this.startedAt = var3;
      } else {
         this.to = var2;
      }

      return this.current(var3);
   }

   public void clear() {
      this.position = null;
      this.from = this.to = null;
   }

   private AABB current(long var1) {
      double var3 = Math.clamp((var1 - this.startedAt) / 170.0, 0.0, 1.0);
      double var5 = 1.0 - Math.pow(1.0 - var3, 3.0);
      return new AABB(
         this.from.minX + (this.to.minX - this.from.minX) * var5,
         this.from.minY + (this.to.minY - this.from.minY) * var5,
         this.from.minZ + (this.to.minZ - this.from.minZ) * var5,
         this.from.maxX + (this.to.maxX - this.from.maxX) * var5,
         this.from.maxY + (this.to.maxY - this.from.maxY) * var5,
         this.from.maxZ + (this.to.maxZ - this.from.maxZ) * var5
      );
   }
}
