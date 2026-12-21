package ru.skycore.mixin;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.ImmutableMultimap.Builder;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin.Patch;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredRlClass;
import ru.skycore.render.PlayerHeadSkinCache;

@Mixin(PlayerSkinRenderCache.class)
public abstract class PlayerSkinRenderCacheMixin_fd {
   public PlayerSkinRenderCacheMixin_fd() {
   }

   @ModifyVariable(method = "getOrDefault", at = @At("HEAD"), argsOnly = true)
   private ResolvableProfile pasta$normalizeProfile(ResolvableProfile var1) {
      return pasta$normalize(var1);
   }

   @ModifyVariable(method = "lookup", at = @At("HEAD"), argsOnly = true)
   private ResolvableProfile pasta$normalizeProfileLookup(ResolvableProfile var1) {
      return pasta$normalize(var1);
   }

   @ModifyVariable(method = "createLookup", at = @At("HEAD"), argsOnly = true)
   private ResolvableProfile pasta$normalizeProfileCreateLookup(ResolvableProfile var1) {
      return pasta$normalize(var1);
   }

   @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
   private void pasta$useCustomHeadSkin(ResolvableProfile var1, CallbackInfoReturnable<RenderInfo> var2) {
      if (var1 != null) {
         ResolvableProfile var3 = pasta$normalize(var1);
         GameProfile var4 = var3.partialProfile();
         if (var4 != null) {
            String var5 = var4.name() != null && !var4.name().isBlank() && !"skycore".equalsIgnoreCase(var4.name())
               ? var4.name().toLowerCase(Locale.ROOT)
               : null;
            String var6 = PlayerHeadSkinCache.urlForProfile(var4);
            if (var6 == null) {
               var6 = PlayerHeadSkinCache.extractUrl(var4);
            }

            if (var6 != null) {
               PlayerHeadSkinCache.request(var6, var5);
               PlayerSkin var7 = PlayerHeadSkinCache.skinIfReadyUrl(var6, var5);
               if (var7 != null) {
                  PlayerSkinRenderCache var10003 = (PlayerSkinRenderCache)(Object)this;
                  Objects.requireNonNull((PlayerSkinRenderCache)(Object)this);
                  Objects.requireNonNull(var10003);
                  var2.setReturnValue(var10003.new RenderInfo(var4, var7, Patch.EMPTY));
               }
            }
         }
      }
   }

   @Unique
   private static ResolvableProfile pasta$normalize(ResolvableProfile var0) {
      if (var0 == null) {
         return null;
      }

      GameProfile var1 = var0.partialProfile();
      if (var1 == null) {
         return var0;
      }

      PropertyMap var2 = var1.properties();
      if (var2 != null && !var2.isEmpty()) {
         boolean var3 = false;
         Builder var4 = ImmutableMultimap.builder();

         for (Property var6 : var2.values()) {
            Property var7 = RecoveredRlClass.fixProperty(var6);
            if (var7 != var6) {
               var3 = true;
            }

            if (var7 != null) {
               var4.put(var7.name(), var7);
            }
         }

         String var9 = var1.name();
         boolean var10 = var9 == null || var9.isBlank();
         if (!var3 && !var10) {
            return var0;
         }

         PropertyMap var11 = new PropertyMap(var4.build());
         GameProfile var8 = RecoveredRlClass.withTextureUniqueId(new GameProfile(var1.id(), var10 ? "skycore" : var9, var11));
         return ResolvableProfile.createResolved(var8);
      } else {
         return var0;
      }
   }
}
