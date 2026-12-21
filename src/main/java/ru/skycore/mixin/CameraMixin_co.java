package ru.skycore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.FreeLookModule;
import ru.skycore.recovered.RecoveredIoClass;
import ru.skycore.recovered.RecoveredSsClass;

@Mixin(Camera.class)
public abstract class CameraMixin_co {
   public CameraMixin_co() {
   }

   @Inject(method = "alignWithEntity", at = @At("HEAD"))
   private void skycore$syncCameraRotation(float var1, CallbackInfo var2) {
      Camera var3 = (Camera)(Object)this;
      Entity var4 = var3.entity();
      if (var4 != null) {
         RecoveredSsClass.applyRenderInterpolation();
         RecoveredSsClass.syncFreeLook(var4.getViewYRot(var1), var4.getViewXRot(var1));
      }
   }

   @Redirect(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
   private void skycore$applyVisualFreeLook(Camera var1, float var2, float var3) {
      Minecraft var4 = Minecraft.getInstance();
      FreeLookModule var5 = FreeLookModule.INSTANCE;
      if (var5.isLooking() && var1.entity() != null && var1.entity() == var4.player) {
         ((CameraMixin_e)var1).skycore$invokeSetRotation(var5.getYaw(), var5.getPitch());
      } else if (RecoveredIoClass.update(var4) && var1.entity() == var4.player) {
         float var8 = RecoveredIoClass.yaw();
         float var9 = RecoveredIoClass.pitch();
         if (var4.options.getCameraType().isMirrored()) {
            var8 += 180.0F;
            var9 = -var9;
         }

         ((CameraMixin_e)var1).skycore$invokeSetRotation(var8, var9);
      } else if (RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() && var1.entity() != null && var1.entity() == var4.player) {
         float var6 = RecoveredSsClass.getFreeYaw();
         float var7 = RecoveredSsClass.getFreePitch();
         if (var4.options.getCameraType().isMirrored()) {
            var6 += 180.0F;
            var7 = -var7;
         }

         ((CameraMixin_e)var1).skycore$invokeSetRotation(var6, var7);
      } else {
         ((CameraMixin_e)var1).skycore$invokeSetRotation(var2, var3);
      }
   }
}
