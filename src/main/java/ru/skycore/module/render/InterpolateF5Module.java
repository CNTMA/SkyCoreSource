package ru.skycore.module.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredSsClass;

public final class InterpolateF5Module extends Module {
   private static final float DISTANCE_SPEED = 0.13F;
   private boolean switchAnimating;
   private float currentDistance;
   private boolean wasThirdPerson;
   private float heightOffset;
   private static final float ROTATION_SMOOTH = 0.28F;
   private float prevHeightOffset;
   private float currentPitch;
   private float prevPitch;
   private float prevDistance;
   private float currentYaw;
   private static final float ANIM_SPEED = 0.13F;
   private float prevYaw;
   private boolean needsInit = true;
   private static final float CAMERA_DISTANCE = 4.1F;
   private static final float SWITCH_ANIM_SPEED = 0.26F;
   private static final float JUMP_MULTIPLIER = 2.0F;
   private static final float SNEAK_OFFSET = 0.5F;

   private void initCamera(boolean var1) {
      LocalPlayer var2 = Minecraft.getInstance().player;
      if (var2 != null) {
         this.currentYaw = this.prevYaw = this.referenceYaw(var2);
         this.currentPitch = this.prevPitch = this.referencePitch(var2);
         this.currentDistance = this.prevDistance = var1 ? 0.0F : 4.1F;
         this.heightOffset = this.prevHeightOffset = 0.0F;
         this.switchAnimating = var1;
         this.needsInit = false;
      }
   }

   private void updateCamera() {
      LocalPlayer var1 = Minecraft.getInstance().player;
      if (var1 != null) {
         if (this.needsInit) {
            this.initCamera(true);
         } else {
            this.prevYaw = this.currentYaw;
            this.prevPitch = this.currentPitch;
            this.prevDistance = this.currentDistance;
            this.prevHeightOffset = this.heightOffset;
            this.currentYaw = this.currentYaw + Mth.wrapDegrees(this.referenceYaw(var1) - this.currentYaw) * 0.28F;
            this.currentPitch = Mth.clamp(this.currentPitch + (this.referencePitch(var1) - this.currentPitch) * 0.28F, -90.0F, 90.0F);
            float var2 = this.switchAnimating ? 0.26F : 0.13F;
            this.currentDistance = this.currentDistance + (4.1F - this.currentDistance) * var2;
            if (this.switchAnimating && Math.abs(4.1F - this.currentDistance) <= 0.02F) {
               this.currentDistance = 4.1F;
               this.switchAnimating = false;
            }

            float var3 = 0.0F;
            if (var1.isShiftKeyDown()) {
               var3 = -0.5F;
            }

            if (!var1.onGround()) {
               var3 += (float)(-var1.getDeltaMovement().y * 2.0);
            }

            this.heightOffset = this.heightOffset + (var3 - this.heightOffset) * 0.13F;
         }
      }
   }

   private static float clamp01(float var0) {
      return Mth.clamp(var0, 0.0F, 1.0F);
   }

   public float getInterpolatedPitch(float var1) {
      this.ensureInitialized();
      return Mth.clamp(this.prevPitch + (this.currentPitch - this.prevPitch) * clamp01(var1), -90.0F, 90.0F);
   }

   private float referenceYaw(LocalPlayer var1) {
      return RecoveredSsClass.isActive() ? RecoveredSsClass.getFreeYaw() : var1.getYRot();
   }

   @Override
   public void onEnable() {
      this.needsInit = true;
      this.wasThirdPerson = false;
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && !var1.options.getCameraType().isFirstPerson()) {
         this.initCamera(true);
         this.wasThirdPerson = true;
      }
   }

   public float getInterpolatedYaw(float var1) {
      this.ensureInitialized();
      return this.prevYaw + (this.currentYaw - this.prevYaw) * clamp01(var1);
   }

   @Override
   public void onDisable() {
      this.needsInit = true;
      this.wasThirdPerson = false;
      this.switchAnimating = false;
      this.currentDistance = 0.0F;
      this.prevDistance = 0.0F;
      this.heightOffset = 0.0F;
      this.prevHeightOffset = 0.0F;
   }

   public float getInterpolatedHeightOffset(float var1) {
      this.ensureInitialized();
      return this.prevHeightOffset + (this.heightOffset - this.prevHeightOffset) * clamp01(var1);
   }

   public InterpolateF5Module() {
      super("InterpolateF5", "Smooth F5 camera transitions", Category.RENDER);
   }

   public float getInterpolatedDistance(float var1) {
      this.ensureInitialized();
      return this.prevDistance + (this.currentDistance - this.prevDistance) * clamp01(var1);
   }

   private void ensureInitialized() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.needsInit && var1.player != null && !var1.options.getCameraType().isFirstPerson()) {
         this.initCamera(true);
         this.wasThirdPerson = true;
      }
   }

   private float referencePitch(LocalPlayer var1) {
      return RecoveredSsClass.isActive() ? RecoveredSsClass.getFreePitch() : var1.getXRot();
   }

   public static InterpolateF5Module enabled() {
      return SkycoreClient.modules().get(InterpolateF5Module.class).filter(Module::isEnabled).orElse(null);
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null && var1.level != null) {
         int var2 = !var1.options.getCameraType().isFirstPerson() ? 1 : 0;
         if (var2 != 0 && !this.wasThirdPerson) {
            this.initCamera(true);
         }

         if (var2 == 0 && this.wasThirdPerson) {
            this.needsInit = true;
            this.switchAnimating = false;
         }

         this.wasThirdPerson = var2 != 0;
         if (var2 != 0) {
            this.updateCamera();
         }
      } else {
         this.needsInit = true;
         this.wasThirdPerson = false;
      }
   }
}
