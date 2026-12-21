package ru.skycore.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.AnimationModule;
import ru.skycore.recovered.RecoveredRoClass;
import ru.skycore.ui.hud.HotbarHud;

@Mixin(Hud.class)
public abstract class HudMixin_bj {
   public HudMixin_bj() {
   }

   @Inject(method = "extractTabList", at = @At("RETURN"))
   private void skycore$renderClosingTab(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      if (AnimationModule.INSTANCE.tabClosing()) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.level != null && var4.player != null) {
            Scoreboard var5 = var4.level.getScoreboard();
            var1.nextStratum();
            ((Hud)(Object)this).getTabList().extractRenderState(var1, var1.guiWidth(), var5, var5.getDisplayObjective(DisplaySlot.LIST));
         }
      }
   }

   @Inject(method = "extractItemHotbar", at = @At("HEAD"), cancellable = true)
   private void skycore$hideVanillaHotbar(CallbackInfo var1) {
      if (HotbarHud.shouldReplaceVanilla()) {
         var1.cancel();
      }
   }

   @Inject(method = "extractHotbarAndDecorations", at = @At("HEAD"))
   private void skycore$moveHotbarDecorationsStart(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      var1.pose().pushMatrix();
      var1.pose().translate(HotbarHud.vanillaHudOffsetX(), HotbarHud.vanillaHudOffsetY());
   }

   @Inject(method = "extractHotbarAndDecorations", at = @At("RETURN"))
   private void skycore$moveHotbarDecorationsEnd(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      var1.pose().popMatrix();
   }

   @Redirect(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedSlot()I"))
   private int skycore$visualHotbarSelection(Inventory var1) {
      int var2 = RecoveredRoClass.getVisualSlot();
      return var2 >= 0 && var2 <= 8 ? var2 : var1.getSelectedSlot();
   }

   @Redirect(
      method = "extractItemHotbar",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;")
   )
   private ItemStack skycore$visualHotbarStack(Inventory var1, int var2) {
      ItemStack var3 = var1.getItem(var2);
      return RecoveredRoClass.getHotbarSpoofStack(var2, var3);
   }

   @Redirect(
      method = "tick()V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedItem()Lnet/minecraft/world/item/ItemStack;")
   )
   private ItemStack skycore$visualSelectedForHighlight(Inventory var1) {
      if (RecoveredRoClass.shouldSuppressTooltip()) {
         int var2 = RecoveredRoClass.getVisualSlot();
         if (var2 >= 0 && var2 <= 8) {
            return RecoveredRoClass.getHotbarSpoofStack(var2, var1.getItem(var2));
         }
      }

      return var1.getSelectedItem();
   }

   @Inject(method = "extractSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void skycore$hideSelectedItemName(CallbackInfo var1) {
      if (RecoveredRoClass.shouldSuppressTooltip()) {
         var1.cancel();
      }
   }
}
