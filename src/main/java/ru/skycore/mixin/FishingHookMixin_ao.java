package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoPushModule;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin_ao {
   public FishingHookMixin_ao() {
   }

   @Inject(method = "pullEntity", at = @At("HEAD"), cancellable = true)
   private void skycore$noFishingRodPull(Entity var1, CallbackInfo var2) {
      if (NoPushModule.fishingRodPush()) {
         LocalPlayer var3 = Minecraft.getInstance().player;
         if (var3 != null && var1 == var3) {
            var2.cancel();
         }
      }
   }
}
