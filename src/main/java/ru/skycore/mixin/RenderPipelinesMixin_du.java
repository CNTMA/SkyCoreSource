package ru.skycore.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredNiClass;
import ru.skycore.recovered.RecoveredNmClass;
import ru.skycore.recovered.RecoveredNqClass;
import ru.skycore.recovered.RecoveredOmClass;
import ru.skycore.recovered.RecoveredOnClass;
import ru.skycore.recovered.RecoveredOpClass;
import ru.skycore.recovered.RecoveredPbClass;
import ru.skycore.recovered.RecoveredPgClass;
import ru.skycore.recovered.RecoveredPsClass;
import ru.skycore.recovered.RecoveredPwClass;
import ru.skycore.recovered.RecoveredPyClass;
import ru.skycore.recovered.RecoveredQaClass;
import ru.skycore.recovered.RecoveredQcClass;
import ru.skycore.recovered.RecoveredQdClass;
import ru.skycore.recovered.RecoveredQkClass;
import ru.skycore.recovered.RecoveredQlClass;
import ru.skycore.recovered.RecoveredQmClass;
import ru.skycore.recovered.RecoveredQoClass;

@Mixin(RenderPipelines.class)
public abstract class RenderPipelinesMixin_du {
   public RenderPipelinesMixin_du() {
   }

   @Shadow
   private static RenderPipeline register(RenderPipeline var0) {
      throw new AssertionError();
   }

   @Inject(method = "<clinit>", at = @At("TAIL"))
   private static void registerSkycorePipelines(CallbackInfo var0) {
      register(RecoveredNqClass.RECT);
      register(RecoveredNqClass.RING);
      register(RecoveredNqClass.TEXT);
      register(RecoveredNqClass.TEXTURE);
      register(RecoveredNqClass.SKYCORE_TAG_RECT);
      register(RecoveredNqClass.SKYCORE_TAG_HEAD);
      register(RecoveredNqClass.GLASS_SHADOW);
      register(RecoveredNqClass.BLUR_RECT);
      register(RecoveredNqClass.MATTE_BLUR_RECT);
      register(RecoveredNqClass.COLOR_GRID);
      register(RecoveredNqClass.MENU_BACKGROUND);
      register(RecoveredNqClass.GUI_BLUR_DOWN);
      register(RecoveredNqClass.GUI_BLUR_UP);
      register(RecoveredNqClass.GUI_MATTE_BLUR_DOWN);
      register(RecoveredNqClass.GUI_MATTE_BLUR_UP);

      for (RenderPipeline var4 : RecoveredNqClass.itemDownscaleVariants()) {
         register(var4);
      }

      register(RecoveredOmClass.pipeline());
      register(RecoveredOnClass.pipeline());
      register(RecoveredOpClass.pipeline());

      for (RenderPipeline var12 : RecoveredPbClass.pipelines()) {
         register(var12);
      }

      for (RenderPipeline var13 : RecoveredNiClass.all()) {
         register(var13);
      }

      for (RenderPipeline var14 : RecoveredNmClass.pipelines()) {
         register(var14);
      }

      for (RenderPipeline var22 : RecoveredPgClass.pipelines()) {
         register(var22);
      }

      for (RenderPipeline var23 : RecoveredQoClass.pipelines()) {
         register(var23);
      }

      for (RenderPipeline var24 : RecoveredQmClass.all()) {
         register(var24);
      }

      register(RecoveredQlClass.pipeline());
      register(RecoveredQlClass.crystalPipeline());
      register(RecoveredQlClass.crystalGlowPipeline());
      register(RecoveredQcClass.pipeline());

      for (RenderPipeline var18 : RecoveredQkClass.pipelines()) {
         register(var18);
      }

      register(RecoveredPwClass.pipeline());
      register(RecoveredQaClass.FOG_BLUR);
      register(RecoveredPyClass.FOCUS_BLUR);
      register(RecoveredPsClass.FOG);
      register(RecoveredPsClass.RAIN_GROUND);
      register(RecoveredPsClass.IMPULSE);
      register(RecoveredPsClass.RAIN_STREAK);
      register(RecoveredQdClass.MOTION_BLUR);
      register(RecoveredQdClass.MOTION_BLUR_BLIT);
   }
}
