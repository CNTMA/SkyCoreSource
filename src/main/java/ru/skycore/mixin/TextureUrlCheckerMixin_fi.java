package ru.skycore.mixin;

import com.mojang.authlib.yggdrasil.TextureUrlChecker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = TextureUrlChecker.class, remap = false)
public abstract class TextureUrlCheckerMixin_fi {
   public TextureUrlCheckerMixin_fi() {
   }

   @Overwrite(remap = false)
   public static boolean isAllowedTextureDomain(String var0) {
      return true;
   }
}
