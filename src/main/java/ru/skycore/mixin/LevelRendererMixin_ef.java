package ru.skycore.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.module.render.BlockOverlayModule;
import ru.skycore.module.render.FireFlyModule;
import ru.skycore.module.render.FocusModule;
import ru.skycore.module.render.KillEffectModule;
import ru.skycore.module.render.MotionBlurModule;
import ru.skycore.module.render.ParticlesModule;
import ru.skycore.module.render.WorldTweaksModule;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin_ef {
   public LevelRendererMixin_ef() {
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void skycore$renderWorldTweaks(
      GraphicsResourceAllocator var1,
      DeltaTracker var2,
      boolean var3,
      CameraRenderState var4,
      Matrix4fc var5,
      GpuBufferSlice var6,
      Vector4f var7,
      boolean var8,
      CallbackInfo var9
   ) {
      WorldTweaksModule var10 = WorldTweaksModule.enabled();
      if (var10 != null) {
         var10.renderWorldEnd(var4);
      }

      FocusModule var11 = FocusModule.enabled();
      if (var11 != null) {
         var11.renderer().render(var4);
      }

      SkycoreClient.modules().get(MotionBlurModule.class).ifPresent(var0 -> var0.renderer().render());
      ParticlesModule.INSTANCE.render();
      KillEffectModule.INSTANCE.render(var2.getGameTimeDeltaPartialTick(true));
      FireFlyModule.INSTANCE.renderWorld();
      SkycoreClient.modules().get(BlockOverlayModule.class).ifPresent(var1x -> var1x.render(var4));
   }
}
