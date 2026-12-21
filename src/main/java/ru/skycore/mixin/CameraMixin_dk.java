package ru.skycore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoWebModule;

@Mixin(Camera.class)
public abstract class CameraMixin_dk {
   @Shadow
   private float eyeHeight;
   @Shadow
   private float eyeHeightOld;

   public CameraMixin_dk() {
   }

   @Inject(method = "alignWithEntity", at = @At("HEAD"))
   private void skycore$hideNoWebCameraDip(float var1, CallbackInfo var2) {
      Entity var3 = ((Camera)(Object)this).entity();
      if (NoWebModule.shouldHideVisualSneak(var3)) {
         this.eyeHeight = var3.getEyeHeight(Pose.STANDING);
         this.eyeHeightOld = this.eyeHeight;
      }
   }
}
