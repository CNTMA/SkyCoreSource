package ru.skycore.mixin;

import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.WorldTweaksModule;

@Mixin(ClientClockManager.class)
public abstract class ClientClockManagerMixin_fs {
   public ClientClockManagerMixin_fs() {
   }

   @Inject(method = "getTotalTicks", at = @At("HEAD"), cancellable = true)
   private void skycore$customWorldTime(Holder<WorldClock> var1, CallbackInfoReturnable<Long> var2) {
      if (var1.is(WorldClocks.OVERWORLD)) {
         WorldTweaksModule var3 = WorldTweaksModule.enabled();
         if (var3 != null && var3.changesTime()) {
            var2.setReturnValue(var3.getCustomTime());
         }
      }
   }
}
