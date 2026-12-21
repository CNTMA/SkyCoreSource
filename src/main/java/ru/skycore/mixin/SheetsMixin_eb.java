package ru.skycore.mixin;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState.ChestMaterialType;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.recovered.RecoveredJxClass;

@Mixin(Sheets.class)
public abstract class SheetsMixin_eb {
   private static final SpriteId SKYCORE_WINTER_ENDER = Sheets.CHEST_MAPPER.apply(Identifier.parse("skycore:winter_ender"));

   public SheetsMixin_eb() {
   }

   @Inject(method = "chooseSprite", at = @At("HEAD"), cancellable = true)
   private static void skycore$winterChest(ChestMaterialType var0, ChestType var1, CallbackInfoReturnable<SpriteId> var2) {
      if (RecoveredJxClass.snowEnabled()) {
         var2.setReturnValue(var0 == ChestMaterialType.ENDER_CHEST ? SKYCORE_WINTER_ENDER : (SpriteId)Sheets.CHEST_CHRISTMAS.select(var1));
      }
   }
}
