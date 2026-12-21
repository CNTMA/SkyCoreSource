package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.math.Transformation;
import java.util.Optional;
import net.minecraft.client.renderer.item.SpecialModelWrapper.Unbaked;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import ru.skycore.recovered.RecoveredXjClass;

@Mixin(Unbaked.class)
public abstract class UnbakedMixin_fa {
   @Shadow
   @Final
   private net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<?> specialModel;

   public UnbakedMixin_fa() {
   }

   @WrapOperation(
      method = "bake",
      at = @At(value = "INVOKE", target = "Lcom/mojang/math/Transformation;compose(Lorg/joml/Matrix4fc;Ljava/util/Optional;)Lorg/joml/Matrix4fc;")
   )
   private Matrix4fc skycore$legacyHeadTransform(Matrix4fc var1, Optional<Transformation> var2, Operation<Matrix4fc> var3) {
      if (this.specialModel instanceof net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer.Unbaked
         || this.specialModel instanceof net.minecraft.client.renderer.special.SkullSpecialRenderer.Unbaked) {
         var2 = RecoveredXjClass.withLegacyDefault(var2);
      }

      return (Matrix4fc)var3.call(new Object[]{var1, var2});
   }
}
