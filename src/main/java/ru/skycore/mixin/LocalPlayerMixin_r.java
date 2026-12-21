package ru.skycore.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LocalPlayer.class)
public interface LocalPlayerMixin_r {
   @Accessor("wasSprinting")
   void skycore$setWasSprinting(boolean var1);

   @Accessor("wasSprinting")
   boolean skycore$getWasSprinting();
}
