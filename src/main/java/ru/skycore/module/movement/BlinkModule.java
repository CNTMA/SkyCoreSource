package ru.skycore.module.movement;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.DoubleSetting;

public final class BlinkModule extends Module {
   private Vec3 releasePosition;
   private int heldTicks;
   private boolean releasing;
   private final DoubleSetting maxSeconds = this.add(new DoubleSetting("Макс. время", 4.0, 1.0, 6.0, 0.25));
   private boolean discardOnDisable;
   private final Queue<Packet<?>> delayedMovement = new ConcurrentLinkedQueue<>();
   public static final BlinkModule INSTANCE = new BlinkModule();
   private boolean rejectingEnable;

   private BlinkModule() {
      super("Blink", "Замораживает серверную позицию и безопасно воспроизводит пройденный путь", Category.MOVEMENT);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onPacketSend);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacketReceive);
      SkycoreClient.events().subscribe(ClientTickEvent.class, this::onClientTick);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.discard());
   }

   @Override
   public void onEnable() {
      if (this.releasing) {
         this.rejectingEnable = true;
         RecoveredQqClass.displayError(RecoveredUuClass.text("Blink ещё отправляет прошлый маршрут"));
         this.setEnabled(false);
         this.rejectingEnable = false;
      } else {
         this.delayedMovement.clear();
         this.heldTicks = 0;
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 == null || var1.connection == null) {
            this.setEnabled(false);
         }
      }
   }

   private void onPacketSend(PacketEventBf var1) {
      if (this.isEnabled() || this.releasing) {
         Packet var2 = var1.getPacket();
         if (var2 instanceof ServerboundMovePlayerPacket) {
            if (this.isEnabled()) {
               this.delayedMovement.add(var2);
            }

            var1.cancel();
         } else if (this.isEnabled() && var2 instanceof ServerboundClientTickEndPacket) {
            this.heldTicks++;
            if (this.heldTicks >= Math.round(this.maxSeconds.get() * 20.0)) {
               this.setEnabled(false);
            }
         }
      }
   }

   private void onClientTick(ClientTickEvent var1) {
      if (this.releasing) {
         LocalPlayer var2 = var1.client().player;
         if (var1.client().getConnection() != null && var2 != null) {
            if (this.releasePosition != null) {
               var2.setPos(this.releasePosition.x, this.releasePosition.y, this.releasePosition.z);
               var2.setDeltaMovement(Vec3.ZERO);
            }

            Packet var3 = this.delayedMovement.poll();
            if (var3 != null) {
               RecoveredRcClass.sendSilentPacket(var3);
            }

            if (this.delayedMovement.isEmpty()) {
               this.releasing = false;
               this.releasePosition = null;
               this.heldTicks = 0;
            }
         } else {
            this.discard();
         }
      }
   }

   public int queuedPackets() {
      return this.delayedMovement.size();
   }

   private void onPacketReceive(PacketEventBe var1) {
      if ((this.isEnabled() || this.releasing) && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.discardOnDisable = true;
         this.delayedMovement.clear();
         this.releasing = false;
         if (this.isEnabled()) {
            this.setEnabled(false);
         }

         this.discardOnDisable = false;
      }
   }

   public boolean isReleasing() {
      return this.releasing;
   }

   @Override
   public void onDisable() {
      if (!this.rejectingEnable) {
         if (this.discardOnDisable) {
            this.delayedMovement.clear();
            this.releasing = false;
            this.releasePosition = null;
         } else {
            this.releasing = !this.delayedMovement.isEmpty();
            LocalPlayer var1 = Minecraft.getInstance().player;
            this.releasePosition = this.releasing && var1 != null ? var1.position() : null;
            this.heldTicks = 0;
         }
      }
   }

   private void discard() {
      this.discardOnDisable = true;
      this.delayedMovement.clear();
      this.releasing = false;
      this.releasePosition = null;
      this.heldTicks = 0;
      if (this.isEnabled()) {
         this.setEnabled(false);
      }

      this.discardOnDisable = false;
   }
}
