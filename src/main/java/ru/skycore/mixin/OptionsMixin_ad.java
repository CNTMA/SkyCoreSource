package ru.skycore.mixin;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRzClass;
import ru.skycore.recovered.RecoveredSiClass;

@Mixin(Options.class)
public abstract class OptionsMixin_ad {
   public OptionsMixin_ad() {
   }

   @Inject(method = "setCameraType", at = @At("TAIL"))
   private void skycore$resetCapeSimulation(CameraType var1, CallbackInfo var2) {
      LocalPlayer var3 = Minecraft.getInstance().player;
      if (var3 instanceof AbstractClientPlayer && var3 instanceof RecoveredRzClass var4) {
         RecoveredSiClass var5 = var4.getSimulation();
         if (var5 != null) {
            var5.points.clear();
            var5.sticks.clear();
            var5.init(16);
         }
      }
   }
}
