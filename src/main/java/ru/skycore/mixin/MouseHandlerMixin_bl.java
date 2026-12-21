package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.module.movement.FreeCameraModule;
import ru.skycore.module.render.FreeLookModule;
import ru.skycore.recovered.RecoveredIoClass;
import ru.skycore.recovered.RecoveredSsClass;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin_bl {
   @Shadow
   @Final
   private Minecraft minecraft;

   public MouseHandlerMixin_bl() {
   }

   @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   private void skycore$handleSilentTurn(LocalPlayer var1, double var2, double var4) {
      if ((this.minecraft.gui.screen() != null || !FreeCameraModule.INSTANCE.turn(var1, var2, var4))
         && !FreeLookModule.INSTANCE.onMouseTurn(this.minecraft, var1, var2, var4)
         && !RecoveredIoClass.turn(this.minecraft, var1, var2, var4)
         && (this.minecraft.gui.screen() != null || !RecoveredSsClass.onMouseTurn(var2, var4))) {
         var1.turn(var2, var4);
      }
   }
}
