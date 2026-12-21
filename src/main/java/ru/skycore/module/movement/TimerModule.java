package ru.skycore.module.movement;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredWpClass;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.NumberSetting;

public final class TimerModule extends Module {
   private float lastPitch;
   public static final TimerModule INSTANCE = new TimerModule();
   private static final float CHARGE_MAX = 100.0F;
   private double lastX;
   private float appliedSpeed;
   private double lastY;
   private final BooleanSetting smart;
   private static float charge = 0.0F;
   private final NumberSetting speed = this.add(new NumberSetting("Скорость", "", 1.8, 1.0, 5.0, 0.1, ""));
   private float lastYaw;
   private final NumberSetting decaySpeed;
   private double lastZ;
   private static final float SMART_THRESHOLD = 10.0F;

   @Override
   public void onDisable() {
      this.appliedSpeed = 1.0F;
      RecoveredWpClass.resetSpeed();
   }

   private void onPreTick(PlayerEventBj var1) {
      LocalPlayer var2 = var1.player();
      if (var2 != null) {
         this.updateCharge(var2.getYRot(), var2.getXRot(), var2.getX(), var2.getY(), var2.getZ(), false);
         this.tickSpeed();
      }
   }

   private void tickSpeed() {
      if (this.smart.get()) {
         this.appliedSpeed = charge > 10.0F ? this.speed.get().floatValue() : 1.0F;
      } else {
         this.appliedSpeed = this.speed.get().floatValue();
      }

      if (this.isEnabled()) {
         RecoveredWpClass.setSpeed(this.appliedSpeed);
      }

      if (charge < 10.0F && this.smart.get() && this.isEnabled()) {
         this.setEnabled(false);
      }
   }

   private boolean sameAsLast(double var1, double var3, double var5, float var7, float var8) {
      return var1 == this.lastX && var3 == this.lastY && var5 == this.lastZ && var7 == this.lastYaw && var8 == this.lastPitch;
   }

   public float getCharge() {
      return charge;
   }

   public void updateCharge(float var1, float var2, double var3, double var5, double var7, boolean var9) {
      if (this.sameAsLast(var3, var5, var7, var1, var2) || var9) {
         charge++;
         charge++;
      } else if (this.isEnabled()) {
         charge = charge - (float)(this.speed.get() * 2.0 * this.decaySpeed.get());
      }

      charge = (float)Mth.clamp(charge, 0.0, 100.0);
      this.lastX = var3;
      this.lastY = var5;
      this.lastZ = var7;
      this.lastYaw = var1;
      this.lastPitch = var2;
   }

   public float getAppliedSpeed() {
      return this.appliedSpeed;
   }

   private TimerModule() {
      super("Timer", "Client tick timer", Category.MOVEMENT);
      this.smart = this.add(new BooleanSetting("Умный", true));
      this.decaySpeed = this.add(new NumberSetting("Скорость убывания", "", 1.0, 0.5, 3.0, 0.1, ""));
      this.appliedSpeed = 1.0F;
      this.decaySpeed.visibleWhen(this.smart::get);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onPreTick);
   }
}
