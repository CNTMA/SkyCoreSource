package ru.skycore.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.nio.ByteBuffer;
import net.minecraft.util.PngInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NativeImage.class)
public abstract class NativeImageMixin_dh {
   public NativeImageMixin_dh() {
   }

   @Redirect(
      method = "read(Lcom/mojang/blaze3d/platform/NativeImage$Format;Ljava/nio/ByteBuffer;)Lcom/mojang/blaze3d/platform/NativeImage;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/PngInfo;validateHeader(Ljava/nio/ByteBuffer;)V")
   )
   private static void skycore$allowJpegTextures(ByteBuffer var0) throws IOException {
      int var1 = var0.position();
      if (var0.remaining() < 3 || (var0.get(var1) & 255) != 255 || (var0.get(var1 + 1) & 255) != 216 || (var0.get(var1 + 2) & 255) != 255) {
         PngInfo.validateHeader(var0);
      }
   }
}
