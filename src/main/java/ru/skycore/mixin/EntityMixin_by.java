package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoWebModule;

@Mixin(Entity.class)
public abstract class EntityMixin_by {
   @Shadow
   public Vec3 stuckSpeedMultiplier;

   public EntityMixin_by() {
   }

   @Inject(method = "move", at = @At("HEAD"))
   private void skycore$clearPendingWebSlowdown(CallbackInfo var1) {
      if ((Object)this == Minecraft.getInstance().player && NoWebModule.shouldClearWebSlowdown()) {
         this.stuckSpeedMultiplier = Vec3.ZERO;
      }
   }

   @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
   private void skycore$ignoreCobwebSlowdown(BlockState var1, Vec3 var2, CallbackInfo var3) {
      if (var1 != null && var1.is(Blocks.COBWEB)) {
         Entity var4 = (Entity)(Object)this;
         if (var4 == Minecraft.getInstance().player) {
            NoWebModule.markWebTouch();
            if (NoWebModule.shouldIgnoreCobwebSlowdown()) {
               var3.cancel();
            }
         }
      }
   }
}
