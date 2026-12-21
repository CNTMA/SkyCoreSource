package ru.skycore.mixin;

import com.mojang.serialization.Codec;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.OptionInstance.IntRange;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin_ae {
   private static final int SKYCORE_MAX_FOV = 150;
   @Shadow
   @Final
   @Mutable
   private OptionInstance<Integer> fov;

   public OptionsMixin_ae() {
   }

   @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
   private void skycore$extendFovRange(Minecraft var1, File var2, CallbackInfo var3) {
      this.fov = new OptionInstance<Integer>("options.fov", OptionInstance.noTooltip(), (var0, var1x) -> {
         return switch (var1x) {
            case 70 -> Options.genericValueLabel(var0, Component.translatable("options.fov.min"));
            case 150 -> Options.genericValueLabel(var0, Component.translatable("options.fov.max"));
            default -> Options.genericValueLabel(var0, var1x);
         };
      }, new IntRange(30, 150), Codec.DOUBLE.xmap(var0 -> (int)(var0 * 40.0 + 70.0), var0 -> (var0.intValue() - 70.0) / 40.0), 70, OptionInstance.NO_ACTION);
   }
}
