package ru.skycore.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.skycore.recovered.RecoveredNsClass;

@Mixin(LivingEntityRenderState.class)
public abstract class LivingEntityRenderStateMixin_cr implements RecoveredNsClass {
   @Unique
   private boolean skycore$customPlayerHead;

   public LivingEntityRenderStateMixin_cr() {
   }

   @Override
   public boolean skycore$isCustomPlayerHead() {
      return this.skycore$customPlayerHead;
   }

   @Override
   public void skycore$setCustomPlayerHead(boolean var1) {
      this.skycore$customPlayerHead = var1;
   }
}
