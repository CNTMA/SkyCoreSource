package ru.skycore.module.misc;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Chat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Util;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Category;
import ru.skycore.module.Module;
import ru.skycore.recovered.RecoveredFyClass;

public final class StaffListModule extends Module {
   private final RecoveredFyClass chatEvidence = new RecoveredFyClass();
   private Object lastLevel;
   public static final StaffListModule INSTANCE = new StaffListModule();
   private int ticks;
   private volatile List<StaffListModule.Entry> entries = List.of();
   private ClientPacketListener lastConnection;

   @Override
   public void onDisable() {
      this.reset();
   }

   public List<StaffListModule.Entry> entries() {
      return this.entries;
   }

   private StaffListModule() {
      super("StaffList", "Отображает персонал сервера и скрытых модераторов", Category.MISC);
      ClientReceiveMessageEvents.GAME.register((Game)(var1, var2) -> {
         if (!var2) {
            this.onIncomingMessage(var1.getString(), null);
         }
      });
      ClientReceiveMessageEvents.CHAT.register((Chat)(var1, var2, var3, var4, var5) -> this.onIncomingMessage(var1.getString(), var3));
      this.setEnabled(true);
   }

   private void syncConnection(Minecraft var1, ClientPacketListener var2) {
      if (var2 != this.lastConnection || var1.level != this.lastLevel) {
         this.entries = List.of();
         this.chatEvidence.clear();
         this.lastConnection = var2;
         this.lastLevel = var1.level;
         this.ticks = 0;
      }
   }

   private void reset() {
      this.entries = List.of();
      this.chatEvidence.clear();
      this.lastConnection = null;
      this.lastLevel = null;
      this.ticks = 0;
   }

   private static boolean valid(String var0, String var1) {
      return RecoveredFyClass.valid(var0) && !var0.equalsIgnoreCase(var1);
   }

   private static String rank(PlayerTeam var0, PlayerInfo var1) {
      String var2 = var0 == null ? "" : var0.getPlayerPrefix().getString();
      String var3 = var0 == null ? "" : var0.getPlayerSuffix().getString();
      String var4 = var1.getTabListDisplayName() == null ? "" : var1.getTabListDisplayName().getString();
      return var2 + " " + var3 + " " + var4;
   }

   private void refresh(Minecraft var1, ClientPacketListener var2) {
      LinkedHashMap var3 = new LinkedHashMap();
      Map<String, String> var4 = SkycoreClient.staff().getEntries();
      HashMap var5 = new HashMap();
      HashSet var6 = new HashSet();
      Scoreboard var7 = var1.level.getScoreboard();
      String var8 = var1.player.getGameProfile().name();

      for (PlayerInfo var10 : var2.getOnlinePlayers()) {
         String var11 = var10.getProfile().name();
         if (RecoveredFyClass.valid(var11)) {
            var5.put(RecoveredFyClass.normalize(var11), var10);
         }
      }

      for (PlayerInfo var22 : var2.getListedOnlinePlayers()) {
         String var26 = var22.getProfile().name();
         if (RecoveredFyClass.valid(var26)) {
            var6.add(RecoveredFyClass.normalize(var26));
         }
      }

      for (Object recoveredElement104 : var5.values()) {
         PlayerInfo var23 = (PlayerInfo)recoveredElement104;
         String var27 = var23.getProfile().name();
         if (valid(var27, var8)) {
            PlayerTeam var12 = var7.getPlayersTeam(var27);
            String var13 = rank(var12, var23);
            String var14 = RecoveredFyClass.normalize(var27);
            if (var4.containsKey(var14) || RecoveredFyClass.hasStaffRank(var13)) {
               var3.put(
                  var14,
                  new StaffListModule.Entry(
                     var4.getOrDefault(var14, var27), rankLabel(var13), var6.contains(var14) ? StaffListModule.Status.ONLINE : StaffListModule.Status.VANISH
                  )
               );
            }
         }
      }

      for (PlayerTeam var24 : var7.getPlayerTeams()) {
         String var28 = var24.getPlayerPrefix().getString();
         String var30 = var28 + " " + var24.getName() + " " + var24.getPlayerSuffix().getString();
         boolean var32 = RecoveredFyClass.hasStaffRank(var30);

         for (String var15 : var24.getPlayers()) {
            if (valid(var15, var8)) {
               String var16 = RecoveredFyClass.normalize(var15);
               if (!var3.containsKey(var16) && (var32 || var4.containsKey(var16))) {
                  var3.put(
                     var16,
                     new StaffListModule.Entry(
                        var4.getOrDefault(var16, var15), rankLabel(var30), var6.contains(var16) ? StaffListModule.Status.ONLINE : StaffListModule.Status.VANISH
                     )
                  );
               }
            }
         }
      }

      for (RecoveredFyClass.Evidence var25 : this.chatEvidence.snapshot(Util.getMillis()).values()) {
         String var29 = var25.name();
         if (valid(var29, var8)) {
            String var31 = RecoveredFyClass.normalize(var29);
            if (!var3.containsKey(var31)) {
               String var33 = var25.rank();
               if (var4.containsKey(var31) || RecoveredFyClass.hasStaffRank(var33)) {
                  var3.put(
                     var31,
                     new StaffListModule.Entry(
                        var4.getOrDefault(var31, var29), rankLabel(var33), var6.contains(var31) ? StaffListModule.Status.ONLINE : StaffListModule.Status.VANISH
                     )
                  );
               }
            }
         }
      }

      ArrayList var21 = new ArrayList(var3.values());
      var21.sort(
         Comparator.<StaffListModule.Entry, Integer>comparing(var0 -> var0.status() == StaffListModule.Status.VANISH ? 0 : 1)
            .thenComparing(StaffListModule.Entry::name, String.CASE_INSENSITIVE_ORDER)
      );
      this.entries = List.copyOf(var21);
   }

   private static String rankLabel(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = var0.replaceAll("§.", "")
         .replace('[', ' ')
         .replace(']', ' ')
         .replace('{', ' ')
         .replace('}', ' ')
         .replace('<', ' ')
         .replace('>', ' ')
         .replace('|', ' ')
         .trim();
      return var1.length() > 24 ? var1.substring(0, 24).trim() : var1;
   }

   @Override
   public void onTick() {
      Minecraft var1 = Minecraft.getInstance();
      ClientPacketListener var2 = var1.getConnection();
      if (var1.player != null && var1.level != null && var2 != null) {
         this.syncConnection(var1, var2);
         if (this.ticks++ % 10 == 0) {
            this.refresh(var1, var2);
         }
      } else {
         this.reset();
      }
   }

   private void onIncomingMessage(String var1, GameProfile var2) {
      if (this.isEnabled() && var1 != null && !var1.isBlank()) {
         Minecraft var3 = Minecraft.getInstance();
         if (!var3.isSameThread()) {
            String var4 = var2 == null ? null : var2.name();
            var3.execute(() -> this.onIncomingText(var1, var4));
         } else {
            this.onIncomingText(var1, var2 == null ? null : var2.name());
         }
      }
   }

   private void onIncomingText(String var1, String var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (this.isEnabled() && var3.level != null && var3.player != null && var3.getConnection() != null) {
         this.syncConnection(var3, var3.getConnection());
         this.chatEvidence.observe(var1, var2, SkycoreClient.staff().getEntries(), Util.getMillis());
      }
   }

   public record Entry(String name, String rank, StaffListModule.Status status) {
      public Entry {
      }
   }

   public enum Status {
      VANISH,
      ONLINE;

      Status() {
      }
   }
}
