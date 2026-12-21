package ru.skycore.event;

import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public final class MovementInputEvent {
   private Vec2 moveVector;
   private final KeyboardInput keyboardInput;
   private Input keyPresses;

   public void clearMovement(boolean var1, boolean var2) {
      Input var3 = this.keyPresses;
      this.keyPresses = new Input(false, false, false, false, var1 && var3.jump(), var2 && var3.shift(), false);
      this.moveVector = Vec2.ZERO;
   }

   public void setSprint(boolean var1) {
      Input var2 = this.keyPresses;
      this.keyPresses = new Input(var2.forward(), var2.backward(), var2.left(), var2.right(), var2.jump(), var2.shift(), var1);
   }

   public void setJump(boolean var1) {
      Input var2 = this.keyPresses;
      this.keyPresses = new Input(var2.forward(), var2.backward(), var2.left(), var2.right(), var1, var2.shift(), var2.sprint());
   }

   public Input keyPresses() {
      return this.keyPresses;
   }

   public KeyboardInput keyboardInput() {
      return this.keyboardInput;
   }

   public void setShift(boolean var1) {
      Input var2 = this.keyPresses;
      this.keyPresses = new Input(var2.forward(), var2.backward(), var2.left(), var2.right(), var2.jump(), var1, var2.sprint());
   }

   public Vec2 moveVector() {
      return this.moveVector;
   }

   public MovementInputEvent(KeyboardInput var1, Input var2, Vec2 var3) {
      this.keyboardInput = var1;
      this.keyPresses = var2 == null ? Input.EMPTY : var2;
      this.moveVector = var3 == null ? Vec2.ZERO : var3;
   }

   public void setKeyPresses(Input var1) {
      this.keyPresses = var1 == null ? Input.EMPTY : var1;
   }

   public void setMoveVector(Vec2 var1) {
      this.moveVector = var1 == null ? Vec2.ZERO : var1;
   }
}
