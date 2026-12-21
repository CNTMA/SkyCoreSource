package ru.skycore.recovered;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.Module;
import ru.skycore.module.misc.ScoreboardHPModule;

public final class RecoveredQsClass {
   public static boolean scoreboardMode() {
      return SkycoreClient.modules().get(ScoreboardHPModule.class).map(Module::isEnabled).orElse(false);
   }

   public static float getScoreboardHealth(LivingEntity var0) {
      if (var0 instanceof Player var1) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2.level != null) {
            Scoreboard var3 = var2.level.getScoreboard();
            Objective var4 = var3.getDisplayObjective(DisplaySlot.BELOW_NAME);
            if (var4 != null) {
               ReadOnlyScoreInfo var5 = var3.getPlayerScoreInfo(var1, var4);
               if (var5 != null) {
                  return var5.value();
               }
            }

            Object2IntMap var9 = var3.listPlayerScores(var1);
            if (!var9.isEmpty()) {
               return var9.values().iterator().nextInt();
            }
         }
      }

      return var0.getHealth() + var0.getAbsorptionAmount();
   }

   private RecoveredQsClass() {
   }

   public static float getLabelHealth(LivingEntity var0) {
      return scoreboardMode() ? getDisplayHealth(var0) : var0.getHealth() + var0.getAbsorptionAmount();
   }

   public static float getDisplayHealth(LivingEntity var0) {
      if (scoreboardMode()) {
         float var1 = getScoreboardHealth(var0);
         float var2 = var0.getHealth() + var0.getAbsorptionAmount();
         return var1 == Math.floor(var2) ? var0.getHealth() : Math.max(0.0F, var1);
      } else {
         return var0.getHealth();
      }
   }
}
