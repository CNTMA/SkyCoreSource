package ru.skycore.recovered;

import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Module;
import ru.skycore.module.movement.PhaseProbeModule;

public final class RecoveredWqClass {
   private RecoveredWqClass() {
   }

   public static void install() {
      if (Boolean.getBoolean("skycore.localPhaseTest")) {
         RecoveredWqClass.Controller var0 = new RecoveredWqClass.Controller();
         ClientTickEvents.START_CLIENT_TICK.register(var0::tick);
      }
   }

   public static final class Controller {
      public String id;
      public int warmup;
      public int ticks = -1;
      public int settled;
      public boolean initialized;

      private Controller() {
      }

      public void tick(Minecraft var1) {
         if (var1.player != null && var1.getCurrentServer() != null && "127.0.0.1:25579".equals(var1.getCurrentServer().ip)) {
            LocalPlayer var2 = var1.player;
            var1.options.pauseOnLostFocus = false;
            if (!this.initialized) {
               Module.runSilently(() -> SkycoreClient.modules().getModules().forEach(var0 -> var0.setEnabled(false)));
               this.initialized = true;
            }

            if (this.warmup++ >= 40) {
               if (this.ticks < 0) {
                  boolean var3 = Boolean.getBoolean("skycore.phaseEmbedded");
                  if (!var2.onGround() && !var3
                     || Math.abs(var2.getX() - 130.5) > 0.05
                     || Math.abs(var2.getY() - 65.0) > 0.05
                     || Math.abs(var2.getZ() - Double.parseDouble(System.getProperty("skycore.phaseStart", "2.7"))) > 0.002) {
                     return;
                  }

                  this.ticks = 0;
                  this.id = "phase-" + System.currentTimeMillis();
                  double var4 = Double.parseDouble(System.getProperty("skycore.phaseStep", "0.0005"));
                  RecoveredTwClass.begin(this.id, "PhaseQA", 0.0F, 0.0F, var4);
                  PhaseProbeModule.INSTANCE.configureProbe(var4);
                  if (Boolean.getBoolean("skycore.phaseInsideMode")) {
                     PhaseProbeModule.INSTANCE.configureInsideTest();
                  }

                  if (var3) {
                     var2.setOnGround(true);
                     var2.setDeltaMovement(Vec3.ZERO);
                  }

                  PhaseProbeModule.INSTANCE.setEnabled(true);
               }

               var2.setYRot(0.0F);
               var2.setXRot(0.0F);
               int var8 = Integer.getInteger("skycore.phaseTicks", 430);
               var1.options.keyUp.setDown(this.ticks < var8 && (PhaseProbeModule.INSTANCE.isEnabled() || PhaseProbeModule.INSTANCE.handedOff()));
               var1.options.keyDown.setDown(false);
               var1.options.keyLeft.setDown(false);
               var1.options.keyRight.setDown(false);
               var1.options.keyJump.setDown(false);
               var1.options.keySprint.setDown(false);
               if (this.ticks % 10 == 0 || !PhaseProbeModule.INSTANCE.isEnabled()) {
                  String var9 = System.currentTimeMillis()
                     + "\t"
                     + this.id
                     + "\t"
                     + this.ticks
                     + "\t"
                     + var2.getX()
                     + "\t"
                     + var2.getY()
                     + "\t"
                     + var2.getZ()
                     + "\t"
                     + PhaseProbeModule.INSTANCE.isEnabled()
                     + "\t"
                     + PhaseProbeModule.INSTANCE.corrections()
                     + "\t"
                     + PhaseProbeModule.INSTANCE.packets()
                     + "\n";

                  try {
                     Files.writeString(RecoveredTwClass.root().resolve("phase-client.tsv"), var9, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                  } catch (Exception var7) {
                     throw new IllegalStateException(var7);
                  }

                  Object var10 = null;
                  String var10001 = "[LocalPhaseTest] {}";
                  var9.trim();
               }

               if (!PhaseProbeModule.INSTANCE.isEnabled()) {
                  this.settled++;
               }

               if (this.ticks >= var8 + 10 || !PhaseProbeModule.INSTANCE.isEnabled() && this.ticks > 20 && this.settled >= 40) {
                  var1.options.keyUp.setDown(false);
                  PhaseProbeModule.INSTANCE.setEnabled(false);
                  Object var11 = null;
                  String var12 = "[LocalPhaseTest] FINISH {} flags={}";
                  Integer.valueOf(RecoveredTwClass.flags(this.id));
                  var1.stop();
               }

               this.ticks++;
            }
         }
      }
   }
}
