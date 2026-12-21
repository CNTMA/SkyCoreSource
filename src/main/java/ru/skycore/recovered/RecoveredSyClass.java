package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import ru.skycore.event.MovementInputEvent;

public final class RecoveredSyClass {
   private boolean active;
   private boolean sawIdleInput;

   public RecoveredSyClass() {
   }

   public void begin() {
      if (!this.active) {
         this.active = true;
         this.sawIdleInput = false;
         this.keepStopped();
      }
   }

   public void cancel() {
      this.active = false;
      this.sawIdleInput = false;
   }

   public void onInput(MovementInputEvent var1) {
      if (this.active && RecoveredXsClass.needsSkycoreActionStop()) {
         var1.setMoveVector(Vec2.ZERO);
         var1.setKeyPresses(Input.EMPTY);
         this.sawIdleInput = true;
         this.keepStopped();
      }
   }

   public boolean readyAtTickEnd() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.active && !RecoveredXsClass.needsSkycoreActionStop()) {
         return true;
      } else if (this.active && this.sawIdleInput && var1.player != null && var1.player.input != null) {
         Input var2 = var1.player.input.keyPresses;
         return var2 != null
            && !var1.player.isSprinting()
            && !var2.forward()
            && !var2.backward()
            && !var2.left()
            && !var2.right()
            && !var2.jump()
            && !var2.shift()
            && !var2.sprint();
      } else {
         return false;
      }
   }

   public void keepStopped() {
      if (this.active && RecoveredXsClass.needsSkycoreActionStop()) {
         RecoveredSnClass.stop = true;
         RecoveredSnClass.stopTicks = Math.max(RecoveredSnClass.stopTicks, 1);
      }
   }
}
