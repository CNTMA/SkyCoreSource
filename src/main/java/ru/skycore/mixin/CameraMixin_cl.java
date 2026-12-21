package ru.skycore.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.skycore.module.render.AspectRatioModule;

@Mixin(Camera.class)
public abstract class CameraMixin_cl {
   public CameraMixin_cl() {
   }

   @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setupPerspective(FFFFF)V"))
   private void skycore$aspectWorldProjection(Args var1) {
      float var2 = (Float)var1.get(3);
      float var3 = (Float)var1.get(4);
      var1.set(3, AspectRatioModule.INSTANCE.width(var2, var3));
   }

   @ModifyArg(
      method = "createProjectionMatrixForCulling",
      at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;perspective(FFFFZ)Lorg/joml/Matrix4f;"),
      index = 1
   )
   private float skycore$aspectCulling(float var1) {
      return AspectRatioModule.INSTANCE.aspect(var1);
   }
}
