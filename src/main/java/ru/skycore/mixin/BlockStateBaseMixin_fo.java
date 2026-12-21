package ru.skycore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.movement.WebIgnoreModule;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(BlockStateBase.class)
public abstract class BlockStateBaseMixin_fo {
   public BlockStateBaseMixin_fo() {
   }

   @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
   private void skycore$hideGrass(CallbackInfoReturnable<RenderShape> var1) {
      BlockState var2 = (BlockState)(Object)this;
      if (NoRenderModule_jv.shouldHideGrass(var2)) {
         var1.setReturnValue(RenderShape.INVISIBLE);
      }
   }

   @Inject(
      method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void skycore$webIgnoreCollision(BlockGetter var1, BlockPos var2, CollisionContext var3, CallbackInfoReturnable<VoxelShape> var4) {
      if (WebIgnoreModule.shouldIgnore((BlockState)(Object)this)) {
         var4.setReturnValue(Shapes.empty());
      }
   }

   @Inject(
      method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
      at = @At("HEAD"),
      cancellable = true,
      require = 0
   )
   private void skycore$webIgnoreOutline(BlockGetter var1, BlockPos var2, CollisionContext var3, CallbackInfoReturnable<VoxelShape> var4) {
      if (WebIgnoreModule.shouldIgnore((BlockState)(Object)this)) {
         var4.setReturnValue(Shapes.empty());
      }
   }

   @Inject(method = "getInteractionShape", at = @At("HEAD"), cancellable = true, require = 0)
   private void skycore$webIgnoreRaycast(BlockGetter var1, BlockPos var2, CallbackInfoReturnable<VoxelShape> var3) {
      if (WebIgnoreModule.shouldIgnore((BlockState)(Object)this)) {
         var3.setReturnValue(Shapes.empty());
      }
   }
}
