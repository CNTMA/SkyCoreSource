package ru.skycore.mixin;

import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredNtClass;

@Mixin(PlayerHeadSpecialRenderer.class)
public abstract class PlayerHeadSpecialRendererMixin_dd {
   @Shadow
   @Final
   private PlayerSkinRenderCache playerSkinRenderCache;

   public PlayerHeadSpecialRendererMixin_dd() {
   }

   @Inject(
      method = "extractArgument(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/renderer/PlayerSkinRenderCache$RenderInfo;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void skycore$resolveItemHead(ItemStack var1, CallbackInfoReturnable<RenderInfo> var2) {
      ResolvableProfile var3 = (ResolvableProfile)var1.get(DataComponents.PROFILE);
      var2.setReturnValue(RecoveredNtClass.resolve(this.playerSkinRenderCache, var1, var3, (RenderInfo)var2.getReturnValue()));
   }
}
