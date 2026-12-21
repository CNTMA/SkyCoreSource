package ru.skycore.recovered;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import ru.skycore.command.impl.FakeplayerCommand;

public final class RecoveredClClass {
   public static final FakeplayerCommand INSTANCE = FakeplayerCommand.INSTANCE;

   public static boolean isFake(Entity var0) {
      return FakeplayerCommand.isFake(var0);
   }

   public List<Player> getFakePlayers() {
      return INSTANCE.getFakePlayers();
   }

   private RecoveredClClass() {
   }
}
