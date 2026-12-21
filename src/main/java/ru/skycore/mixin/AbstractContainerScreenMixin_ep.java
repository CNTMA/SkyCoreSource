package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.skycore.module.player.ChestStealerModule;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin_ep extends Screen {
   @Shadow
   public int leftPos;
   @Shadow
   public int topPos;
   @Shadow
   @Final
   public int imageWidth;
   @Shadow
   @Final
   public int imageHeight;
   @Unique
   private boolean skycore$toolPressed;
   @Unique
   private Button skycore$storeButton;
   @Unique
   private Button skycore$dropButton;

   public AbstractContainerScreenMixin_ep() {
      super(Component.empty());
   }

   @Unique
   private AbstractContainerScreen<?> skycore$container() {
      return (AbstractContainerScreen<?>)(Object)this;
   }

   @Unique
   private boolean skycore$isChest() {
      return this.skycore$container().getMenu() instanceof ChestMenu;
   }

   @Unique
   private boolean skycore$hasTools() {
      return this.skycore$isChest() || (Object)this instanceof InventoryScreen;
   }

   @Unique
   private void skycore$layoutButtons() {
      if (this.skycore$hasTools()) {
         if (this.skycore$dropButton == null) {
            this.skycore$dropButton = Button.builder(Component.literal("Выкинуть всё"), var1x -> this.skycore$performTool(true)).bounds(0, 0, 90, 20).build();
         }

         if (this.skycore$isChest() && this.skycore$storeButton == null) {
            this.skycore$storeButton = Button.builder(Component.literal("Сложить всё"), var1x -> this.skycore$performTool(false)).bounds(0, 0, 90, 20).build();
         }

         boolean var1 = this.skycore$isChest();
         int var2 = this.leftPos + (this.imageWidth - 90) / 2;
         int var3 = this.topPos >= 24 ? this.topPos - 24 : Math.min(this.height - 20, this.topPos + this.imageHeight + 4);
         boolean var4 = false;
         if (var1) {
            if (this.leftPos + this.imageWidth + 94 <= this.width) {
               var2 = this.leftPos + this.imageWidth + 4;
               var4 = true;
            } else if (this.leftPos >= 94) {
               var2 = this.leftPos - 94;
               var4 = true;
            } else {
               var2 = Math.max(0, (this.width - 184) / 2);
            }

            if (var4) {
               var3 = this.topPos + (this.imageHeight - 44) / 2;
            }

            this.skycore$storeButton.setPosition(var2, var3);
            this.skycore$storeButton.visible = var2 >= 0 && var2 + 90 <= this.width && var3 >= 0 && var3 + 20 <= this.height;
            if (var4) {
               var3 += 24;
            } else {
               var2 += 94;
            }
         }

         if (!var1) {
            var2 = Math.max(0, Math.min(this.width - 90, var2));
         }

         this.skycore$dropButton.setPosition(var2, var3);
         this.skycore$dropButton.visible = var2 >= 0 && var2 + 90 <= this.width && var3 >= 0 && var3 + 20 <= this.height;
      }
   }

   @Inject(method = "extractContents", at = @At("RETURN"))
   private void skycore$drawInventoryTools(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.skycore$hasTools() && Minecraft.getInstance().player != null) {
         this.skycore$layoutButtons();
         var1.nextStratum();
         if (this.skycore$isChest()) {
            this.skycore$storeButton.extractRenderState(var1, var2, var3, var4);
         }

         this.skycore$dropButton.extractRenderState(var1, var2, var3, var4);
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void skycore$clickInventoryTools(MouseButtonEvent var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this.skycore$hasTools() && var1.button() == 0) {
         this.skycore$layoutButtons();
         Button var4 = this.skycore$dropButton.isMouseOver(var1.x(), var1.y())
            ? this.skycore$dropButton
            : (this.skycore$isChest() && this.skycore$storeButton.isMouseOver(var1.x(), var1.y()) ? this.skycore$storeButton : null);
         if (var4 != null) {
            this.skycore$toolPressed = true;
            if (!var2) {
               var4.mouseClicked(var1, false);
            }

            var3.setReturnValue(true);
         }
      }
   }

   @Unique
   private void skycore$performTool(boolean var1) {
      ChestStealerModule.INSTANCE.startManual(this.skycore$container(), var1);
   }

   @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
   private void skycore$releaseInventoryTools(MouseButtonEvent var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1.button() == 0 && this.skycore$toolPressed) {
         this.skycore$toolPressed = false;
         var2.setReturnValue(true);
      }
   }
}
