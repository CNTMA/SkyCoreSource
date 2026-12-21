package ru.skycore.recovered;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.phys.Vec3;

public final class RecoveredCvClass {
   private Vec3 position;
   private Vec3 completedVelocity;
   private RecoveredTdClass movement;
   private RecoveredTdClass useThisTick;
   private long completedTicks;
   private Vec3 movementThisTick = Vec3.ZERO;
   private RecoveredTdClass completedMovement;

   public RecoveredCvClass() {
   }

   public Vec3 velocity(Vec3 var1) {
      return this.completedVelocity == null ? var1 : this.completedVelocity;
   }

   public RecoveredTdClass useThisTick() {
      return this.useThisTick;
   }

   public RecoveredTdClass rotationAfterTick(long var1) {
      return this.completedTicks > var1 ? this.shotRotation() : null;
   }

   public RecoveredTdClass shotRotation() {
      return this.useThisTick == null && this.completedMovement == this.movement ? this.completedMovement : null;
   }

   public void reset() {
      this.movement = null;
      this.completedMovement = null;
      this.useThisTick = null;
      this.position = null;
      this.movementThisTick = Vec3.ZERO;
      this.completedVelocity = null;
      this.completedTicks = 0L;
   }

   private void useItem(float var1, float var2) {
      if (this.useThisTick == null) {
         this.useThisTick = new RecoveredTdClass(var1, var2);
      }

      if (this.movement != null && (this.movement.getYaw() != var1 || this.movement.getPitch() != var2)) {
         this.movement = null;
      }
   }

   public Vec3 position() {
      return this.position;
   }

   public long completedTicks() {
      return this.completedTicks;
   }

   public void sent(Packet<?> var1) {
      if (var1 instanceof ServerboundMovePlayerPacket var2) {
         if (var2.hasRotation()) {
            this.movement = new RecoveredTdClass(var2.getYRot(0.0F), var2.getXRot(0.0F));
         }

         if (var2.hasPosition()) {
            Vec3 var4 = new Vec3(var2.getX(0.0), var2.getY(0.0), var2.getZ(0.0));
            if (this.position != null) {
               this.movementThisTick = var4.subtract(this.position);
            }

            this.position = var4;
         }
      } else if (var1 instanceof ServerboundUseItemPacket var3) {
         this.useItem(var3.getYRot(), var3.getXRot());
      } else if (var1 instanceof ServerboundClientTickEndPacket) {
         this.completedTicks++;
         this.completedMovement = this.movement;
         this.useThisTick = null;
         this.completedVelocity = this.position == null ? null : this.movementThisTick;
         this.movementThisTick = Vec3.ZERO;
      }
   }
}
