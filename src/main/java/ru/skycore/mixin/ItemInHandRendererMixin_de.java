package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.HandsModule;
import ru.skycore.module.render.SwingAnimationsModule;
import ru.skycore.module.render.ViewModelModule;
import ru.skycore.recovered.RecoveredJeClass;
import ru.skycore.recovered.RecoveredJuClass;
import ru.skycore.recovered.RecoveredMeClass;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.recovered.RecoveredSsClass;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin_de {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   private ItemStack mainHandItem;
   @Shadow
   private float mainHandHeight;
   @Shadow
   private float oMainHandHeight;

   public ItemInHandRendererMixin_de() {
   }

   @Shadow
   public abstract void renderPlayerArm(PoseStack var1, SubmitNodeCollector var2, int var3, float var4, float var5, HumanoidArm var6);

   @Shadow
   public abstract void renderMap(PoseStack var1, SubmitNodeCollector var2, int var3, ItemStack var4);

   @ModifyExpressionValue(
      method = "submitHandsWithItems",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;mainHandItem:Lnet/minecraft/world/item/ItemStack;")
   )
   private ItemStack skycore$visualMainHandAtRender(ItemStack var1) {
      return RecoveredRoClass.getVisualStack(var1);
   }

   @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
   private void skycore$holdMyItemsFrame(CallbackInfo var1) {
      if (SwingAnimationsModule.INSTANCE.isHoldMyItems()) {
         RecoveredJeClass.beginFrame();
      }
   }

   @ModifyExpressionValue(
      method = "submitHandsWithItems",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer$HandRenderSelection;renderMainHand:Z"),
            @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer$HandRenderSelection;renderOffHand:Z")
      }
   )
   private boolean skycore$holdMyItemsBothHands(boolean var1) {
      return SwingAnimationsModule.INSTANCE.isHoldMyItems()
         || SwingAnimationsModule.INSTANCE.is3DMode() && SwingAnimationsModule.INSTANCE.show3DOffhand.get()
         || var1;
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void skycore$stabilizeVisualSwap(CallbackInfo var1) {
      if (RecoveredRoClass.shouldSuppressEquipAnimation()) {
         LocalPlayer var2 = this.minecraft.player;
         if (var2 != null) {
            this.mainHandItem = RecoveredRoClass.getVisualStack(var2.getMainHandItem());
            this.mainHandHeight = 1.0F;
            this.oMainHandHeight = 1.0F;
         }
      }
   }

   @Inject(method = "tick", at = @At("RETURN"))
   private void skycore$finishStabilizingVisualSwap(CallbackInfo var1) {
      if (RecoveredRoClass.shouldSuppressEquipAnimation()) {
         this.mainHandHeight = 1.0F;
         this.oMainHandHeight = 1.0F;
      }
   }

   @Redirect(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;")
   )
   private ItemStack skycore$spoofMainHandInTick(LocalPlayer var1) {
      return RecoveredRoClass.getVisualStack(var1.getMainHandItem());
   }

   @Inject(method = "shouldInstantlyReplaceVisibleItem", at = @At("HEAD"), cancellable = true)
   private void skycore$instantReplaceDuringVisualHold(ItemStack var1, ItemStack var2, CallbackInfoReturnable<Boolean> var3) {
      if (RecoveredRoClass.shouldSuppressEquipAnimation()) {
         var3.setReturnValue(true);
      }
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot(F)F"), require = 0)
   private float skycore$useFreeLookPitchLocal(LocalPlayer var1, float var2) {
      return this.skycore$freeLookPitch(var1, var2);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getXRot(F)F"), require = 0)
   private float skycore$useFreeLookPitchEntity(Entity var1, float var2) {
      return var1 instanceof LocalPlayer var3 ? this.skycore$freeLookPitch(var3, var2) : var1.getXRot(var2);
   }

   private float skycore$freeLookPitch(LocalPlayer var1, float var2) {
      return RecoveredSsClass.isActive() && !RecoveredSsClass.isClientLook() ? RecoveredSsClass.getFreePitch() : var1.getXRot(var2);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getViewXRot(F)F"), require = 0)
   private float skycore$useCameraPitch(LocalPlayer var1, float var2) {
      return this.minecraft.gameRenderer.mainCamera().xRot();
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"), require = 0)
   private float skycore$useCameraPitchEntity(Entity var1, float var2) {
      return this.minecraft.gameRenderer.mainCamera().xRot();
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getViewYRot(F)F"), require = 0)
   private float skycore$useCameraYaw(LocalPlayer var1, float var2) {
      float var3 = Mth.lerp(var2, var1.yBobO, var1.yBob);
      return RecoveredMeClass.cameraYawNearBob(this.minecraft.gameRenderer.mainCamera().yRot(), var3);
   }

   @Redirect(method = "submitHandsWithItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"), require = 0)
   private float skycore$useCameraYawEntity(Entity var1, float var2) {
      LocalPlayer var3 = var1 instanceof LocalPlayer var4 ? var4 : this.minecraft.player;
      float var6 = this.minecraft.gameRenderer.mainCamera().yRot();
      if (var3 == null) {
         return var6;
      }

      float var5 = Mth.lerp(var2, var3.yBobO, var3.yBob);
      return RecoveredMeClass.cameraYawNearBob(var6, var5);
   }

   @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
   private void skycore$captureSwingProgress(
      AbstractClientPlayer var1,
      float var2,
      float var3,
      InteractionHand var4,
      float var5,
      ItemStack var6,
      float var7,
      PoseStack var8,
      SubmitNodeCollector var9,
      int var10,
      CallbackInfo var11
   ) {
      SwingAnimationsModule.captureSwing(var5, var7);
      HandsModule.INSTANCE.observeSwing(var4, var5);
      if (SwingAnimationsModule.INSTANCE.is3DMode()
         && RecoveredJuClass.INSTANCE
            .render(
               (ItemInHandRenderer)(Object)this,
               this::renderPlayerArm,
               var1,
               var2,
               var4,
               var5,
               var4 == InteractionHand.MAIN_HAND ? RecoveredRoClass.getVisualStack(var6) : var6,
               var7,
               var8,
               var9,
               var10
            )) {
         var11.cancel();
      } else if (SwingAnimationsModule.INSTANCE.isHoldMyItems()) {
         RecoveredJeClass.render(
            (ItemInHandRenderer)(Object)this,
            (var1x, var2x, var3x, var4x) -> this.renderPlayerArm(var1x, var2x, var3x, 0.0F, 0.0F, var4x),
            this::renderMap,
            var1,
            var2,
            var3,
            var4,
            var5,
            var6,
            var7,
            var8,
            var9,
            var10
         );
         var11.cancel();
      }
   }

   @Inject(method = "applyItemArmTransform", at = @At("HEAD"), cancellable = true)
   private void skycore$modifyEquipOffset(PoseStack var1, HumanoidArm var2, float var3, CallbackInfo var4) {
      SwingAnimationsModule var5 = SwingAnimationsModule.INSTANCE;
      if (var5.shouldSkipEquipOffset(var2)) {
         ViewModelModule.INSTANCE.applyHandPosition(var1, var2);
         var4.cancel();
      } else {
         float var6 = var5.modifyEquipProgress(var2, var3);
         if (var6 != var3) {
            int var7 = var2 == HumanoidArm.RIGHT ? 1 : -1;
            var1.translate(var7 * 0.56F, -0.52F + var6 * -0.6F, -0.72F);
            ViewModelModule.INSTANCE.applyHandPosition(var1, var2);
            var4.cancel();
         }
      }
   }

   @Inject(method = "applyItemArmTransform", at = @At("RETURN"))
   private void skycore$applyViewModel(PoseStack var1, HumanoidArm var2, float var3, CallbackInfo var4) {
      ViewModelModule.INSTANCE.applyHandPosition(var1, var2);
   }

   @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true)
   private void skycore$customSwingArm(float var1, PoseStack var2, int var3, HumanoidArm var4, CallbackInfo var5) {
      SwingAnimationsModule var6 = SwingAnimationsModule.INSTANCE;
      float var7 = SwingAnimationsModule.capturedEquip();
      if (var6.applyCustomSwing(var2, var1, var7, var4)) {
         var5.cancel();
      }
   }

   @Inject(method = "applyEatTransform", at = @At("HEAD"), cancellable = true)
   private void skycore$customEatTransform(PoseStack var1, float var2, HumanoidArm var3, ItemStack var4, Player var5, CallbackInfo var6) {
      SwingAnimationsModule var7 = SwingAnimationsModule.INSTANCE;
      if (var7.shouldApplyAnimation() && var7.eatAnim.get() && var5.isUsingItem()) {
         var7.applyCustomEatTransform(var1, var2, var3, var4);
         var6.cancel();
      }
   }
}
