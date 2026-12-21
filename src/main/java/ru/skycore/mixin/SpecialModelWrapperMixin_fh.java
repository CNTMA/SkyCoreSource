package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.skycore.recovered.RecoveredXgClass;

@Mixin(SpecialModelWrapper.class)
public abstract class SpecialModelWrapperMixin_fh {
   public SpecialModelWrapperMixin_fh() {
   }

   @WrapOperation(
      method = "update",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setupSpecialModel(Lnet/minecraft/client/renderer/special/SpecialModelRenderer;Ljava/lang/Object;)V"
      )
   )
   private void skycore$positionPlayerHeadInGui(
      LayerRenderState var1,
      SpecialModelRenderer<?> var2,
      Object var3,
      Operation<Void> var4,
      ItemStackRenderState var5,
      ItemStack var6,
      ItemModelResolver var7,
      ItemDisplayContext var8,
      ClientLevel var9,
      ItemOwner var10,
      int var11
   ) {
      if (var8 == ItemDisplayContext.GUI && var6 != null && var6.is(Items.PLAYER_HEAD) && var2 != null && var2.getClass() == PlayerHeadSpecialRenderer.class) {
         SpecialModelRenderer var12 = var2;
         var4.call(new Object[]{var1, new RecoveredXgClass(var12), var3});
      } else {
         var4.call(new Object[]{var1, var2, var3});
      }
   }
}
