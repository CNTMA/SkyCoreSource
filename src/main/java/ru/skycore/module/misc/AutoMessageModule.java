package ru.skycore.module.misc;

import java.util.Locale;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.PacketEventBe;
import ru.skycore.module.Category;
import ru.skycore.module.Module;

public final class AutoMessageModule extends Module {
   private static final String KILL_MARKER = "вы убили";
   public static final AutoMessageModule INSTANCE = new AutoMessageModule();
   private final Random random = new Random();
   private static final String[] INSULT_MESSAGES = new String[]{
      "You got outplayed by Skycore 26.2",
      "Better luck next time — Skycore 26.2",
      "Want to play like that? Try Skycore 26.2",
      "Back to spawn — Skycore 26.2",
      "Skycore 26.2 won that fight"
   };

   private void onPacket(PacketEventBe var1) {
      if (this.isEnabled()) {
         Minecraft var2 = Minecraft.getInstance();
         LocalPlayer var3 = var2.player;
         if (var3 != null && var2.level != null) {
            String var4 = chatText(var1.getPacket());
            if (var4 != null && var4.toLowerCase(Locale.ROOT).contains("вы убили")) {
               String var5 = extractPlayerNameFromKillMessage(var4);
               if (var5 != null && !var5.isEmpty()) {
                  String var6 = INSULT_MESSAGES[this.random.nextInt(INSULT_MESSAGES.length)];
                  var3.connection.sendChat("! -ezz " + var5 + " " + var6);
               }
            }
         }
      }
   }

   private static String extractPlayerNameFromKillMessage(String var0) {
      int var1 = var0.toLowerCase(Locale.ROOT).indexOf("вы убили");
      if (var1 == -1) {
         return null;
      }

      String var2 = var0.substring(var1 + "вы убили".length()).trim();
      if (var2.isEmpty()) {
         return null;
      }

      var2 = var2.replaceAll("^[!.,:;\\s]+", "");
      String[] var3 = var2.split("\\s+");
      if (var3.length == 0) {
         return null;
      }

      String var4 = var3[0].trim().replaceAll("[!.,:;]+$", "");
      return var4.isEmpty() ? null : var4;
   }

   private static String strip(String var0) {
      return var0 == null ? null : ChatFormatting.stripFormatting(var0);
   }

   private static String chatText(Packet<?> var0) {
      if (var0 instanceof ClientboundSystemChatPacket var5) {
         return strip(var5.content().getString());
      } else {
         return var0 instanceof ClientboundDisguisedChatPacket var1 ? strip(var1.message().getString()) : null;
      }
   }

   private AutoMessageModule() {
      super("Auto Message", "Automatically sends a message after a kill", Category.MISC);
      SkycoreClient.events().subscribe(PacketEventBe.class, this::onPacket);
   }

   @Override
   public boolean affectsGameplay() {
      return true;
   }
}
