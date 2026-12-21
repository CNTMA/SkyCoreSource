package ru.skycore.event;

import net.minecraft.client.Minecraft;

public record ClientTickEvent(Minecraft client) {
   public ClientTickEvent {
   }
}
