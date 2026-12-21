package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRjClass;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin_br {
   public MinecraftMixin_br() {
   }

   @Inject(method = "clearDownloadedResourcePacks", at = @At("RETURN"))
   private void skycore$restoreAfterClear(CallbackInfo var1) {
      RecoveredRjClass.clearAll();
   }
}
