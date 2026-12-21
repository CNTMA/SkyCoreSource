package ru.skycore.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredNsClass;
import ru.skycore.recovered.RecoveredNtClass;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin_cq<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   public LivingEntityRendererMixin_cq() {
   }

   @Inject(
      method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
      at = @At("TAIL")
   )
   private void skycore$captureCustomHead(T var1, S var2, float var3, CallbackInfo var4) {
      ItemStack var5 = var1.getItemBySlot(EquipmentSlot.HEAD);
      ((RecoveredNsClass)var2).skycore$setCustomPlayerHead(RecoveredNtClass.isJackHead(var5));
   }
}
