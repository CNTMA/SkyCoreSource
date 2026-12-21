package ru.skycore.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.client.SkycoreClient;
import ru.skycore.event.RenderFrameEvent;
import ru.skycore.module.render.ArrowsModule;
import ru.skycore.module.render.DamageIndicatorModule;
import ru.skycore.module.render.ItemHLModule;
import ru.skycore.module.render.NameTagsModule;
import ru.skycore.module.render.PredictionModule;
import ru.skycore.module.render.WaypointModule;
import ru.skycore.recovered.RecoveredMpClass;

@Mixin(Gui.class)
public abstract class GuiMixin_at {
   @Shadow
   @Final
   private GuiRenderState guiRenderState;

   public GuiMixin_at() {
   }

   @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
   private void skycore$blockAutoBagInventory(Screen var1, CallbackInfo var2) {
      if (RecoveredMpClass.active() && (var1 instanceof InventoryScreen || var1 instanceof CreativeModeInventoryScreen)) {
         var2.cancel();
      }
   }

   @Inject(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
         shift = Shift.AFTER
      )
   )
   private void skycore$postRenderEvent(DeltaTracker var1, boolean var2, boolean var3, CallbackInfo var4) {
      SkycoreClient.modules().get(NameTagsModule.class).ifPresent(var2x -> var2x.render(this.guiRenderState, var1));
      SkycoreClient.modules().get(ItemHLModule.class).ifPresent(var2x -> var2x.render(this.guiRenderState, var1));
      ArrowsModule.INSTANCE.render(this.guiRenderState, var1);
      DamageIndicatorModule.INSTANCE.render(this.guiRenderState, var1);
      SkycoreClient.modules().get(WaypointModule.class).ifPresent(var2x -> var2x.render(this.guiRenderState, var1));
      PredictionModule.INSTANCE.render(this.guiRenderState, var1);
      if (SkycoreClient.interfaceRenderer() != null) {
         SkycoreClient.interfaceRenderer().render(this.guiRenderState, var1);
      }

      SkycoreClient.events().post(new RenderFrameEvent(Minecraft.getInstance(), var1));
   }
}
