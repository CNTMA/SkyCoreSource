package ru.skycore.recovered;

import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.lenni0451.commons.httpclient.HttpClient;
import net.minecraft.client.Minecraft;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;
import net.raphimc.minecraftauth.java.model.MinecraftProfile;
import net.raphimc.minecraftauth.msa.model.MsaDeviceCode;
import net.raphimc.minecraftauth.msa.service.impl.DeviceCodeMsaAuthService;

public final class RecoveredRwClass {
   private static void onClient(Runnable var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null) {
         var1.execute(var0);
      }
   }

   public static void begin(Consumer<String> var0, Consumer<RecoveredRwClass.Account> var1) {
      AtomicBoolean var2 = new AtomicBoolean(true);
      AtomicBoolean var3 = new AtomicBoolean(false);
      AtomicReference var4 = new AtomicReference<>("starting HTTP client");
      AtomicReference var5 = new AtomicReference();
      Thread var6 = new Thread(() -> {
         try {
            Thread.sleep(35000L);
         } catch (InterruptedException var13) {
            return;
         }

         if (var2.compareAndSet(true, false)) {
            var3.set(true);
            Thread var5x = (Thread)var5.get();
            if (var5x != null) {
               Object var14 = null;
               String var16 = "Microsoft auth timed out during {}; thread state: {}";
               var4.get();
               var5x.getState();

               for (StackTraceElement var11 : var5x.getStackTrace()) {
                  ;
               }
            } else {
               Object var10000 = null;
               String var10001 = "Microsoft auth timed out before worker started: {}";
               var4.get();
            }

            onClient(() -> var0.accept("Microsoft timed out: " + (String)var4.get()));
         }
      }, "Skycore-Microsoft-Timeout");
      var6.setDaemon(true);
      var6.start();
      Thread var7 = new Thread(() -> {
         var5.set(Thread.currentThread());

         try {
            var4.set("creating HTTP client");
            HttpClient var6x = MinecraftAuth.createHttpClient();
            var4.set("requesting Microsoft code");
            Consumer<MsaDeviceCode> deviceCodeCallback = var4xxx -> {
               var4.set("waiting for confirmation in browser");
               var2.set(false);
               if (!var3.get()) {
                  String var5xx = var4xxx.getUserCode();
                  String var6xx = var4xxx.getVerificationUri();
                  onClient(() -> {
                     var0.accept("Microsoft: enter code " + var5xx);
                     openVerificationPage(var6xx);
                  });
               }
            };
            JavaAuthManager var15 = JavaAuthManager.create(var6x).login(DeviceCodeMsaAuthService::new, deviceCodeCallback);
            var4.set("fetching Minecraft profile");
            MinecraftProfile var8 = var15.getMinecraftProfile().getUpToDate();
            String var9 = var15.getMinecraftToken().getUpToDate().getToken();
            var2.set(false);
            RecoveredRwClass.Account var10 = new RecoveredRwClass.Account(var8.getName(), var8.getId(), var9);
            if (!var3.get()) {
               onClient(() -> var1.accept(var10));
            }
         } catch (Throwable var14) {
            var2.set(false);
            Object var10000 = null;
            String var10001 = "Microsoft authentication failed at stage: {}";
            var4.get();
            String var7x = var14.getMessage() == null ? var14.getClass().getSimpleName() : var14.getClass().getSimpleName() + ": " + var14.getMessage();
            if (!var3.get()) {
               onClient(() -> var0.accept("Microsoft sign-in failed: " + var7x));
            }
         }
      }, "Skycore-Microsoft-Auth");
      var7.setDaemon(true);
      var7.start();
   }

   private static void openVerificationPage(String var0) {
      try {
         URI var1 = URI.create(var0);
         String var2 = var1.getHost();
         if (!"https".equalsIgnoreCase(var1.getScheme())
            || var2 == null
            || !var2.equalsIgnoreCase("microsoft.com")
               && !var2.toLowerCase(Locale.ROOT).endsWith(".microsoft.com")
               && !var2.equalsIgnoreCase("microsoftonline.com")
               && !var2.toLowerCase(Locale.ROOT).endsWith(".microsoftonline.com")) {
            Object var10000 = null;
            String var10001 = "Unexpected Microsoft verification URL";
            return;
         }

         String var3 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         if (var3.contains("linux")) {
            try {
               new ProcessBuilder("xdg-open", var1.toString()).start();
               return;
            } catch (IOException var6) {
            }
         }

         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.BROWSE)) {
            try {
               Desktop.getDesktop().browse(var1);
               return;
            } catch (IOException | RuntimeException var5) {
            }
         }

         if (var3.contains("win")) {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", var1.toString()).start();
         } else if (var3.contains("mac")) {
            new ProcessBuilder("open", var1.toString()).start();
         }
      } catch (IOException | RuntimeException var7) {
      }
   }

   private RecoveredRwClass() {
   }

   static {
      Class<RecoveredRwClass> var0 = RecoveredRwClass.class;
   }

   public record Account(String name, UUID id, String minecraftToken) {
      public Account {
      }
   }
}
