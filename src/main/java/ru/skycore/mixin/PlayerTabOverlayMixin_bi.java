package ru.skycore.mixin;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.misc.MediaHiderModule;
import ru.skycore.module.misc.StreamerModeModule;
import ru.skycore.module.render.AnimationModule;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin_bi {
   @Shadow
   private Component header;
   @Shadow
   private Component footer;
   @Unique
   private boolean skycore$tabScaled;

   public PlayerTabOverlayMixin_bi() {
   }

   @Shadow
   private List<PlayerInfo> getPlayerInfos() {
      throw new AssertionError();
   }

   @Inject(method = "setVisible", at = @At("HEAD"))
   private void skycore$updateTab(boolean var1, CallbackInfo var2) {
      AnimationModule.INSTANCE.updateTabVisible(var1);
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void skycore$slideTab(GuiGraphicsExtractor var1, int var2, Scoreboard var3, Objective var4, CallbackInfo var5) {
      AnimationModule var6 = AnimationModule.INSTANCE;
      if (var6.tabEnabled()) {
         float var7 = var6.tabProgress();
         if (!(var7 >= 1.0F)) {
            int var8 = this.getPlayerInfos().size();
            int var9 = Math.max(1, (var8 + 19) / 20);
            int var10 = (var8 + var9 - 1) / var9;
            Font var11 = Minecraft.getInstance().font;
            int var12 = this.header == null ? 0 : var11.split(this.header, Math.max(1, var2 - 50)).size() * 9;
            int var13 = this.footer == null ? 0 : var11.split(this.footer, Math.max(1, var2 - 50)).size() * 9;
            float var14 = var10 * 9 + var12 + var13 + 10;
            var1.pose().pushMatrix();
            var1.pose().translate(0.0F, -(1.0F - var7) * var14);
            this.skycore$tabScaled = true;
         }
      }
   }

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void skycore$endTab(GuiGraphicsExtractor var1, int var2, Scoreboard var3, Objective var4, CallbackInfo var5) {
      if (this.skycore$tabScaled) {
         var1.pose().popMatrix();
      }

      this.skycore$tabScaled = false;
   }

   @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
   private void skycore$protectTabName(PlayerInfo var1, CallbackInfoReturnable<Component> var2) {
      Component var3 = (Component)var2.getReturnValue();
      Component var4 = MediaHiderModule.INSTANCE.isEnabled()
         ? MediaHiderModule.tab(var3, var1.getProfile().name())
         : StreamerModeModule.protectTabName(var3, var1.getProfile().name());
      if (var3 != var4) {
         var2.setReturnValue(var4);
      }
   }
}
