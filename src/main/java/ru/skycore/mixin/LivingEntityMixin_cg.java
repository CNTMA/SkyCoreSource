package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.skycore.module.movement.NoWebModule;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_cg {
   public LivingEntityMixin_cg() {
   }

   @ModifyReturnValue(method = "getSpeed", at = @At("RETURN"))
   private float skycore$normalizeWebSpeed(float var1) {
      return (Object)this instanceof LocalPlayer var2 ? NoWebModule.normalizedWebMovementSpeed(var2, var1) : var1;
   }
}
