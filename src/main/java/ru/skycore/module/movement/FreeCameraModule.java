package ru.skycore.module.movement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredBmClass;
import ru.skycore.setting.DoubleSetting;

public final class FreeCameraModule extends Module {
   private final DoubleSetting speedXZ = this.add(new DoubleSetting("Скорость XZ", 1.5, 0.1, 5.0, 0.1));
   private float pitch;
   private float yaw;
   private LocalPlayer owner;
   public static final FreeCameraModule INSTANCE = new FreeCameraModule();
   private Vec3 position;
   private final DoubleSetting speedY = this.add(new DoubleSetting("Скорость Y", 1.0, 0.1, 5.0, 0.1));
   private Vec3 previousPosition;

   public float yaw() {
      return this.yaw;
   }

   public boolean turn(LocalPlayer var1, double var2, double var4) {
      if (!this.isActiveFor(var1)) {
         return false;
      }

      this.yaw = Mth.wrapDegrees(this.yaw + (float)var2 * 0.15F);
      this.pitch = Mth.clamp(this.pitch + (float)var4 * 0.15F, -90.0F, 90.0F);
      return true;
   }

   @Override
   public void onEnable() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1 == null ? null : var1.player;
      if (var2 != null && var1.getCameraEntity() == var2) {
         this.attach(var2);
      }
   }

   private void attach(LocalPlayer var1) {
      this.owner = var1;
      this.position = var1.getEyePosition();
      this.previousPosition = this.position;
      this.yaw = var1.getYRot();
      this.pitch = var1.getXRot();
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      LocalPlayer var2 = var1.player;
      if (var2 != null && var1.getCameraEntity() == var2 && var2.isAlive() && (this.owner == null || this.owner == var2)) {
         if (this.owner == null) {
            this.attach(var2);
         }

         this.previousPosition = this.position;
         Options var3 = var1.options;
         Vec2 var4 = new Vec2(Boolean.compare(var3.keyLeft.isDown(), var3.keyRight.isDown()), Boolean.compare(var3.keyUp.isDown(), var3.keyDown.isDown()))
            .normalized();
         double var5 = Math.toRadians(this.yaw);
         double var7 = this.speedXZ.get();
         double var9 = (-Math.sin(var5) * var4.y + Math.cos(var5) * var4.x) * var7;
         double var11 = (Math.cos(var5) * var4.y + Math.sin(var5) * var4.x) * var7;
         double var13 = var3.keyJump.isDown() ? this.speedY.get() : (var3.keyShift.isDown() ? -this.speedY.get() : 0.0);
         this.position = this.position.add(var9, var13, var11);
      } else {
         this.setEnabled(false);
      }
   }

   @Override
   public void onDisable() {
      this.owner = null;
   }

   private FreeCameraModule() {
      super("Free Camera", "Moves the view independently of the player", Category.MOVEMENT);
      this.position = Vec3.ZERO;
      this.previousPosition = Vec3.ZERO;
      SkycoreClient.events().subscribe(RecoveredBmClass.class, var1 -> {
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      });
   }

   public boolean isActiveFor(Entity var1) {
      return this.owner != null && this.owner == var1;
   }

   public Vec3 position(float var1) {
      return this.previousPosition.lerp(this.position, var1);
   }

   public float pitch() {
      return this.pitch;
   }
}
