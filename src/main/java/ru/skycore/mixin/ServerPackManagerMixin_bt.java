package ru.skycore.mixin;

import java.nio.file.Path;
import java.util.Collection;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.server.packs.DownloadQueue.BatchResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRjClass;

@Mixin(ServerPackManager.class)
public abstract class ServerPackManagerMixin_bt {
   public ServerPackManagerMixin_bt() {
   }

   @Inject(method = "onDownload", at = @At("TAIL"))
   private void skycore$rememberDownloadedPaths(Collection<?> var1, BatchResult var2, CallbackInfo var3) {
      if (var2 != null && var2.downloaded() != null) {
         for (Entry var5 : var2.downloaded().entrySet()) {
            UUID var6 = (UUID)var5.getKey();
            Path var7 = (Path)var5.getValue();
            if (var6 != null && var7 != null) {
               RecoveredRjClass.remember(var6, null, var7);
            }
         }
      }
   }
}
