package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.CapeModule;
import ru.skycore.recovered.RecoveredRzClass;
import ru.skycore.recovered.RecoveredSiClass;
import ru.skycore.recovered.RecoveredUeClass;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin_bw implements RecoveredRzClass {
   @Unique
   private final RecoveredSiClass skycore$capeSimulation = new RecoveredSiClass();

   public AbstractClientPlayerMixin_bw() {
   }

   @Override
   public RecoveredSiClass getSimulation() {
      return this.skycore$capeSimulation;
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void skycore$capeSimulate(CallbackInfo var1) {
      if (CapeModule.INSTANCE.isEnabled()) {
         AbstractClientPlayer var2 = (AbstractClientPlayer)(Object)this;
         if (var2.level() != null) {
            boolean var3 = var2 == Minecraft.getInstance().player;
            boolean var4 = RecoveredUeClass.INSTANCE.isFriend(var2.getGameProfile().name());
            if (var3 || var4) {
               CapeModule.INSTANCE.syncConfigIfNeeded();
               this.updateSimulation(var2, 16);
               this.simulate(var2);
            }
         }
      }
   }
}
