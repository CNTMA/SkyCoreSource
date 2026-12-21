package ru.skycore.mixin;

import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.client.resources.server.ServerPackManager.PackPromptStatus;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRjClass;

@Mixin(DownloadedPackSource.class)
public abstract class DownloadedPackSourceMixin_bq {
   @Shadow
   @Final
   private ServerPackManager manager;

   public DownloadedPackSourceMixin_bq() {
   }

   @Shadow
   public abstract void allowServerPacks();

   @Shadow
   public abstract void pushLocalPack(UUID var1, Path var2);

   @Inject(method = "cleanupAfterDisconnect", at = @At("RETURN"))
   private void skycore$restoreStickyPacks(CallbackInfo var1) {
      RecoveredRjClass.clearAll();
   }

   @Inject(method = "configureForServerControl", at = @At("RETURN"))
   private void skycore$forceAllowPacks(Connection var1, PackPromptStatus var2, CallbackInfo var3) {
   }

   @Inject(method = "pushLocalPack", at = @At("HEAD"))
   private void skycore$rememberLocal(UUID var1, Path var2, CallbackInfo var3) {
      RecoveredRjClass.remember(var1, null, var2);
   }
}
