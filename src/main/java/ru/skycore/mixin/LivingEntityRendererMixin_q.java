package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererMixin_q {
   @Invoker("setupRotations")
   void skycore$invokeSetupRotations(LivingEntityRenderState var1, PoseStack var2, float var3, float var4);

   @Invoker("scale")
   void skycore$invokeScale(LivingEntityRenderState var1, PoseStack var2);
}
