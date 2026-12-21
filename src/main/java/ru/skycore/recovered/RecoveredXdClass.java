package ru.skycore.recovered;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class RecoveredXdClass {
   private static final Set<String> PRESERVED = Set.of("lastServer", "resourcePacks", "incompatibleResourcePacks");

   private RecoveredXdClass() {
   }

   public static String merge(String var0, String var1) {
      LinkedHashMap var2 = new LinkedHashMap<>(parse(var0));
      parse(var1).forEach((var1x, var2xx) -> {
         if (!PRESERVED.contains(var1x)) {
            var2.put(var1x, var2xx);
         }
      });
      StringBuilder var3 = new StringBuilder();
      var2.forEach((var1x, var2x) -> var3.append(var1x).append(':').append(var2x).append('\n'));
      return var3.toString();
   }

   public static Map<String, String> parse(String var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (String var5 : var0.split("\\R")) {
         int var6 = var5.indexOf(58);
         if (var6 > 0 && !var5.startsWith("#")) {
            var1.put(var5.substring(0, var6), var5.substring(var6 + 1));
         }
      }

      return var1;
   }

   public static String resource(String var0) throws IOException {
      try (InputStream var1 = RecoveredXdClass.class.getResourceAsStream("/assets/skycore/presets/" + var0)) {
         if (var1 == null) {
            throw new IOException("Missing settings profile: " + var0);
         } else {
            return new String(var1.readAllBytes(), StandardCharsets.UTF_8);
         }
      }
   }

   public static void backupOnce(Path var0) throws IOException {
      if (Files.exists(var0)) {
         Path var1 = var0.resolveSibling(var0.getFileName() + ".skycore-backup");
         if (!Files.exists(var1)) {
            Files.copy(var0, var1);
         }
      }
   }

   public static void writeAtomic(Path var0, byte[] var1) throws IOException {
      Path var2 = var0.toAbsolutePath();
      Files.createDirectories(var2.getParent());
      Path var3 = Files.createTempFile(var2.getParent(), "skycore-settings-", ".tmp");

      try {
         Files.write(var3, var1);

         try {
            Files.move(var3, var2, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException var11) {
            Files.move(var3, var2, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var3);
      }
   }
}
