package ru.skycore.mixin;

import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredXsClass;

@Pseudo
@Mixin(targets = "com.viaversion.viafabricplus.protocoltranslator.ProtocolTranslator", remap = false)
public class ProtocolTranslatorMixin_fn {
   public ProtocolTranslatorMixin_fn() {
   }

   @Inject(method = "injectViaPipeline", at = @At("HEAD"), cancellable = true, remap = false)
   private static void skycore$skipNativePipeline(Connection var0, Channel var1, CallbackInfo var2) {
      if (RecoveredXsClass.shouldBypassViaPipeline()) {
         var2.cancel();
      }
   }
}
