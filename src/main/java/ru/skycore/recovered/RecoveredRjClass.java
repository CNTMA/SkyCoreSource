package ru.skycore.recovered;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.server.DownloadedPackSource;

public final class RecoveredRjClass {
   private static final Map<UUID, RecoveredRjClass.StickyPack> STICKY = new ConcurrentHashMap<>();

   public static void remember(UUID var0, URL var1, Path var2) {
      if (var0 != null && var2 != null && Files.isRegularFile(var2)) {
         STICKY.put(var0, new RecoveredRjClass.StickyPack(var0, var1, var2.toAbsolutePath()));
         Object var10000 = null;
         String var10001 = "Remembered server pack {} -> {}";
         var2.getFileName();
      }
   }

   private static Path findCachedDownload(UUID var0, URL var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2 != null && var2.gameDirectory != null) {
         Path var3 = var2.gameDirectory.toPath().resolve("downloads").resolve(var0.toString());
         if (!Files.isDirectory(var3)) {
            return null;
         }

         try (Stream<Path> var4 = Files.list(var3)) {
            return var4.filter(var0x -> Files.isRegularFile(var0x)).findFirst().orElse(null);
         } catch (Exception var12) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void restore(DownloadedPackSource var0) {
      if (var0 != null && !STICKY.isEmpty()) {
         var0.allowServerPacks();

         for (RecoveredRjClass.StickyPack var2 : STICKY.values()) {
            Path var3 = var2.path;
            if (var3 == null || !Files.isRegularFile(var3)) {
               var3 = findCachedDownload(var2.id, var2.url);
            }

            if (var3 != null && Files.isRegularFile(var3)) {
               var2.path = var3;

               try {
                  var0.pushLocalPack(var2.id, var3);
                  Object var10 = null;
                  String var10x = "Restored server pack {}";
               } catch (Throwable var8) {
                  Object var9 = null;
                  String var6 = "Failed to restore server pack {}";
               }
            } else {
               Object var10000 = null;
               String var9 = "Cannot restore server pack {}, cache missing";
            }
         }
      }
   }

   public static void rememberDownloaded(UUID var0, URL var1, String var2) {
      if (var0 != null) {
         RecoveredRjClass.StickyPack var3 = STICKY.get(var0);
         if (var3 == null || var3.path == null) {
            STICKY.putIfAbsent(var0, new RecoveredRjClass.StickyPack(var0, var1, null));
         }
      }
   }

   public static void restoreLater() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null) {
         var0.execute(() -> {
            DownloadedPackSource var1 = var0.getDownloadedPackSource();
            if (var1 != null) {
               restore(var1);
            }
         });
      }
   }

   private RecoveredRjClass() {
   }

   public static boolean hasSticky() {
      return !STICKY.isEmpty();
   }

   public static void clearAll() {
      STICKY.clear();
   }

   public static final class StickyPack {
      public Path path;
      public final URL url;
      public final UUID id;

      public StickyPack(UUID var1, URL var2, Path var3) {
         this.id = var1;
         this.url = var2;
         this.path = var3;
      }
   }
}
