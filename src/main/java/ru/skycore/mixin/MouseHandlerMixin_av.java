package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.MouseInputEvent;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin_av {
   public MouseHandlerMixin_av() {
   }

   @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
   private void skycore$scrollHudSlider(long var1, double var3, double var5, CallbackInfo var7) {
      if (SkycoreClient.interfaceRenderer() != null && SkycoreClient.interfaceRenderer().onMouseScroll(var1, var5)) {
         var7.cancel();
      }
   }

   @Inject(method = "onButton", at = @At("HEAD"))
   private void skycore$postMouseEvent(long var1, MouseButtonInfo var3, int var4, CallbackInfo var5) {
      if (SkycoreClient.interfaceRenderer() != null) {
         SkycoreClient.interfaceRenderer().onMouseButton(var3, var4);
      }

      SkycoreClient.events().post(new MouseInputEvent(Minecraft.getInstance(), var3, var4));
   }
}
