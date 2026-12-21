package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.player.ItemScrollerModule;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin_eq {
   @Shadow
   public Slot hoveredSlot;
   @Shadow
   public int leftPos;
   @Shadow
   public int topPos;
   private long skycore$lastScroll;

   public AbstractContainerScreenMixin_eq() {
   }

   @Shadow
   public abstract void slotClicked(Slot var1, int var2, int var3, ContainerInput var4);

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void skycore$scrollItems(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      ItemScrollerModule var6 = ItemScrollerModule.INSTANCE;
      Minecraft var7 = Minecraft.getInstance();
      long var8 = var7.getWindow().handle();
      if (var6.isEnabled()
         && this.hoveredSlot != null
         && this.hoveredSlot.hasItem()
         && GLFW.glfwGetMouseButton(var8, 0) == 1
         && (GLFW.glfwGetKey(var8, 340) == 1 || GLFW.glfwGetKey(var8, 344) == 1)) {
         long var10 = Math.round(var6.delay.get() * 10.0);
         if (System.currentTimeMillis() - this.skycore$lastScroll >= var10) {
            this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 0, ContainerInput.QUICK_MOVE);
            this.skycore$lastScroll = System.currentTimeMillis();
         }
      }
   }

   @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
   private void skycore$dragItems(MouseButtonEvent var1, double var2, double var4, CallbackInfoReturnable<Boolean> var6) {
      if (ItemScrollerModule.INSTANCE.isEnabled() && var1.button() == 0 && var1.hasShiftDown()) {
         AbstractContainerScreen var7 = (AbstractContainerScreen)(Object)this;
         Slot var8 = null;
         double var9 = var1.x() - this.leftPos;
         double var11 = var1.y() - this.topPos;

         for (Slot var14 : var7.getMenu().slots) {
            if (var14.isActive() && var9 >= var14.x - 1 && var9 < var14.x + 17 && var11 >= var14.y - 1 && var11 < var14.y + 17) {
               var8 = var14;
               break;
            }
         }

         if (var8 != null && var8.hasItem()) {
            long var17 = Math.round(ItemScrollerModule.INSTANCE.delay.get() * 10.0);
            long var15 = System.currentTimeMillis();
            if (var15 - this.skycore$lastScroll < var17) {
               var6.setReturnValue(true);
            } else {
               this.slotClicked(var8, var8.index, 0, ContainerInput.QUICK_MOVE);
               this.skycore$lastScroll = var15;
               var6.setReturnValue(true);
            }
         }
      }
   }
}
