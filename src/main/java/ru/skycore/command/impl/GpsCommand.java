package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.List;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent.Type;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.config.WaypointManager;
import ru.skycore.recovered.RecoveredUuClass;

public final class GpsCommand extends Command {
   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("add")
            .then(
               arg("X", IntegerArgumentType.integer())
                  .then(
                     ((RequiredArgumentBuilder)arg("Z", IntegerArgumentType.integer())
                           .executes(
                              var1x -> this.addPoint((Integer)var1x.getArgument("X", Integer.class), (Integer)var1x.getArgument("Z", Integer.class), null)
                           ))
                        .then(
                           arg("name", StringArgumentType.greedyString())
                              .executes(
                                 var1x -> this.addPoint(
                                    (Integer)var1x.getArgument("X", Integer.class),
                                    (Integer)var1x.getArgument("Z", Integer.class),
                                    StringArgumentType.getString(var1x, "name")
                                 )
                              )
                        )
                  )
            )
      );
      var1.then(
         arg("X", IntegerArgumentType.integer())
            .then(
               ((RequiredArgumentBuilder)arg("Z", IntegerArgumentType.integer())
                     .executes(var1x -> this.addPoint((Integer)var1x.getArgument("X", Integer.class), (Integer)var1x.getArgument("Z", Integer.class), null)))
                  .then(
                     arg("name", StringArgumentType.greedyString())
                        .executes(
                           var1x -> this.addPoint(
                              (Integer)var1x.getArgument("X", Integer.class),
                              (Integer)var1x.getArgument("Z", Integer.class),
                              StringArgumentType.getString(var1x, "name")
                           )
                        )
                  )
            )
      );
      var1.then(literal("list").executes(var1x -> this.listPoints()));
      var1.then(
         ((LiteralArgumentBuilder)literal("remove").executes(var1x -> this.clearAll()))
            .then(arg("target", StringArgumentType.greedyString()).executes(var1x -> this.removePoint(StringArgumentType.getString(var1x, "target"))))
      );
      var1.then(literal("off").executes(var1x -> this.clearAll()));
      var1.then(literal("clear").executes(var1x -> this.clearAll()));
      var1.then(
         literal("player")
            .then(
               arg("name", StringArgumentType.word())
                  .then(arg("X", IntegerArgumentType.integer()).then(arg("Z", IntegerArgumentType.integer()).executes(var0 -> {
                     String var1x = (String)var0.getArgument("name", String.class);
                     int var2 = (Integer)var0.getArgument("X", Integer.class);
                     int var3 = (Integer)var0.getArgument("Z", Integer.class);
                     double var4 = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getY() : 64.0;
                     SkycoreClient.waypoints().setPlayerWaypoint(new WaypointManager.Waypoint(var1x, var2, var4, var3));
                     playGpsSound("enableairpods.wav");
                     CommandMessages.displayInfo(RecoveredUuClass.format("GPS на игрока %s создан: XZ %s, %s", var1x, var2, var3));
                     return 1;
                  })))
            )
      );
      var1.then(literal("player").then(literal("remove").executes(var0 -> {
         WaypointManager var1x = SkycoreClient.waypoints();
         if (!var1x.isEmptyPlayerWaypoint()) {
            var1x.clearPlayerWaypoint();
            playGpsSound("disableairpods.wav");
            CommandMessages.displayInfo(RecoveredUuClass.text("GPS на игрока удален"));
         } else {
            CommandMessages.displayInfo(RecoveredUuClass.text("Нет активного GPS на игрока"));
         }

         return 1;
      })));
   }

   private static void playGpsSound(String var0) {
      Thread.startVirtualThread(() -> {
         InputStream var1 = GpsCommand.class.getResourceAsStream("/assets/skycore/gpssounds/" + var0);
         if (var1 != null) {
            try (
               var1;
               BufferedInputStream var3 = new BufferedInputStream(var1);
               AudioInputStream var4 = AudioSystem.getAudioInputStream(var3);
            ) {
               Clip var5 = AudioSystem.getClip();
               var5.open(var4);
               var5.addLineListener(var1x -> {
                  if (var1x.getType() == Type.STOP) {
                     var5.close();
                  }
               });
               var5.start();
            } catch (Exception var13) {
            }
         }
      });
   }

   private int listPoints() {
      WaypointManager var1 = SkycoreClient.waypoints();
      List<WaypointManager.Waypoint> var2 = var1.getWaypoints();
      int var3 = !var1.isEmptyPlayerWaypoint() ? 1 : 0;
      if (var2.isEmpty() && var3 == 0) {
         CommandMessages.displayInfo("Список меток пуст");
         return 1;
      }

      CommandMessages.displayInfo(RecoveredUuClass.format("Метки GPS (%s):", var2.size()));

      for (int var4 = 0; var4 < var2.size(); var4++) {
         WaypointManager.Waypoint var5 = var2.get(var4);
         String var6 = ChatFormatting.WHITE
            + "#"
            + (var4 + 1)
            + ChatFormatting.GRAY
            + " "
            + var5.getDisplayName()
            + " — XZ "
            + Math.round(var5.x())
            + ", "
            + Math.round(var5.z());
         CommandMessages.displayInfo(var6);
      }

      if (var3 != 0) {
         WaypointManager.Waypoint var10 = var1.getActivePlayerWaypoint();
         CommandMessages.displayInfo(
            RecoveredUuClass.format(
               "%splayer%s %s — XZ %s, %s", ChatFormatting.WHITE, ChatFormatting.GRAY, var10.getDisplayName(), Math.round(var10.x()), Math.round(var10.z())
            )
         );
      }

      return 1;
   }

   private int clearAll() {
      WaypointManager var1 = SkycoreClient.waypoints();
      if (var1.resolveActive() == null) {
         CommandMessages.displayInfo("Нет активных меток");
         return 1;
      } else {
         var1.clearAll();
         playGpsSound("disableairpods.wav");
         CommandMessages.displayInfo(RecoveredUuClass.text("Все GPS-метки удалены"));
         return 1;
      }
   }

   private int removePoint(String var1) {
      WaypointManager var2 = SkycoreClient.waypoints();
      if (var2.isEmpty()) {
         CommandMessages.displayInfo("Список меток пуст");
         return 1;
      }

      String var3 = var1.trim();

      try {
         int var4 = Integer.parseInt(var3);
         WaypointManager.Waypoint var5 = var4 >= 1 && var4 <= var2.size() ? var2.getWaypoints().get(var4 - 1) : null;
         if (var5 != null && var2.removeAt(var4)) {
            playGpsSound("disableairpods.wav");
            CommandMessages.displayInfo("Удалена #" + var4 + " «" + var5.getDisplayName() + "»");
            return 1;
         } else {
            CommandMessages.displayInfo("Нет метки с номером #" + var4);
            return 1;
         }
      } catch (NumberFormatException var9) {
         if (var2.removeByName(var3)) {
            playGpsSound("disableairpods.wav");
            CommandMessages.displayInfo("Удалена метка «" + var3 + "»");
            return 1;
         } else {
            CommandMessages.displayInfo("Метка «" + var3 + "» не найдена");
            return 1;
         }
      }
   }

   private int addPoint(int var1, int var2, String var3) {
      double var4 = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getY() : 64.0;
      String var6 = var3 != null && !var3.isBlank() ? var3.trim() : null;
      WaypointManager var7 = SkycoreClient.waypoints();
      var7.set(new WaypointManager.Waypoint(var6, var1, var4, var2));
      playGpsSound("enableairpods.wav");
      if (var6 != null) {
         CommandMessages.displayInfo(RecoveredUuClass.format("Метка «%s» → XZ %s, %s", var6, var1, var2));
      } else {
         CommandMessages.displayInfo(RecoveredUuClass.format("Метка → XZ %s, %s", var1, var2));
      }

      return 1;
   }

   public GpsCommand() {
      super("gps");
   }
}
