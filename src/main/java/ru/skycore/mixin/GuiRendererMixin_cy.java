package ru.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.SamplerCache;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredMqClass;
import ru.skycore.recovered.RecoveredMsClass;
import ru.skycore.recovered.RecoveredNqClass;
import ru.skycore.recovered.RecoveredPhClass;
import ru.skycore.recovered.RecoveredUlClass;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin_cy {
   @Shadow
   @Final
   private List<?> draws;
   @Unique
   private final IntList skycore$backdropSplits = new IntArrayList();
   @Unique
   private final IntList skycore$backdropKinds = new IntArrayList();
   @Unique
   private int skycore$previousBackdropKind;
   @Unique
   private boolean skycore$openingBackdropCaptured;

   public GuiRendererMixin_cy() {
   }

   @Inject(method = "prepare", at = @At("HEAD"))
   private void skycore$resetGlassSplits(CallbackInfo var1) {
      this.skycore$backdropSplits.clear();
      this.skycore$backdropKinds.clear();
      this.skycore$previousBackdropKind = 0;
      this.skycore$openingBackdropCaptured = false;
   }

   @Inject(method = "addElementToMesh", at = @At("HEAD"))
   private void skycore$markGlassRuns(GuiElementRenderState var1, CallbackInfo var2) {
      int var3 = skycore$backdropKind(var1.pipeline());
      if (var3 != 0 && var3 != this.skycore$previousBackdropKind) {
         this.skycore$backdropSplits.add(this.draws.size());
         this.skycore$backdropKinds.add(var3);
      }

      this.skycore$previousBackdropKind = var3;
   }

   @WrapOperation(
      method = "draw",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;executeDrawRange(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;II)V"
      )
   )
   private void skycore$captureBackdropBeforeGlassRuns(
      GuiRenderer var1, Supplier<String> var2, RenderTarget var3, GpuBufferSlice var4, int var5, int var6, Operation<Void> var7
   ) {
      int var8 = var5;

      for (int var9 = 0; var9 < this.skycore$backdropSplits.size(); var9++) {
         int var10 = this.skycore$backdropSplits.getInt(var9);
         if (var10 >= var8 && var10 < var6) {
            if (var10 > var8) {
               var7.call(new Object[]{var1, var2, var3, var4, var8, var10});
            }

            if (this.skycore$backdropKinds.getInt(var9) == 2) {
               RecoveredMsClass.captureNow();
            } else if (!RecoveredUlClass.stabilizeOpeningBlur() || !this.skycore$openingBackdropCaptured) {
               RecoveredMqClass.captureNow();
               this.skycore$openingBackdropCaptured = true;
            }

            var8 = var10;
         }
      }

      if (var8 < var6) {
         var7.call(new Object[]{var1, var2, var3, var4, var8, var6});
      }
   }

   @ModifyArg(
      method = "submitBlitFromItemAtlas",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"
      ),
      index = 11
   )
   private int skycore$fadeItemBlit(int var1, @Local(argsOnly = true) GuiItemRenderState var2) {
      float var3 = RecoveredPhClass.consume(var2);
      if (var3 >= 0.999F) {
         return var1;
      }

      int var4 = Math.round(var3 * 255.0F);
      return var4 << 24 | var4 << 16 | var4 << 8 | var4;
   }

   @WrapOperation(
      method = "submitBlitFromItemAtlas",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/SamplerCache;getRepeat(Lcom/mojang/blaze3d/textures/FilterMode;)Lcom/mojang/blaze3d/textures/GpuSampler;"
      )
   )
   private GpuSampler skycore$smoothDownscaledItems(
      SamplerCache var1, FilterMode var2, Operation<GpuSampler> var3, @Local(argsOnly = true) GuiItemRenderState var4
   ) {
      return skycore$isDownscaled(var4) ? (GpuSampler)var3.call(new Object[]{var1, FilterMode.LINEAR}) : (GpuSampler)var3.call(new Object[]{var1, var2});
   }

   @WrapOperation(
      method = "submitBlitFromItemAtlas",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/RenderPipelines;GUI_TEXTURED_PREMULTIPLIED_ALPHA:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"
      )
   )
   private RenderPipeline skycore$bicubicDownscalePipeline(Operation<RenderPipeline> var1, @Local(argsOnly = true) GuiItemRenderState var2) {
      return skycore$isDownscaled(var2)
         ? RecoveredNqClass.itemDownscale(Minecraft.getInstance().getWindow().getGuiScale())
         : (RenderPipeline)var1.call(new Object[0]);
   }

   @Unique
   private static int skycore$backdropKind(RenderPipeline var0) {
      if (var0 == RecoveredNqClass.MATTE_BLUR_RECT) {
         return 2;
      } else {
         return var0 != RecoveredNqClass.BLUR_RECT && var0 != RecoveredNqClass.GLASS_SHADOW ? 0 : 1;
      }
   }

   @Unique
   private static boolean skycore$isDownscaled(GuiItemRenderState var0) {
      return var0.pose().m00 < 0.999F;
   }
}
