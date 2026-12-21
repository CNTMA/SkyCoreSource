package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.command.impl.FakeplayerCommand;
import ru.skycore.module.combat.NoFriendDamageModule;

@Mixin(value = MultiPlayerGameMode.class, priority = 2000)
public abstract class MultiPlayerGameModeMixin_ag {
   public MultiPlayerGameModeMixin_ag() {
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   private void skycore$attackFakePlayer(Player var1, Entity var2, CallbackInfo var3) {
      if (FakeplayerCommand.isFake(var2) && var2 instanceof FakeplayerCommand.FakePlayer var4) {
         var4.hurtClient(var1.damageSources().playerAttack(var1));
         var3.cancel();
      } else if (NoFriendDamageModule.INSTANCE.shouldCancelAttack(var2)) {
         var3.cancel();
      }
   }
}
