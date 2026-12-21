package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.CapeModule;
import ru.skycore.recovered.RecoveredScClass;
import ru.skycore.recovered.RecoveredUeClass;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin_cp {
   public CapeLayerMixin_cp() {
   }

   @Inject(
      method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void skycore$renderCustomCape(PoseStack var1, SubmitNodeCollector var2, int var3, AvatarRenderState var4, float var5, float var6, CallbackInfo var7) {
      if (CapeModule.INSTANCE.isEnabled()) {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.level != null && var8.level.getEntity(var4.id) instanceof AbstractClientPlayer var9) {
            if (var9.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
               var7.cancel();
            } else {
               boolean var13 = var9 == var8.player;
               boolean var11 = RecoveredUeClass.INSTANCE.isFriend(var9.getGameProfile().name());
               if ((!var13 || !var8.options.getCameraType().isFirstPerson()) && (var13 || var11)) {
                  CapeModule.INSTANCE.syncConfigIfNeeded();
                  float var12 = var8.getDeltaTracker().getGameTimeDeltaPartialTick(true);
                  RecoveredScClass.render(var1, var2, var9, var12, var3);
                  var7.cancel();
               }
            }
         }
      }
   }
}
