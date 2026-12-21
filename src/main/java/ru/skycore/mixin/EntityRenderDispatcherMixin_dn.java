package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.ImpulseModule;
import ru.skycore.module.render.KillEffectModule;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin_dn {
   public EntityRenderDispatcherMixin_dn() {
   }

   @Inject(method = "extractEntity", at = @At("RETURN"))
   private void skycore$rememberPose(Entity var1, float var2, CallbackInfoReturnable<EntityRenderState> var3) {
      EntityRenderState var4 = (EntityRenderState)var3.getReturnValue();
      KillEffectModule.INSTANCE.remember(var1, var4);
      if (var4 instanceof ItemEntityRenderState var5) {
         ImpulseModule.INSTANCE.lightItem(var5, var2);
      }
   }

   @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
   private void skycore$hideKillEffectCorpse(Entity var1, Frustum var2, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
      if (KillEffectModule.INSTANCE.hides(var1)) {
         var9.setReturnValue(false);
      }
   }

   @Inject(
      method = "submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private <S extends EntityRenderState> void skycore$hidePlayers(
      S var1, CameraRenderState var2, double var3, double var5, double var7, PoseStack var9, SubmitNodeCollector var10, CallbackInfo var11
   ) {
      if (var1 instanceof AvatarRenderState var12) {
         Minecraft var13 = Minecraft.getInstance();
         LocalPlayer var14 = var13.player;
         if (var14 != null) {
            boolean var15 = !var13.options.getCameraType().isFirstPerson();
            if (NoRenderModule_jv.shouldRemoveThirdPersonSelf() && var15 && var12.id == var14.getId()) {
               var11.cancel();
            } else if (NoRenderModule_jv.shouldRemoveOtherPlayers() && var12.id != var14.getId()) {
               var11.cancel();
            }
         }
      }
   }
}
