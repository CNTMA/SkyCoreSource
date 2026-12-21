package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.skycore.module.movement.AirStuckModule;

@Mixin(Entity.class)
public abstract class EntityMixin_al {
   public EntityMixin_al() {
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Vec3 skycore$airStuckMovement(Vec3 var1) {
      return (Object)this instanceof LocalPlayer var2 ? AirStuckModule.INSTANCE.onMove(var2, var1) : var1;
   }
}
