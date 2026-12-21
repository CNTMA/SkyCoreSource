package ru.skycore.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.special.PlayerHeadSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.skycore.recovered.RecoveredRlClass;
import ru.skycore.recovered.RecoveredXhClass;
import ru.skycore.render.PlayerHeadSkinCache;

@Mixin(targets = "net.minecraft.client.renderer.item.ItemStackRenderState$LayerRenderState")
public abstract class LayerRenderStateMixin_ez {
   @Shadow
   private SpecialModelRenderer<Object> specialRenderer;
   @Shadow
   private Object argumentForSpecialRendering;
   @Unique
   private String pasta$boundHeadUrl;

   public LayerRenderStateMixin_ez() {
   }

   @Inject(method = "setupSpecialModel", at = @At("TAIL"))
   private void pasta$afterSetup(SpecialModelRenderer<?> var1, Object var2, CallbackInfo var3) {
      if (!pasta$isPlayerHeadRenderer(var1)) {
         this.pasta$boundHeadUrl = null;
      } else {
         this.pasta$bindHeadUrl(RecoveredXhClass.peek());
         this.pasta$replaceIfHead();
      }
   }

   @Inject(method = "submit", at = @At("HEAD"))
   private void pasta$beforeSubmit(PoseStack var1, SubmitNodeCollector var2, int var3, int var4, int var5, CallbackInfo var6) {
      if (pasta$isPlayerHeadRenderer(this.specialRenderer)) {
         this.pasta$replaceIfHead();
      }
   }

   @Unique
   private void pasta$bindHeadUrl(ItemStack var1) {
      if (var1 != null && !var1.isEmpty()) {
         RecoveredRlClass.fixItemStack(var1);
         this.pasta$boundHeadUrl = PlayerHeadSkinCache.urlFromStack(var1);
      }
   }

   @Unique
   private void pasta$replaceIfHead() {
      SpecialModelRenderer var1 = this.specialRenderer;
      if (pasta$isPlayerHeadRenderer(var1) && this.argumentForSpecialRendering instanceof RenderInfo var3) {
         ItemStack var4 = RecoveredXhClass.peek();
         if (this.pasta$boundHeadUrl == null && var4 != null) {
            this.pasta$bindHeadUrl(var4);
         }

         Minecraft var5 = Minecraft.getInstance();
         if (var5 != null) {
            PlayerSkinRenderCache var6 = var5.playerSkinRenderCache();
            String var7 = this.pasta$boundHeadUrl;
            if (var7 == null && var4 != null) {
               var7 = PlayerHeadSkinCache.urlFromStack(var4);
               this.pasta$boundHeadUrl = var7;
            }

            if (var7 != null) {
               RenderInfo var8 = PlayerHeadSkinCache.renderInfoForUrl(var6, var7, var4, var3);
               if (var8 != null) {
                  this.argumentForSpecialRendering = var8;
               }
            }
         }
      }
   }

   @Unique
   private static boolean pasta$isPlayerHeadRenderer(SpecialModelRenderer<?> var0) {
      return var0 != null && var0.getClass() == PlayerHeadSpecialRenderer.class;
   }
}
