package ru.skycore.recovered;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public record RecoveredEoClass(BlockPos base, Vec3 blast, boolean obsidian, List<BlockPos> chain, float enemyDamage, float selfDamage) {
   public RecoveredEoClass {
   }

   public BlockPos firstDig() {
      return this.chain.isEmpty() ? null : this.chain.getFirst();
   }
}
