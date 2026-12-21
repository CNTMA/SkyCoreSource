package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.AnimationModule;
import ru.skycore.module.render.NoRenderModule_jv;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin_ck {
   public LevelRendererMixin_ck() {
   }

   @Inject(method = "submitFeatures", at = @At("HEAD"))
   private void skycore$beginBlockAnimationFrame(LevelRenderState var1, SubmitNodeCollector var2, boolean var3, CallbackInfo var4) {
      AnimationModule.INSTANCE.beginBlockAnimationFrame();
   }

   @WrapOperation(
      method = "submitBlockOutline",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"
      )
   )
   private void skycore$syncMiningOutline(
      LevelRenderer var1,
      PoseStack var2,
      SubmitNodeCollector var3,
      RenderType var4,
      BlockOutlineRenderState var5,
      int var6,
      float var7,
      boolean var8,
      Operation<Void> var9
   ) {
      AnimationModule var10 = AnimationModule.INSTANCE;
      Minecraft var11 = Minecraft.getInstance();
      BlockPos var12 = var5.pos();
      if (var11.level == null || !NoRenderModule_jv.shouldHideGrass(var11.level.getBlockState(var12))) {
         if (var11.level != null && var11.gameMode != null && var10.isLocalBreaking(var12)) {
            BlockState var13 = var11.level.getBlockState(var12);
            if (!NoRenderModule_jv.shouldHideGrass(var13)) {
               if (!var13.isAir() && !var13.hasBlockEntity() && var13.getRenderShape() == RenderShape.MODEL) {
                  var2.pushPose();

                  try {
                     Vec3 var14 = var13.getOffset(var12);
                     var2.translate(var14);
                     var10.transformCracks(var2, var10.wobbleDegrees(var12, Math.max(0, var11.gameMode.getDestroyStage())));
                     var2.translate(-var14.x, -var14.y, -var14.z);
                     var9.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8});
                  } finally {
                     var2.popPose();
                  }
               } else {
                  var9.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8});
               }
            }
         } else {
            var9.call(new Object[]{var1, var2, var3, var4, var5, var6, var7, var8});
         }
      }
   }

   @Inject(method = "submitBlockDestroyAnimation", at = @At("HEAD"))
   private void skycore$heldBlockWithoutVanillaCracks(PoseStack var1, SubmitNodeCollector var2, LevelRenderState var3, CallbackInfo var4) {
      AnimationModule.INSTANCE.renderHeldBlockWhenCracksMissing(var1, var2, var3);
   }

   @WrapOperation(
      method = "submitBlockDestroyAnimation",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitBreakingBlockModel(Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/util/List;I)V"
      ),
      require = 0
   )
   private void skycore$wobbleBreakingBlock(
      SubmitNodeCollector var1, PoseStack var2, List<BlockStateModelPart> var3, int var4, Operation<Void> var5, @Local BlockPos var6
   ) {
      AnimationModule var7 = AnimationModule.INSTANCE;
      if (!var7.isLocalBreaking(var6)) {
         var5.call(new Object[]{var1, var2, var3, var4});
      } else {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.level == null) {
            var5.call(new Object[]{var1, var2, var3, var4});
         } else {
            BlockState var9 = var8.level.getBlockState(var6);
            if (!NoRenderModule_jv.shouldHideGrass(var9)) {
               if (!var9.isAir() && !var9.hasBlockEntity() && var9.getRenderShape() == RenderShape.MODEL) {
                  var7.renderWobblingBlock(var2, var1, var6, var9, var4);
                  float var10 = var7.wobbleDegrees(var6, var4);
                  var2.pushPose();

                  try {
                     var7.transformCracks(var2, var10);
                     var5.call(new Object[]{var1, var2, var3, var4});
                  } finally {
                     var2.popPose();
                  }
               } else {
                  var5.call(new Object[]{var1, var2, var3, var4});
               }
            }
         }
      }
   }
}
