package ru.skycore.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList.OnlineServerEntry;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredReClass;

@Mixin(OnlineServerEntry.class)
public abstract class OnlineServerEntryMixin_eu {
   @Shadow
   @Final
   private JoinMultiplayerScreen screen;
   @Shadow
   @Final
   private ServerData serverData;

   public OnlineServerEntryMixin_eu() {
   }

   @Inject(method = "extractContent", at = @At("HEAD"))
   private void skycore$highlightPinned(GuiGraphicsExtractor var1, int var2, int var3, boolean var4, float var5, CallbackInfo var6) {
      if (RecoveredReClass.matches(this.serverData)) {
         RecoveredReClass.applyIdentity(this.serverData);
         LayoutElement var7 = (LayoutElement)this;
         int var8 = var7.getX();
         int var9 = var7.getY();
         int var10 = var8 + var7.getWidth();
         int var11 = var9 + var7.getHeight();
         var1.fill(var8, var9, var10, var11, 956256336);
      }
   }

   @Inject(method = "swap", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedReorder(int var1, int var2, CallbackInfo var3) {
      ServerList var4 = this.screen.getServers();
      if (RecoveredReClass.matches(this.serverData)) {
         var3.cancel();
      } else if ((var1 == 0 || var2 == 0) && RecoveredReClass.isFirstPinned(var4)) {
         var3.cancel();
      }
   }
}
