package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PlayerEventBj;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.setting.BooleanSetting;
import ru.skycore.setting.DoubleSetting;
import ru.skycore.setting.ModeSetting;

public final class SpeedHVHModule extends Module {
   private boolean appliedHorizontalBoost;
   public static final SpeedHVHModule INSTANCE = new SpeedHVHModule();
   private final BooleanSetting buffOnly;
   private final ModeSetting buffLevel;
   private int testCorrections;
   private final ModeSetting mode = this.add(new ModeSetting("Мод", "Ваниль", "Ваниль"));
   private int testOrderPackets;
   private final DoubleSetting speed;

   @Override
   public void onEnable() {
      this.testCorrections = 0;
      this.testOrderPackets = 0;
      this.appliedHorizontalBoost = false;
   }

   public int getTestOrderPackets() {
      return this.testOrderPackets;
   }

   private int requiredBuffLevel() {
      if (this.buffLevel.is("Скорость 2")) {
         return 2;
      } else {
         return this.buffLevel.is("Скорость 3") ? 3 : 1;
      }
   }

   private int getBuffLevel(LocalPlayer var1) {
      MobEffectInstance var2 = var1.getEffect(MobEffects.SPEED);
      return var2 == null ? 0 : var2.getAmplifier() + 1;
   }

   private float targetSpeed(LocalPlayer var1) {
      float var2 = this.speed.get().floatValue();
      MobEffectInstance var3 = var1.getEffect(MobEffects.SLOWNESS);
      if (var3 != null) {
         var2 *= Math.max(0.3F, 1.0F - 0.15F * (var3.getAmplifier() + 1));
      }

      return var2;
   }

   private boolean canRun(LocalPlayer var1) {
      return var1 != null && !var1.getAbilities().flying && (!this.buffOnly.get() || this.getBuffLevel(var1) >= this.requiredBuffLevel());
   }

   private void onMoving(PlayerEventBj var1) {
      if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null && var3.input != null) {
            Vec2 var4 = var3.input.getMoveVector();
            int var5 = !var2.options.keyUp.isDown() && !var2.options.keyDown.isDown() && !var2.options.keyLeft.isDown() && !var2.options.keyRight.isDown()
               ? 0
               : 1;
            if (var5 != 0 && !(var4.lengthSquared() < 1.0E-4F)) {
               if (!this.canRun(var3)) {
                  this.appliedHorizontalBoost = false;
               } else {
                  float var10 = this.targetSpeed(var3);
                  setSpeed(var3, var4, var10);
                  this.appliedHorizontalBoost = true;
               }
            } else if (this.appliedHorizontalBoost) {
               Vec3 var6 = var3.getDeltaMovement();
               var3.setDeltaMovement(0.0, var6.y, 0.0);
               this.appliedHorizontalBoost = false;
            }
         } else {
            this.appliedHorizontalBoost = false;
         }
      }
   }

   private static void setSpeed(LocalPlayer var0, Vec2 var1, double var2) {
      if (var1 != null && !(var1.lengthSquared() < 1.0E-4F)) {
         float var4 = var0.getYRot();
         if (var1.y < 0.0F) {
            var4 += 180.0F;
         }

         float var5 = var1.y < 0.0F ? -0.5F : (var1.y > 0.0F ? 0.5F : 1.0F);
         if (var1.x > 0.0F) {
            var4 -= 90.0F * var5;
         }

         if (var1.x < 0.0F) {
            var4 += 90.0F * var5;
         }

         double var6 = Math.toRadians(var4);
         Vec3 var8 = var0.getDeltaMovement();
         var0.setDeltaMovement(-Math.sin(var6) * var2, var8.y, Math.cos(var6) * var2);
      }
   }

   private SpeedHVHModule() {
      super("SpeedHVH", "Спиды ёпта", Category.MOVEMENT);
      this.buffOnly = this.add(new BooleanSetting("Только под бафом", true));
      this.buffLevel = this.add(new ModeSetting("Уровень бафа", "Любой", "Любой", "Скорость 1", "Скорость 2", "Скорость 3"));
      this.speed = this.add(new DoubleSetting("Скорость", 0.4, 0.2, 1.0, 0.1));
      this.buffLevel.visibleWhen(this.buffOnly::get);
      SkycoreClient.events().subscribe(PlayerEventBj.class, this::onMoving);
   }

   @Override
   public void onDisable() {
      this.appliedHorizontalBoost = false;
   }

   public Vec3 onMove(Vec3 var1) {
      return var1;
   }

   public boolean configureLocalTest(boolean var1) {
      ServerData var2 = Minecraft.getInstance().getCurrentServer();
      if (Boolean.getBoolean("skycore.localSpeedTest") && var2 != null && "127.0.0.1:25579".equals(var2.ip)) {
         this.mode.set("Ваниль");
         return true;
      } else {
         return false;
      }
   }

   public int getTestCorrections() {
      return this.testCorrections;
   }
}
