package ru.skycore.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraMixin_e {
   @Invoker("setRotation")
   void skycore$invokeSetRotation(float var1, float var2);
}
