package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class PhaseProbeModule extends Module {
   private int corrections;
   private Object level;
   private Vec3 position;
   private final ModeSetting mode = this.add(new ModeSetting("Режим", "Probe", "Inside", "Probe"));
   public static final PhaseProbeModule INSTANCE = new PhaseProbeModule();
   private Object connection;
   private float pitch;
   private float yaw;
   private final DoubleSetting step = this.add(new DoubleSetting("Шаг", 5.0E-4, 1.0E-4, 0.2, 1.0E-4));
   private boolean awaitingTeleport;
   private int packets;

   private boolean ready() {
      Minecraft var1 = Minecraft.getInstance();
      return !this.awaitingTeleport && this.position != null && var1.player != null && var1.level == this.level && var1.getConnection() == this.connection;
   }

   private void clearSession() {
      this.position = null;
      this.level = null;
      this.connection = null;
   }

   private PhaseProbeModule() {
      super("Phase Probe", "Локальная проверка столкновений; обход не подтверждён", Category.MOVEMENT);
      this.step.visibleWhen(() -> this.mode.is("Probe"));
      SkycoreClient.events().subscribe(PacketEventBf.class, this::send);
      SkycoreClient.events().subscribe(MovementInputEvent.class, var1 -> {
         if (this.isEnabled() && this.ready()) {
            var1.setKeyPresses(Input.EMPTY);
         }
      });
      SkycoreClient.events().subscribe(PacketEventBe.class, var1 -> {
         if (this.isEnabled() && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
            this.awaitingTeleport = false;
            this.clearSession();
         }
      });
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         this.awaitingTeleport = false;
         this.clearSession();
      });
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> {
         if (this.isEnabled() && !this.awaitingTeleport && !this.ready()) {
            this.clearSession();
            this.captureSession();
         }
      });
   }

   public boolean handedOff() {
      return false;
   }

   private void send(PacketEventBf var1) {
      if (this.isEnabled() && !var1.isCancelled() && this.ready()) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.player == null || var2.level != this.level || var2.getConnection() != this.connection) {
            this.clearSession();
         } else if (var1.getPacket() instanceof ServerboundMovePlayerPacket) {
            var1.cancel();
         } else if (var1.getPacket() instanceof ServerboundClientTickEndPacket) {
            Vec3 var3 = this.position;
            if (var2.options.keyUp.isDown()) {
               double var4 = Math.toRadians(var2.player.getYRot());
               double var6 = this.mode.is("Inside") ? 9.0E-4 : this.step.get();
               var3 = this.position.add(-Math.sin(var4) * var6, 0.0, Math.cos(var4) * var6);
            }

            AABB var11 = new AABB(var3.x - 0.29, var3.y - 0.01, var3.z - 0.29, var3.x + 0.29, var3.y, var3.z + 0.29);
            int var5 = !var2.level.noCollision(var2.player, var11) ? 1 : 0;
            if (var5 == 0) {
               this.clearSession();
               return;
            }

            this.position = var3;
            var2.player.setPos(this.position.x, this.position.y, this.position.z);
            var2.player.setDeltaMovement(Vec3.ZERO);
            var2.player.setOnGround(var5 != 0);
            float var12 = var2.player.getYRot();
            float var7 = var2.player.getXRot();
            if (var12 == this.yaw && var7 == this.pitch) {
               RecoveredRcClass.sendSilentPacket(new Pos(this.position.x, this.position.y, this.position.z, var5 != 0, var2.player.horizontalCollision));
            } else {
               RecoveredRcClass.sendSilentPacket(
                  new PosRot(this.position.x, this.position.y, this.position.z, var12, var7, var5 != 0, var2.player.horizontalCollision)
               );
            }

            this.yaw = var12;
            this.pitch = var7;
            this.packets++;
         }
      }
   }

   public void configureInsideTest() {
      this.mode.set("Inside");
   }

   private void captureSession() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null
         && var1.level != null
         && var1.getConnection() != null
         && var1.player.onGround()
         && (!this.mode.is("Inside") || !var1.level.noCollision(var1.player, var1.player.getBoundingBox()))) {
         this.position = var1.player.position();
         this.level = var1.level;
         this.connection = var1.getConnection();
         this.yaw = var1.player.getYRot();
         this.pitch = var1.player.getXRot();
      }
   }

   public int corrections() {
      return this.corrections;
   }

   @Override
   public void onDisable() {
      this.awaitingTeleport = false;
      this.clearSession();
   }

   public void configureProbe(double var1) {
      this.mode.set("Probe");
      this.step.set(var1);
   }

   @Override
   public void onEnable() {
      this.awaitingTeleport = false;
      this.corrections = 0;
      this.packets = 0;
      this.clearSession();
      this.captureSession();
   }

   public void beforeServerTeleport() {
      if (this.isEnabled()) {
         this.corrections++;
         this.awaitingTeleport = true;
         this.clearSession();
      }
   }

   public int packets() {
      return this.packets;
   }
}
