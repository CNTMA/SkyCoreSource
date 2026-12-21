package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.module.combat.TriggerBotModule;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_af {
   public MultiPlayerGameModeMixin_af() {
   }

   @Inject(method = "attack", at = @At("HEAD"))
   private void skycore$criticalsAttackPre(Player var1, Entity var2, CallbackInfo var3) {
      if (!TriggerBotModule.isVanillaClickActive()) {
         CriticalsModule.INSTANCE.onAttackPre(var2);
      }
   }

   @Inject(method = "attack", at = @At("RETURN"))
   private void skycore$criticalsAttackPost(Player var1, Entity var2, CallbackInfo var3) {
      if (!TriggerBotModule.isVanillaClickActive()) {
         CriticalsModule.INSTANCE.onAttackPost(var2);
      }
   }
}
