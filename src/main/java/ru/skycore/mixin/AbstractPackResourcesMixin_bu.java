package ru.skycore.mixin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.recovered.RecoveredQyClass;

@Mixin(AbstractPackResources.class)
public abstract class AbstractPackResourcesMixin_bu {
   public AbstractPackResourcesMixin_bu() {
   }

   @Redirect(
      method = "loadMetadata",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/packs/resources/ResourceMetadata;fromJsonStream(Ljava/io/InputStream;)Lnet/minecraft/server/packs/resources/ResourceMetadata;"
      )
   )
   private static ResourceMetadata skycore$readLegacyServerMetadata(InputStream var0, PackResources var1) throws IOException {
      if (!var1.location().id().startsWith("server/")) {
         return ResourceMetadata.fromJsonStream(var0);
      }

      byte[] var2 = var0.readAllBytes();
      JsonObject var3 = JsonParser.parseString(new String(var2, StandardCharsets.UTF_8)).getAsJsonObject();
      RecoveredQyClass.normalize(var3);
      return ResourceMetadata.fromJsonStream(new ByteArrayInputStream(var3.toString().getBytes(StandardCharsets.UTF_8)));
   }
}
