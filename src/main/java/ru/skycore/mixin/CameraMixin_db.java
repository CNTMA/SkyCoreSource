package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.render.InterpolateF5Module;

@Mixin(Camera.class)
public abstract class CameraMixin_db {
   @Shadow
   private boolean detached;

   public CameraMixin_db() {
   }

   @Shadow
   public abstract void setPosition(Vec3 var1);

   @Inject(method = "alignWithEntity", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Camera;detached:Z", opcode = 181))
   private void skycore$freeCameraBeforeThirdPersonOffset(float var1, CallbackInfo var2) {
      Camera var3 = (Camera)(Object)this;
      FreeCameraModule var4 = FreeCameraModule.INSTANCE;
      if (var4.isActiveFor(var3.entity()) && !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
         this.setPosition(var4.position(var1));
         ((CameraMixin_e)var3).skycore$invokeSetRotation(var4.yaw(), var4.pitch());
      }
   }

   @Inject(method = "alignWithEntity", at = @At("TAIL"))
   private void skycore$renderFreeCameraAndPlayer(float var1, CallbackInfo var2) {
      Camera var3 = (Camera)(Object)this;
      FreeCameraModule var4 = FreeCameraModule.INSTANCE;
      if (var4.isActiveFor(var3.entity())) {
         if (!this.detached) {
            this.setPosition(var4.position(var1));
            ((CameraMixin_e)var3).skycore$invokeSetRotation(var4.yaw(), var4.pitch());
         }

         this.detached = true;
      }
   }

   @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
   private float skycore$interpolateThirdPersonYaw(Entity var1, float var2, Operation<Float> var3) {
      InterpolateF5Module var4 = skycore$module();
      return var4 == null ? (Float)var3.call(new Object[]{var1, var2}) : var4.getInterpolatedYaw(var2);
   }

   @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
   private float skycore$interpolateThirdPersonPitch(Entity var1, float var2, Operation<Float> var3) {
      InterpolateF5Module var4 = skycore$module();
      return var4 == null ? (Float)var3.call(new Object[]{var1, var2}) : var4.getInterpolatedPitch(var2);
   }

   @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
   private float skycore$interpolateThirdPersonDistance(Camera var1, float var2, Operation<Float> var3, @Local(argsOnly = true) float var4) {
      InterpolateF5Module var5 = skycore$module();
      if (var5 != null) {
         var2 = var5.getInterpolatedDistance(var4);
      }

      return FreeCameraModule.INSTANCE.isActiveFor(var1.entity()) ? var2 : (Float)var3.call(new Object[]{var1, var2});
   }

   @WrapOperation(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;move(FFF)V"))
   private void skycore$interpolateThirdPersonHeight(Camera var1, float var2, float var3, float var4, Operation<Void> var5, @Local(argsOnly = true) float var6) {
      InterpolateF5Module var7 = skycore$module();
      if (var7 != null) {
         var3 += var7.getInterpolatedHeightOffset(var6);
      }

      var5.call(new Object[]{var1, var2, var3, var4});
   }

   private static InterpolateF5Module skycore$module() {
      Minecraft var0 = Minecraft.getInstance();
      return var0.player != null && var0.level != null && !var0.options.getCameraType().isFirstPerson() ? InterpolateF5Module.enabled() : null;
   }
}
