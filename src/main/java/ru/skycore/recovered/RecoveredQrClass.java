package ru.skycore.recovered;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;

public final class RecoveredQrClass {
   public static String resolvePlainName(LivingEntity var0) {
      Component var1 = resolveEntityDisplayName(var0);
      return RecoveredRgClass.replaceSymbols(var1.getString());
   }

   public static Component resolveEntityDisplayName(LivingEntity var0) {
      Component var1 = resolveRawDisplayName(var0);
      var1 = RecoveredRgClass.sanitizeDisplayText(var1);
      if (var0 instanceof Player var2) {
         var1 = RecoveredRgClass.truncateAfterPlayerName(var1, var2.getGameProfile().name());
      }

      return RecoveredRgClass.replaceSymbols(var1);
   }

   private static boolean containsRankSymbol(Component var0) {
      if (var0 == null) {
         return false;
      }

      boolean[] var1 = new boolean[]{false};
      var0.getVisualOrderText().accept((var1xx, var2, var3) -> {
         if (RecoveredRgClass.isRankCodePoint(var3)) {
            var1[0] = true;
            return false;
         } else {
            String var4 = RecoveredRgClass.replaceCodePoint(var3);
            if (var4 != null && var4.length() > 1) {
               var1[0] = true;
               return false;
            } else {
               return true;
            }
         }
      });
      return var1[0];
   }

   private RecoveredQrClass() {
   }

   private static Component resolveRawDisplayName(LivingEntity var0) {
      if (var0 instanceof Player var1) {
         Minecraft var2 = Minecraft.getInstance();
         PlayerTeam var3 = var1.getTeam();
         MutableComponent var4 = var3 != null ? PlayerTeam.formatNameForTeam(var3, var1.getName()) : null;
         if (var2.getConnection() != null) {
            PlayerInfo var5 = var2.getConnection().getPlayerInfo(var1.getUUID());
            if (var5 == null) {
               var5 = var2.getConnection().getPlayerInfo(var1.getGameProfile().name());
            }

            if (var5 != null && var5.getTabListDisplayName() != null) {
               Component var6 = var5.getTabListDisplayName();
               if (var4 != null && !containsRankSymbol(var6) && containsRankSymbol(var4)) {
                  return var4;
               }

               return var6;
            }
         }

         if (var4 != null) {
            return var4;
         }
      }

      return var0.getDisplayName();
   }
}
