package ru.skycore.mixin;

import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredRlClass;
import ru.skycore.render.PlayerHeadSkinCache;

@Mixin(PlayerHeadSpecialRenderer.class)
public abstract class PlayerHeadSpecialRendererMixin_fc {
   @Shadow
   @Final
   private PlayerSkinRenderCache playerSkinRenderCache;

   public PlayerHeadSpecialRendererMixin_fc() {
   }

   @Inject(method = "extractArgument(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/Object;", at = @At("HEAD"))
   private void pasta$preloadBridge(ItemStack var1, CallbackInfoReturnable<Object> var2) {
      if (var1 != null) {
         RecoveredRlClass.fixItemStack(var1);
         PlayerHeadSkinCache.preloadFromStack(var1);
      }
   }

   @Inject(method = "extractArgument(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/Object;", at = @At("RETURN"), cancellable = true)
   private void pasta$extractBridge(ItemStack var1, CallbackInfoReturnable<Object> var2) {
      RenderInfo var3 = PlayerHeadSkinCache.buildRenderInfo(this.playerSkinRenderCache, var1, var2.getReturnValue() instanceof RenderInfo var4 ? var4 : null);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }
}
