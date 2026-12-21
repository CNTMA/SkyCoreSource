package ru.skycore.event;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;

public record RenderFrameEvent(Minecraft client, DeltaTracker deltaTracker) {
   public RenderFrameEvent {
   }
}
