package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionCompiler.Results;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.render.NoRenderModule_jv;
import ru.skycore.recovered.RecoveredJxClass;
import ru.skycore.recovered.RecoveredKiClass;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin_dw {
   @Shadow
   @Final
   private BlockStateModelSet blockModelSet;

   public SectionCompilerMixin_dw() {
   }

   @WrapOperation(
      method = "compile",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;"
      )
   )
   private BlockStateModel skycore$winterLeafModel(BlockStateModelSet var1, BlockState var2, Operation<BlockStateModel> var3) {
      return RecoveredKiClass.resolve(var2, (BlockStateModel)var3.call(new Object[]{var1, var2}));
   }

   @Inject(
      method = "compile",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;")
   )
   private void skycore$snow(
      SectionPos var1,
      RenderSectionRegion var2,
      VertexSorting var3,
      SectionBufferBuilderPack var4,
      CallbackInfoReturnable<Results> var5,
      @Local(name = "blockRenderer") ModelBlockRenderer var6,
      @Local(name = "quadOutput") BlockQuadOutput var7,
      @Local(name = "pos") BlockPos var8,
      @Local(name = "blockState") LocalRef<BlockState> var9
   ) {
      if (RecoveredJxClass.snowEnabled() || RecoveredJxClass.autumnEnabled()) {
         BlockState var10 = (BlockState)var9.get();
         if (RecoveredJxClass.autumnEnabled()) {
            if (var10.is(Blocks.GRASS_BLOCK)
               || var10.is(Blocks.DIRT_PATH)
               || var10.is(Blocks.PODZOL)
               || var10.is(Blocks.COARSE_DIRT)
               || var10.is(Blocks.ROOTED_DIRT)) {
               BlockPos var18 = var8.above();
               if (var18.getY() < var2.getMinY() + var2.getHeight()) {
                  BlockState var19 = var2.getBlockState(var18);
                  if (var19.isAir() || var19.getFluidState().isEmpty() && NoRenderModule_jv.shouldHideGrass(var19)) {
                     float var20 = var10.is(Blocks.DIRT_PATH) ? 0.9375F : 1.0F;
                     int var21 = var8.hashCode();
                     BlockState var22 = (BlockState)((BlockState)Blocks.LEAF_LITTER
                           .defaultBlockState()
                           .setValue(BlockStateProperties.SEGMENT_AMOUNT, 3 + Math.floorMod(var21, 2)))
                        .setValue(LeafLitterBlock.FACING, Plane.HORIZONTAL.getRandomDirection(RandomSource.create(var21)));
                     var6.tesselateBlock(
                        var7,
                        SectionPos.sectionRelative(var8.getX()),
                        SectionPos.sectionRelative(var8.getY()) + var20,
                        SectionPos.sectionRelative(var8.getZ()),
                        var2,
                        var18,
                        var22,
                        this.blockModelSet.get(var22),
                        var22.getSeed(var18)
                     );
                  }
               }
            }
         } else if (RecoveredJxClass.snowEnabled()
            && !var10.is(Blocks.SNOW)
            && !var10.is(Blocks.SNOW_BLOCK)
            && var10.getFluidState().isEmpty()
            && !var10.isAir()
            && !var10.canBeReplaced()) {
            BlockPos var11 = var8.above();
            if (var11.getY() < var2.getMinY() + var2.getHeight()) {
               BlockState var12 = var2.getBlockState(var11);
               if (var12.isAir() || var12.canBeReplaced() && var12.getFluidState().isEmpty()) {
                  boolean var13 = var10.getBlock() instanceof LeavesBlock;
                  if (var13 || var10.isFaceSturdy(var2, var8, Direction.UP)) {
                     if (var10.hasProperty(BlockStateProperties.SNOWY) && !(Boolean)var10.getValue(BlockStateProperties.SNOWY)) {
                        var9.set((BlockState)var10.setValue(BlockStateProperties.SNOWY, true));
                     }

                     float var14 = SectionPos.sectionRelative(var8.getX());
                     float var15 = SectionPos.sectionRelative(var8.getY());
                     float var16 = SectionPos.sectionRelative(var8.getZ());
                     BlockState var17 = (BlockState)Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, RecoveredJxClass.snowLayersFor(var11));
                     var6.tesselateBlock(var7, var14, var15 + 1.0F, var16, var2, var11, var17, this.blockModelSet.get(var17), var17.getSeed(var11));
                  }
               }
            }
         }
      }
   }
}
