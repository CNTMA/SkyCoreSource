package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.event.PacketEventBf;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredQqClass;
import ru.skycore.recovered.RecoveredRcClass;
import ru.skycore.recovered.RecoveredUuClass;
import ru.skycore.setting.DoubleSetting;

public final class NoClipModule extends Module {
   public static final NoClipModule INSTANCE = new NoClipModule();
   private double cruiseY;
   private boolean requireRelease;
   private Vec3 exit;
   private final DoubleSetting routeStep;
   private Vec3 start;
   private Vec3 serverPosition;
   private final DoubleSetting maxDepth = this.add(new DoubleSetting("Макс. толщина", 3.0, 1.0, 6.0, 0.25));
   private Vec3 direction;
   private NoClipModule.Stage stage;
   private final DoubleSetting visualSpeed = this.add(new DoubleSetting("Скорость прохода", 0.22, 0.08, 0.45, 0.01));

   @Override
   public void onEnable() {
      this.reset();
   }

   private void onReceive(PacketEventBe var1) {
      if (this.isEnabled() && this.stage != NoClipModule.Stage.IDLE && var1.getPacket() instanceof ClientboundPlayerPositionPacket) {
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null) {
            var2.noPhysics = false;
         }

         this.stage = NoClipModule.Stage.IDLE;
         this.requireRelease = true;
         RecoveredQqClass.displayError(RecoveredUuClass.text("No Clip: сервер отклонил маршрут"));
      }
   }

   private NoClipModule() {
      super("No Clip", "Проходит сквозь стены через безопасный /fly маршрут", Category.MOVEMENT);
      this.routeStep = this.add(new DoubleSetting("Скорость маршрута", 1.0, 0.25, 4.0, 0.25));
      this.stage = NoClipModule.Stage.IDLE;
      SkycoreClient.events().subscribe(PacketEventBf.class, this::onSend);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onReceive);
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.reset());
   }

   private void tickServerRoute(LocalPlayer var1) {
      Vec3 var2;
      if (this.stage == NoClipModule.Stage.CLIMB) {
         var2 = new Vec3(this.start.x, this.cruiseY, this.start.z);
         if (Math.abs(this.serverPosition.y - this.cruiseY) <= 0.03) {
            this.stage = NoClipModule.Stage.CROSS;
         }
      } else if (this.stage == NoClipModule.Stage.CROSS) {
         var2 = new Vec3(this.exit.x, this.cruiseY, this.exit.z);
         if (horizontalDistance(this.serverPosition, this.exit) <= 0.03) {
            this.stage = NoClipModule.Stage.DESCEND;
         }
      } else {
         var2 = this.exit;
      }

      Vec3 var3 = var2.subtract(this.serverPosition);
      double var4 = var3.length();
      if (var4 > 0.02) {
         double var6 = Math.min(this.routeStep.get(), var4);
         this.serverPosition = this.serverPosition.add(var3.scale(var6 / var4));
         RecoveredRcClass.sendSilentPacket(new Pos(this.serverPosition.x, this.serverPosition.y, this.serverPosition.z, false, false));
      }

      if (this.stage == NoClipModule.Stage.DESCEND && this.serverPosition.distanceTo(this.exit) <= 0.03) {
         RecoveredRcClass.sendSilentPacket(new Pos(this.exit.x, this.exit.y, this.exit.z, false, false));
         var1.setPos(this.exit.x, this.exit.y, this.exit.z);
         var1.setDeltaMovement(Vec3.ZERO);
         var1.noPhysics = false;
         this.stage = NoClipModule.Stage.IDLE;
         this.requireRelease = true;
      }
   }

   private void onSend(PacketEventBf var1) {
      if (this.isEnabled() && this.stage != NoClipModule.Stage.IDLE && var1.getPacket() instanceof ServerboundMovePlayerPacket) {
         var1.cancel();
      }
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.level != null && var2.connection != null) {
         int var3 = var1.gui.screen() == null && var1.options.keyUp.isDown() ? 1 : 0;
         if (var3 == 0) {
            this.requireRelease = false;
            if (this.stage == NoClipModule.Stage.IDLE) {
               var2.noPhysics = false;
            }
         } else if (!this.requireRelease) {
            if (this.stage == NoClipModule.Stage.IDLE) {
               double var4 = Math.toRadians(var2.getYRot());
               Vec3 var6 = new Vec3(-Math.sin(var4), 0.0, Math.cos(var4));
               Vec3 var7 = this.findExit(var1, var6);
               if (var7 == null) {
                  return;
               }

               if (!var2.getAbilities().mayfly && !var2.isCreative()) {
                  this.requireRelease = true;
                  RecoveredQqClass.displayError(RecoveredUuClass.text("No Clip: сначала включи серверный /fly"));
                  return;
               }

               if (!var2.getAbilities().flying) {
                  var2.getAbilities().flying = true;
                  var2.onUpdateAbilities();
               }

               double var8 = this.findSafeCruiseY(var1, var7, var6);
               if (!Double.isFinite(var8)) {
                  this.requireRelease = true;
                  RecoveredQqClass.displayError(RecoveredUuClass.text("No Clip: над стеной нет безопасного маршрута"));
                  return;
               }

               this.start = var2.position();
               this.exit = var7;
               this.direction = var6;
               this.serverPosition = this.start;
               this.cruiseY = var8;
               this.stage = NoClipModule.Stage.CLIMB;
            }

            this.tickVisual(var2);
            this.tickServerRoute(var2);
         }
      }
   }

   private Vec3 findExit(Minecraft var1, Vec3 var2) {
      LocalPlayer var3 = var1.player;
      if (var3 == null) {
         return null;
      }

      Vec3 var4 = var3.position();
      AABB var5 = var3.getBoundingBox().deflate(1.0E-4);
      byte var6 = 0;
      double var7 = this.maxDepth.get() + 1.2;

      for (double var9 = 0.05; var9 <= var7; var9 += 0.05) {
         AABB var11 = var5.move(var2.scale(var9));
         boolean var12 = var1.level.noCollision(var3, var11);
         if (var6 == 0) {
            if (!var12) {
               var6 = 1;
            } else if (var9 > 0.75) {
               return null;
            }
         } else if (var12 && !var1.level.noCollision(var3, var11.move(0.0, -0.08, 0.0))) {
            return var4.add(var2.scale(var9 + 0.06));
         }
      }

      return null;
   }

   private void tickVisual(LocalPlayer var1) {
      var1.noPhysics = true;
      Vec3 var2 = this.exit.subtract(var1.position());
      double var3 = Math.hypot(var2.x, var2.z);
      if (var3 <= 0.02) {
         var1.setPos(this.exit.x, this.exit.y, this.exit.z);
      } else {
         double var5 = Math.min(this.visualSpeed.get(), var3);
         var1.setPos(var1.getX() + this.direction.x * var5, this.exit.y, var1.getZ() + this.direction.z * var5);
      }

      var1.setDeltaMovement(Vec3.ZERO);
   }

   private void reset() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         var1.noPhysics = false;
      }

      this.start = null;
      this.exit = null;
      this.direction = null;
      this.serverPosition = null;
      this.cruiseY = 0.0;
      this.stage = NoClipModule.Stage.IDLE;
      this.requireRelease = false;
   }

   private static double horizontalDistance(Vec3 var0, Vec3 var1) {
      return Math.hypot(var1.x - var0.x, var1.z - var0.z);
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private double findSafeCruiseY(Minecraft var1, Vec3 var2, Vec3 var3) {
      LocalPlayer var4 = var1.player;
      AABB var5 = var4.getBoundingBox().deflate(1.0E-4);
      Vec3 var6 = var4.position();
      double var7 = horizontalDistance(var6, var2);

      for (double var9 = 0.5; var9 <= 16.0; var9 += 0.5) {
         byte var11 = 1;

         for (double var12 = 0.0; var12 <= var7 + 0.05; var12 += 0.25) {
            AABB var14 = var5.move(var3.scale(var12)).move(0.0, var9, 0.0);
            if (!var1.level.noCollision(var4, var14)) {
               var11 = 0;
               break;
            }
         }

         if (var11 != 0) {
            return var6.y + var9;
         }
      }

      return Double.NaN;
   }

   public enum Stage {
      CLIMB,
      DESCEND,
      CROSS,
      IDLE;

      Stage() {
      }
   }
}
