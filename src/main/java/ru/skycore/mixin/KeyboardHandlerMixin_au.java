package ru.skycore.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.KeyInputEvent;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin_au {
   public KeyboardHandlerMixin_au() {
   }

   @Inject(method = "keyPress", at = @At("HEAD"))
   private void skycore$postKeyEvent(long var1, int var3, KeyEvent var4, CallbackInfo var5) {
      SkycoreClient.events().post(new KeyInputEvent(Minecraft.getInstance(), var4, var3));
   }
}
