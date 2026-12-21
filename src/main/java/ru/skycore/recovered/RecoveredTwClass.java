package ru.skycore.recovered;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

public final class RecoveredTwClass {
   public static Path root() {
      return Path.of(System.getProperty("skycore.qaRoot"));
   }

   private RecoveredTwClass() {
   }

   public static void result(String var0) {
      try {
         Files.writeString(root().resolve("booster-results.tsv"), var0 + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      } catch (IOException var5) {
         throw new UncheckedIOException(var5);
      }
   }

   public static void begin(String var0, String var1, float var2, float var3, double var4) {
      try {
         Files.createDirectories(root());
         Properties var6 = new Properties();
         var6.setProperty("case", var0);
         var6.setProperty("user", var1);
         var6.setProperty("yaw", Float.toString(var2));
         var6.setProperty("pitch", Float.toString(var3));
         var6.setProperty("coefficient", Double.toString(var4));
         Path var7 = root().resolve("case.tmp");

         try (OutputStream var8 = Files.newOutputStream(var7)) {
            var6.store(var8, "Local test case");
         }

         Files.move(var7, root().resolve("case.properties"), StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException var16) {
         throw new UncheckedIOException(var16);
      }
   }

   public static int flags(String var0) {
      for (int var1 = 0; var1 < 3; var1++) {
         try {
            Properties var2 = new Properties();

            try (InputStream var3 = Files.newInputStream(root().resolve("counts.properties"))) {
               var2.load(var3);
            }

            return Integer.parseInt(var2.getProperty(var0, "0"));
         } catch (IOException | NumberFormatException var11) {
            Thread.onSpinWait();
         }
      }

      return -1;
   }
}
