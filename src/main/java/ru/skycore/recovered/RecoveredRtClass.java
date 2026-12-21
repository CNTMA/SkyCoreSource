package ru.skycore.recovered;

import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

public final class RecoveredRtClass {
   private boolean frozen;
   private LocalPlayer owner;
   private Object levelIdentity;
   private final RecoveredRsClass peak = new RecoveredRsClass();
   private final BooleanSupplier enabled;
   private final RecoveredRrClass network = new RecoveredRrClass();
   private Object connectionIdentity;
   private final BooleanSupplier chestSwapEnabled;
   private Vec3 anchor;
   private double eyeHeight;
   private final RecoveredRqClass equipment = new RecoveredRqClass();
   private float serverPitch;
   private final BooleanSupplier catchMoment;
   private float serverYaw;
   private Vec3 storedMotion = Vec3.ZERO;
   private Vec3 serverPosition;
   private final BooleanSupplier networkMode;

   public boolean pausingSwap() {
      return this.equipment.movementPaused();
   }

   private boolean valid() {
      return this.validFor(Minecraft.getInstance().player);
   }

   private void freeze(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      this.owner = var1;
      this.levelIdentity = var2.level;
      this.connectionIdentity = var2.getConnection();
      this.anchor = var1.position();
      this.eyeHeight = var1.getEyeHeight();
      this.storedMotion = var1.getDeltaMovement();
      this.serverPosition = null;
      this.serverYaw = var1.getYRot();
      this.serverPitch = var1.getXRot();
      this.frozen = true;
      if (this.networkMode.getAsBoolean() && var1.connection != null) {
         this.network.send(new ServerboundPlayerInputPacket(Input.EMPTY));
         if (RecoveredRiClass.sprinting(var1)) {
            this.network.send(new ServerboundPlayerCommandPacket(var1, Action.STOP_SPRINTING));
         }

         this.hold(var1);
      }

      if (this.catchMoment.getAsBoolean() && !this.networkMode.getAsBoolean()) {
         this.hold(var1);
      }

      if (this.chestSwapEnabled.getAsBoolean() && RecoveredRqClass.wearingElytra(var1)) {
         this.equipment.startChestSwap(var1, var2);
      }
   }

   private void hold(LocalPlayer var1) {
      if (var1 != null && this.anchor != null) {
         var1.setDeltaMovement(Vec3.ZERO);
         var1.setPos(this.anchor.x, this.anchor.y, this.anchor.z);
         var1.xo = this.anchor.x;
         var1.yo = this.anchor.y;
         var1.zo = this.anchor.z;
         var1.fallDistance = 0.0;
      }
   }

   public Vec3 move(LocalPlayer var1, Vec3 var2) {
      if (!this.frozen) {
         return var2;
      }

      if (!this.networkMode.getAsBoolean()) {
         return Vec3.ZERO;
      }

      if (!this.validFor(var1)) {
         return var2;
      }

      this.hold(var1);
      return Vec3.ZERO;
   }

   public Vec3 frozenPosition() {
      return this.anchor == null ? Vec3.ZERO : this.anchor;
   }

   public void disable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1 == null ? null : var1.player;
      boolean var3 = this.networkMode.getAsBoolean();
      this.equipment.stopPause(var1);
      if (var2 != null && var2 == this.owner) {
         if (this.frozen) {
            if (this.anchor != null && this.serverPosition != null) {
               var2.setPos(this.serverPosition.x, this.serverPosition.y, this.serverPosition.z);
               var2.setDeltaMovement(Vec3.ZERO);
            }

            if (var3 && this.validFor(var2) && var2.connection != null) {
               Vec3 var4 = this.serverPosition != null ? this.serverPosition : this.anchor;
               if (var4 != null) {
                  var2.setPos(var4.x, var4.y, var4.z);
                  var2.xo = var4.x;
                  var2.yo = var4.y;
                  var2.zo = var4.z;
               }

               var2.setDeltaMovement(this.storedMotion.x, 0.0, this.storedMotion.z);
               int var5 = var2.getDeltaMovement().y <= 0.0 && var1.level != null && !var1.level.noCollision(var2, var2.getBoundingBox().move(0.0, -0.05, 0.0))
                  ? 1
                  : 0;
               var2.setOnGround(var5 != 0);
               Input var6 = var2.input != null && var2.input.keyPresses != null ? var2.input.keyPresses : Input.EMPTY;
               this.network.send(new ServerboundPlayerInputPacket(var6));
               this.syncSprint(var2);
            } else if (!var3) {
               var2.setDeltaMovement(this.storedMotion);
            }
         }

         this.equipment.restoreOrClear(var1);
      } else {
         this.equipment.clear(var1);
      }

      this.clearState();
   }

   public RecoveredRtClass(BooleanSupplier var1, BooleanSupplier var2, BooleanSupplier var3, BooleanSupplier var4) {
      this.enabled = var1;
      this.networkMode = var2;
      this.catchMoment = var3;
      this.chestSwapEnabled = var4;
   }

   public void beforeCorrection(ClientboundPlayerPositionPacket var1) {
      if (this.enabled.getAsBoolean()) {
         if (this.catchMoment.getAsBoolean()) {
            this.rearm();
         } else if (this.frozen && this.networkMode.getAsBoolean() && this.valid()) {
            PositionMoveRotation var2 = new PositionMoveRotation(
               this.serverPosition == null ? this.anchor : this.serverPosition, this.storedMotion, this.serverYaw, this.serverPitch
            );
            PositionMoveRotation var3 = PositionMoveRotation.calculateAbsolute(var2, var1.change(), var1.relatives());
            this.serverPosition = var3.position();
            this.anchor = this.serverPosition;
         }
      }
   }

   public void worldChanged(Minecraft var1) {
      this.equipment.clear(var1);
   }

   public void enable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1 == null ? null : var1.player;
      this.equipment.prepare(var2, var1);
      this.owner = var2;
      this.levelIdentity = var1 == null ? null : var1.level;
      this.connectionIdentity = var1 == null ? null : var1.getConnection();
      this.frozen = false;
      this.anchor = null;
      this.storedMotion = Vec3.ZERO;
      this.serverPosition = null;
      this.peak.reset(var2 == null || var2.onGround(), var2 == null ? Double.NaN : var2.getY());
      if (!this.catchMoment.getAsBoolean() && var2 != null) {
         this.freeze(var2);
      }
   }

   public void postTick(LocalPlayer var1) {
      if (this.frozen && (this.networkMode.getAsBoolean() || this.catchMoment.getAsBoolean()) && this.validFor(var1)) {
         this.hold(var1);
      }
   }

   public boolean intercept(Packet<?> var1) {
      return this.network.intercept(var1, this.frozen && this.networkMode.getAsBoolean() && this.valid());
   }

   public void clientTickWhileDisabled(Minecraft var1) {
      if (!this.enabled.getAsBoolean() && this.equipment.restoring()) {
         this.equipment.tick(var1, false);
      }
   }

   public Vec3 cameraPosition() {
      return this.frozenPosition().add(0.0, this.eyeHeight, 0.0);
   }

   private void clearState() {
      this.frozen = false;
      this.peak.clear();
      this.anchor = null;
      this.eyeHeight = 0.0;
      this.storedMotion = Vec3.ZERO;
      this.serverPosition = null;
      this.owner = null;
      this.levelIdentity = null;
      this.connectionIdentity = null;
      this.serverYaw = 0.0F;
      this.serverPitch = 0.0F;
   }

   public boolean suppressVanillaPosition() {
      return !this.frozen ? false : !this.networkMode.getAsBoolean() || this.valid();
   }

   public void preTick(LocalPlayer var1) {
      if (var1 != null) {
         if (this.catchMoment.getAsBoolean()) {
            if (var1.onGround()) {
               this.rearm();
            } else if (!this.frozen && this.peak.reachedDescent(false, var1.getY())) {
               this.freeze(var1);
            }
         } else if (!this.frozen) {
            this.freeze(var1);
         }

         if (this.frozen && (this.networkMode.getAsBoolean() || this.catchMoment.getAsBoolean()) && this.validFor(var1)) {
            this.hold(var1);
         }

         this.equipment.tick(Minecraft.getInstance(), this.chestSwapEnabled.getAsBoolean());
      }
   }

   public void afterCorrection(LocalPlayer var1) {
      if (this.frozen && this.networkMode.getAsBoolean() && this.validFor(var1)) {
         this.hold(var1);
      }
   }

   private void rearm() {
      int var1 = this.frozen && this.networkMode.getAsBoolean() ? 1 : 0;
      this.frozen = false;
      this.anchor = null;
      this.serverPosition = null;
      this.storedMotion = Vec3.ZERO;
      this.peak.clear();
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var1 != 0 && var2 != null && var2 == this.owner && var2.connection != null) {
         this.network.send(new ServerboundPlayerInputPacket(var2.input == null ? Input.EMPTY : var2.input.keyPresses));
         this.syncSprint(var2);
      }
   }

   private void syncSprint(LocalPlayer var1) {
      if (RecoveredRiClass.sprinting(var1) != var1.isSprinting()) {
         this.network.send(new ServerboundPlayerCommandPacket(var1, var1.isSprinting() ? Action.START_SPRINTING : Action.STOP_SPRINTING));
      }
   }

   private boolean validFor(LocalPlayer var1) {
      Minecraft var2 = Minecraft.getInstance();
      return this.anchor != null && var1 != null && var1 == this.owner && var2.level == this.levelIdentity && var2.getConnection() == this.connectionIdentity;
   }

   public boolean frozen() {
      return this.frozen;
   }
}
