package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.module.combat.ElytraTargetModule;
import ru.skycore.module.movement.SuperFireworkExploitModule;
import ru.skycore.module.movement.SuperFireworkModule;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin_am {
   @Shadow
   private LivingEntity attachedToEntity;
   @Unique
   private Vec3 skycore$look;
   @Unique
   private int skycore$fireworkAge;

   public FireworkRocketEntityMixin_am() {
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"))
   private Vec3 skycore$captureLook(LivingEntity var1) {
      this.skycore$look = var1.getLookAngle();
      return this.skycore$look;
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;", ordinal = 0))
   private Vec3 skycore$elytraBoost(Vec3 var1, double var2, double var4, double var6) {
      SuperFireworkExploitModule var8 = SuperFireworkExploitModule.INSTANCE;
      SuperFireworkModule var9 = SuperFireworkModule.INSTANCE;
      Minecraft var10 = Minecraft.getInstance();
      LocalPlayer var11 = var10.player;
      ElytraTargetModule.INSTANCE.onFirework(this.attachedToEntity);
      if (this.attachedToEntity == var11 && this.skycore$look != null) {
         if (var8.shouldBoost()) {
            float[] var16 = var8.resolveBoost(this.skycore$look);
            this.skycore$fireworkAge++;
            float var13 = var16[0];
            float var14 = var16[1];
            Vec3 var15 = this.skycore$look;
            return var1.add(
               var15.x * 0.1 + (var15.x * var13 - var1.x) * 0.5,
               var15.y * 0.1 + (var15.y * var14 - var1.y) * 0.5,
               var15.z * 0.1 + (var15.z * var13 - var1.z) * 0.5
            );
         }

         if (var9.shouldBoost()) {
            Vec3 var12 = var9.onFirework(this.attachedToEntity, this.skycore$look, var1);
            this.skycore$fireworkAge++;
            if (var12 != null) {
               return var12;
            }
         }
      }

      this.skycore$fireworkAge = 0;
      return var1.add(var2, var4, var6);
   }

   @Redirect(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V")
   )
   private void skycore$hideOwnFirstPersonFireworkTrail(
      Level var1, ParticleOptions var2, double var3, double var5, double var7, double var9, double var11, double var13
   ) {
      Minecraft var15 = Minecraft.getInstance();
      LocalPlayer var16 = var15.player;
      if (var16 == null || this.attachedToEntity != var16 || !var16.isFallFlying() || !var15.options.getCameraType().isFirstPerson()) {
         var1.addParticle(var2, var3, var5, var7, var9, var11, var13);
      }
   }
}
