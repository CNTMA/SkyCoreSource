package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.recovered.RecoveredRgClass;

@Mixin(PlayerTeam.class)
public abstract class PlayerTeamMixin_fk {
   public PlayerTeamMixin_fk() {
   }

   @ModifyArg(
      method = "getFormattedName(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/chat/MutableComponent;append(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;",
         ordinal = 1
      ),
      index = 0
   )
   private Component skycore$protectDecoratedName(Component var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null) {
         return var1;
      }

      String var3 = var2.player.getScoreboardName();
      String var4 = StreamerModeModule.getCustomName(var3);
      return var3.equals(var4) ? var1 : RecoveredRgClass.replaceLiteral(var1, var3, var4);
   }

   @Inject(
      method = "getFormattedName(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;",
      at = @At("RETURN"),
      cancellable = true
   )
   private void skycore$maskOwnDonation(Component var1, CallbackInfoReturnable<MutableComponent> var2) {
      if (Minecraft.getInstance().player != null) {
         MutableComponent var3 = (MutableComponent)var2.getReturnValue();
         String var4 = StreamerModeModule.maskOwnNametag(var3.getString(), var1.getString());
         if (!var4.equals(var3.getString())) {
            var2.setReturnValue(Component.empty().append(RecoveredRgClass.replaceLiteral(var3, var3.getString(), var4)));
         }
      }
   }
}
