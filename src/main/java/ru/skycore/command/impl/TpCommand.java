package ru.skycore.command.impl;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import java.util.Comparator;
import java.util.TreeSet;
import java.util.concurrent.CompletionException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ru.skycore.command.Command;
import ru.skycore.command.CommandMessages;
import ru.skycore.module.movement.TeleportExploitModule;
import ru.skycore.recovered.RecoveredAqClass;
import ru.skycore.recovered.RecoveredHlClass;
import ru.skycore.recovered.RecoveredWkClass;
import ru.skycore.recovered.RecoveredWzClass;

public final class TpCommand extends Command {
   private long requestId;

   @Override
   public void execute(LiteralArgumentBuilder<ClientSuggestionProvider> var1) {
      var1.executes(var1x -> this.showPlayers());
      var1.then(arg("player", RecoveredAqClass.create()).suggests((var0, var1x) -> {
         TreeSet var2 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
         Minecraft var3 = Minecraft.getInstance();
         if (var3.getConnection() != null) {
            var3.getConnection().getOnlinePlayers().forEach(var1xx -> var2.add(var1xx.getProfile().name()));
         }

         String var4 = RecoveredWzClass.resolveUsername();
         String var5 = var3.player == null ? "" : var3.player.getGameProfile().name();
         return RecoveredWkClass.players(false).handle((var3x, var4xx) -> {
            if (var3x != null) {
               var2.addAll((Collection<? extends String>)var3x);
            }

            var2.remove(var4);
            var2.remove(var5);
            return var2;
         }).thenCompose(var1xxx -> SharedSuggestionProvider.suggest(var1xxx, var1x));
      }).executes(var1x -> this.teleportTo((String)var1x.getArgument("player", String.class))));
      var1.then(
         arg("X", DoubleArgumentType.doubleArg())
            .then(
               arg("Y", DoubleArgumentType.doubleArg())
                  .then(
                     arg("Z", DoubleArgumentType.doubleArg())
                        .executes(
                           var1x -> this.teleportTo(
                              new Vec3(
                                 DoubleArgumentType.getDouble(var1x, "X"), DoubleArgumentType.getDouble(var1x, "Y"), DoubleArgumentType.getDouble(var1x, "Z")
                              )
                           )
                        )
                  )
            )
      );
   }

   public TpCommand() {
      super("tp");
   }

   private int showPlayers() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1.getConnection() == null) {
         CommandMessages.displayError("Сначала зайди на сервер");
         return 0;
      } else {
         ClientPacketListener var2 = var1.getConnection();
         String var3 = RecoveredWzClass.resolveUsername();
         String var4 = RecoveredWzClass.resolveGameNick();
         RecoveredWkClass.players(true)
            .whenComplete(
               (var4xx, var5) -> var1.execute(
                  () -> {
                     if (var1.getConnection() == var2) {
                        if (var5 != null) {
                           CommandMessages.displayError("Не удалось получить список IRC: " + errorMessage(var5));
                        } else {
                           String var6 = String.join(
                              ", ", var4xx.stream().filter(var2xxx -> !var2xxx.equalsIgnoreCase(var3) && !var2xxx.equalsIgnoreCase(var4)).toList()
                           );
                           CommandMessages.displayInfo(var6.isEmpty() ? "Других игроков в IRC нет" : "Игроки IRC: " + var6);
                           CommandMessages.displayInfo("Введи .tp X Y Z или .tp <ник IRC или игровой ник>");
                        }
                     }
                  }
               )
            );
         return 1;
      }
   }

   private int teleportTo(Vec3 var1) {
      this.requestId++;
      if (!TeleportExploitModule.INSTANCE.start(var1)) {
         return 0;
      }

      RecoveredHlClass.INSTANCE.cancel();
      return 1;
   }

   private static String errorMessage(Throwable var0) {
      while (var0 instanceof CompletionException && var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getMessage() == null ? "Ошибка соединения с IRC" : var0.getMessage();
   }

   private int teleportTo(String var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && var2.level != null && var2.getConnection() != null) {
         long var3 = ++this.requestId;
         if (!var1.equalsIgnoreCase(var2.player.getGameProfile().name()) && !var1.equalsIgnoreCase(RecoveredWzClass.resolveUsername())) {
            Player var5 = var2.level
               .players()
               .stream()
               .filter(var1xx -> var1xx.getGameProfile().name().equalsIgnoreCase(var1))
               .min(Comparator.comparingDouble(var2.player::distanceToSqr))
               .orElse(null);
            if (var5 == null) {
               RecoveredWkClass.Scope var6 = RecoveredWkClass.currentScope();
               if (var6 == null) {
                  CommandMessages.displayError("Координаты IRC доступны при игре на сервере");
                  return 0;
               } else {
                  ClientPacketListener var7 = var2.getConnection();
                  ClientLevel var8 = var2.level;
                  RecoveredWkClass.position(var1, var6).whenComplete((var7xx, var8xx) -> var2.execute(() -> {
                     if (var3 == this.requestId && var2.getConnection() == var7 && var2.level == var8 && var6.equals(RecoveredWkClass.currentScope())) {
                        if (var8xx != null) {
                           CommandMessages.displayError("Не удалось получить координаты: " + errorMessage(var8xx));
                        } else if (var7xx.gameNick().equalsIgnoreCase(var2.player.getGameProfile().name())) {
                           CommandMessages.displayError("Ты уже находишься у этого игрока");
                        } else if (RecoveredHlClass.INSTANCE.start(var7xx.gameNick(), var7xx.position())) {
                           TeleportExploitModule.INSTANCE.setEnabled(false);
                        }
                     }
                  }));
                  return 1;
               }
            } else {
               if (!RecoveredHlClass.INSTANCE.start(var5)) {
                  return 0;
               }

               TeleportExploitModule.INSTANCE.setEnabled(false);
               return 1;
            }
         } else {
            CommandMessages.displayError("Ты уже находишься у этого игрока");
            return 0;
         }
      } else {
         CommandMessages.displayError("Сначала зайди на сервер");
         return 0;
      }
   }
}
