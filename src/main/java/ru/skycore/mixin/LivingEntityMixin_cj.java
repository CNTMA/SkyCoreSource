package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import ru.skycore.module.combat.AutoSpearModule_cp;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.module.movement.GrimGlideModule;
import ru.skycore.module.movement.SuperFireworkModule;
import ru.skycore.recovered.RecoveredUfClass;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_cj {
   public LivingEntityMixin_cj() {
   }

   @ModifyReturnValue(method = "updateFallFlyingMovement", at = @At("RETURN"))
   private Vec3 skycore$gliding(Vec3 var1) {
      if (!((Object)this instanceof LocalPlayer) || !RecoveredUfClass.isActive()) {
         return var1;
      }

      if (GrimGlideModule.INSTANCE.shouldUseVanillaGlideLook()) {
         return GrimGlideModule.INSTANCE.onGlidingVelocity(var1);
      }

      if (AutoSpearModule_cp.INSTANCE.isBoosting()) {
         return AutoSpearModule_cp.INSTANCE.onGlidingVelocity(var1);
      }

      var1 = SuperFireworkModule.INSTANCE.onGlidingVelocity(var1);
      return ElytraTargetModule.INSTANCE.onGlidingVelocity(var1);
   }
}
