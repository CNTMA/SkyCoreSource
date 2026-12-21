package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.CapeModule;
import ru.skycore.recovered.RecoveredUeClass;

@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin_ea {
   private static final Identifier CAPE_ON_ELYTRA = Identifier.parse("skycore:textures/cape.png");

   public WingsLayerMixin_ea() {
   }

   @Inject(
      method = "getPlayerElytraTexture(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)Lnet/minecraft/resources/Identifier;",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void skycore$capeTextureOnElytra(HumanoidRenderState var0, CallbackInfoReturnable<Identifier> var1) {
      if (CapeModule.INSTANCE.isEnabled() && var0 instanceof AvatarRenderState var2) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.level != null && var3.level.getEntity(var2.id) instanceof AbstractClientPlayer var4 && skycore$capeApplies(var4)) {
            var1.setReturnValue(CAPE_ON_ELYTRA);
         }
      }
   }

   private static boolean skycore$capeApplies(AbstractClientPlayer var0) {
      Minecraft var1 = Minecraft.getInstance();
      return var0 == var1.player || RecoveredUeClass.INSTANCE.isFriend(var0.getGameProfile().name());
   }
}
