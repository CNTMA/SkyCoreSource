package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.mixin.LivingEntityMixin_x;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.recovered.RecoveredRiClass;
import ru.skycore.recovered.RecoveredTsClass;
import ru.skycore.recovered.RecoveredUbClass;
import ru.skycore.recovered.RecoveredUcClass;
import ru.skycore.setting.ModeSetting;

public final class SuperFireworkModule extends Module {
   private Object trackedB;
   public static final SuperFireworkModule INSTANCE = new SuperFireworkModule();
   private Vec3 vecB;
   public static final String REALLY_WORLD = "ReallyWorld";
   private String lastMode;
   private LocalPlayer trackedPlayer;
   private boolean localTestOverride;
   private Vec3 tickStart;
   private float localTestCoefficient;
   private int movementSentTick;
   private final ModeSetting mode = this.add(new ModeSetting("Режим", "ReallyWorld", "ReallyWorld", "Bravo"));
   public static final String BRAVO = "Bravo";
   private int tickB;
   private Object trackedA;
   private Vec3 vecA;
   private int corrections;
   private int tickA;

   private void finishFrame(LocalPlayer var1) {
      if (var1 != null && var1 == this.trackedPlayer && this.tickStart != null && var1.connection != null) {
         Vec3 var2 = var1.position().subtract(this.tickStart);
         if (finite(var2)) {
            this.trackedA = var1;
            this.tickA = var1.tickCount;
            this.vecA = var2;
         }
      }
   }

   public boolean shouldBoost() {
      return this.isEnabled();
   }

   public static Vec3 reallyWorldGlideVelocity(LocalPlayer var0, Vec3 var1) {
      if (var0 != null && !var0.isInWater()) {
         Vec3 var2 = var0.getLookAngle();
         RecoveredRiClass.Snapshot var3 = RecoveredRiClass.snapshot(var0);
         Vec3 var4 = Vec3.directionFromRotation(var3.pitch(), var3.yaw());
         return reallyWorldGlideVelocity(var2, var4, var0.getDeltaMovement(), var1, var0.getXRot(), gravity(var0), var0.hasEffect(MobEffects.SLOW_FALLING));
      } else {
         return var1;
      }
   }

   private static double scan(Vec3 var0, float var1, double var2, SuperFireworkModule.Window var4, double var5, double var7) {
      if (var7 - var5 < RecoveredTsClass.a(0)) {
         return -1.0;
      }

      Vec3 var9 = step(var0.scale(var5), var0, var1, var2);
      Vec3 var10 = step(var0.scale(var7), var0, var1, var2);
      Vec3 var11 = var10.subtract(var9).scale(1.0 / (var7 - var5));
      Vec3 var12 = var9.subtract(var11.scale(var5));
      double[] var13 = new double[]{var5, var7};
      return cut(var13, var11.x, var12.x, var4.min.x, var4.max.x)
            && cut(var13, var11.y, var12.y, var4.min.y, var4.max.y)
            && cut(var13, var11.z, var12.z, var4.min.z, var4.max.z)
         ? var13[1]
         : -1.0;
   }

   private static SuperFireworkModule.Window window(Vec3 var0, Vec3 var1, Vec3 var2, float var3, double var4, boolean var6) {
      SuperFireworkModule.Window var7 = directionWindow(var0, var1);
      double var8 = var6 && var2.y <= 0.0 ? Math.min(var4, RecoveredUbClass.a(0)) : var4;
      Vec3 var10 = step(var2, var0, var3, var8);
      Vec3 var11 = var10.add(Math.min(0.0, var7.min.x - var2.x), Math.min(0.0, var7.min.y - var2.y), Math.min(0.0, var7.min.z - var2.z));
      Vec3 var12 = var10.add(Math.max(0.0, var7.max.x - var2.x), Math.max(0.0, var7.max.y - var2.y), Math.max(0.0, var7.max.z - var2.z));
      return new SuperFireworkModule.Window(var11, var12);
   }

   public static Vec3 reallyWorldGlideVelocity(Vec3 var0, Vec3 var1, Vec3 var2, Vec3 var3, float var4, double var5, boolean var7) {
      Vec3 var8 = limit(var0, var0, Vec3.ZERO, var4, var5, var7);
      if (var8 == null) {
         return var3;
      }

      Vec3 var9 = var0.normalize();
      double var10 = var7 && var9.y <= 0.0 ? Math.min(var5, RecoveredUbClass.a(0)) : var5;
      Vec3 var12 = step(var8, var9, var4, var10);
      if (!finite(var12)) {
         return var3;
      }

      Vec3 var13 = limit(var0, var1, var2, var4, var5, var7, var8.length());
      Vec3 var14 = var13 == null ? var3 : step(var13, var9, var4, var10);
      return !finite(var14) ? var3 : capGlideSpeed(var14, var12);
   }

   public boolean isReallyWorld() {
      return this.isEnabled() && this.mode.is("ReallyWorld");
   }

   public Vec3 onFirework(LivingEntity var1, Vec3 var2, Vec3 var3) {
      LocalPlayer var4 = Minecraft.getInstance().player;
      if (!this.isEnabled() || var4 == null || var1 != var4 || !var4.isFallFlying() || var2 == null || var3 == null) {
         return null;
      } else if (this.localTestOverride) {
         return mix(var3, var2, this.localTestCoefficient, this.localTestCoefficient, this.localTestCoefficient);
      } else if (this.mode.is("Bravo")) {
         float[] var10 = this.bravo(var4.getYRot(), var4.getXRot());
         return mix(var3, var2, var10[0], var10[1], var10[2]);
      } else if (var4.isInWater()) {
         return null;
      } else {
         Vec3 var5 = this.pick(var4, var4.tickCount);
         if (var5 == null) {
            return vanillaRocket(var2, var3);
         } else {
            Vec3 var6 = this.limitFor(var4, var2, var5);
            if (var6 != null) {
               this.trackedB = var4;
               this.tickB = var4.tickCount;
               this.vecB = var5;
               return var6;
            } else {
               return vanillaRocket(var2, var3);
            }
         }
      }
   }

   private static Vec3 mix(Vec3 var0, Vec3 var1, float var2, float var3, float var4) {
      double var5 = RecoveredUbClass.a(2);
      double var7 = RecoveredUcClass.a(1);
      return var0.add(
         var1.x * var5 + (var1.x * var2 - var0.x) * var7, var1.y * var5 + (var1.y * var3 - var0.y) * var7, var1.z * var5 + (var1.z * var4 - var0.z) * var7
      );
   }

   private void clearFrame() {
      this.trackedA = null;
      this.vecA = null;
      this.trackedB = null;
      this.vecB = null;
      this.trackedPlayer = null;
      this.tickStart = null;
   }

   @Override
   public void onDisable() {
      this.resetProfile();
      this.localTestOverride = false;
      this.localTestCoefficient = (float)RecoveredUcClass.a(0);
   }

   private float[] bravo(float var1, float var2) {
      float var3 = Math.abs(fold(Mth.wrapDegrees(var1)));
      float var4 = Math.abs(fold(var2));
      if (var3 > RecoveredTsClass.b(8)) {
         var3 = RecoveredTsClass.b(9) - var3;
      }

      if (var4 > RecoveredTsClass.b(8)) {
         var4 = RecoveredTsClass.b(9) - var4;
      }

      int var5 = 8;

      for (int var6 = 0; var6 < 8; var6++) {
         float var7 = RecoveredTsClass.b(var6);
         if (var3 <= var7 && var4 <= var7) {
            var5 = var6;
            break;
         }
      }

      int var12 = 8;

      for (int var13 = 0; var13 < 8; var13++) {
         if (var4 <= RecoveredTsClass.b(var13)) {
            var12 = var13;
            break;
         }
      }

      float var14 = RecoveredUbClass.b(var5);
      float var8 = RecoveredUcClass.b(var12);
      return new float[]{var14, var8, var14};
   }

   private static boolean cut(double[] var0, double var1, double var3, double var5, double var7) {
      if (!(Math.abs(var1) < RecoveredTsClass.a(0))) {
         double var9 = (var5 - var3) / var1;
         double var11 = (var7 - var3) / var1;
         var0[0] = Math.max(var0[0], Math.min(var9, var11));
         var0[1] = Math.min(var0[1], Math.max(var9, var11));
         return var0[0] <= var0[1];
      } else {
         return var3 >= var5 && var3 <= var7;
      }
   }

   private static double gravity(LocalPlayer var0) {
      return ((LivingEntityMixin_x)var0).skycore$getEffectiveGravity();
   }

   private static boolean finite(Vec3 var0) {
      return var0 != null && Double.isFinite(var0.x) && Double.isFinite(var0.y) && Double.isFinite(var0.z);
   }

   public void onMovementPacketSent(Packet<?> var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (this.isReallyWorld() && var2 != null && var1 instanceof ServerboundMovePlayerPacket var3 && var3.hasPosition()) {
         this.movementSentTick = var2.tickCount;
      }
   }

   @Override
   public void onEnable() {
      SuperFireworkExploitModule.INSTANCE.setEnabled(false);
      this.lastMode = this.mode.get();
      this.corrections = 0;
      this.resetProfile();
   }

   private Vec3 limitFor(LocalPlayer var1, Vec3 var2, Vec3 var3) {
      RecoveredRiClass.Snapshot var4 = RecoveredRiClass.snapshot(var1);
      Vec3 var5 = Vec3.directionFromRotation(var4.pitch(), var4.yaw());
      return limit(var2, var5, var3, var1.getXRot(), gravity(var1), var1.hasEffect(MobEffects.SLOW_FALLING));
   }

   public boolean configureLocalBoosterTest(double var1, boolean var3) {
      ServerData var4 = Minecraft.getInstance().getCurrentServer();
      if (Boolean.getBoolean("skycore.localBoosterTest") && var4 != null && "127.0.0.1:25579".equals(var4.ip)) {
         this.localTestOverride = true;
         this.localTestCoefficient = (float)var1;
         return true;
      } else {
         return false;
      }
   }

   private static float fold(float var0) {
      float var1 = RecoveredTsClass.b(10);
      float var2 = RecoveredTsClass.b(9);
      float var3 = var0 % var1;
      if (var3 > var2) {
         var3 -= var1;
      } else if (var3 < RecoveredTsClass.b(11)) {
         var3 += var1;
      }

      return var3;
   }

   private static double upper(double var0, double var2) {
      return Math.min(RecoveredTsClass.a(2), RecoveredTsClass.a(2) * (Math.max(RecoveredTsClass.a(3), var0) + Math.max(RecoveredTsClass.a(3), var2)))
         - RecoveredTsClass.a(4);
   }

   private static double lower(double var0, double var2) {
      return Math.max(RecoveredTsClass.a(1), RecoveredTsClass.a(2) * (Math.min(-RecoveredTsClass.a(3), var0) + Math.min(-RecoveredTsClass.a(3), var2)))
         + RecoveredTsClass.a(4);
   }

   private SuperFireworkModule() {
      super("Super Firework", "Усиливает ускорение фейерверков на элитрах", Category.MOVEMENT);
      this.movementSentTick = Integer.MIN_VALUE;
      this.lastMode = "ReallyWorld";
      this.localTestCoefficient = (float)RecoveredUcClass.a(0);
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> {
         if (this.isEnabled()) {
            if (!this.lastMode.equals(this.mode.get())) {
               this.resetProfile();
               this.lastMode = this.mode.get();
            }

            this.movementSentTick = Integer.MIN_VALUE;
            if (this.mode.is("ReallyWorld")) {
               this.beginFrame(var1.player());
            } else {
               this.clearFrame();
            }
         }
      });
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> this.resetProfile());
   }

   private static Vec3 limit(Vec3 var0, Vec3 var1, Vec3 var2, float var3, double var4, boolean var6) {
      return limit(var0, var1, var2, var3, var4, var6, RecoveredTsClass.a(5));
   }

   private static Vec3 limit(Vec3 var0, Vec3 var1, Vec3 var2, float var3, double var4, boolean var6, double var7) {
      if (finite(var0)
         && finite(var1)
         && finite(var2)
         && Float.isFinite(var3)
         && Double.isFinite(var4)
         && !(var4 < 0.0)
         && Double.isFinite(var7)
         && !(var7 <= RecoveredTsClass.a(0))
         && !(var0.lengthSqr() < RecoveredTsClass.a(0))) {
         var0 = var0.normalize();
         var1 = var1.lengthSqr() < RecoveredTsClass.a(0) ? var0 : var1.normalize();
         SuperFireworkModule.Window var9 = window(var0, var1, var2, var3, var4, var6);
         if (var6 && var0.y <= 0.0) {
            var4 = Math.min(var4, RecoveredUbClass.a(0));
         }

         double var10 = var3 * RecoveredUcClass.b(9);
         double var12 = Math.cos(var10);
         double var14 = var4 * (-1.0 + var12 * var12 * RecoveredUbClass.a(1));
         double var16 = var0.y > RecoveredTsClass.a(0) ? Math.clamp(-var14 / var0.y, 0.0, var7) : var7;
         double var18 = scan(var0, var3, var4, var9, 0.0, var16);
         if (var16 < var7) {
            var18 = Math.max(var18, scan(var0, var3, var4, var9, var16, var7));
         }

         return var18 > 0.0 ? var0.scale(var18 * RecoveredTsClass.a(6)) : null;
      } else {
         return null;
      }
   }

   private static Vec3 step(Vec3 var0, Vec3 var1, float var2, double var3) {
      float var5 = var2 * RecoveredUcClass.b(9);
      double var6 = Math.hypot(var1.x, var1.z);
      double var8 = Math.hypot(var0.x, var0.z);
      double var10 = Math.cos(var5);
      double var12 = var10 * var10;
      var0 = var0.add(0.0, var3 * (-1.0 + var12 * RecoveredUbClass.a(1)), 0.0);
      if (var0.y < 0.0 && var6 > 0.0) {
         double var14 = var0.y * -RecoveredUbClass.a(2) * var12;
         var0 = var0.add(var1.x * var14 / var6, var14, var1.z * var14 / var6);
      }

      if (var5 < 0.0F && var6 > 0.0) {
         double var20 = var8 * -Mth.sin(var5) * RecoveredUbClass.a(3);
         var0 = var0.add(-var1.x * var20 / var6, var20 * RecoveredUbClass.a(4), -var1.z * var20 / var6);
      }

      if (var6 > 0.0) {
         var0 = var0.add((var1.x / var6 * var8 - var0.x) * RecoveredUbClass.a(2), 0.0, (var1.z / var6 * var8 - var0.z) * RecoveredUbClass.a(2));
      }

      return var0.multiply(RecoveredUbClass.a(5), RecoveredUbClass.a(6), RecoveredUbClass.a(5));
   }

   private void beginFrame(LocalPlayer var1) {
      if (var1 != null && var1.isFallFlying()) {
         this.trackedPlayer = var1;
         this.tickStart = var1.position();
      } else {
         this.clearFrame();
      }
   }

   private Vec3 pick(Object var1, int var2) {
      if (var1 == this.trackedB && var2 == this.tickB) {
         return this.vecB;
      }

      if (var1 == this.trackedA) {
         long var3 = (long)var2 - this.tickA;
         if (var3 >= 0L && var3 <= 1L) {
            return this.vecA;
         }
      }

      return null;
   }

   public Vec3 onGlidingVelocity(Vec3 var1) {
      if (this.isReallyWorld() && var1 != null) {
         LocalPlayer var2 = Minecraft.getInstance().player;
         if (var2 != null && var2.isFallFlying()) {
            Vec3 var3 = var2 == this.trackedB && (long)var2.tickCount - this.tickB == 1L ? this.vecB : null;
            if (var3 == null) {
               return var1;
            }

            Vec3 var4 = var2.getLookAngle();
            Vec3 var5 = this.limitFor(var2, var4, var3);
            if (var5 == null) {
               return var1;
            }

            double var6 = gravity(var2);
            if (var5.y <= 0.0 && var2.hasEffect(MobEffects.SLOW_FALLING)) {
               var6 = Math.min(var6, RecoveredUbClass.a(0));
            }

            Vec3 var8 = step(var5, var4.normalize(), var2.getXRot(), var6);
            return finite(var8) ? var8 : var1;
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   public static Vec3 capReallyWorldGlideVelocity(LocalPlayer var0, Vec3 var1) {
      if (var0 != null && finite(var1)) {
         Vec3 var2 = var0.getLookAngle();
         float var3 = var0.getXRot();
         double var4 = gravity(var0);
         boolean var6 = var0.hasEffect(MobEffects.SLOW_FALLING);
         Vec3 var7 = limit(var2, var2, Vec3.ZERO, var3, var4, var6);
         if (var7 == null) {
            return var1;
         }

         Vec3 var8 = var2.normalize();
         double var9 = var6 && var8.y <= 0.0 ? Math.min(var4, RecoveredUbClass.a(0)) : var4;
         Vec3 var11 = step(var7, var8, var3, var9);
         return capGlideSpeed(var1, var11);
      } else {
         return var1;
      }
   }

   private static SuperFireworkModule.Window directionWindow(Vec3 var0, Vec3 var1) {
      return new SuperFireworkModule.Window(
         new Vec3(lower(var0.x, var1.x), lower(var0.y, var1.y), lower(var0.z, var1.z)),
         new Vec3(upper(var0.x, var1.x), upper(var0.y, var1.y), upper(var0.z, var1.z))
      );
   }

   private static Vec3 vanillaRocket(Vec3 var0, Vec3 var1) {
      if (finite(var0) && finite(var1)) {
         Vec3 var2 = mix(var1, var0, (float)RecoveredUcClass.a(0), (float)RecoveredUcClass.a(0), (float)RecoveredUcClass.a(0));
         return var2.lengthSqr() >= var1.lengthSqr() ? var2 : var1;
      } else {
         return null;
      }
   }

   public void incoming(Packet<?> var1) {
      if (this.isEnabled() && var1 instanceof ClientboundPlayerPositionPacket) {
         this.corrections++;
         this.resetProfile();
      }
   }

   public void afterMovementSync(LocalPlayer var1) {
      if (this.isReallyWorld() && var1 != null && this.movementSentTick == var1.tickCount) {
         this.finishFrame(var1);
      }
   }

   private void resetProfile() {
      this.movementSentTick = Integer.MIN_VALUE;
      this.clearFrame();
   }

   private static Vec3 capGlideSpeed(Vec3 var0, Vec3 var1) {
      if (finite(var0) && finite(var1)) {
         double var2 = var1.length();
         double var4 = var0.length();
         return var4 > var2 && var4 > 0.0 ? var0.scale(var2 / var4) : var0;
      } else {
         return var0;
      }
   }

   public int getGrimCorrections() {
      return this.corrections;
   }

   public record Window(Vec3 min, Vec3 max) {
      public Window {
      }
   }
}
