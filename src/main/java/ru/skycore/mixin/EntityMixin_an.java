package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.movement.NoPushModule;

@Mixin(Entity.class)
public abstract class EntityMixin_an {
   public EntityMixin_an() {
   }

   @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
   private void skycore$noPlayerPush(Entity var1, CallbackInfo var2) {
      if (NoPushModule.playersPush()) {
         LocalPlayer var3 = Minecraft.getInstance().player;
         if (var3 != null) {
            Entity var4 = (Entity)(Object)this;
            if (var4 == var3 || var1 == var3) {
               var2.cancel();
            }
         }
      }
   }
}
