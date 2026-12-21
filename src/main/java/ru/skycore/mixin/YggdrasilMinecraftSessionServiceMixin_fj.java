package ru.skycore.mixin;

import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import ru.skycore.recovered.RecoveredRmClass;

@Mixin(value = YggdrasilMinecraftSessionService.class, remap = false)
public abstract class YggdrasilMinecraftSessionServiceMixin_fj {
   public YggdrasilMinecraftSessionServiceMixin_fj() {
   }

   @Overwrite(remap = false)
   public MinecraftProfileTextures unpackTextures(Property var1) {
      return RecoveredRmClass.unpack(var1);
   }
}
