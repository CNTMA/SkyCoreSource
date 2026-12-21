package ru.skycore.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityMixin_ap {
   @Unique
   private float skycore$resolvedYaw;
   @Unique
   private float skycore$resolvedPitch;

   public EntityMixin_ap() {
   }
}
