package ru.skycore.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.module.render.AnimationModule;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin_eo {
   @Unique
   private long skycore$openTime;
   @Unique
   private boolean skycore$contentScaled;
   @Unique
   private boolean skycore$backgroundScaled;

   public InventoryScreenMixin_eo() {
   }

   @Unique
   private boolean skycore$scale(GuiGraphicsExtractor var1) {
      if (!AnimationModule.INSTANCE.inventoryEnabled()) {
         this.skycore$openTime = 0L;
         return false;
      }

      if (this.skycore$openTime == 0L) {
         this.skycore$openTime = System.nanoTime();
      }

      float var2 = 0.5F + 0.5F * AnimationModule.cubicOut(this.skycore$openTime);
      if (var2 >= 1.0F) {
         return false;
      }

      Matrix3x2fStack var3 = var1.pose();
      var3.pushMatrix();
      float var4 = var1.guiWidth() * 0.5F;
      float var5 = var1.guiHeight() * 0.5F;
      var3.translate(var4, var5).scale(var2, var2).translate(-var4, -var5);
      return true;
   }

   @Inject(
      method = "extractBackground",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractRecipeBookScreen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
         shift = Shift.AFTER
      )
   )
   private void skycore$scalePanel(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.skycore$backgroundScaled = !this.skycore$contentScaled && this.skycore$scale(var1);
   }

   @Redirect(
      method = "extractEntityInInventoryFollowsMouse",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3fc;Lorg/joml/Quaternionfc;Lorg/joml/Quaternionfc;IIII)V"
      )
   )
   private static void skycore$scalePlayerPreview(
      GuiGraphicsExtractor var0,
      EntityRenderState var1,
      float var2,
      Vector3fc var3,
      Quaternionfc var4,
      Quaternionfc var5,
      int var6,
      int var7,
      int var8,
      int var9
   ) {
      if (AnimationModule.INSTANCE.inventoryEnabled() && Minecraft.getInstance().gui.screen() instanceof InventoryScreen) {
         Matrix3x2fStack var10 = var0.pose();
         float var11 = var10.m00();
         if (var11 > 0.0F && var11 < 1.0F && Math.abs(var10.m11() - var11) < 1.0E-4F && Math.abs(var10.m01()) < 1.0E-4F && Math.abs(var10.m10()) < 1.0E-4F) {
            var0.entity(
               var1,
               var2 * var11,
               var3,
               var4,
               var5,
               Math.round(var6 * var11 + var10.m20()),
               Math.round(var7 * var11 + var10.m21()),
               Math.round(var8 * var11 + var10.m20()),
               Math.round(var9 * var11 + var10.m21())
            );
            return;
         }
      }

      var0.entity(var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   @Inject(method = "extractBackground", at = @At("RETURN"))
   private void skycore$endPanel(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.skycore$backgroundScaled) {
         var1.pose().popMatrix();
      }

      this.skycore$backgroundScaled = false;
   }

   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void skycore$scaleContents(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      this.skycore$contentScaled = this.skycore$scale(var1);
   }

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void skycore$endContents(GuiGraphicsExtractor var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.skycore$contentScaled) {
         var1.pose().popMatrix();
      }

      this.skycore$contentScaled = false;
   }
}
