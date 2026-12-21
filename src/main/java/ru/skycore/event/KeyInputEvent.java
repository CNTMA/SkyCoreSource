package ru.skycore.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

public record KeyInputEvent(Minecraft client, KeyEvent key, int action) {
   public KeyInputEvent {
   }

   public boolean pressed() {
      return this.action == 1;
   }

   public boolean released() {
      return this.action == 0;
   }

   public boolean repeated() {
      return this.action == 2;
   }
}
