package ru.skycore.mixin;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import net.minecraft.client.resources.SkinManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.skycore.recovered.RecoveredRlClass;

@Mixin(SkinManager.class)
public abstract class SkinManagerMixin_ff {
   public SkinManagerMixin_ff() {
   }

   @Redirect(
      method = "get",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/authlib/minecraft/MinecraftSessionService;getPackedTextures(Lcom/mojang/authlib/GameProfile;)Lcom/mojang/authlib/properties/Property;"
      )
   )
   private Property pasta$fixPackedTextures(MinecraftSessionService var1, GameProfile var2) {
      Property var3 = var1.getPackedTextures(var2);
      if (var3 != null && var3.value() != null && !var3.value().isBlank()) {
         Property var8 = RecoveredRlClass.fixPropertyKeepSignature(var3);
         return var8 != null ? var8 : var3;
      }

      if (var2 != null && var2.properties() != null) {
         for (Property var5 : var2.properties().values()) {
            Property var6 = RecoveredRlClass.fixPropertyKeepSignature(var5);
            if (var6 != null && var6.value() != null && !var6.value().isBlank()) {
               String var7 = var6.name();
               if ("textures".equals(var7) || looksLikeTexture(var6.value())) {
                  return "textures".equals(var7) ? var6 : new Property("textures", var6.value(), var6.signature());
               }
            }
         }

         return var3;
      } else {
         return var3;
      }
   }

   private static boolean looksLikeTexture(String var0) {
      String var1 = var0.trim();
      return var1.startsWith("eyJ") || var1.startsWith("ewog");
   }
}
