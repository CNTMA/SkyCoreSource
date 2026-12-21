package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.combat.AttackAuraModule;
import ru.skycore.module.combat.CriticalsModule;
import ru.skycore.recovered.RecoveredRpClass;
import ru.skycore.recovered.RecoveredUfClass;
import ru.skycore.recovered.RecoveredWoClass;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin_ac {
   public MinecraftMixin_ac() {
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void skycore$criticalClientTick(CallbackInfo var1) {
      RecoveredWoClass.onClientTickStart();
      CriticalsModule.INSTANCE.onClientTickStart();
      if (RecoveredUfClass.isActive()) {
         SkycoreClient.modules().get(AttackAuraModule.class).ifPresent(AttackAuraModule::onSlowFallingClientTick);
      }
   }

   @Inject(method = "tick", at = @At("RETURN"))
   private void skycore$actionsEnd(CallbackInfo var1) {
      RecoveredWoClass.onClientTickEnd();
   }

   @Inject(method = "updateTitle", at = @At("HEAD"), cancellable = true)
   private void skycore$applyWindowBranding(CallbackInfo var1) {
      Minecraft var2 = (Minecraft)(Object)this;
      if (var2.getWindow() != null) {
         RecoveredRpClass.apply(var2);
         var1.cancel();
      }
   }
}
