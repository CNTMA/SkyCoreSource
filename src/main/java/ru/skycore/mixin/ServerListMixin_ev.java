package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredReClass;

@Mixin(ServerList.class)
public abstract class ServerListMixin_ev {
   public ServerListMixin_ev() {
   }

   @Inject(method = "load", at = @At("RETURN"))
   private void skycore$injectPinnedAfterLoad(CallbackInfo var1) {
      RecoveredReClass.ensurePresent((ServerList)(Object)this);
   }

   @Inject(method = "save", at = @At("HEAD"))
   private void skycore$injectPinnedBeforeSave(CallbackInfo var1) {
      RecoveredReClass.ensurePresent((ServerList)(Object)this);
   }

   @Inject(method = "add", at = @At("TAIL"))
   private void skycore$dedupePinnedAfterAdd(ServerData var1, boolean var2, CallbackInfo var3) {
      if (!var2) {
         RecoveredReClass.ensurePresent((ServerList)(Object)this);
      }
   }

   @Inject(method = "remove", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedRemove(ServerData var1, CallbackInfo var2) {
      if (RecoveredReClass.matches(var1)) {
         var2.cancel();
      }
   }

   @Inject(method = "swap", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedSwap(int var1, int var2, CallbackInfo var3) {
      ServerList var4 = (ServerList)(Object)this;
      if ((var1 == 0 || var2 == 0) && RecoveredReClass.isFirstPinned(var4)) {
         var3.cancel();
      }
   }

   @Inject(method = "replace", at = @At("HEAD"), cancellable = true)
   private void skycore$blockPinnedReplace(int var1, ServerData var2, CallbackInfo var3) {
      ServerList var4 = (ServerList)(Object)this;
      if (var1 == 0 && RecoveredReClass.isFirstPinned(var4)) {
         var3.cancel();
      } else if (RecoveredReClass.matches(var2)) {
         RecoveredReClass.applyIdentity(var2);
      }
   }
}
