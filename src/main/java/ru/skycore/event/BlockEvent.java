package ru.skycore.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public final class BlockEvent {
   private final BlockPos pos;
   private final Block block;

   public BlockEvent(Block var1, BlockPos var2) {
      this.block = var1;
      this.pos = var2;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Block getBlock() {
      return this.block;
   }
}
