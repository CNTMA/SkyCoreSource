package ru.skycore.recovered;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public record RecoveredDhClass(
   RecoveredDhClass.Kind kind,
   BlockPos base,
   BlockPos actionPos,
   Direction face,
   EndCrystal crystal,
   float targetDamage,
   float selfDamage,
   float splashDamage,
   float friendDamage,
   int breakCost,
   boolean pocket,
   boolean faceplace,
   boolean elytraHold,
   double score
) {
   public RecoveredDhClass {
   }

   public boolean sameAnchor(RecoveredDhClass var1) {
      if (var1 == null) {
         return false;
      }

      BlockPos var2 = this.base != null ? this.base : this.actionPos;
      BlockPos var3 = var1.base != null ? var1.base : var1.actionPos;
      return var2 != null && var2.equals(var3);
   }

   public enum Kind {
      PLACE_CRYSTAL,
      PROTECT,
      EXPLODE,
      PLACE_OBSIDIAN,
      DIG;

      Kind() {
      }
   }
}
