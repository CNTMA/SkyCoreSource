package ru.skycore.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.LayerRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredMiClass;
import ru.skycore.recovered.RecoveredMoClass;

@Mixin(ItemModelResolver.class)
public abstract class ItemModelResolverMixin_ey {
   public ItemModelResolverMixin_ey() {
   }

   @Inject(method = "appendItemLayers", at = @At("HEAD"), cancellable = true)
   private void skycore$customSword(ItemStackRenderState var1, ItemStack var2, ItemDisplayContext var3, Level var4, ItemOwner var5, int var6, CallbackInfo var7) {
      RecoveredMiClass var8 = RecoveredMiClass.INSTANCE;
      RecoveredMiClass.Argument var9 = var8.prepare(var2, var3);
      if (var9 != null) {
         var8.setupLayer(var1.newLayer(), var9);
         var1.setAnimated();
         var7.cancel();
      } else if (RecoveredMoClass.shouldReplace(var2)) {
         RecoveredMoClass.Argument var10 = RecoveredMoClass.selected(var3);
         if (var10 != null) {
            LayerRenderState var11 = var1.newLayer();
            if (RecoveredMoClass.INSTANCE.setupLayer(var11, var10)) {
               var1.setAnimated();
               var7.cancel();
            }
         }
      }
   }
}
