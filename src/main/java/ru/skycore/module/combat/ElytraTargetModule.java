package ru.skycore.module.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.module.movement.SuperFireworkExploitModule;
import ru.skycore.module.movement.SuperFireworkModule;
import ru.skycore.recovered.RecoveredPmClass;
import ru.skycore.recovered.RecoveredQgClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredTqClass;
import ru.skycore.recovered.RecoveredTzClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class ElytraTargetModule extends Module {
   private int visualTick;
   public final BooleanSetting slowdown;
   public final DoubleSetting fillOpacity;
   public static final ElytraTargetModule INSTANCE = new ElytraTargetModule();
   public final BooleanSetting filled;
   public final ModeSetting marker;
   private Vec3 currentVisualPos;
   public final DoubleSetting attackRange = this.add(new DoubleSetting("Дистанция атаки", 3.0, 1.0, 5.0, 0.1));
   public static Vec3 predictPos = Vec3.ZERO;
   public final BooleanSetting drawPredict;
   private Vec3 previousVisualPos;
   private boolean responsePending;
   private LivingEntity visualTarget;
   public final ModeSetting predictionMode = this.add(new ModeSetting("Режим предикта", "По взгляду", "По взгляду", "По движению", "Bravoffa"));
   public static final float BPS_THRESHOLD = 20.0F;
   public final DoubleSetting jarPredictStrength = this.add(new DoubleSetting("Сила предикта", 3.0, 1.5, 10.0, 0.5));
   public static final float DETECT_RANGE = 100.0F;

   @Override
   public void onDisable() {
      this.responsePending = false;
      predictPos = Vec3.ZERO;
      this.resetVisualPosition();
   }

   public boolean isMotionCompatible(LivingEntity var1) {
      return var1 != null && (!var1.isFallFlying() || (!this.isOvertakeActive() || !this.isBravoffa()) && isBelowMotionLimit(speedBps(var1)));
   }

   private static int vibrantThemeColor(int var0) {
      float[] var1 = RecoveredPmClass.hsv(var0);
      return RecoveredPmClass.fromHsv(var1[0], Mth.clamp(var1[1] * 1.15F, 0.0F, 1.0F), Math.max(var1[2], 0.9F), 255);
   }

   private Vec3 smoothVisualPosition(LivingEntity var1, Vec3 var2, float var3, int var4) {
      if (this.visualTarget != var1 || this.visualTick == Integer.MIN_VALUE) {
         this.visualTarget = var1;
         this.previousVisualPos = this.currentVisualPos = var2;
         this.visualTick = var4;
      } else if (this.visualTick != var4) {
         this.previousVisualPos = this.currentVisualPos;
         this.currentVisualPos = var2;
         this.visualTick = var4;
      } else {
         this.currentVisualPos = var2;
      }

      return this.previousVisualPos.lerp(this.currentVisualPos, Mth.clamp(var3, 0.0F, 1.0F));
   }

   public void onFirework(LivingEntity var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (this.isEnabled() && var2 != null) {
         AttackAuraModule var3 = aura();
         LivingEntity var4 = var3 != null ? var3.currentTarget() : null;
         Vec3 var5 = var4 != null ? RecoveredTzClass.closest(var2.getEyePosition(), var4.getBoundingBox()) : Vec3.ZERO;
         if (var1 == var2 && (var4 == null || !var2.isFallFlying() || var4.isFallFlying() || !(var2.getEyePosition().distanceTo(var5) < 2.6F))) {
            this.responsePending = true;
         }
      }
   }

   public Vec3 predictDonor(LivingEntity var1) {
      if (this.isBravoffa() && var1.isFallFlying()) {
         return this.predict(var1, var1.getEyePosition());
      }

      LocalPlayer var2 = Minecraft.getInstance().player;
      return this.predict(var1, var1.position().add(0.0, var1.getBbHeight() / 2.0F + (var2 != null && var2.isFallFlying() ? 0.5F : 0.0F), 0.0));
   }

   private ElytraTargetModule() {
      super("ElytraTarget", "Преследует игрока на элитрах", Category.COMBAT);
      this.drawPredict = this.add(new BooleanSetting("Рендерить предикт", true));
      this.slowdown = this.add(new BooleanSetting("Замедление", true));
      this.marker = this.add(new ModeSetting("Отображение", "Модель игрока", "Квадрат", "Модель игрока"));
      this.filled = this.add(new BooleanSetting("Filled", false));
      this.fillOpacity = this.add(new DoubleSetting("Opacity", 35.0, 0.0, 100.0, 1.0));
      this.previousVisualPos = Vec3.ZERO;
      this.currentVisualPos = Vec3.ZERO;
      this.visualTick = Integer.MIN_VALUE;
      this.filled.visibleWhen(() -> this.marker.is("Квадрат"));
      this.fillOpacity.visibleWhen(() -> this.marker.is("Квадрат") && this.filled.get());
      SkycoreClient.events().subscribe(PlayerEventBj.class, var1 -> this.preTick());
   }

   private boolean isBravoffa() {
      return this.predictionMode.is("Bravoffa");
   }

   private void preTick() {
      if (this.isEnabled()) {
         LocalPlayer var1 = Minecraft.getInstance().player;
         if (var1 != null && !var1.isFallFlying()) {
            this.responsePending = false;
         }
      }
   }

   public boolean isOvertakeActive() {
      return this.isEnabled();
   }

   public void renderPredictCube() {
      Minecraft var1 = Minecraft.getInstance();
      AttackAuraModule var2 = aura();
      LivingEntity var3 = var2 != null ? var2.currentTarget() : null;
      if (this.isEnabled()
         && this.drawPredict.get()
         && var1.player != null
         && var1.level != null
         && var2 != null
         && var2.isEnabled()
         && var1.player.isFallFlying()
         && var3 != null
         && var3.isFallFlying()) {
         Vec3 var4 = this.predictDonor(var3);
         predictPos = var4;
         float var5 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         RecoveredQlClass.beginFrame();
         if (this.marker.is("Модель игрока")) {
            int var6 = vibrantThemeColor(SkycoreClient.themes().accent());
            RecoveredQgClass.addModel(
               var3,
               this.smoothVisualPosition(var3, var4, var5, var1.player.tickCount),
               var5,
               var6,
               RecoveredPmClass.lerp(var6, -1, 0.88F),
               (var3.tickCount + var5) / 20.0F
            );
         } else {
            Vec3 var12 = this.smoothVisualPosition(var3, var4, var5, var1.player.tickCount);
            AABB var7 = AABB.ofSize(var12, 0.75, 0.75, 0.75);
            if (this.filled.get()) {
               int var8 = Mth.clamp(Math.round(this.fillOpacity.get().floatValue() * 2.55F), 0, 255);
               RecoveredQlClass.addFilledBox(var7, RecoveredPmClass.withAlpha(SkycoreClient.themes().accent(), var8));
            }
         }

         RecoveredQlClass.endFrame();
      } else {
         predictPos = Vec3.ZERO;
         this.resetVisualPosition();
      }
   }

   public static double speedBps(LivingEntity var0) {
      if (var0 == null) {
         return Double.POSITIVE_INFINITY;
      }

      Vec3 var1 = var0.position().subtract(var0.xo, var0.yo, var0.zo);
      return Math.hypot(var1.x, var1.z) * 20.0;
   }

   public Vec3 predict(LivingEntity var1, Vec3 var2) {
      if (var1 == null) {
         return var2;
      } else if (this.isBravoffa() && this.isPredicting(var1)) {
         return RecoveredTqClass.predict(var2, var1.getXRot(), var1.getYHeadRot(), this.jarPredictStrength.get());
      } else if (this.isMotionCompatible(var1)) {
         return var2.add(var1.position().subtract(var1.xo, var1.yo, var1.zo));
      } else if (!this.isPredicting(var1)) {
         return var2;
      } else {
         return this.predictionMode.is("По взгляду")
            ? var2.add(var1.calculateViewVector(RecoveredTzClass.pitch(var1), RecoveredTzClass.yaw(var1)).scale(this.jarPredictStrength.get().floatValue()))
            : var2.add(RecoveredTzClass.predictOffset(var1, this.jarPredictStrength.get().floatValue()));
      }
   }

   public static AttackAuraModule aura() {
      return SkycoreClient.modules().get(AttackAuraModule.class).orElse(null);
   }

   public boolean isPredicting(LivingEntity var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      return this.isOvertakeActive()
         && var2 != null
         && var2.isFallFlying()
         && var1 != null
         && var1.isFallFlying()
         && (this.isBravoffa() || !this.isMotionCompatible(var1));
   }

   private void resetVisualPosition() {
      this.visualTarget = null;
      this.previousVisualPos = this.currentVisualPos = Vec3.ZERO;
      this.visualTick = Integer.MIN_VALUE;
   }

   public static boolean isBelowMotionLimit(double var0) {
      return Double.isFinite(var0) && var0 < 20.0;
   }

   public Vec3 onGlidingVelocity(Vec3 var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (this.isEnabled() && var2 != null && var2.isFallFlying()) {
         AttackAuraModule var3 = aura();
         LivingEntity var4 = var3 != null ? var3.currentTarget() : null;
         boolean var5 = SuperFireworkExploitModule.INSTANCE.shouldBoost();
         int var6 = !var5 && SuperFireworkModule.INSTANCE.shouldBoost() ? 1 : 0;
         if (this.responsePending) {
            this.responsePending = false;
            Vec3 var14 = Vec3.directionFromRotation(var2.getXRot(), var2.getYRot());
            float var15 = 1.7F;
            float var9 = var15;
            if (this.slowdown.get() && var4 != null && var2.getEyePosition().distanceTo(var4.getEyePosition().add(var4.getDeltaMovement())) < 2.0) {
               var15 = (float)var4.getDeltaMovement().length();
               var9 = var15;
            } else {
               if (var6 != 0) {
                  return var1;
               }

               if (var5) {
                  float[] var10 = SuperFireworkExploitModule.INSTANCE.resolveBoost(var14);
                  var15 = var10[0] + 0.17F;
                  var9 = var10[1] + 0.17F;
               }
            }

            Vec3 var16 = RecoveredTzClass.flightStep(var2, var14.multiply(var15, var9, var15), 1.0);
            return RecoveredTzClass.limitResponseSpeed(var1, var16);
         } else {
            if (var6 != 0) {
               return var1;
            }

            if (var4 != null) {
               Vec3 var7 = RecoveredTzClass.flightStep(var2, var2.getDeltaMovement(), 3.2);
               Vec3 var8 = new Vec3(var4.getDeltaMovement().x * 1.0E-5F, var4.getDeltaMovement().y * 1.0E-5F, var4.getDeltaMovement().z * 1.0E-5F);
               if (var2.getEyePosition().distanceTo(var4.getEyePosition().add(var4.getDeltaMovement())) < 4.5
                  && var4.isFallFlying()
                  && Math.hypot(var4.getDeltaMovement().x, var4.getDeltaMovement().z) != 0.0) {
                  return RecoveredTzClass.limitResponseSpeed(var1, var7.add(var8));
               }
            }

            return var1;
         }
      } else {
         return var1;
      }
   }
}
