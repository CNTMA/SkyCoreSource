package ru.skycore.module.movement;

import com.adl.nativeprotect.Native;
import com.adl.nativeprotect.NativeLoader;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ContainerClickEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.KeyMappingMixin_o;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredQwClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredSpClass;
import ru.skycore.setting.ModeSetting;
import ru.skycore.setting.NumberSetting;

public final class GuiMoveModule extends Module {
   private boolean wasMoving;
   private final Queue<GuiMoveModule.PendingContainerClick> pendingContainerClicks;
   private static final long HOLYWORLD_MOVE_DELAY_MS = 125L;
   private final NumberSetting stopSwapTicks;
   public final ModeSetting mode = this.add(new ModeSetting("Mode", "Vanilla", "Vanilla", "Reallyworld", "Funtime"));
   private static final long FUNTIME_MOVE_DELAY_MS = 100L;
   private static final long LONYGRIEF_FLUSH_DELAY_MS = 50L;
   private int containerClickPauseTicks;
   private static final long HOLYWORLD_INPUT_DELAY_MS = 222L;
   private final List<ServerboundContainerClickPacket> pendingPackets;
   private int pendingClickCounter;
   private int tickCounter;
   private boolean isStealing;
   public static final GuiMoveModule INSTANCE = new GuiMoveModule();
   private final ModeSetting swapMode = this.add(new ModeSetting("Swap Mode", "Rage", "Rage", "Legit"));
   private static final long LONYGRIEF_MOVE_DELAY_MS = 50L;
   private static final long LONYGRIEF_INPUT_DELAY_MS = 50L;
   private int delayCounter;
   private int extraClickCount;
   private long stealTimer;
   public boolean bypassInventorySwap;
   private boolean useDelay;
   public boolean slow;
   private boolean prevStealing;
   private final Queue<ServerboundContainerClickPacket> packetQueue;
   private boolean inventoryOpen;
   private final List<GuiMoveModule.PendingClick> pendingClicks;
   private static final long FUNTIME_INPUT_DELAY_MS = 190L;

   private void onInput(MovementInputEvent var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled() && var2.player != null) {
         int var3 = this.mode.is("Reallyworld") && this.pendingClickCounter > 0
               || this.mode.is("Funtime") && !this.hasStealTimerElapsed(190L)
               || this.mode.is("Holyworld") && this.delayCounter > 0 && !this.hasStealTimerElapsed(222L)
               || this.mode.is("SpookyTime") && this.prevStealing
               || this.mode.is("LonyGrief") && this.isStealing && !this.hasStealTimerElapsed(50L)
            ? 1
            : 0;
         if (this.containerClickPauseTicks > 0) {
            var3 = 1;
         }

         if (var3 != 0) {
            this.slow = true;
            Input var4 = var1.keyPresses();
            var1.setMoveVector(Vec2.ZERO);
            var1.setKeyPresses(new Input(false, false, false, false, false, false, var4.sprint()));
         } else {
            this.slow = false;
         }
      }
   }

   public boolean hasPendingInventoryActions() {
      return this.isEnabled()
         && (
            this.inventoryOpen
               || this.isStealing
               || this.useDelay
               || !this.pendingClicks.isEmpty()
               || !this.pendingPackets.isEmpty()
               || !this.packetQueue.isEmpty()
               || !this.pendingContainerClicks.isEmpty()
         );
   }

   private void discardStaleInventoryClose() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.isEnabled()
         && (this.isStealing || this.useDelay || !this.pendingClicks.isEmpty() || !this.pendingPackets.isEmpty())
         && !this.isPlayerInventoryContext(var1)) {
         this.isStealing = false;
         this.useDelay = false;
         this.pendingClickCounter = 0;
         this.delayCounter = 0;
         this.pendingClicks.clear();
         this.pendingPackets.clear();
      }
   }

   private void sendClosePacket(Minecraft var1) {
      if (this.isPlayerInventoryContext(var1)) {
         var1.player.connection.send(new ServerboundContainerClosePacket(var1.player.inventoryMenu.containerId));
      }
   }

   private void sendPendingClicks(Minecraft var1) {
      if (!this.isPlayerInventoryContext(var1)) {
         this.pendingClicks.clear();
      } else if (var1.player != null && var1.gameMode != null && !this.pendingClicks.isEmpty()) {
         this.inventoryOpen = true;

         try {
            for (GuiMoveModule.PendingClick var3 : this.pendingClicks) {
               this.restoreClickState(var3, var1.player.containerMenu);
               var1.gameMode.handleContainerInput(var3.containerId(), var3.slotId(), var3.button(), var3.containerInput(), var1.player);
            }
         } finally {
            this.pendingClicks.clear();
            this.inventoryOpen = false;
         }
      }
   }

   private void onWindowClick(ContainerClickEvent var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.isEnabled()
         && !this.bypassInventorySwap
         && this.isAnyModeActive()
         && !this.mode.is("SpookyTime")
         && !this.mode.is("LonyGrief")
         && !this.inventoryOpen
         && var2.player != null) {
         if (!(var2.gui.screen() instanceof AbstractContainerScreen)
            || var2.gui.screen() instanceof InventoryScreen
            || var1.getContainerId() != var2.player.containerMenu.containerId
            || !RecoveredSpClass.hasPlayerMovement() && this.containerClickPauseTicks <= 0) {
            if (var2.gui.screen() instanceof InventoryScreen && RecoveredSpClass.hasPlayerMovement()) {
               GuiMoveModule.PendingClick var3 = this.createPendingClick(var1, var2.player.containerMenu, var2.player);
               if (var3 != null) {
                  this.pendingClicks.add(var3);
                  var1.cancel();
               }
            }
         } else {
            this.pendingContainerClicks
               .add(new GuiMoveModule.PendingContainerClick(var1.getContainerId(), var1.getSlotId(), var1.getButton(), var1.getContainerInput()));
            this.containerClickPauseTicks = 2;
            var1.cancel();
         }
      }
   }

   @Native
   public boolean interceptInventoryClose() {
      Minecraft var1 = Minecraft.getInstance();
      if (!this.isEnabled() || !this.isAnyModeActive() || this.mode.is("SpookyTime")) {
         return false;
      }

      if (this.mode.is("LonyGrief")) {
         if (var1.gui.screen() instanceof InventoryScreen) {
            this.isStealing = true;
            this.resetStealTimer();
            return true;
         } else {
            return false;
         }
      } else {
         if (!(var1.gui.screen() instanceof InventoryScreen) || !RecoveredSpClass.hasPlayerMovement()) {
            return false;
         }

         if (this.pendingClicks.isEmpty()) {
            return true;
         }

         this.isStealing = true;
         if (this.mode.is("Funtime")) {
            this.resetStealTimer();
            return true;
         }

         if (this.mode.is("Holyworld")) {
            this.delayCounter = 2;
            this.useDelay = true;
         } else {
            this.pendingClickCounter = 3;
         }

         return true;
      }
   }

   public void prepareEmergencyInventorySwap() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.isEnabled() && !this.pendingClicks.isEmpty() && var1.player != null) {
         GuiMoveModule.PendingClick var2 = this.pendingClicks.get(0);
         if (var2.containerId() == var1.player.containerMenu.containerId) {
            this.restoreClickState(var2, var1.player.containerMenu);
            this.pendingClicks.clear();
            this.pendingClickCounter = 0;
            this.delayCounter = 0;
            this.useDelay = false;
            if (var1.gui.screen() instanceof InventoryScreen) {
               this.isStealing = false;
            }
         }
      }
   }

   public boolean usesLegitSwaps() {
      return this.swapMode.is("Legit");
   }

   public boolean isReallyworldMode() {
      return this.isEnabled() && this.mode.is("Reallyworld");
   }

   private boolean isHoldingItem() {
      Minecraft var1 = Minecraft.getInstance();
      return var1.gui.screen() instanceof AbstractContainerScreen
         && this.isMoving()
         && var1.player != null
         && !var1.player.containerMenu.getCarried().isEmpty();
   }

   private void setExtraClickCount(ContainerInput var1) {
      if (this.isEnabled() && this.mode.is("SpookyTime")) {
         this.extraClickCount = this.getClickPriority(var1 == null ? ContainerInput.PICKUP : var1) + 1;
      }
   }

   @Override
   public void onDisable() {
      this.flushPacketQueue();
      this.tickCounter = 1;
      this.pendingClicks.clear();
      this.pendingPackets.clear();
      this.pendingClickCounter = 0;
      this.delayCounter = 0;
      this.extraClickCount = 0;
      this.prevStealing = false;
      this.isStealing = false;
      this.useDelay = false;
      this.inventoryOpen = false;
      this.packetQueue.clear();
      this.slow = false;
      this.bypassInventorySwap = false;
      this.pendingContainerClicks.clear();
      this.containerClickPauseTicks = 0;
   }

   private void flushContainerClicks(Minecraft var1) {
      if (var1.gui.screen() instanceof AbstractContainerScreen && !(var1.gui.screen() instanceof InventoryScreen) && var1.gameMode != null) {
         this.bypassInventorySwap = true;

         try {
            while (!this.pendingContainerClicks.isEmpty()) {
               GuiMoveModule.PendingContainerClick var2 = this.pendingContainerClicks.poll();
               if (var2.containerId() == var1.player.containerMenu.containerId) {
                  var1.gameMode.handleContainerInput(var2.containerId(), var2.slotId(), var2.button(), var2.containerInput(), var1.player);
               }
            }
         } finally {
            this.bypassInventorySwap = false;
         }
      } else {
         this.pendingContainerClicks.clear();
      }
   }

   private boolean isMoving() {
      return RecoveredSpClass.hasPlayerMovement() || this.prevStealing;
   }

   private boolean isPlayerInventoryContext(Minecraft var1) {
      return var1.player != null && var1.player.containerMenu == var1.player.inventoryMenu
         ? !(var1.gui.screen() instanceof AbstractContainerScreen) || var1.gui.screen() instanceof InventoryScreen
         : false;
   }

   @Native
   private void onPacketSend(PacketEventBf var1) {
      if (this.isEnabled() && !this.bypassInventorySwap) {
         Minecraft var2 = Minecraft.getInstance();
         if (this.mode.is("LonyGrief")) {
            if (var1.getPacket() instanceof ServerboundContainerClickPacket var4 && var2.gui.screen() instanceof InventoryScreen && !this.inventoryOpen) {
               this.pendingPackets.add(var4);
               var1.cancel();
            }
         } else if (this.mode.is("SpookyTime")
            && var1.getPacket() instanceof ServerboundContainerClickPacket var3
            && !this.inventoryOpen
            && this.isMoving()
            && var3.slotNum() != -1) {
            this.setExtraClickCount(var3.containerInput());
            if (!this.prevStealing && this.enqueuePacket(var3)) {
               this.tickCounter = 0;
               var1.cancel();
            }
         }
      }
   }

   private boolean enqueuePacket(ServerboundContainerClickPacket var1) {
      return !this.packetQueue.contains(var1) && this.packetQueue.add(var1);
   }

   private void sendPendingPackets() {
      if (!this.isPlayerInventoryContext(Minecraft.getInstance())) {
         this.pendingPackets.clear();
      } else {
         for (ServerboundContainerClickPacket var2 : this.pendingPackets) {
            RecoveredRcClass.sendSilentPacket(var2);
         }
      }
   }

   @Native
   private void onPacketReceive(PacketEventBe var1) {
      if (this.isEnabled()
         && this.mode.is("SpookyTime")
         && var1.getPacket() instanceof ClientboundContainerClosePacket
         && Minecraft.getInstance().player != null
         && Minecraft.getInstance().player.containerMenu == Minecraft.getInstance().player.inventoryMenu) {
         var1.cancel();
      }
   }

   private int getClickPriority(ContainerInput var1) {
      return var1 == ContainerInput.PICKUP ? 1 : (this.extraClickCount > 1 ? 2 : 3);
   }

   public void runPriorityInventorySwap(Runnable var1) {
      if (var1 != null) {
         if (this.isEnabled() && !this.mode.is("Vanilla")) {
            boolean var2 = this.bypassInventorySwap;
            this.bypassInventorySwap = true;

            try {
               var1.run();
            } finally {
               this.bypassInventorySwap = var2;
            }
         } else {
            var1.run();
         }
      }
   }

   private void restoreClickState(GuiMoveModule.PendingClick var1, AbstractContainerMenu var2) {
      int var3 = Math.min(var2.slots.size(), var1.slots().size());

      for (int var4 = 0; var4 < var3; var4++) {
         ((Slot)var2.slots.get(var4)).set(var1.slots().get(var4).copy());
      }

      var2.setCarried(var1.carried().copy());
   }

   @Override
   public void onEnable() {
      this.flushPacketQueue();
      this.packetQueue.clear();
      this.pendingClicks.clear();
      this.tickCounter = 1;
   }

   private KeyMapping[] movementKeys(Minecraft var1) {
      return new KeyMapping[]{var1.options.keyUp, var1.options.keyDown, var1.options.keyLeft, var1.options.keyRight, var1.options.keyJump};
   }

   private void resetStealTimer() {
      this.stealTimer = System.currentTimeMillis();
   }

   private void updateKeyBindingState(KeyMapping[] var1) {
      for (KeyMapping var5 : var1) {
         var5.setDown(this.isPressed(var5));
      }
   }

   private void flushPacketQueue() {
      Minecraft var1 = Minecraft.getInstance();
      if (!this.packetQueue.isEmpty() && var1.player != null && var1.getConnection() != null) {
         while (!this.packetQueue.isEmpty()) {
            ServerboundContainerClickPacket var2 = this.packetQueue.poll();
            if (var2 != null && var2.containerId() == var1.player.containerMenu.containerId) {
               RecoveredRcClass.sendSilentPacket(var2);
            }
         }

         this.tickCounter = 0;
      }
   }

   public int stopSwapTicks() {
      return this.stopSwapTicks.get().intValue();
   }

   public boolean isBypassMode() {
      return this.mode.is("Reallyworld");
   }

   private void onUpdate() {
      this.discardStaleInventoryClose();
      if (this.isEnabled()) {
         Minecraft var1 = Minecraft.getInstance();
         if (var1.player != null && var1.getConnection() != null) {
            if (this.containerClickPauseTicks > 0) {
               this.containerClickPauseTicks--;
               if (this.containerClickPauseTicks == 0) {
                  this.flushContainerClicks(var1);
               }
            }

            if (this.pendingClickCounter > 0) {
               this.pendingClickCounter--;
            }

            if (this.delayCounter > 0) {
               this.delayCounter--;
            }

            if (this.mode.is("SpookyTime")) {
               if (this.wasMoving && this.prevStealing && this.extraClickCount > 0) {
                  this.flushPacketQueue();
               }

               this.wasMoving = this.prevStealing;
               if (this.isHoldingItem()) {
                  this.setExtraClickCount(null);
               } else if (this.extraClickCount > 0) {
                  this.extraClickCount--;
               }

               this.prevStealing = this.extraClickCount > 0;
               this.tickCounter++;
               if (this.prevStealing) {
                  this.tickCounter = 0;
               }
            }

            if ((!this.mode.is("Reallyworld") || this.pendingClickCounter <= 0)
               && (!this.mode.is("Funtime") || this.hasStealTimerElapsed(100L))
               && (!this.mode.is("Holyworld") || this.delayCounter <= 0 || this.hasStealTimerElapsed(125L))
               && (!this.mode.is("SpookyTime") || !this.prevStealing)
               && (!this.mode.is("LonyGrief") || !this.isStealing || this.hasStealTimerElapsed(50L))
               && !(var1.gui.screen() instanceof ChatScreen)
               && !(var1.gui.screen() instanceof AbstractSignEditScreen)) {
               if (!AirStuckModule.INSTANCE.isPausingSwap()) {
                  this.updateKeyBindingState(this.movementKeys(var1));
               }

               if (this.isStealing && this.mode.is("Reallyworld")) {
                  this.sendPendingClicks(var1);
                  this.sendClosePacket(var1);
                  this.isStealing = false;
               }

               if (this.isStealing && this.mode.is("Funtime")) {
                  var1.gui.setScreen(new InventoryScreen(var1.player));
                  this.sendPendingClicks(var1);
                  this.isStealing = false;
                  this.sendClosePacket(var1);
                  var1.gui.setScreen(null);
               }

               if (this.useDelay && this.mode.is("Holyworld") && this.delayCounter == 0) {
                  this.sendPendingClicks(var1);
                  this.sendClosePacket(var1);
                  this.useDelay = false;
                  this.isStealing = false;
               }

               if (this.isStealing && this.mode.is("LonyGrief") && this.hasStealTimerElapsed(50L)) {
                  this.sendPendingPackets();
                  this.sendClosePacket(var1);
                  this.pendingPackets.clear();
                  this.isStealing = false;
                  if (var1.gui.screen() instanceof InventoryScreen) {
                     var1.gui.setScreen(null);
                  }
               }
            }
         }
      }
   }

   private boolean isPressed(KeyMapping var1) {
      int var2 = ((KeyMappingMixin_o)var1).skycore$getKey().getValue();
      return var2 >= 0 && RecoveredQwClass.isDown(var2);
   }

   private boolean isAnyModeActive() {
      return this.mode.is("Reallyworld") || this.mode.is("Funtime") || this.mode.is("Holyworld") || this.mode.is("SpookyTime") || this.mode.is("LonyGrief");
   }

   private GuiMoveModule() {
      super("Gui Move", "Allows movement while a GUI is open", Category.MOVEMENT);
      this.stopSwapTicks = this.add(new NumberSetting("Stop ticks", 4.0, 0.0, 20.0, 1.0));
      this.packetQueue = new LinkedList<>();
      this.pendingClicks = new ArrayList<>();
      this.pendingPackets = new ArrayList<>();
      this.pendingContainerClicks = new LinkedList<>();
      this.stealTimer = System.currentTimeMillis();
      this.stopSwapTicks.visibleWhen(this::usesLegitSwaps);
      SkycoreClient.events().subscribe(ContainerClickEvent.class, this::onWindowClick);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacketSend);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacketReceive);
      SkycoreClient.events().subscribe(MovementInputEvent.class, this::onInput);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.onUpdate());
   }

   private GuiMoveModule.PendingClick createPendingClick(ContainerClickEvent var1, AbstractContainerMenu var2, Player var3) {
      if (var1.getContainerId() != var2.containerId) {
         return null;
      }

      ArrayList var4 = new ArrayList(var2.slots.size());

      for (Slot var6 : var2.slots) {
         var4.add(var6.getItem().copy());
      }

      ItemStack var10 = var2.getCarried().copy();
      var2.clicked(var1.getSlotId(), var1.getButton(), var1.getContainerInput(), var3);
      return new GuiMoveModule.PendingClick(var1.getContainerId(), var1.getSlotId(), var1.getButton(), var1.getContainerInput(), var4, var10);
   }

   private boolean hasStealTimerElapsed(long var1) {
      return System.currentTimeMillis() - this.stealTimer > var1;
   }

   private static int __adl_guard_429d076ade4dcdf9() {
      return 1495576875;
   }

   static {
      NativeLoader.ensureNativeClassInitialized("nativo4ka", "ru/skycore/module/movement/GuiMoveModule", GuiMoveModule.class);
   }

   public record PendingClick(int containerId, int slotId, int button, ContainerInput containerInput, List<ItemStack> slots, ItemStack carried) {
      public PendingClick {
      }
   }

   public record PendingContainerClick(int containerId, int slotId, int button, ContainerInput containerInput) {
      public PendingContainerClick {
      }
   }
}
