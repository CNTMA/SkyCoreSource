package ru.skycore.recovered;

import java.util.Set;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;

public final class RecoveredGjClass {
   private Vec3 position;
   private Object owner;
   private Vec3 savedVelocity = Vec3.ZERO;
   private float yaw;
   private Object connection;
   private float pitch;
   private Object level;

   public RecoveredGjClass() {
   }

   public Vec3 resumeVelocity() {
      return new Vec3(this.savedVelocity.x, 0.0, this.savedVelocity.z);
   }

   public void correct(PositionMoveRotation var1, Set<Relative> var2) {
      if (this.active()) {
         PositionMoveRotation var3 = PositionMoveRotation.calculateAbsolute(
            new PositionMoveRotation(this.position, this.savedVelocity, this.yaw, this.pitch), var1, var2
         );
         this.position = var3.position();
      }
   }

   public boolean matches(Object var1, Object var2, Object var3) {
      return this.active() && var1 != null && var2 != null && var3 != null && this.owner == var1 && this.level == var2 && this.connection == var3;
   }

   public Vec3 savedVelocity() {
      return this.savedVelocity;
   }

   public static boolean suppresses(Class<? extends Packet> var0) {
      return ServerboundMovePlayerPacket.class.isAssignableFrom(var0)
         || ServerboundPlayerInputPacket.class.isAssignableFrom(var0)
         || ServerboundPlayerCommandPacket.class.isAssignableFrom(var0)
         || ServerboundClientTickEndPacket.class.isAssignableFrom(var0);
   }

   public Vec3 position() {
      return this.position;
   }

   public void clear() {
      this.owner = this.level = this.connection = null;
      this.position = null;
      this.savedVelocity = Vec3.ZERO;
      this.yaw = this.pitch = 0.0F;
   }

   public boolean active() {
      return this.position != null;
   }

   public void begin(Object var1, Object var2, Object var3, Vec3 var4, Vec3 var5, float var6, float var7) {
      this.owner = var1;
      this.level = var2;
      this.connection = var3;
      this.position = var4;
      this.savedVelocity = var5;
      this.yaw = var6;
      this.pitch = var7;
   }
}
