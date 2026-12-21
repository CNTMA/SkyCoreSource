package ru.skycore.recovered;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.skycore.module.movement.GrimGlideModule;

public final class RecoveredTvClass {
   public static void install() {
      if (Boolean.getBoolean("skycore.localFlightTest")) {
         class Anonymous1 implements EndTick {
            private double lowestY;
            private double distance;
            private long startTime;
            private final double[] delays;
            private double toggleY;
            private double peakBps;
            private Vec3 previous;
            private final double[] supports;
            private int tick = -1;
            private long previousTime;
            private int completedRounds;

            public void onEndTick(Minecraft var1) {
               LocalPlayer var2 = var1.player;
               ServerData var3 = var1.getCurrentServer();
               if (var2 == null) {
                  this.tick = -1;
                  this.peakBps = 0.0;
                  this.distance = 0.0;
                  this.completedRounds = 0;
               } else if (var1.gameMode != null && var3 != null && "127.0.0.1:25565".equals(var3.ip) && this.tick <= 362) {
                  if (this.tick == -1) {
                     if (var2.getY() < 150.0
                        || var2.onGround()
                        || !var2.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
                        || !var2.getMainHandItem().is(Items.FIREWORK_ROCKET)) {
                        return;
                     }

                     GrimGlideModule.INSTANCE.setEnabled(false);
                     var2.setXRot(-20.0F);
                     this.tick = 0;
                  }

                  this.tick++;
                  if (this.tick == 1) {
                     var1.options.keyJump.setDown(true);
                  }

                  if (this.tick == 3) {
                     var1.options.keyJump.setDown(false);
                  }

                  if (this.tick == 4) {
                     if (!var2.isFallFlying()) {
                        this.tick = 363;
                        return;
                     }

                     var1.gameMode.useItem(var2, InteractionHand.MAIN_HAND);
                  }

                  if (this.tick == 40) {
                     var2.setXRot(0.0F);
                  }

                  if (this.tick == 62) {
                     this.previous = var2.position();
                     this.previousTime = System.nanoTime();
                     this.startTime = this.previousTime;
                     Object var10000 = null;
                     String var10001 = "[LocalFlightTest] repeated toggles starting; rocket count={}";
                     Integer.valueOf(var2.getMainHandItem().getCount());
                  }

                  if (this.tick >= 62 && this.tick < 362) {
                     int var4 = (this.tick - 62) / 100;
                     int var5 = (this.tick - 62) % 100;
                     if (var5 == 0) {
                        GrimGlideModule.INSTANCE.configureLocalStartTest(this.supports[var4], this.delays[var4]);
                        GrimGlideModule.INSTANCE.setEnabled(true);
                        this.toggleY = var2.getY();
                        this.lowestY = this.toggleY;
                        Object var13 = null;
                        String var18 = "[LocalFlightTest] TOGGLE round={} supportBps={} delaySeconds={} startY={} startHorizontalBps={}";
                        Object[] var10000 = new Object[]{
                           var4 + 1, this.supports[var4], this.delays[var4], this.toggleY, var2.getDeltaMovement().horizontalDistance() * 20.0
                        };
                     }

                     if (var5 <= 40) {
                        this.lowestY = Math.min(this.lowestY, var2.getY());
                     }

                     if (var5 == 40) {
                        Object var14 = null;
                        String var19 = "[LocalFlightTest] TOGGLE_RESULT round={} supportBps={} delaySeconds={} netDrop={} maxDrop={} endY={} corrections={}";
                        Object[] var25 = new Object[]{
                           var4 + 1,
                           this.supports[var4],
                           this.delays[var4],
                           this.toggleY - var2.getY(),
                           this.toggleY - this.lowestY,
                           var2.getY(),
                           GrimGlideModule.INSTANCE.getPositionCorrectionCount()
                        };
                     }

                     if (var5 == 80) {
                        Object var15 = null;
                        String var20 = "[LocalFlightTest] BOOST_RESULT round={} netDrop4s={} horizontalBps={} corrections={}";
                        Object[] var24 = new Object[]{
                           var4 + 1,
                           this.toggleY - var2.getY(),
                           var2.getDeltaMovement().horizontalDistance() * 20.0,
                           GrimGlideModule.INSTANCE.getPositionCorrectionCount()
                        };
                        this.completedRounds++;
                        GrimGlideModule.INSTANCE.setEnabled(false);
                     }
                  }

                  if (this.tick > 62) {
                     long var12 = System.nanoTime();
                     double var6 = var2.position().subtract(this.previous).horizontalDistance();
                     double var8 = (var12 - this.previousTime) / 1.0E9;
                     double var10 = var8 > 0.0 ? var6 / var8 : 0.0;
                     this.peakBps = Math.max(this.peakBps, var10);
                     this.distance += var6;
                     this.previous = var2.position();
                     this.previousTime = var12;
                     if (this.tick % 20 == 0) {
                        Object var16 = null;
                        String var21 = "[LocalFlightTest] tick={} horizontalBps={} y={} x={} z={} gliding={}";
                        Object[] var27 = new Object[]{this.tick, var10, var2.getY(), var2.getX(), var2.getZ(), var2.isFallFlying()};
                     }

                     if (this.tick == 362 || !var2.isFallFlying()) {
                        GrimGlideModule.INSTANCE.setEnabled(false);
                        Object var17 = null;
                        String var22 = "[LocalFlightTest] FINISH rounds={} peakLocalBps={} meanPathBps={} gliding={}; verify server corrections separately";
                        Object[] var26 = new Object[]{
                           this.completedRounds, this.peakBps, this.distance / ((var12 - this.startTime) / 1.0E9), var2.isFallFlying()
                        };
                        this.tick = 363;
                     }
                  }
               }
            }

            public Anonymous1() {
               this.supports = new double[]{1.2, 1.2, 1.2};
               this.delays = new double[]{2.5, 2.5, 2.5};
            }
         }

         ClientTickEvents.END_CLIENT_TICK.register(new Anonymous1());
      }
   }

   private RecoveredTvClass() {
   }
}
