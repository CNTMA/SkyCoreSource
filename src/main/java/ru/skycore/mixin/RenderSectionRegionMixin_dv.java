package ru.skycore.mixin;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredJxClass;

@Mixin(RenderSectionRegion.class)
public abstract class RenderSectionRegionMixin_dv {
   public RenderSectionRegionMixin_dv() {
   }

   @Inject(method = "getBlockTint", at = @At("RETURN"), cancellable = true)
   private void skycore$winterGrass(BlockPos var1, ColorResolver var2, CallbackInfoReturnable<Integer> var3) {
      if (!RecoveredJxClass.autumnEnabled() || var2 != BiomeColors.GRASS_COLOR_RESOLVER && var2 != BiomeColors.FOLIAGE_COLOR_RESOLVER) {
         if (RecoveredJxClass.snowEnabled() && (var2 == BiomeColors.GRASS_COLOR_RESOLVER || var2 == BiomeColors.FOLIAGE_COLOR_RESOLVER)) {
            if (var2 == BiomeColors.FOLIAGE_COLOR_RESOLVER) {
               var3.setReturnValue(var3.getReturnValueI() & 0xFF000000 | 10859953);
            } else {
               int var12 = var3.getReturnValueI();
               int var5 = var12 >>> 16 & 0xFF;
               int var13 = var12 >>> 8 & 0xFF;
               int var14 = var12 & 0xFF;
               float var15 = var5 * 0.2126F + var13 * 0.7152F + var14 * 0.0722F;
               int var9 = Math.clamp(Math.round(var5 * 0.16F + var15 * 0.2F + 88.96F), 0, 255);
               int var10 = Math.clamp(Math.round(var13 * 0.16F + var15 * 0.2F + 96.64F), 0, 255);
               int var11 = Math.clamp(Math.round(var14 * 0.16F + var15 * 0.2F + 93.439995F), 0, 255);
               var3.setReturnValue(var12 & 0xFF000000 | var9 << 16 | var10 << 8 | var11);
            }
         }
      } else {
         double var4 = 0.5 + 0.24 * Math.sin(var1.getX() * 0.09) + 0.2 * Math.cos(var1.getZ() * 0.11);
         int var6 = (int)(155.0 + 75.0 * var4);
         int var7 = (int)(48.0 + 100.0 * var4);
         int var8 = (int)(21.0 + 19.0 * var4);
         if (var2 == BiomeColors.GRASS_COLOR_RESOLVER) {
            var6 = (int)(var6 * 0.83);
            var7 = (int)(var7 * 0.86);
         }

         var3.setReturnValue(var3.getReturnValueI() & 0xFF000000 | var6 << 16 | var7 << 8 | var8);
      }
   }
}
