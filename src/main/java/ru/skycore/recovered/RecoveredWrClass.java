package ru.skycore.recovered;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.movement.SpeedHVHModule;

public final class RecoveredWrClass {
   public static void install() {
      if (Boolean.getBoolean("skycore.localSpeedTest")) {
         RecoveredWrClass.Controller var0 = new RecoveredWrClass.Controller();
         ClientTickEvents.START_CLIENT_TICK.register(var0::start);
         ClientTickEvents.END_CLIENT_TICK.register(var0::end);
      }
   }

   private RecoveredWrClass() {
   }

   public static final class Controller {
      private String phaseId;
      private Vec3 start;
      private long time;
      private final String run;
      private int tick = -1;

      public void end(Minecraft var1) {
         if (this.tick >= 0 && this.tick <= 240 && var1.player != null) {
            if (this.tick % 20 == 0) {
               Object var10000 = null;
               String var10001 = "[LocalSpeedTest] tick={} x={} z={} localVelocityBps={} corrections={} orderPackets={}";
               Object[] var10000x = new Object[]{
                  this.tick,
                  var1.player.getX(),
                  var1.player.getZ(),
                  var1.player.getDeltaMovement().horizontalDistance() * 20.0,
                  SpeedHVHModule.INSTANCE.getTestCorrections(),
                  SpeedHVHModule.INSTANCE.getTestOrderPackets()
               };
            }

            if (this.tick == 240) {
               this.report(var1, "Test, PacketOrderO probe");
               SpeedHVHModule.INSTANCE.setEnabled(false);
               var1.options.keyUp.setDown(false);
               var1.options.keySprint.setDown(false);
               this.tick = 241;
               RecoveredTwClass.begin("idle", "", 0.0F, 0.0F, 0.0);
            }
         }
      }

      public void report(Minecraft var1, String var2) {
         double var3 = var1.player.position().subtract(this.start).horizontalDistance();
         Object var10000 = null;
         String var10001 = "[LocalSpeedTest] RESULT phase={} netDistance={} netBps={} corrections={} orderPackets={} flags={} case={}";
         Object[] var10002 = new Object[]{
            var2,
            var3,
            var3 / ((System.nanoTime() - this.time) / 1.0E9),
            SpeedHVHModule.INSTANCE.getTestCorrections(),
            SpeedHVHModule.INSTANCE.getTestOrderPackets(),
            RecoveredTwClass.flags(this.phaseId),
            this.phaseId
         };
      }

      private Controller() {
         this.run = "speed-" + System.currentTimeMillis();
      }

      public void start(Minecraft var1) {
         LocalPlayer var2 = var1.player;
         ServerData var3 = var1.getCurrentServer();
         if (var2 != null && var3 != null && "127.0.0.1:25579".equals(var3.ip)) {
            int var4 = var2.onGround() && Math.abs(var2.getY() - 65.0) < 0.2 && Math.abs(var2.getX() - 130.5) < 2.0 && Math.abs(var2.getZ() - 0.5) < 2.0
               ? 1
               : 0;
            if (this.tick >= 240) {
               if (var4 == 0) {
                  return;
               }

               this.tick = -1;
            }

            if (this.tick < 0) {
               if (var4 == 0) {
                  return;
               }

               SpeedHVHModule.INSTANCE.setEnabled(false);
               this.start = var2.position();
               this.time = System.nanoTime();
               this.tick = 0;
               this.phaseId = this.run + "-normal";
               RecoveredTwClass.begin(this.phaseId, "SpeedQA", 0.0F, 0.0F, 0.0);
            }

            if (this.tick == 40 || this.tick == 140) {
               this.report(var1, this.tick == 40 ? "normal sprint" : "Test, normal order");
               SpeedHVHModule.INSTANCE.setEnabled(false);
               SpeedHVHModule.INSTANCE.configureLocalTest(this.tick == 140);
               SpeedHVHModule.INSTANCE.setEnabled(true);
               this.start = var2.position();
               this.time = System.nanoTime();
               this.phaseId = this.run + (this.tick == 140 ? "-packet" : "-plain");
               RecoveredTwClass.begin(this.phaseId, "SpeedQA", 0.0F, 0.0F, 15.0);
            }

            var1.options.keyUp.setDown(true);
            var1.options.keySprint.setDown(true);
            this.tick++;
         }
      }
   }
}
