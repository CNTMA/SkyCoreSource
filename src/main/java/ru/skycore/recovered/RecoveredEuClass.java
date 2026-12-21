package ru.skycore.recovered;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RecoveredEuClass implements BlockGetter {
   private Object field457;
   private Vec3 field463;
   private static int field453;
   private CollisionContext field465;
   private final long[] field454 = new long[8192];
   private final int[] field460;
   private static int field466 = Integer.MIN_VALUE;
   private static long field467 = -7046029254386353131L;
   private final long[] field458;
   private CollisionContext field461;
   private static int field452;
   private final BlockState[] field455 = new BlockState[8192];
   private Vec3 field464;
   private static int field468 = Integer.MIN_VALUE;
   private int field462;
   public static RecoveredEuClass INSTANCE;
   private final VoxelShape[] field459;
   private int field456 = Integer.MIN_VALUE;

   public FluidState getFluidState(BlockPos var1) {
      return this.getBlockState(var1).getFluidState();
   }

   public BlockEntity getBlockEntity(BlockPos var1) {
      return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getBlockEntity(var1);
   }

   public int getMinY() {
      return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getMinY();
   }

   private static BlockPos firstHit(RecoveredEuClass var0, BlockPos var1) {
      VoxelShape var2 = var0.collision(var1);
      if (var2.isEmpty()) {
         return null;
      }

      BlockHitResult var3 = var2.clip(var0.field463, var0.field464, var1);
      return var3 == null ? null : var1.immutable();
   }

   public BlockPos rayBlock(Vec3 var1, Vec3 var2, CollisionContext var3) {
      if (Minecraft.getInstance().level == null) {
         return null;
      }

      if (this.field461 != var3) {
         this.field461 = var3;
         this.field462++;
      }

      this.field463 = var1;
      this.field464 = var2;
      this.field465 = var3;
      return (BlockPos)BlockGetter.traverseBlocks(var1, var2, this, RecoveredEuClass::firstHit, var0 -> null);
   }

   public int getHeight() {
      return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getHeight();
   }

   private VoxelShape collision(BlockPos var1) {
      long var2 = var1.asLong();
      int var4 = (int)HashCommon.mix(var2 ^ -7046029254386353131L) & 8191;
      if (this.field460[var4] == this.field462 && this.field458[var4] == var2 && this.field459[var4] != null) {
         return this.field459[var4];
      }

      VoxelShape var5 = this.getBlockState(var1).getCollisionShape(this, var1, this.field465);
      this.field458[var4] = var2;
      this.field459[var4] = var5;
      this.field460[var4] = this.field462;
      return var5;
   }

   public BlockState getBlockState(BlockPos var1) {
      if (Minecraft.getInstance().level == null) {
         return Blocks.AIR.defaultBlockState();
      }

      int var2 = Minecraft.getInstance().player == null ? Integer.MIN_VALUE : Minecraft.getInstance().player.tickCount;
      if (var2 != this.field456 || this.field457 != Minecraft.getInstance().level) {
         this.field456 = var2;
         this.field457 = Minecraft.getInstance().level;
         this.invalidate();
      }

      long var3 = var1.asLong();
      int var5 = (int)HashCommon.mix(var3) & 8191;
      BlockState var6 = this.field455[var5];
      if (var6 != null && this.field454[var5] == var3) {
         return var6;
      }

      BlockState var7 = Minecraft.getInstance().level.getBlockState(var1);
      this.field454[var5] = var3;
      this.field455[var5] = var7;
      return var7;
   }

   public void invalidate() {
      Arrays.fill(this.field455, null);
      this.field462++;
   }

   private RecoveredEuClass() {
      this.field458 = new long[8192];
      this.field459 = new VoxelShape[8192];
      this.field460 = new int[8192];
   }

   public static void initialize() {
      INSTANCE = new RecoveredEuClass();
   }

   static {
      initialize();
   }
}
