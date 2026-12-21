package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.combat.CrystalAuraModule;
import ru.skycore.recovered.RecoveredEaClass;

@Mixin(Inventory.class)
public abstract class InventoryMixin_bx {
   public InventoryMixin_bx() {
   }

   @Inject(method = "setSelectedSlot", at = @At("HEAD"))
   private void skycore$manualHotbarSelection(int var1, CallbackInfo var2) {
      LocalPlayer var3 = Minecraft.getInstance().player;
      if (var3 != null && var3.getInventory() == (Object)this && !RecoveredEaClass.isInternalSlotChange()) {
         CrystalAuraModule.INSTANCE.onUserHotbarSelection(var1);
      }
   }
}
