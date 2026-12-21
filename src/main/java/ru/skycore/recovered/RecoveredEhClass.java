package ru.skycore.recovered;

import java.util.Set;
import net.minecraft.core.BlockPos;

public final class RecoveredEhClass {
   public boolean enabled;
   public boolean preferReadyPlacement;
   public int footY;
   public float preferredDamage;
   public Set<BlockPos> rejectedCrystalBases;
   public boolean fastExposure;
   public BlockPos preferredBase;
   public BlockPos stickyBase;
   public BlockPos currentBlock;
   public float digRange;
   public float supportRange = 3.0F;
   public int maxAttempts;
   public BlockPos standBlock;
   public boolean preferMaximumDamage;
   public Set<BlockPos> blacklist;
   public int maxBlocks;
   public float progress;

   public void useUndercutCycle() {
      this.preferReadyPlacement = true;
      this.maxBlocks = 4;
      this.maxAttempts = 16;
   }

   public RecoveredEhClass() {
      this.digRange = 3.0F;
      this.rejectedCrystalBases = Set.of();
      this.maxBlocks = 4;
      this.maxAttempts = 16;
      this.footY = Integer.MIN_VALUE;
   }
}
