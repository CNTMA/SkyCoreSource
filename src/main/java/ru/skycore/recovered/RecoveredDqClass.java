package ru.skycore.recovered;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RecoveredDqClass implements BlockGetter {
   private ClientLevel level;
   private final VoxelShape[] shapeValues;
   private int generation;
   private static final Minecraft MC = Minecraft.getInstance();
   private final long[] stateKeys = new long[8192];
   private static final long SHAPE_SALT = -7046029254386353131L;
   private static final CollisionContext EMPTY = CollisionContext.empty();
   private static final RecoveredDqClass INSTANCE = new RecoveredDqClass();
   private int tick;
   private final int[] shapeGenerations;
   private static final int MASK = 8191;
   private final BlockState[] stateValues = new BlockState[8192];
   private CollisionContext context;
   private final long[] shapeKeys = new long[8192];

   public BlockState getBlockState(BlockPos var1) {
      this.checkWorld();
      if (this.level == null) {
         return Blocks.AIR.defaultBlockState();
      }

      long var2 = var1.asLong();
      int var4 = (int)HashCommon.mix(var2) & 8191;
      BlockState var5 = this.stateValues[var4];
      if (var5 != null && this.stateKeys[var4] == var2) {
         return var5;
      }

      var5 = this.level.getBlockState(var1);
      this.stateKeys[var4] = var2;
      this.stateValues[var4] = var5;
      return var5;
   }

   public static BlockPos rayBlock(Vec3 var0, Vec3 var1) {
      return INSTANCE.trace(var0, var1, EMPTY);
   }

   public int getMinY() {
      return MC.level == null ? 0 : MC.level.getMinY();
   }

   public static BlockState blockState(BlockPos var0) {
      return INSTANCE.getBlockState(var0);
   }

   private RecoveredDqClass() {
      this.shapeValues = new VoxelShape[8192];
      this.shapeGenerations = new int[8192];
      this.tick = Integer.MIN_VALUE;
   }

   public int getHeight() {
      return MC.level == null ? 0 : MC.level.getHeight();
   }

   public static BlockPos firstHit(BlockGetter var0, Vec3 var1, Vec3 var2) {
      return (BlockPos)BlockGetter.traverseBlocks(var1, var2, var0, (var2xx, var3) -> {
         VoxelShape var4 = var2xx.getBlockState(var3).getCollisionShape(var2xx, var3, EMPTY);
         return !var4.isEmpty() && var4.clip(var1, var2, var3) != null ? var3.immutable() : null;
      }, var0x -> null);
   }

   private BlockPos trace(Vec3 var1, Vec3 var2, CollisionContext var3) {
      this.checkWorld();
      if (this.level == null) {
         return null;
      }

      if (this.context != var3) {
         this.context = var3;
         this.generation++;
      }

      return (BlockPos)BlockGetter.traverseBlocks(var1, var2, this, (var2xx, var3x) -> {
         VoxelShape var4 = var2xx.shape(var3x);
         return !var4.isEmpty() && var4.clip(var1, var2, var3x) != null ? var3x.immutable() : null;
      }, var0 -> null);
   }

   private void invalidateInternal() {
      Arrays.fill(this.stateValues, null);
      this.generation++;
   }

   private void checkWorld() {
      ClientLevel var1 = MC.level;
      int var2 = MC.player == null ? Integer.MIN_VALUE : MC.player.tickCount;
      if (var1 != this.level || var2 != this.tick) {
         this.level = var1;
         this.tick = var2;
         this.invalidateInternal();
      }
   }

   private VoxelShape shape(BlockPos var1) {
      long var2 = var1.asLong();
      int var4 = (int)HashCommon.mix(var2 ^ -7046029254386353131L) & 8191;
      VoxelShape var5 = this.shapeValues[var4];
      if (this.shapeGenerations[var4] == this.generation && this.shapeKeys[var4] == var2 && var5 != null) {
         return var5;
      }

      var5 = this.getBlockState(var1).getCollisionShape(this, var1, this.context);
      this.shapeValues[var4] = var5;
      this.shapeKeys[var4] = var2;
      this.shapeGenerations[var4] = this.generation;
      return var5;
   }

   public FluidState getFluidState(BlockPos var1) {
      return this.getBlockState(var1).getFluidState();
   }

   public static void invalidate() {
      INSTANCE.invalidateInternal();
   }

   public BlockEntity getBlockEntity(BlockPos var1) {
      return MC.level == null ? null : MC.level.getBlockEntity(var1);
   }
}
