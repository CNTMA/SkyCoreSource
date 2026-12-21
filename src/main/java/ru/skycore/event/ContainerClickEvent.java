package ru.skycore.event;

import net.minecraft.world.inventory.ContainerInput;

public final class ContainerClickEvent {
   private final int slotId;
   private boolean cancelled;
   private final int button;
   private final ContainerInput containerInput;
   private final int containerId;

   public ContainerInput getContainerInput() {
      return this.containerInput;
   }

   public int getButton() {
      return this.button;
   }

   public int getSlotId() {
      return this.slotId;
   }

   public int getContainerId() {
      return this.containerId;
   }

   public void cancel() {
      this.cancelled = true;
   }

   public ContainerClickEvent(int var1, int var2, int var3, ContainerInput var4) {
      this.containerId = var1;
      this.slotId = var2;
      this.button = var3;
      this.containerInput = var4;
   }

   public boolean isCancelled() {
      return this.cancelled;
   }
}
