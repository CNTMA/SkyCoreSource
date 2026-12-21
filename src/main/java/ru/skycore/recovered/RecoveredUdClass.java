package ru.skycore.recovered;

import ru.skycore.client.SkycoreClient;

@Deprecated
public final class RecoveredUdClass {
   public static boolean handle(String var0) {
      return SkycoreClient.commands() != null && SkycoreClient.commands().tryExecute(var0);
   }

   private RecoveredUdClass() {
   }
}
