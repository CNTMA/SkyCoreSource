package ru.skycore.mixin;

import net.minecraft.client.Options;
import net.minecraft.client.PreferredGraphicsApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Options.class)
public interface OptionsMixin_v {
   @Accessor("preferredGraphicsBackendFromStartup")
   PreferredGraphicsApi skycore$getStartupGraphicsBackend();

   @Accessor("preferredGraphicsBackendFromStartup")
   void skycore$setStartupGraphicsBackend(PreferredGraphicsApi var1);

   @Accessor("exclusiveFullscreenFromStartup")
   boolean skycore$getStartupExclusiveFullscreen();

   @Accessor("exclusiveFullscreenFromStartup")
   void skycore$setStartupExclusiveFullscreen(boolean var1);
}
