package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.SwingAnimationsModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_ca {
   public LivingEntityMixin_ca() {
   }

   @Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
   private void skycore$customSwingDuration(CallbackInfoReturnable<Integer> var1) {
      LivingEntity var2 = (LivingEntity)(Object)this;
      if (var2 == Minecraft.getInstance().player) {
         InteractionHand var3 = var2.swingingArm != null ? var2.swingingArm : InteractionHand.MAIN_HAND;
         Integer var4 = SwingAnimationsModule.INSTANCE.customSwingDuration(var3);
         if (var4 != null) {
            var1.setReturnValue(var4);
         }
      }
   }
}
