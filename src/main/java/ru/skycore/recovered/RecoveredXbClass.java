package ru.skycore.recovered;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ProcessBuilder.Redirect;
import java.lang.ProcessHandle.Info;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.fabricmc.loader.api.FabricLoader;

public final class RecoveredXbClass implements AutoCloseable {
   private final Process helper;
   private final DataOutputStream output;
   private boolean committed;

   private RecoveredXbClass(Process var1) {
      this.helper = var1;
      this.output = new DataOutputStream(var1.getOutputStream());
   }

   public static RecoveredXbClass prepare(Path var0) throws IOException {
      ProcessHandle var1 = ProcessHandle.current();
      Info var2 = var1.info();
      String var3 = var2.command()
         .orElseGet(
            () -> Path.of(System.getProperty("java.home"), "bin", System.getProperty("os.name", "").startsWith("Windows") ? "javaw.exe" : "java").toString()
         );
      ArrayList var4 = new ArrayList();
      var4.add(var3);
      if (var2.arguments().isPresent()) {
         var4.addAll(List.of(var2.arguments().orElseThrow()));
      } else {
         var4.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
         var4.add("-cp");
         var4.add(System.getProperty("java.class.path"));
         var4.add("net.fabricmc.loader.impl.launch.knot.KnotClient");
         var4.addAll(List.of(FabricLoader.getInstance().getLaunchArguments(false)));
      }

      List var19 = withoutForcedBackend(var4);
      Path var5 = Files.createTempDirectory("skycore-restart-");
      String var6 = RecoveredXcClass.class.getName().replace('.', '/') + ".class";
      Path var7 = var5.resolve(var6);
      Files.createDirectories(var7.getParent());

      try (InputStream var8 = RecoveredXcClass.class.getResourceAsStream("/" + var6)) {
         if (var8 == null) {
            throw new IOException("Restart helper is unavailable");
         }

         Files.copy(var8, var7);
      }

      Path var20 = var0.resolve("logs/skycore-restart.log");
      Files.createDirectories(var20.getParent());
      Process var9 = new ProcessBuilder(var3, "-cp", var5.toString(), RecoveredXcClass.class.getName())
         .redirectError(Redirect.appendTo(var20.toFile()))
         .start();
      RecoveredXbClass var10 = new RecoveredXbClass(var9);

      try {
         var10.output.writeLong(var1.pid());
         var10.output.writeUTF(Path.of(System.getProperty("user.dir")).toAbsolutePath().toString());
         var10.output.writeUTF(var20.toAbsolutePath().toString());
         var10.output.writeInt(var19.size());

         for (Object recoveredElement75 : var19) {
            String var12 = (String)recoveredElement75;
            var10.output.writeUTF(var12);
         }

         var10.output.flush();
         CompletableFuture var21 = CompletableFuture.supplyAsync(() -> {
            try {
               return new BufferedReader(new InputStreamReader(var9.getInputStream())).readLine();
            } catch (IOException var5x) {
               return null;
            }
         });
         if (!"READY".equals(var21.get(5L, TimeUnit.SECONDS))) {
            throw new IOException("Restart helper did not become ready");
         } else {
            return var10;
         }
      } catch (Exception var17) {
         var10.close();
         throw new IOException("Could not prepare restart");
      }
   }

   @Override
   public void close() {
      try {
         this.output.close();
      } catch (IOException var2) {
      }

      if (!this.committed) {
         this.helper.destroy();
      }
   }

   public static List<String> withoutForcedBackend(List<String> var0) {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         String var3 = var0.get(var2);
         if (var3.equals("--graphicsBackend")) {
            var2++;
         } else if (!var3.startsWith("--graphicsBackend=")) {
            var1.add(var3);
         }
      }

      return var1;
   }

   public void commit() throws IOException {
      this.output.writeBoolean(true);
      this.output.flush();
      this.committed = true;
   }
}
