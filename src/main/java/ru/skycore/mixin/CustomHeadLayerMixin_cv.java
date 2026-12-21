package ru.skycore.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock.Type;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.recovered.RecoveredNsClass;
import ru.skycore.recovered.RecoveredNtClass;

@Mixin(CustomHeadLayer.class)
public abstract class CustomHeadLayerMixin_cv<S extends LivingEntityRenderState, M extends EntityModel<S> & HeadedModel> extends RenderLayer<S, M> {
   public CustomHeadLayerMixin_cv(RenderLayerParent<S, M> var1) {
      super(var1);
   }

   @Redirect(
      method = "resolveSkullRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lnet/minecraft/world/level/block/SkullBlock$Type;)Lnet/minecraft/client/renderer/rendertype/RenderType;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/PlayerSkinRenderCache;getOrDefault(Lnet/minecraft/world/item/component/ResolvableProfile;)Lnet/minecraft/client/renderer/PlayerSkinRenderCache$RenderInfo;"
      )
   )
   private RenderInfo skycore$resolveEquippedHead(PlayerSkinRenderCache var1, ResolvableProfile var2, S var3, Type var4) {
      RenderInfo var5 = var1.getOrDefault(var2);
      boolean var6 = ((RecoveredNsClass)var3).skycore$isCustomPlayerHead();
      return RecoveredNtClass.resolve(var1, var2, var5, var6);
   }
}
