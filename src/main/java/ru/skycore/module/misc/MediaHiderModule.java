package ru.skycore.module.misc;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.ClientTickEvent;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredRgClass;
import ru.skycore.recovered.RecoveredRnClass;

public final class MediaHiderModule extends Module {
   public static final MediaHiderModule INSTANCE = new MediaHiderModule();
   private Object connection;
   private final Map<String, String> aliases = new LinkedHashMap<>();
   private static final Pattern GRIEF = Pattern.compile("(?iu)(гриф\\s*#\\s*)\\d+");
   private static final Pattern CLAN = Pattern.compile("(?iu)((?:клан|clan)\\s*:\\s*)[^\\r\\n]+");
   private long revision;
   private RecoveredRnClass mask = new RecoveredRnClass(Map.of());

   public static Component names(Component var0) {
      return INSTANCE.isEnabled() && var0 != null ? INSTANCE.mask.mask(var0) : var0;
   }

   private MediaHiderModule() {
      super("MediaHider", "Hides player names and clan tags locally", Category.MISC);
      SkycoreClient.events().subscribe(ClientTickEvent.class, var1 -> {
         if (this.isEnabled()) {
            this.refresh();
         }
      });
   }

   public static Component tab(Component var0, String var1) {
      if (INSTANCE.isEnabled() && var0 != null) {
         alias(var1);
         return names(var0);
      } else {
         return var0;
      }
   }

   public static long revision() {
      return INSTANCE.revision;
   }

   public static Component scoreboard(Component var0) {
      if (INSTANCE.isEnabled() && var0 != null) {
         Component var1 = names(var0);
         String var2 = var1.getString();
         String var3 = GRIEF.matcher(var2).replaceAll(var0x -> var0x.group(1) + "9");
         var3 = CLAN.matcher(var3).replaceAll(var0x -> var0x.group(1) + "Hidden");
         return var2.equals(var3) ? var1 : RecoveredRgClass.replaceLiteral(var1, var2, var3);
      } else {
         return var0;
      }
   }

   private boolean remember(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.toLowerCase(Locale.ROOT);
         if (this.aliases.containsKey(var2)) {
            return false;
         }

         this.aliases.put(var2, String.format(Locale.ROOT, "Player_%03d", this.aliases.size() + 1));
         return true;
      } else {
         return false;
      }
   }

   private void refresh() {
      Minecraft var1 = Minecraft.getInstance();
      if (this.connection != var1.getConnection()) {
         this.connection = var1.getConnection();
         this.aliases.clear();
         this.rebuild();
      }

      if (var1.getConnection() != null) {
         byte var2 = 0;

         for (PlayerInfo var4 : var1.getConnection().getOnlinePlayers()) {
            var2 |= (byte)(this.remember(var4.getProfile().name()) ? 1 : 0);
         }

         if (var1.player != null) {
            var2 |= (byte)(this.remember(var1.player.getScoreboardName()) ? 1 : 0);
         }

         if (var2 != 0) {
            this.rebuild();
         }
      }
   }

   @Override
   public void onEnable() {
      this.refresh();
      this.revision++;
   }

   private void rebuild() {
      this.mask = new RecoveredRnClass(this.aliases);
      this.revision++;
   }

   public static String alias(String var0) {
      if (INSTANCE.isEnabled() && var0 != null) {
         if (INSTANCE.remember(var0)) {
            INSTANCE.rebuild();
         }

         return INSTANCE.aliases.getOrDefault(var0.toLowerCase(Locale.ROOT), var0);
      } else {
         return var0;
      }
   }

   @Override
   public void onDisable() {
      this.revision++;
   }

   public static Component chat(Component var0) {
      return INSTANCE.isEnabled() && var0 != null ? names(var0) : var0;
   }
}
