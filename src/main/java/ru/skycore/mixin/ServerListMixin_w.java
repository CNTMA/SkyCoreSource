package ru.skycore.mixin;

import java.util.List;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerList.class)
public interface ServerListMixin_w {
   @Accessor("serverList")
   List<ServerData> skycore$getServerList();

   @Accessor("hiddenServerList")
   List<ServerData> skycore$getHiddenServerList();
}
