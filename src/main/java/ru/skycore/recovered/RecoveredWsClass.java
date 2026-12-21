package ru.skycore.recovered;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MovementInputEvent;
import ru.skycore.module.Module;
import ru.skycore.module.movement.NoWebModule;

public final class RecoveredWsClass {
   private static final int SETTLE_TICKS = 20;
   private static final boolean ENABLED = Boolean.getBoolean("skycore.localWebTest");
   private static final int WALK_TICKS = 160;
   private static boolean measuring;
   private static int corrections;

   public static void observeCorrection() {
      if (ENABLED && measuring) {
         corrections++;
      }
   }

   public static void install() {
      if (ENABLED) {
         if (Boolean.getBoolean("skycore.localWebVerticalTest")) {
            ClientTickEvents.START_CLIENT_TICK.register(new RecoveredWsClass.VerticalController()::tick);
         } else {
            RecoveredWsClass.Controller var0 = new RecoveredWsClass.Controller();
            ClientTickEvents.START_CLIENT_TICK.register(var0::tick);
            SkycoreClient.events().subscribe(MovementInputEvent.class, var1 -> {
               if (measuring && var1.keyPresses().sprint()) {
                  var0.sprintInputTicks++;
               }
            });
         }
      }
   }

   private RecoveredWsClass() {
   }

   public static final class Controller {
      private int lane;
      private int sprintInputTicks;
      private double startZ;
      private String caseId;
      private int ticks = -1;
      private int sprintTicks;
      private long startMs;

      public void tick(Minecraft var1) {
         if (var1.player != null
            && var1.level != null
            && var1.getCurrentServer() != null
            && "127.0.0.1:25579".equals(var1.getCurrentServer().ip)
            && this.lane < 2) {
            LocalPlayer var2 = var1.player;
            var1.options.pauseOnLostFocus = false;
            if (this.ticks == -1) {
               double var3 = this.lane == 0 ? 130.5 : 132.5;
               if (Math.abs(var2.getX() - var3) > 0.1
                  || Math.abs(var2.getZ() - 0.5) > 0.1
                  || Math.abs(var2.getY() - 65.0) > 0.1
                  || !var1.level.getBlockState(var2.blockPosition()).is(Blocks.COBWEB)) {
                  return;
               }

               Module.runSilently(() -> SkycoreClient.modules().getModules().forEach(var0 -> var0.setEnabled(false)));
               this.caseId = "web-" + System.currentTimeMillis() + (this.lane == 0 ? "-baseline" : "-modern");
               RecoveredTwClass.begin(this.caseId, "WebQA", 0.0F, 0.0F, this.lane);
               this.ticks = -21;
               RecoveredWsClass.corrections = 0;
               this.sprintTicks = 0;
               this.sprintInputTicks = 0;
            }

            if (this.ticks == 0) {
               var1.gui.setScreen(null);
               NoWebModule.INSTANCE.setEnabled(this.lane == 1);
               this.startZ = var2.getZ();
               this.startMs = System.currentTimeMillis();
               RecoveredWsClass.measuring = true;
            }

            var2.setYRot(0.0F);
            var2.setXRot(0.0F);
            var1.options.keyUp.setDown(this.ticks >= 0 && this.ticks < 160);
            var1.options.keyDown.setDown(false);
            var1.options.keyLeft.setDown(false);
            var1.options.keyRight.setDown(false);
            var1.options.keySprint.setDown(false);
            var1.options.keyJump.setDown(false);
            var1.options.keyShift.setDown(false);
            if (this.ticks > 0 && this.ticks <= 160 && var2.isSprinting()) {
               this.sprintTicks++;
            }

            if (this.ticks == 180) {
               RecoveredWsClass.measuring = false;
               NoWebModule.INSTANCE.setEnabled(false);
               String var6 = String.join(
                  "\t",
                  this.caseId,
                  Long.toString(this.startMs),
                  Long.toString(System.currentTimeMillis()),
                  Double.toString(this.startZ),
                  Double.toString(var2.getZ()),
                  Integer.toString(this.sprintTicks),
                  Integer.toString(RecoveredWsClass.corrections),
                  Integer.toString(RecoveredTwClass.flags(this.caseId)),
                  Integer.toString(this.sprintInputTicks)
               );

               try {
                  Files.writeString(RecoveredTwClass.root().resolve("web-client.tsv"), var6 + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
               } catch (IOException var5) {
                  throw new UncheckedIOException(var5);
               }

               this.ticks = -1;
               if (++this.lane == 2) {
                  var1.stop();
               }
            } else if (++this.ticks == -1) {
               this.ticks = 0;
            }
         }
      }

      private Controller() {
      }
   }

   public static final class VerticalController {
      private static final int LEG_TICKS = 80;
      private int tick = -20;
      private String caseId;
      private static final int PAUSE_TICKS = 20;

      private VerticalController() {
      }

      public void tick(Minecraft var1) {
         if (var1.player != null && var1.level != null && var1.getCurrentServer() != null && "127.0.0.1:25579".equals(var1.getCurrentServer().ip)) {
            LocalPlayer var2 = var1.player;
            var1.options.pauseOnLostFocus = false;
            if (this.caseId == null) {
               if (Math.abs(var2.getX() - 130.5) > 0.1
                  || Math.abs(var2.getZ() - 0.5) > 0.1
                  || Math.abs(var2.getY() - 65.0) > 0.1
                  || !var1.level.getBlockState(var2.blockPosition()).is(Blocks.COBWEB)) {
                  return;
               }

               Module.runSilently(() -> SkycoreClient.modules().getModules().forEach(var0 -> var0.setEnabled(false)));
               this.caseId = "web-vertical-" + System.currentTimeMillis();
               RecoveredTwClass.begin(this.caseId, "WebQA", 0.0F, 0.0F, 0.45);
            }

            short var3 = 200;
            if (this.tick <= var3) {
               if (this.tick == 0) {
                  var1.gui.setScreen(null);
                  RecoveredWsClass.corrections = 0;
                  RecoveredWsClass.measuring = true;
               }

               var1.options.keyUp.setDown(false);
               var1.options.keyDown.setDown(false);
               var1.options.keyLeft.setDown(false);
               var1.options.keyRight.setDown(false);
               var1.options.keySprint.setDown(false);
               var1.options.keyJump.setDown(this.tick >= 0 && this.tick < 80);
               var1.options.keyShift.setDown(this.tick >= 100 && this.tick < var3 - 20);
               if (this.tick >= 0) {
                  String var4 = String.join(
                     "\t",
                     this.caseId,
                     Long.toString(System.currentTimeMillis()),
                     Integer.toString(this.tick),
                     Double.toString(var2.getY()),
                     Integer.toString(RecoveredWsClass.corrections),
                     Boolean.toString(var1.options.keyJump.isDown()),
                     Boolean.toString(var1.options.keyShift.isDown())
                  );

                  try {
                     Files.writeString(
                        RecoveredTwClass.root().resolve("web-vertical-client.tsv"), var4 + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND
                     );
                  } catch (IOException var8) {
                     throw new UncheckedIOException(var8);
                  }
               }

               if (this.tick++ == var3) {
                  RecoveredWsClass.measuring = false;
                  Object var9 = null;
                  String var10001 = "[LocalWebVerticalTest] FINISH {} teleports={} flags={}";
                  Object[] var10002 = new Object[]{this.caseId, RecoveredWsClass.corrections, RecoveredTwClass.flags(this.caseId)};
                  var1.stop();
               }
            }
         }
      }
   }
}
