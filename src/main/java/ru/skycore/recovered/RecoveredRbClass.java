package ru.skycore.recovered;

import com.adl.nativeprotect.User;
import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class RecoveredRbClass implements SimpleSynchronousResourceReloadListener {
   private static volatile boolean assetsWarmed;
   private static final Identifier ID = Identifier.parse("skycore:native_asset_preloader");
   private static final Set<String> BUNDLED_NAMESPACES = Set.of("skycore", "dsurround", "sound_visualizer");
   private static boolean firstWhitePhaseFinished;
   private static final AtomicBoolean UI_PREWARMED = new AtomicBoolean();
   private static final long MIN_WHITE_SCREEN_NS = 450000000L;
   private static long firstWhiteFrameNs = -1L;

   public RecoveredRbClass() {
   }

   private static boolean shouldPreload(Identifier var0) {
      if (!BUNDLED_NAMESPACES.contains(var0.getNamespace())) {
         return false;
      }

      if (!"skycore".equals(var0.getNamespace())) {
         return true;
      }

      String var1 = var0.getPath();
      return !var1.startsWith("cosmetica_api/")
         && !var1.startsWith("cosmetics_port/")
         && !var1.startsWith("item_replacer/")
         && !var1.startsWith("textures/item_replacer/")
         && !var1.startsWith("textures/pet/")
         && !var1.startsWith("models/pet/")
         && !var1.equals("textures/cape.png");
   }

   public static synchronized boolean showInitialWhiteScreen() {
      if (!firstWhitePhaseFinished && !User.getInstance().isNativeFailed()) {
         long var0 = System.nanoTime();
         if (firstWhiteFrameNs < 0L) {
            firstWhiteFrameNs = var0;
         }

         if (assetsWarmed && var0 - firstWhiteFrameNs >= 450000000L) {
            firstWhitePhaseFinished = true;
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void beforeMainMenu() {
      if (assetsWarmed && !User.getInstance().isNativeFailed() && UI_PREWARMED.compareAndSet(false, true)) {
         long var0 = System.nanoTime();

         try {
            RecoveredNeClass[] var2 = new RecoveredNeClass[]{
               RecoveredMzClass.expensiveMedium(),
               RecoveredMzClass.expensiveSemibold(),
               RecoveredMzClass.expensiveBold(),
               RecoveredMzClass.expensiveExtraBold(),
               RecoveredMzClass.clickGuiIcons(),
               RecoveredMzClass.csGuiIcons(),
               RecoveredMzClass.skycore(),
               RecoveredMzClass.skycoreNew()
            };

            for (RecoveredNeClass var6 : var2) {
               var6.textureSetup();
            }

            Object var10000 = null;
            String var10001 = "Render asset warmup completed in {} ms";
            Long.valueOf((System.nanoTime() - var0) / 1000000L);
         } catch (Throwable var7) {
         }
      }
   }

   public void onResourceManagerReload(ResourceManager var1) {
      if (!assetsWarmed && !User.getInstance().isNativeFailed()) {
         long var2 = System.nanoTime();
         Map<Identifier, Resource> var4 = var1.listResources("", RecoveredRbClass::shouldPreload);
         byte[] var5 = new byte[65536];
         long var6 = 0L;
         int var8 = 0;
         int var9 = 0;

         for (Object recoveredElement99 : var4.entrySet().stream().sorted(Entry.comparingByKey(Comparator.comparing(Identifier::toString))).toList()) {
            Entry var11 = (Entry)recoveredElement99;

            try (InputStream var12 = ((Resource)var11.getValue()).open()) {
               int var13;
               while ((var13 = var12.read(var5)) != -1) {
                  var6 += var13;
               }

               var8++;
            } catch (IOException | RuntimeException var20) {
               var9++;
               Object var10000 = null;
               String var10001 = "Unable to preload protected asset {}";
               var11.getKey();
            }
         }

         assetsWarmed = true;
         Object var21 = null;
         String var22 = "Native asset warmup completed: {} files, {} failures, {} MiB in {} ms";
         Object[] var100001 = new Object[]{var8, var9, var6 / 1048576L, (System.nanoTime() - var2) / 1000000L};
      }
   }

   public Identifier getFabricId() {
      return ID;
   }
}
