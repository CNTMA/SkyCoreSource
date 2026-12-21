package ru.skycore.recovered;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import ru.skycore.client.SkycoreClient;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.config.WaypointManager;

public final class RecoveredAlClass extends Command {
   private int list() {
      List<WaypointManager.Waypoint> var1 = SkycoreClient.waypoints().getWaypoints();
      if (var1.isEmpty()) {
         CommandMessages.displayInfo("Список точек пуст");
         return 1;
      }

      CommandMessages.displayInfo("Список точек:");

      for (Object recoveredElement28 : var1) {
         WaypointManager.Waypoint var3 = (WaypointManager.Waypoint)recoveredElement28;
         CommandMessages.displayInfo(
            ChatFormatting.WHITE
               + var3.getDisplayName()
               + ChatFormatting.GRAY
               + " {x: "
               + format(var3.x())
               + ", y: "
               + format(var3.y())
               + ", z: "
               + format(var3.z())
               + "}"
         );
      }

      CommandMessages.displayInfo("Всего: " + ChatFormatting.WHITE + var1.size());
      return 1;
   }

   private int clear() {
      SkycoreClient.waypoints().clearAll();
      CommandMessages.displayInfo("Все точки удалены");
      return 1;
   }

   private int addAtPlayer(String var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var2.player == null ? this.usage() : this.add(var1, var2.player.getX(), var2.player.getY(), var2.player.getZ());
   }

   public RecoveredAlClass(String var1) {
      super(var1);
   }

   private int usage() {
      CommandMessages.displayInfo(RecoveredUuClass.text(".way add <name> [x y z], remove <name>, list, clear"));
      return 1;
   }

   private static boolean validName(String var0) {
      return var0 != null && var0.matches("^[A-Za-z0-9]{3,8}$");
   }

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.then(
         literal("add")
            .then(
               ((RequiredArgumentBuilder)arg("name", StringArgumentType.word())
                     .executes(var1x -> this.addAtPlayer(StringArgumentType.getString(var1x, "name"))))
                  .then(
                     arg("x", DoubleArgumentType.doubleArg())
                        .then(
                           arg("y", DoubleArgumentType.doubleArg())
                              .then(
                                 arg("z", DoubleArgumentType.doubleArg())
                                    .executes(
                                       var1x -> this.add(
                                          StringArgumentType.getString(var1x, "name"),
                                          DoubleArgumentType.getDouble(var1x, "x"),
                                          DoubleArgumentType.getDouble(var1x, "y"),
                                          DoubleArgumentType.getDouble(var1x, "z")
                                       )
                                    )
                              )
                        )
                  )
            )
      );
      var1.then(literal("remove").then(arg("name", StringArgumentType.word()).suggests((var0, var1x) -> {
         for (WaypointManager.Waypoint var3 : SkycoreClient.waypoints().getWaypoints()) {
            var1x.suggest(var3.getDisplayName());
         }

         return var1x.buildFuture();
      }).executes(var1x -> this.remove(StringArgumentType.getString(var1x, "name")))));
      var1.then(literal("clear").executes(var1x -> this.clear()));
      var1.then(literal("list").executes(var1x -> this.list()));
      var1.executes(var1x -> this.usage());
   }

   private static String format(double var0) {
      return String.format(Locale.ROOT, "%.1f", var0);
   }

   private int add(String var1, double var2, double var4, double var6) {
      if (!validName(var1)) {
         CommandMessages.displayError("Имя точки: 3–8 символов A-Z/0-9");
         return 0;
      } else {
         SkycoreClient.waypoints().add(new WaypointManager.Waypoint(var1, var2, var4, var6));
         CommandMessages.displayInfo(
            "Точка '" + ChatFormatting.WHITE + var1 + ChatFormatting.GRAY + "' установлена: " + format(var2) + ", " + format(var4) + ", " + format(var6)
         );
         return 1;
      }
   }

   private int remove(String var1) {
      if (SkycoreClient.waypoints().removeByName(var1)) {
         CommandMessages.displayInfo("Точка '" + ChatFormatting.WHITE + var1 + ChatFormatting.GRAY + "' удалена");
         return 1;
      } else {
         CommandMessages.displayError("Точка '" + var1 + "' не найдена");
         return 0;
      }
   }
}
