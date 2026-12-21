package ru.skycore.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityMixin_x {
   @Invoker("getEffectiveGravity")
   double skycore$getEffectiveGravity();
}
