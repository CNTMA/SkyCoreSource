package ru.skycore.recovered;

import java.io.DataInputStream;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public final class RecoveredXcClass {
   public static void main(String[] var0) {
      try (DataInputStream var1 = new DataInputStream(System.in)) {
         long var2 = var1.readLong();
         Path var4 = Path.of(var1.readUTF());
         Path var5 = Path.of(var1.readUTF());
         int var6 = var1.readInt();
         if (var6 >= 1 && var6 <= 10000) {
            ArrayList var7 = new ArrayList(var6);

            for (int var8 = 0; var8 < var6; var8++) {
               var7.add(var1.readUTF());
            }

            Optional<ProcessHandle> var21 = ProcessHandle.of(var2);
            String var10001 = "READY";
            if (var1.readBoolean()) {
               if (var21.isPresent()) {
                  var21.get().onExit().get(120L, TimeUnit.SECONDS);
               }

               new ProcessBuilder(var7)
                  .directory(var4.toFile())
                  .redirectOutput(Redirect.appendTo(var5.toFile()))
                  .redirectError(Redirect.appendTo(var5.toFile()))
                  .start();
            }
         }
      } catch (Exception var17) {
      } finally {
         deleteHelper();
      }
   }

   private RecoveredXcClass() {
   }

   private static void deleteHelper() {
      try {
         Path var0 = Path.of(RecoveredXcClass.class.getProtectionDomain().getCodeSource().getLocation().toURI());
         if (!var0.getFileName().toString().startsWith("skycore-restart-")) {
            return;
         }

         if (!var0.toAbsolutePath().normalize().startsWith(Path.of(System.getProperty("java.io.tmpdir")).toAbsolutePath().normalize())) {
            return;
         }

         Path var1 = var0.resolve(RecoveredXcClass.class.getName().replace('.', '/') + ".class");
         Files.deleteIfExists(var1);

         for (Path var2 = var1.getParent(); var2 != null && var2.startsWith(var0); var2 = var2.getParent()) {
            Files.deleteIfExists(var2);
            if (var2.equals(var0)) {
               break;
            }
         }
      } catch (Exception var3) {
      }
   }
}
