package ru.skycore.recovered;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;

public final class RecoveredQuClass {
   public static final String TELEGRAM = "https://t.me/skycorexyz";
   public static final String DISCORD = "https://discord.gg/wh8uWjRCwG";

   private RecoveredQuClass() {
   }

   public static void openOnce(Path var0) {
   }

   public static synchronized void openOnce(Path var0, RecoveredQuClass.Browser var1) throws IOException {
   }

   @FunctionalInterface
   public interface Browser {
      void open(URI var1) throws IOException;
   }
}
