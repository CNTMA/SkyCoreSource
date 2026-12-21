package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.HandsModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_da {
   public MultiPlayerGameModeMixin_da() {
   }

   @Inject(method = "attack", at = @At("HEAD"))
   private void skycore$handsHitPulse(Player var1, Entity var2, CallbackInfo var3) {
      HandsModule.INSTANCE.onHit();
   }
}
