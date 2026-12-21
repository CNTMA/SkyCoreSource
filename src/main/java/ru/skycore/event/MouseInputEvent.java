package ru.skycore.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseButtonInfo;

public record MouseInputEvent(Minecraft client, MouseButtonInfo button, int action) {
   public MouseInputEvent {
   }

   public boolean pressed() {
      return this.action == 1;
   }

   public boolean released() {
      return this.action == 0;
   }
}
