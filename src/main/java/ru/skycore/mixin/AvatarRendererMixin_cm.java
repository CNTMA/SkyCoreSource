package ru.skycore.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredMjClass;
import ru.skycore.recovered.RecoveredMnClass;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin_cm extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
   public AvatarRendererMixin_cm(Context var1, PlayerModel var2, float var3) {
      super(var1, var2, var3);
   }

   @Inject(method = "<init>", at = @At("TAIL"))
   private void skycore$addCosmeticsLayer(Context var1, boolean var2, CallbackInfo var3) {
      this.addLayer(new RecoveredMnClass(this));
      this.addLayer(new RecoveredMjClass(this));
   }
}
