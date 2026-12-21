package ru.skycore.recovered;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import ru.skycore.client.SkycoreClient;

public final class RecoveredQqClass {
   private static final String PREFIX = "SkyCore Client ⇨";

   public static void sendParty(Component var0) {
      sendChannel("PARTY", var0);
   }

   public static void sendChannel(String var0, Component var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var1 != null) {
         String var3 = var0 != null && !var0.isBlank() ? var0 : "IRC";
         MutableComponent var4 = Component.empty()
            .append(gradientTag("[" + var3 + "]"))
            .append(Component.literal(" » ").withStyle(ChatFormatting.DARK_GRAY))
            .append(var1);
         var2.player.sendSystemMessage(var4);
      }
   }

   public static void send(Component var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.player != null) {
         var1.player.sendSystemMessage(prefix().append(Component.literal(" ")).append(var0));
      }
   }

   public static void sendDonation(Component var0) {
      sendChannel("DONATE", var0);
   }

   public static void displayError(String var0) {
      send(Component.literal(var0).withStyle(ChatFormatting.RED));
   }

   public static void sendDonation(String var0) {
      sendChannel("DONATE", var0);
   }

   public static void sendIrc(String var0) {
      sendChannel("IRC", var0);
   }

   public static void sendChannel(String var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         sendChannel(var0, Component.literal(var1).withStyle(ChatFormatting.RESET));
      }
   }

   public static void sendIrc(Component var0) {
      sendChannel("IRC", var0);
   }

   public static MutableComponent prefix() {
      int var0 = SkycoreClient.themes() != null ? SkycoreClient.themes().accent() : -10008600;
      int var1 = RecoveredPmClass.lerp(var0, -16777216, 0.45F);
      MutableComponent var2 = Component.empty();
      int var3 = Math.max("SkyCore Client ⇨".length() - 1, 1);

      for (int var4 = 0; var4 < "SkyCore Client ⇨".length(); var4++) {
         char var5 = "SkyCore Client ⇨".charAt(var4);
         MutableComponent var6 = Component.literal(String.valueOf(var5));
         if (var5 == 8680) {
            var6.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(8947848)));
         } else {
            float var7 = (float)var4 / var3;
            int var8 = RecoveredPmClass.lerp(var0, var1, var7) & 16777215;
            var6.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(var8)).withBold(true));
         }

         var2.append(var6);
      }

      return var2;
   }

   private RecoveredQqClass() {
   }

   public static void displayInfo(String var0) {
      send(Component.literal(var0).withStyle(ChatFormatting.GRAY));
   }

   public static void displayWarning(String var0) {
      send(Component.literal(var0).withStyle(ChatFormatting.YELLOW));
   }

   private static MutableComponent gradientTag(String var0) {
      int var1 = SkycoreClient.themes() != null ? SkycoreClient.themes().accent() : -10008600;
      int var2 = RecoveredPmClass.lerp(var1, -16777216, 0.45F);
      MutableComponent var3 = Component.empty();
      int var4 = Math.max(var0.length() - 1, 1);

      for (int var5 = 0; var5 < var0.length(); var5++) {
         float var6 = (float)var5 / var4;
         int var7 = RecoveredPmClass.lerp(var1, var2, var6) & 16777215;
         var3.append(Component.literal(String.valueOf(var0.charAt(var5))).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(var7)).withBold(true)));
      }

      return var3;
   }

   public static void sendParty(String var0) {
      sendChannel("PARTY", var0);
   }
}
