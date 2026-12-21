package ru.skycore.recovered;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerData.Type;
import ru.skycore.mixin.ServerListMixin_w;

public final class RecoveredReClass {
   private static final String LEGACY_PINNED_HOST = "mc.bravohvh.fun";
   public static final int HIGHLIGHT_COLOR = 956256336;
   public static final String PINNED_IP = "skycore.bravohvh.su";
   public static final String PINNED_NAME = "Best PvP Server";

   public static void ensurePresent(ServerList var0) {
      ServerListMixin_w var1 = (ServerListMixin_w)var0;
      List<ServerData> var2 = var1.skycore$getServerList();
      List<ServerData> var3 = var1.skycore$getHiddenServerList();
      ServerData var4 = null;
      var4 = removeMatching(var2, var4);
      var4 = removeMatching(var3, var4);
      if (var4 == null) {
         var4 = create();
      } else {
         applyIdentity(var4);
      }

      var2.remove(var4);
      var2.add(0, var4);
   }

   private static String normalizeHost(String var0) {
      String var1 = var0.trim();
      int var2 = var1.indexOf(58);
      if (var2 >= 0) {
         var1 = var1.substring(0, var2);
      }

      return var1.toLowerCase(Locale.ROOT);
   }

   public static void applyIdentity(ServerData var0) {
      var0.name = "Best PvP Server";
      var0.ip = "skycore.bravohvh.su";
   }

   public static boolean isFirstPinned(ServerList var0) {
      return var0.size() > 0 && matches(var0.get(0));
   }

   public static ServerData create() {
      ServerData var0 = new ServerData("Best PvP Server", "skycore.bravohvh.su", Type.OTHER);
      applyIdentity(var0);
      return var0;
   }

   public static boolean matches(ServerData var0) {
      if (var0 != null && var0.ip != null) {
         String var1 = normalizeHost(var0.ip);
         return "skycore.bravohvh.su".equalsIgnoreCase(var1) || "mc.bravohvh.fun".equalsIgnoreCase(var1);
      } else {
         return false;
      }
   }

   private RecoveredReClass() {
   }

   private static ServerData removeMatching(List<ServerData> var0, ServerData var1) {
      Iterator<ServerData> var2 = var0.iterator();

      while (var2.hasNext()) {
         ServerData var3 = var2.next();
         if (matches(var3)) {
            if (var1 == null) {
               var1 = var3;
            }

            var2.remove();
         }
      }

      return var1;
   }
}
