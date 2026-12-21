package ru.skycore.mixin;

import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoWebModule;

@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin_dl {
   public HumanoidMobRendererMixin_dl() {
   }

   @Inject(method = "extractHumanoidRenderState", at = @At("TAIL"))
   private static void skycore$hideNoWebModelCrouch(LivingEntity var0, HumanoidRenderState var1, float var2, ItemModelResolver var3, CallbackInfo var4) {
      if (NoWebModule.shouldHideVisualSneak(var0)) {
         var1.isCrouching = false;
         if (var1.pose == Pose.CROUCHING) {
            var1.pose = Pose.STANDING;
         }

         var1.eyeHeight = var0.getEyeHeight(Pose.STANDING);
         var1.boundingBoxHeight = var0.getDimensions(Pose.STANDING).height();
      }
   }
}
