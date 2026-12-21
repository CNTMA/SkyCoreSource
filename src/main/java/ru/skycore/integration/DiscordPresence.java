package ru.skycore.integration;

import com.adl.nativeprotect.User;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public final class DiscordPresence {
   private final long startTimestamp = System.currentTimeMillis() / 1000L;
   private int ticks;
   private static final int RECONNECT_DELAY_TICKS = 100;
   private volatile String discordUserId;
   private static final String APPLICATION_ID = "1549044194553766068";
   private volatile boolean reconnectRequested;
   private static final String LARGE_IMAGE = "https://files.catbox.moe/fzwp3p.gif";
   private static final String VERSION = "26.2";
   private volatile String lastPresenceKey;
   private int reconnectTicks;
   private static final String SMALL_IMAGE_FMT = "https://mc-heads.net/avatar/%s";
   private static final String DISCORD_URL = "https://discord.gg/skycorexyz";
   private static final String SITE_URL = "https://skycoreclient.xyz";
   private volatile String discordAvatar;
   private volatile String discordUsername;
   private boolean running;

   public DiscordPresence() {
   }

   private static String blankToNull(String var0) {
      return var0 != null && !var0.isBlank() ? var0.trim() : null;
   }

   public String getDiscordAvatar() {
      return this.discordAvatar;
   }

   private String resolveDetails() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.level == null) {
         return "In main menu";
      }

      if (var1.hasSingleplayerServer()) {
         return "Singleplayer";
      }

      if (var1.getConnection() == null) {
         return "Multiplayer";
      }

      ServerData var2 = var1.getCurrentServer();
      if (var2 == null) {
         return "Multiplayer";
      }

      String var3 = var2.ip != null ? var2.ip.trim() : "";
      return var3.isEmpty() ? "Multiplayer" : "Playing on " + var3;
   }

   private void restartRpc() {
   }

   public void updatePresence() {
   }

   public DiscordPresence start() {
      return this;
   }

   public String getDiscordUsername() {
      return this.discordUsername;
   }

   public String getAvatarUrl() {
      return this.discordUserId != null && !this.discordUserId.isBlank() && this.discordAvatar != null && !this.discordAvatar.isBlank()
         ? "https://cdn.discordapp.com/avatars/" + this.discordUserId + "/" + this.discordAvatar + ".png"
         : null;
   }

   private void requestReconnect(String var1, Object var2) {
   }

   private void startRpc() {
   }

   public String getDiscordUserId() {
      return this.discordUserId;
   }

   public boolean hasDiscordUser() {
      return this.discordUsername != null && !this.discordUsername.isBlank();
   }

   public void stopRpc() {
   }

   private String resolveUsername() {
      String var1 = blankToNull(User.getInstance().profile("username"));
      if (var1 != null) {
         return var1;
      }

      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null) {
         String var3 = blankToNull(var2.player.getGameProfile().name());
         if (var3 != null) {
            return var3;
         }
      }

      if (var2.getUser() != null) {
         String var7 = blankToNull(var2.getUser().getName());
         if (var7 != null) {
            return var7;
         }
      }

      return "Unknown";
   }
}
