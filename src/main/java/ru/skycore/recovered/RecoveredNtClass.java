package ru.skycore.recovered;

import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.core.ClientAsset.ResourceTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin.Patch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import ru.skycore.module.render.EntityESPModule;

public final class RecoveredNtClass {
   private static final Identifier HEAD_TEXTURE = Identifier.fromNamespaceAndPath("skycore", "textures/entity/jack_rw.png");

   public static RenderInfo resolve(PlayerSkinRenderCache var0, ResolvableProfile var1, RenderInfo var2, boolean var3) {
      if (EntityESPModule.INSTANCE.isJackRwFixEnabled() && var3 && var2 != null) {
         PlayerSkin var4 = var2.playerSkin();
         ResourceTexture var5 = new ResourceTexture(HEAD_TEXTURE, HEAD_TEXTURE);
         PlayerSkin var6 = new PlayerSkin(var5, var4.cape(), var4.elytra(), var4.model(), false);
         Objects.requireNonNull(var0);
         Objects.requireNonNull(var0);
         return var0.new RenderInfo(var2.gameProfile(), var6, Patch.EMPTY);
      } else {
         return var2;
      }
   }

   private RecoveredNtClass() {
   }

   public static boolean isJackHead(ItemStack var0) {
      if (var0 != null && var0.is(Items.PLAYER_HEAD)) {
         String var1 = ChatFormatting.stripFormatting(var0.getHoverName().getString());
         return var1 != null && "Голова Джека".equalsIgnoreCase(var1.replace(' ', ' ').strip());
      } else {
         return false;
      }
   }

   public static RenderInfo resolve(PlayerSkinRenderCache var0, ItemStack var1, ResolvableProfile var2, RenderInfo var3) {
      return resolve(var0, var2, var3, isJackHead(var1));
   }
}
