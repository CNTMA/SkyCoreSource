package ru.skycore.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ContainerClickEvent;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin_ax {
   public MultiPlayerGameModeMixin_ax() {
   }

   @Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
   private void skycore$clickSlot(int var1, int var2, int var3, ContainerInput var4, Player var5, CallbackInfo var6) {
      ContainerClickEvent var7 = new ContainerClickEvent(var1, var2, var3, var4);
      SkycoreClient.events().post(var7);
      if (var7.isCancelled()) {
         var6.cancel();
      }
   }
}
