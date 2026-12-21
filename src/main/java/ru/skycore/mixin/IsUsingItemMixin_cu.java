package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.AnimationModule;

@Mixin(IsUsingItem.class)
public abstract class IsUsingItemMixin_cu {
   public IsUsingItemMixin_cu() {
   }

   @Inject(method = "get", at = @At("RETURN"), cancellable = true)
   private void skycore$gateConsumptionSprites(
      ItemStack var1, ClientLevel var2, LivingEntity var3, int var4, ItemDisplayContext var5, CallbackInfoReturnable<Boolean> var6
   ) {
      if (var6.getReturnValueZ()) {
         AnimationModule var7 = AnimationModule.INSTANCE;
         if (!var1.is(Items.APPLE) && !var1.is(Items.GOLDEN_APPLE) && !var1.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            if (var1.is(Items.POTION) && !var7.potionsEnabled()) {
               var6.setReturnValue(false);
            }
         } else if (!var7.applesEnabled()) {
            var6.setReturnValue(false);
         }
      }
   }
}
