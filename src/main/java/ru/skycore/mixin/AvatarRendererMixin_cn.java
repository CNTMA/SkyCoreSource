package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredSsClass;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin_cn {
   public AvatarRendererMixin_cn() {
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
      at = @At("TAIL")
   )
   private void skycore$fixElytraFlyingTwist(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      Minecraft var5 = Minecraft.getInstance();
      if (var1 instanceof LocalPlayer var6 && var6 == var5.player && RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook()) {
         float var7 = RecoveredSsClass.getRenderServerYaw(var3);
         float var8 = RecoveredSsClass.getVisualBodyYaw(var3);
         var2.bodyRot = var8;
         var2.yRot = Mth.wrapDegrees(var7 - var8);
         var2.xRot = RecoveredSsClass.getRenderServerPitch(var3);
         if (var2.isFallFlying) {
            float var9 = var6.getYRot();
            float var10 = var6.getXRot();
            Vec3 var11 = Vec3.directionFromRotation(var10, var9);
            Vec3 var12;
            if (var1 instanceof ClientAvatarEntity var13) {
               var12 = var13.avatarState().deltaMovementOnPreviousTick().lerp(var1.getDeltaMovement(), var3);
            } else {
               var12 = var1.getDeltaMovement();
            }

            if (var12.horizontalDistanceSqr() > 1.0E-5 && var11.horizontalDistanceSqr() > 1.0E-5) {
               Vec3 var19 = var12.horizontal().normalize();
               Vec3 var14 = var11.horizontal().normalize();
               double var15 = var19.dot(var14);
               double var17 = var12.x * var11.z - var12.z * var11.x;
               var2.shouldApplyFlyingYRot = true;
               var2.flyingYRot = (float)(Math.signum(var17) * Math.acos(Math.min(1.0, Math.abs(var15))));
            } else {
               var2.shouldApplyFlyingYRot = false;
               var2.flyingYRot = 0.0F;
            }
         }
      }
   }
}
