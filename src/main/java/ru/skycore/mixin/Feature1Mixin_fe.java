package ru.skycore.mixin;

import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.recovered.RecoveredRmClass;

@Mixin(targets = "net.minecraft.client.resources.SkinManager$1")
public abstract class Feature1Mixin_fe {
   public Feature1Mixin_fe() {
   }

   @Redirect(
      method = "lambda$load$0",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;unpackTextures(Lcom/mojang/authlib/properties/Property;)Lcom/mojang/authlib/minecraft/MinecraftProfileTextures;",
         remap = false
      )
   )
   private static MinecraftProfileTextures pasta$noDomainCheck(MinecraftSessionService var0, Property var1) {
      return RecoveredRmClass.unpack(var1);
   }
}
