package ru.skycore.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredJxClass;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin_fr {
   public ClientLevelMixin_fr() {
   }

   @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
   private void skycore$snowCollapse(BlockPos var1, BlockState var2, BlockState var3, int var4, CallbackInfo var5) {
      if (RecoveredJxClass.snowEnabled() && !var2.isAir() && var3.isAir()) {
         RecoveredJxClass.INSTANCE.onSupportBroken(var1, var2);
      }
   }
}
