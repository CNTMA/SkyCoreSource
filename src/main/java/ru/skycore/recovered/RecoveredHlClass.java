package ru.skycore.recovered;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.event.PlayerEventBj;

public final class RecoveredHlClass {
   public static final RecoveredHlClass INSTANCE = new RecoveredHlClass();
   private static final int CHARGE_PADDING = 2;
   private UUID targetId;
   private RecoveredHlClass.State state = RecoveredHlClass.State.IDLE;
   private static final int ROLLBACK_PAUSE_TICKS = 30;
   private static final double STEP = 9.5;
   private static final int VERIFY_TICKS = 600;
   private int chargeTicks;
   private ClientLevel targetLevel;
   private int rollbackPauseTicks;
   private Vec3 fixedDestination;
   private int retries;
   private int verifyTicks;
   private static final int MAX_RETRIES = 3;
   private Vec3 serverPosition;
   private ClientPacketListener targetConnection;

   private boolean start(String var1, Vec3 var2, UUID var3) {
      Minecraft var4 = Minecraft.getInstance();
      LocalPlayer var5 = var4.player;
      if (var5 == null || var5.connection == null || var4.level == null || var1 == null || !RecoveredWkClass.validPosition(var2)) {
         return false;
      }

      if (!var5.getAbilities().mayfly && !var5.isCreative()) {
         return false;
      }

      if (!var5.getAbilities().flying) {
         var5.getAbilities().flying = true;
         var5.onUpdateAbilities();
      }

      this.targetId = var3;
      this.fixedDestination = var3 == null ? var2 : null;
      this.targetLevel = var4.level;
      this.targetConnection = var5.connection;
      this.serverPosition = var5.position();
      this.retries = 0;
      this.prepareCharge(var2);
      return true;
   }

   private void onReceive(PacketEventBe var1) {
      if (this.hasCurrentSession() && this.state != RecoveredHlClass.State.IDLE && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null) {
            this.serverPosition = var2.position();
         }

         this.rollbackPauseTicks = 30;
         this.state = RecoveredHlClass.State.ROLLBACK_PAUSE;
      }
   }

   private void prepareCharge(Vec3 var1) {
      this.chargeTicks = packetsFor(var1.distanceTo(this.serverPosition)) + 2;
      this.verifyTicks = 0;
      this.rollbackPauseTicks = 0;
      this.state = RecoveredHlClass.State.CHARGING;
   }

   private void chargedClip(Vec3 var1) {
      int var2 = packetsFor(var1.distanceTo(this.serverPosition));

      for (int var3 = 1; var3 < var2; var3++) {
         double var4 = (var3 & 1) == 0 ? -0.04 : 0.04;
         send(this.serverPosition.add(var4, 0.0, 0.0));
      }

      send(var1);
   }

   private static void send(Vec3 var0) {
      RecoveredRcClass.sendSilentPacket(new Pos(var0.x, var0.y, var0.z, false, false));
      RecoveredRcClass.sendSilentPacket(ServerboundClientTickEndPacket.INSTANCE);
   }

   private Player findTarget(LocalPlayer var1) {
      return var1 != null && var1.level() != null && this.targetId != null
         ? var1.level().players().stream().filter(var1x -> var1x.getUUID().equals(this.targetId)).findFirst().orElse(null)
         : null;
   }

   private boolean hasCurrentSession() {
      if (this.state == RecoveredHlClass.State.IDLE) {
         return false;
      }

      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == this.targetLevel && var1.getConnection() == this.targetConnection) {
         return true;
      }

      this.clear();
      return false;
   }

   private static int packetsFor(double var0) {
      return Math.max(1, (int)Math.ceil(var0 / 9.5));
   }

   private void onTick(PlayerEventBj var1) {
      if (this.state != RecoveredHlClass.State.IDLE) {
         LocalPlayer var2 = var1.player();
         if (var2 == null || var2.level() != this.targetLevel || var2.connection != this.targetConnection) {
            this.clear();
         } else if (!var2.getAbilities().mayfly && !var2.isCreative()) {
            this.clear();
         } else {
            Player var3 = this.findTarget(var2);
            Vec3 var4 = var3 == null ? this.fixedDestination : var3.position();
            if (var4 == null) {
               this.clear();
            } else {
               var2.setDeltaMovement(Vec3.ZERO);
               var2.fallDistance = 0.0;
               if (this.state == RecoveredHlClass.State.ROLLBACK_PAUSE) {
                  this.serverPosition = var2.position();
                  if (--this.rollbackPauseTicks <= 0) {
                     if (++this.retries > 3) {
                        this.clear();
                     } else {
                        this.prepareCharge(var4);
                     }
                  }
               } else if (this.state == RecoveredHlClass.State.CHARGING) {
                  var2.setPos(this.serverPosition);
                  if (this.chargeTicks-- <= 0) {
                     this.chargedClip(var4);
                     this.serverPosition = var4;
                     var2.setPos(var4);
                     this.verifyTicks = 600;
                     this.state = RecoveredHlClass.State.VERIFYING;
                  }
               } else {
                  var2.setPos(this.serverPosition);
                  if (--this.verifyTicks <= 0) {
                     this.clear();
                  }
               }
            }
         }
      }
   }

   public boolean start(String var1, Vec3 var2) {
      return this.start(var1, var2, null);
   }

   public boolean start(Player var1) {
      return this.start(var1 == null ? null : var1.getGameProfile().name(), var1 == null ? null : var1.position(), var1 == null ? null : var1.getUUID());
   }

   private void onSend(PacketEventBf var1) {
      if (this.hasCurrentSession()
         && (this.state == RecoveredHlClass.State.CHARGING || this.state == RecoveredHlClass.State.ROLLBACK_PAUSE)
         && (var1.getPacket() instanceof ServerboundMovePlayerPacket || var1.getPacket() instanceof ServerboundClientTickEndPacket)) {
         var1.cancel();
      }
   }

   private RecoveredHlClass() {
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onTick);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onReceive);
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onSend);
   }

   private void clear() {
      this.targetId = null;
      this.fixedDestination = null;
      this.targetLevel = null;
      this.targetConnection = null;
      this.serverPosition = null;
      this.chargeTicks = 0;
      this.verifyTicks = 0;
      this.rollbackPauseTicks = 0;
      this.retries = 0;
      this.state = RecoveredHlClass.State.IDLE;
   }

   public void cancel() {
      this.clear();
   }

   public enum State {
      VERIFYING,
      ROLLBACK_PAUSE,
      IDLE,
      CHARGING;

      State() {
      }
   }
}
