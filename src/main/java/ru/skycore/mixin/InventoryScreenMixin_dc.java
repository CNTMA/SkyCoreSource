package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredObClass;
import ru.skycore.recovered.RecoveredSsClass;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin_dc {
   @Unique
   private static boolean skycore$useServerRotation;

   public InventoryScreenMixin_dc() {
   }

   @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"))
   private static void skycore$beginRotationPreview(
      GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, LivingEntity var9, CallbackInfo var10
   ) {
      skycore$useServerRotation = !RecoveredObClass.isActive()
         && var9 == Minecraft.getInstance().player
         && RecoveredSsClass.isActive()
         && !RecoveredSsClass.isClientLook();
   }

   @Redirect(
      method = "extractEntityInInventoryFollowsMouse",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;bodyRot:F", opcode = 181)
   )
   private static void skycore$previewBodyYaw(LivingEntityRenderState var0, float var1) {
      if (RecoveredObClass.isActive()) {
         var0.bodyRot = 180.0F + RecoveredObClass.yaw();
      } else if (!skycore$useServerRotation) {
         var0.bodyRot = var1;
      } else {
         float var2 = Mth.wrapDegrees(RecoveredSsClass.getServerYaw() - RecoveredSsClass.getFreeYaw());
         var0.bodyRot = 180.0F + var2;
      }
   }

   @Redirect(
      method = "extractEntityInInventoryFollowsMouse",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;yRot:F", opcode = 181)
   )
   private static void skycore$previewHeadYaw(LivingEntityRenderState var0, float var1) {
      var0.yRot = RecoveredObClass.isActive()
         ? RecoveredObClass.yaw()
         : (skycore$useServerRotation ? Mth.wrapDegrees(RecoveredSsClass.getServerYaw() - RecoveredSsClass.getFreeYaw()) : var1);
   }

   @Redirect(
      method = "extractEntityInInventoryFollowsMouse",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;xRot:F", opcode = 181)
   )
   private static void skycore$previewPitch(LivingEntityRenderState var0, float var1) {
      var0.xRot = RecoveredObClass.isActive() ? RecoveredObClass.pitch() : (skycore$useServerRotation ? RecoveredSsClass.getServerPitch() : var1);
   }

   @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("RETURN"))
   private static void skycore$endRotationPreview(
      GuiGraphicsExtractor var0, int var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, LivingEntity var9, CallbackInfo var10
   ) {
      skycore$useServerRotation = false;
   }
}
