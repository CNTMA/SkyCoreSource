package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftMixin_s {
   @Accessor("rightClickDelay")
   int skycore$getRightClickDelay();

   @Accessor("rightClickDelay")
   void skycore$setRightClickDelay(int var1);

   @Accessor("missTime")
   int skycore$getMissTime();

   @Accessor("missTime")
   void skycore$setMissTime(int var1);

   @Mutable
   @Accessor("user")
   void skycore$setUser(User var1);
}
