package ru.skycore.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.TeleportAnimationModule;

@Mixin(value = Camera.class, priority = 800)
public abstract class CameraMixin_dz {
   public CameraMixin_dz() {
   }

   @Shadow
   public abstract void setPosition(Vec3 var1);

   @Inject(method = "alignWithEntity", at = @At("TAIL"))
   private void skycore$interpolateTeleport(float var1, CallbackInfo var2) {
      Vec3 var3 = TeleportAnimationModule.INSTANCE.cameraPosition((Camera)(Object)this, var1);
      if (var3 != null) {
         this.setPosition(var3);
      }
   }
}
