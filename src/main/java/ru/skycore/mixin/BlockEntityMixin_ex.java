package ru.skycore.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredRlClass;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin_ex {
   public BlockEntityMixin_ex() {
   }

   @Inject(method = "loadStatic", at = @At("HEAD"))
   private static void pasta$normalizeSkullProfileOnChunkLoad(
      BlockPos var0, BlockState var1, CompoundTag var2, Provider var3, CallbackInfoReturnable<BlockEntity> var4
   ) {
      RecoveredRlClass.normalize(var2);
   }
}
