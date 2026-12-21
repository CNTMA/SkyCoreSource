package ru.skycore.recovered;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.movement.SuperFireworkModule;

public final class RecoveredTuClass {
   public static void install() {
      if (Boolean.getBoolean("skycore.localBoosterTest")) {
         ClientTickEvents.START_CLIENT_TICK.register(new RecoveredTuClass.Controller()::tick);
      }
   }

   private RecoveredTuClass() {
   }

   public static List<RecoveredTuClass.Case> cases() {
      ArrayList var0 = new ArrayList();

      for (double var4 : new double[]{1.5, 1.501, 1.502, 1.505, 1.51, 1.55}) {
         var0.add(new RecoveredTuClass.Case("calibration", 0.0F, 0.0F, var4, true, 80));
      }

      for (int var9 = 0; var9 <= 360; var9++) {
         var0.add(new RecoveredTuClass.Case("yaw", var9, 0.0F, 0.0, false, 24));
      }

      for (int var10 = 0; var10 <= 90; var10++) {
         var0.add(new RecoveredTuClass.Case("pitch", 0.0F, var10, 0.0, false, 24));
      }

      for (byte var11 = 0; var11 < 360; var11 = (byte)(var11 + 45)) {
         for (byte var12 = 0; var12 <= 90; var12 = (byte)(var12 + 15)) {
            var0.add(new RecoveredTuClass.Case("combined", var11, var12, 0.0, false, 24));
         }
      }

      var0.add(new RecoveredTuClass.Case("camera-smooth", 0.0F, 0.0F, 0.0, false, 200));
      var0.add(new RecoveredTuClass.Case("camera-snap", 0.0F, 0.0F, 0.0, false, 200));
      return List.copyOf(var0);
   }

   public record Case(String phase, float yaw, float pitch, double coefficient, boolean raw, int ticks) {
      public Case {
      }
   }

   public static final class Controller {
      private long started;
      private int flaggedCases;
      private boolean done;
      private int startCorrections;
      private double startY;
      private int warmup;
      private final String run;
      private double best;
      private int index;
      private Vec3 start;
      private final List<RecoveredTuClass.Case> plan = RecoveredTuClass.cases();
      private double applied;
      private int age;
      private String id;

      public void finish(Minecraft var1) {
         RecoveredTuClass.Case var2 = this.plan.get(this.index);
         int var3 = RecoveredTwClass.flags(this.id);
         int var4 = SuperFireworkModule.INSTANCE.getGrimCorrections() - this.startCorrections;
         double var5 = var1.player.position().subtract(this.start).horizontalDistance() / ((System.nanoTime() - this.started) / 1.0E9);
         if (var3 < 0) {
            this.abort("authoritative flag monitor unavailable");
         } else {
            if (var3 > 0 || var4 > 0) {
               this.flaggedCases++;
            }

            if (var2.raw() && var3 == 0 && var4 == 0) {
               this.best = Math.max(this.best, this.applied);
            }

            if (!var2.raw() && (var3 > 0 || var4 > 0)) {
               this.best = 1.5;
            }

            RecoveredTwClass.result(
               this.id
                  + "\t"
                  + var2.phase()
                  + "\t"
                  + var2.yaw()
                  + "\t"
                  + var2.pitch()
                  + "\t"
                  + this.applied
                  + "\t"
                  + var3
                  + "\t"
                  + var4
                  + "\t"
                  + var5
                  + "\t"
                  + (this.startY - var1.player.getY())
            );
         }
      }

      public void tick(Minecraft var1) {
         LocalPlayer var2 = var1.player;
         var1.options.pauseOnLostFocus = false;
         ServerData var3 = var1.getCurrentServer();
         if (!this.done && var2 != null && var1.gameMode != null && var3 != null && "127.0.0.1:25579".equals(var3.ip)) {
            if (this.warmup < 0) {
               if (var2.getY() < 6000.0 || var2.onGround() || !var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
                  return;
               }

               SuperFireworkModule.INSTANCE.setEnabled(false);
               var2.setYRot(0.0F);
               var2.setXRot(0.0F);
               this.warmup = 0;
               Object var10000 = null;
               String var10001 = "[LocalBoosterTest] START cases={} yaw=0..360 pitch=0..90 step=1";
               Integer.valueOf(this.plan.size());
            }

            if (this.warmup < 60) {
               this.warmup++;
               if (this.warmup == 1) {
                  var1.options.keyJump.setDown(true);
               }

               if (this.warmup == 3) {
                  var1.options.keyJump.setDown(false);
               }

               if (this.warmup == 8 || this.warmup == 32 || this.warmup == 56) {
                  if (!var2.isFallFlying()) {
                     this.abort("elytra did not open");
                     return;
                  }

                  this.rocket(var1);
               }
            } else if (!var2.isFallFlying()) {
               this.abort("flight ended before coverage completed");
            } else {
               if (this.index < 0 || this.age >= this.plan.get(this.index).ticks()) {
                  if (this.index >= 0) {
                     this.finish(var1);
                  }

                  if (this.done || ++this.index >= this.plan.size()) {
                     SuperFireworkModule.INSTANCE.setEnabled(false);
                     RecoveredTwClass.begin("idle", "", 0.0F, 0.0F, 0.0);
                     RecoveredTwClass.result(this.run + "\tFINISH\tcompleted=" + this.index + "\tflaggedCases=" + this.flaggedCases + "\tselected=" + this.best);
                     this.done = true;
                     this.progress();
                     return;
                  }

                  RecoveredTuClass.Case var4 = this.plan.get(this.index);
                  this.applied = var4.raw() ? var4.coefficient() : this.best;
                  SuperFireworkModule.INSTANCE.setEnabled(false);
                  SuperFireworkModule.INSTANCE.configureLocalBoosterTest(this.applied, var4.raw());
                  SuperFireworkModule.INSTANCE.setEnabled(true);
                  var2.setYRot(var4.yaw());
                  var2.setXRot(var4.pitch());
                  this.id = this.run + "-" + this.index;
                  RecoveredTwClass.begin(this.id, "BoosterQA", var4.yaw(), var4.pitch(), this.applied);
                  this.start = var2.position();
                  this.startY = var2.getY();
                  this.started = System.nanoTime();
                  this.startCorrections = SuperFireworkModule.INSTANCE.getGrimCorrections();
                  this.age = 0;
                  this.progress();
               }

               RecoveredTuClass.Case var5 = this.plan.get(this.index);
               if (var5.phase().equals("camera-smooth")) {
                  var2.setYRot(this.age * 2.0F);
                  var2.setXRot((float)(45.0 + 30.0 * Math.sin(this.age * 0.05)));
               } else if (var5.phase().equals("camera-snap")) {
                  var2.setYRot(this.age / 10 % 2 * 180.0F);
                  var2.setXRot(this.age / 10 % 2 * 90.0F);
               }

               if (this.age % 24 == 4) {
                  this.rocket(var1);
               }

               this.age++;
            }
         }
      }

      public void abort(String var1) {
         SuperFireworkModule.INSTANCE.setEnabled(false);
         this.done = true;
         RecoveredTwClass.result(this.run + "\tABORT\t" + var1);
         this.progress();
      }

      private Controller() {
         this.run = "booster-" + System.currentTimeMillis();
         this.warmup = -1;
         this.index = -1;
         this.best = 1.5;
      }

      public void progress() {
         Properties var1 = new Properties();
         var1.setProperty("run", this.run);
         var1.setProperty("completed", Integer.toString(Math.max(0, this.index)));
         var1.setProperty("total", Integer.toString(this.plan.size()));
         var1.setProperty("selected", Double.toString(this.best));
         var1.setProperty("flaggedCases", Integer.toString(this.flaggedCases));
         var1.setProperty("done", Boolean.toString(this.done));
         if (this.index >= 0 && this.index < this.plan.size()) {
            var1.setProperty("phase", this.plan.get(this.index).phase());
         }

         try (OutputStream var2 = Files.newOutputStream(RecoveredTwClass.root().resolve("progress.properties"))) {
            var1.store(var2, "Local booster coverage progress");
         } catch (IOException var10) {
            throw new UncheckedIOException(var10);
         }
      }

      public void rocket(Minecraft var1) {
         int var2 = RecoveredQxClass.findHotbarSlot(Items.FIREWORK_ROCKET, 0);
         if (var2 < 0) {
            this.abort("no rockets in hotbar");
         } else {
            RecoveredQxClass.switchToHotbarSlot(var2);
            var1.gameMode.useItem(var1.player, InteractionHand.MAIN_HAND);
         }
      }
   }
}
